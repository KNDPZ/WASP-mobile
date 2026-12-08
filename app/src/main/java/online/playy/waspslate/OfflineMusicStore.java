package online.playy.waspslate;

import android.content.Context;
import android.net.Uri;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.webkit.CookieManager;
import android.webkit.WebResourceResponse;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.DigestInputStream;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/**
 * User-requested offline WASP library. Only authorized same-origin WASP audio
 * URLs are downloaded. Plaintext audio is never written to storage: each
 * 256 KiB block is AES-256-GCM authenticated and encrypted under a nonexportable
 * Android Keystore key. A SHA-256 of the original audio is retained for
 * download integrity. This is at-rest protection, NOT DRM.
 */
final class OfflineMusicStore {
    private static final String KEY_ALIAS="wasp_offline_music_aes_v1";
    private static final int BLOCK=OfflineGcmBlocks.BLOCK;
    private static final long LIMIT=250L*1024*1024;
    private static final String BASE="/__wasp_local/";
    private final Context context;
    private final File root, indexFile;
    private JSONObject catalogue;

    OfflineMusicStore(Context context){
        this.context=context.getApplicationContext();
        this.root=new File(context.getNoBackupFilesDir(),"wasp-offline-music");
        if(!root.exists()&&!root.mkdirs())throw new IllegalStateException("Cannot create offline storage");
        this.indexFile=new File(root,"index.json");
        readIndex();
    }
    File directory(){return root;}
    // Native MediaSession artwork must come from encrypted-library metadata.
    // Local WebView cover URLs cannot be fetched through HttpURLConnection.
    synchronized File cachedArtworkFile(String id){
        if(pathId(id).isEmpty()||(byUid(id)==null&&!hasPlaylistId(id)))return null;
        File cover=new File(root,id+".cover");
        return cover.isFile()&&cover.length()>0&&cover.length()<=2_000_000?cover:null;
    }
    synchronized String snapshot(){return catalogue.toString();}
    synchronized int count(){return catalogue.optJSONArray("songs").length();}
    // Expose on-device recordings in the same JSON shape as WASP /api/tracks.
    // Never include a remote origin or a remote media URL: the WASP player
    // resolves these IDs exclusively through the local encrypted-audio bridge.
    synchronized String waspTracks(){
        JSONArray result=new JSONArray(),saved=catalogue.optJSONArray("songs");
        if(saved==null)return "[]";
        for(int i=0;i<saved.length();i++){
            JSONObject item=saved.optJSONObject(i);if(item==null)continue;
            String uid=item.optString("uid","");
            if(pathId(uid).isEmpty()||!new File(root,uid+".wasp").isFile())continue;
            try{
                JSONObject row=new JSONObject();
                row.put("id",uid);row.put("title",item.optString("title","Untitled song"));
                row.put("artist",item.optString("artist","Unknown artist"));
                row.put("album",item.optString("album",""));
                row.put("genre",item.optString("genre",""));
                row.put("year",item.optString("year",""));
                row.put("duration",item.optDouble("duration",0));
                row.put("plays",0);row.put("hearts",0);
                row.put("offline_download",true);row.put("local_uid",uid);
                row.put("source","On this phone");
                result.put(row);
            }catch(Exception ignored){}
        }
        return result.toString();
    }
    synchronized String waspPlaylists(){
        JSONArray result=new JSONArray(),saved=catalogue.optJSONArray("playlists");
        if(saved==null)return "[]";
        for(int i=0;i<saved.length();i++){
            JSONObject pl=saved.optJSONObject(i);if(pl==null)continue;
            try{
                JSONObject row=new JSONObject();
                row.put("id",pl.optString("id"));row.put("name",pl.optString("name","Downloaded playlist"));
                JSONArray valid=new JSONArray(),uids=pl.optJSONArray("songs");
                if(uids!=null)for(int j=0;j<uids.length();j++){
                    String uid=uids.optString(j);
                    if(!pathId(uid).isEmpty()&&byUid(uid)!=null&&new File(root,uid+".wasp").isFile())valid.put(uid);
                }
                row.put("tracks",valid);row.put("downloaded",true);row.put("offline_owned",false);
                String playlistId=pl.optString("id","");
                if(!pathId(playlistId).isEmpty() && new File(root,playlistId+".cover").isFile())
                    row.put("cover_url",BASE+"cover/"+playlistId);
                result.put(row);
            }catch(Exception ignored){}
        }
        JSONArray owned=localPlaylistArray();
        for(int i=0;i<owned.length();i++){
            JSONObject pl=owned.optJSONObject(i);if(pl==null)continue;
            try{result.put(publicLocalPlaylist(pl));}catch(Exception ignored){}
        }
        return result.toString();
    }
    // On-device playlists are personal app data, not WASP server accounts.
    // Store only references to existing encrypted downloads; never copy MP3s.
    private JSONArray localPlaylistArray(){
        JSONArray a=catalogue.optJSONArray("userPlaylists");
        return a==null?new JSONArray():a;
    }
    private boolean validLocalSong(String uid){
        return !pathId(uid).isEmpty()&&byUid(uid)!=null&&new File(root,uid+".wasp").isFile();
    }
    private JSONObject publicLocalPlaylist(JSONObject playlist) throws Exception {
        JSONObject item=new JSONObject();
        item.put("id",playlist.optString("id"));
        item.put("name",playlist.optString("name"));
        item.put("downloaded",true);
        item.put("offline_owned",true);
        item.put("kind","offline-user");
        item.put("updated_at",playlist.optLong("updatedAt",0));
        JSONArray tracks=new JSONArray(),old=playlist.optJSONArray("songs");
        for(int k=0;old!=null&&k<old.length();k++){
            String uid=old.optString(k,"");
            if(validLocalSong(uid))tracks.put(uid);
        }
        item.put("tracks",tracks);
        return item;
    }
    synchronized String localUserPlaylists(){
        JSONArray output=new JSONArray(),saved=localPlaylistArray();
        for(int i=0;i<saved.length();i++)try{
            JSONObject pl=saved.optJSONObject(i);
            if(pl!=null)output.put(publicLocalPlaylist(pl));
        }catch(Exception ignored){}
        return output.toString();
    }
    /** Atomic playlist-only edits. Never remove encrypted recordings from here. */
    synchronized String changeLocalPlaylist(JSONObject input){
        try{
            String action=input.optString("action","");
            String id=input.optString("id","");
            JSONArray saved=localPlaylistArray();
            JSONObject current=null;
            for(int i=0;i<saved.length();i++){
                JSONObject row=saved.optJSONObject(i);
                if(row!=null&&id.equals(row.optString("id")))current=row;
            }
            if("create".equals(action)){
                String name=input.optString("name","").trim();
                String uid=input.optString("uid","");
                if(name.isEmpty()||name.length()>80)throw new IllegalArgumentException("Playlist name must be 1 to 80 characters.");
                if(!validLocalSong(uid))throw new IllegalArgumentException("Download a song before adding it to a playlist.");
                String newId=UUID.randomUUID().toString();
                JSONObject row=new JSONObject();row.put("id",newId);row.put("name",name);
                JSONArray songs=new JSONArray();songs.put(uid);row.put("songs",songs);
                row.put("createdAt",System.currentTimeMillis());row.put("updatedAt",System.currentTimeMillis());
                saved.put(row);catalogue.put("userPlaylists",saved);saveIndex();
                JSONObject result=new JSONObject();result.put("ok",true);result.put("id",newId);
                return result.toString();
            }
            if(current==null||pathId(id).isEmpty())throw new IllegalArgumentException("Local playlist not found.");
            if("delete".equals(action)){
                JSONArray next=new JSONArray();
                for(int i=0;i<saved.length();i++){
                    JSONObject row=saved.optJSONObject(i);
                    if(row!=null&&!id.equals(row.optString("id")))next.put(row);
                }
                catalogue.put("userPlaylists",next);
            }else if("rename".equals(action)){
                String name=input.optString("name","").trim();
                if(name.isEmpty()||name.length()>80)throw new IllegalArgumentException("Playlist name must be 1 to 80 characters.");
                current.put("name",name);
            }else if("add".equals(action)){
                JSONArray members=current.optJSONArray("songs");if(members==null)members=new JSONArray();
                JSONArray incoming=input.optJSONArray("uids");
                if(incoming==null||incoming.length()<1||incoming.length()>1000)throw new IllegalArgumentException("Choose downloaded songs to add.");
                java.util.LinkedHashSet<String> ids=new java.util.LinkedHashSet<>();
                for(int j=0;j<members.length();j++)ids.add(members.optString(j));
                for(int j=0;j<incoming.length();j++){
                    String uid=incoming.optString(j,"");
                    if(!validLocalSong(uid))throw new IllegalArgumentException("A song is not available offline.");
                    ids.add(uid);
                }
                if(ids.size()>3000)throw new IllegalArgumentException("Playlist is full.");
                JSONArray next=new JSONArray();for(String uid:ids)next.put(uid);
                current.put("songs",next);
            }else if("remove".equals(action)||"move".equals(action)){
                String uid=input.optString("uid","");
                JSONArray members=current.optJSONArray("songs");
                if(members==null)throw new IllegalArgumentException("Playlist is empty.");
                java.util.ArrayList<String> ids=new java.util.ArrayList<>();
                for(int j=0;j<members.length();j++)ids.add(members.optString(j));
                int position=ids.indexOf(uid);
                if(position<0)throw new IllegalArgumentException("Song is not in this playlist.");
                if("remove".equals(action))ids.remove(position);
                else{
                    int direction=input.optInt("direction",0),newPosition=position+direction;
                    if((direction!=-1&&direction!=1)||newPosition<0||newPosition>=ids.size())throw new IllegalArgumentException("Cannot move this song farther.");
                    java.util.Collections.swap(ids,position,newPosition);
                }
                JSONArray next=new JSONArray();for(String member:ids)next.put(member);
                current.put("songs",next);
            }else throw new IllegalArgumentException("Unsupported local playlist action.");
            if(!"delete".equals(action))current.put("updatedAt",System.currentTimeMillis());
            saveIndex();
            return "{\"ok\":true}";
        }catch(Exception e){
            JSONObject result=new JSONObject();
            try{result.put("error",e.getMessage()==null?"Playlist change failed.":e.getMessage());}catch(Exception ignored){}
            return result.toString();
        }
    }
    synchronized String artistBiography(String name){
        if(name==null||name.length()>160)return "{}";
        JSONArray songs=catalogue.optJSONArray("songs");
        for(int i=0;songs!=null&&i<songs.length();i++){
            JSONObject s=songs.optJSONObject(i);if(s==null||!name.equalsIgnoreCase(s.optString("artist","")))continue;
            String bio=s.optString("bio","");if(bio.isEmpty())continue;
            try{
                JSONObject result=new JSONObject();result.put("text",bio);
                result.put("source",s.optString("bioSource","Saved when downloaded"));
                result.put("url","");result.put("genres",new JSONArray());
                return result.toString();
            }catch(Exception ignored){}
        }
        return "{}";
    }
    synchronized long occupiedBytes(){return size(root);}
    private static long size(File f){
        if(f==null||!f.exists())return 0;
        if(f.isFile())return f.length();
        long n=0;File[] items=f.listFiles();if(items!=null)for(File i:items)n+=size(i);return n;
    }
    synchronized void clear(){
        File[] files=root.listFiles();if(files!=null)for(File file:files)remove(file);
        catalogue=blank();saveIndex();
    }
    private static void remove(File f){if(f.isDirectory()){File[] a=f.listFiles();if(a!=null)for(File e:a)remove(e);}f.delete();}
    private static JSONObject blank(){JSONObject d=new JSONObject();try{d.put("songs",new JSONArray());d.put("playlists",new JSONArray());d.put("userPlaylists",new JSONArray());}catch(Exception ignored){}return d;}
    private synchronized void readIndex(){
        catalogue=blank();
        if(!indexFile.isFile())return;
        try(InputStream in=new FileInputStream(indexFile)){
            ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[4096];int n;
            while((n=in.read(b))>0){out.write(b,0,n);if(out.size()>5_000_000)throw new IOException("Large index");}
            JSONObject j=new JSONObject(out.toString("UTF-8"));
            if(j.optJSONArray("songs")!=null&&j.optJSONArray("playlists")!=null){
                if(j.optJSONArray("userPlaylists")==null)j.put("userPlaylists",new JSONArray());
                catalogue=j;
            }
        }catch(Exception ignored){ /* A damaged catalogue must not make the whole app unavailable. */ }
    }
    private void saveIndex(){
        File temp=new File(root,"index.tmp");
        try(FileOutputStream out=new FileOutputStream(temp)){
            out.write(catalogue.toString().getBytes(StandardCharsets.UTF_8));out.getFD().sync();
        }catch(Exception e){throw new IllegalStateException("Cannot save offline catalogue",e);}
        if(!temp.renameTo(indexFile)){
            if(indexFile.exists()&&!indexFile.delete())throw new IllegalStateException("Cannot replace index");
            if(!temp.renameTo(indexFile))throw new IllegalStateException("Cannot publish index");
        }
    }
    private SecretKey secret() throws Exception {
        KeyStore store=KeyStore.getInstance("AndroidKeyStore");store.load(null);
        KeyStore.Entry entry=store.getEntry(KEY_ALIAS,null);
        if(entry instanceof KeyStore.SecretKeyEntry)return ((KeyStore.SecretKeyEntry)entry).getSecretKey();
        KeyGenerator generator=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
                .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
        return generator.generateKey();
    }
    private static String hash(String input) throws Exception {
        MessageDigest md=MessageDigest.getInstance("SHA-256");byte[] digest=md.digest(input.getBytes(StandardCharsets.UTF_8));
        return hex(digest);
    }
    private static String hex(byte[] b){StringBuilder s=new StringBuilder(b.length*2);for(byte x:b)s.append(String.format(Locale.US,"%02x",x&255));return s.toString();}
    private static void bounded(JSONObject obj,String key,int max){String value=obj.optString(key,"");if(value.length()>max)throw new IllegalArgumentException(key+" is too long");}
    private static boolean sameOrigin(String origin,String url){
        Uri a=Uri.parse(origin),b=Uri.parse(url);
        return a.getHost()!=null&&a.getScheme()!=null&&a.getScheme().equalsIgnoreCase(b.getScheme())&&
            a.getHost().equalsIgnoreCase(b.getHost())&&a.getPort()==b.getPort()&&
            ("https".equalsIgnoreCase(b.getScheme())||"http".equalsIgnoreCase(b.getScheme()));
    }
    private static String pathId(String id){return id.matches("[a-f0-9\\-]{36}")?id:"";}
    private synchronized JSONObject existing(String key){
        JSONArray a=catalogue.optJSONArray("songs");
        for(int i=0;i<a.length();i++){
            JSONObject item=a.optJSONObject(i);if(item!=null&&key.equals(item.optString("key")))return item;
        }
        return null;
    }
    private static String sanitizeMime(String mime){
        String m=mime==null?"":mime.split(";",2)[0].trim().toLowerCase(Locale.ROOT);
        return m.startsWith("audio/")?m:"audio/mpeg";
    }
    private static void text(JSONObject src,JSONObject dst,String key,int limit) throws Exception {
        String value=src.optString(key,"");if(value.length()>limit)value=value.substring(0,limit);
        dst.put(key,value);
    }
    private static HttpURLConnection open(String sourceUrl,String originalOrigin,String accept,String cookie) throws Exception {
        URL u=new URL(sourceUrl);
        if(!sameOrigin(originalOrigin,u.toString()))throw new SecurityException("Offline download must use this WASP server's origin");
        HttpURLConnection c=(HttpURLConnection)u.openConnection();
        c.setConnectTimeout(15000);c.setReadTimeout(25000);c.setInstanceFollowRedirects(false);
        c.setRequestProperty("Accept",accept);c.setRequestProperty("User-Agent","WASP-Android/0.4.17");
        if(cookie!=null&&!cookie.isEmpty())c.setRequestProperty("Cookie",cookie);
        int code=c.getResponseCode();
        if(code!=200){c.disconnect();throw new IOException("Server did not allow download (HTTP "+code+")");}
        return c;
    }
    private void writeBlock(RandomAccessFile out,SecretKey key,String id,int index,byte[] plain,int len) throws Exception {
        // The AndroidKeyStore provider generates the IV. OfflineGcmBlocks
        // persists it in the existing record format, for unchanged decryption.
        OfflineGcmBlocks.write(out,key,id,index,plain,len);
    }
    /** Returns stored metadata, never the remote URL or any keystore secret. */
    interface Progress { void report(long downloadedBytes,long expectedBytes) throws IOException; }
    JSONObject download(JSONObject input,String origin) throws Exception {return download(input,origin,null);}
    JSONObject download(JSONObject input,String origin,Progress progress) throws Exception {
        for(String key:new String[]{"title","artist","album","genre","url","id","coverUrl","bio"})bounded(input,key,15000);
        String url=input.optString("url","").trim();
        if(!sameOrigin(origin,url))throw new SecurityException("Audio source must be on your selected WASP server");
        String keyId=hash(origin+"|"+input.optString("id","")+"|"+url);
        JSONObject prior=existing(keyId);
        if(prior!=null&&new File(root,prior.optString("uid")+".wasp").isFile()){
            if(progress!=null)progress.report(1,1);
            return prior;
        }
        String uid=UUID.randomUUID().toString();File temp=new File(root,uid+".part"),dest=new File(root,uid+".wasp");
        SecretKey k=secret();HttpURLConnection connection=null;long total=0;String checksum;String mime;
        try {
            connection=open(url,origin,"audio/*,application/octet-stream",CookieManager.getInstance().getCookie(url));
            String remoteType=connection.getContentType();
            if(remoteType!=null){
                String t=remoteType.split(";",2)[0].trim().toLowerCase(Locale.ROOT);
                if(!t.startsWith("audio/") && !t.equals("application/octet-stream") &&
                   !t.equals("application/binary"))throw new IOException("Server did not return an audio file");
            }
            mime=sanitizeMime(remoteType);
            long declared=connection.getContentLengthLong();
            if(declared>LIMIT)throw new IOException("Song is too large for secure offline storage");
            if(progress!=null)progress.report(0,declared);
            MessageDigest digest=MessageDigest.getInstance("SHA-256");
            try(InputStream in=connection.getInputStream();RandomAccessFile out=new RandomAccessFile(temp,"rw")){
                byte[] block=new byte[BLOCK];int index=0,filled=0,read;
                while((read=in.read(block,filled,BLOCK-filled))!=-1){
                    if(read==0)continue;
                    filled+=read;total+=read;
                    if(total>LIMIT)throw new IOException("Song exceeded the offline download limit");
                    if(progress!=null)progress.report(total,declared);
                    if(filled==BLOCK){digest.update(block,0,filled);writeBlock(out,k,uid,index++,block,filled);filled=0;}
                }
                if(filled>0){digest.update(block,0,filled);writeBlock(out,k,uid,index,block,filled);}
                out.getFD().sync();
            }
            if(total==0)throw new IOException("Audio download was empty");
            if(progress!=null)progress.report(total,declared>0?declared:total);
            checksum=hex(digest.digest());
            if(!temp.renameTo(dest))throw new IOException("Could not finalize secure audio file");
        }catch(Exception e){temp.delete();dest.delete();throw e;}
        finally{if(connection!=null)connection.disconnect();}
        JSONObject meta=new JSONObject();
        meta.put("uid",uid);meta.put("key",keyId);meta.put("sourceOrigin",origin);meta.put("bytes",total);meta.put("sha256",checksum);meta.put("mime",mime);
        for(String f:new String[]{"id","title","artist","album","genre","year","duration","source","bio","bioSource"})text(input,meta,f,"bio".equals(f)?12000:250);
        meta.put("savedAt",System.currentTimeMillis());
        // Artwork is optional and is limited to same-origin, small image responses.
        String art=input.optString("coverUrl","");
        if(!art.isEmpty()&&sameOrigin(origin,art))try {downloadArt(art,origin,uid);}catch(Exception ignored){}
        synchronized(this){
            JSONArray songs=catalogue.getJSONArray("songs");
            JSONArray next=new JSONArray();
            for(int i=0;i<songs.length();i++)if(!keyId.equals(songs.getJSONObject(i).optString("key")))next.put(songs.getJSONObject(i));
            next.put(meta);catalogue.put("songs",next);saveIndex();
        }
        return meta;
    }
    private void downloadArt(String url,String origin,String uid) throws Exception {
        HttpURLConnection c=null;File dest=new File(root,uid+".cover");
        try{c=open(url,origin,"image/*",CookieManager.getInstance().getCookie(url));
            String mime=c.getContentType();if(mime==null||!mime.startsWith("image/"))return;
            if(c.getContentLengthLong()>1_500_000)return;
            try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(dest)){
                byte[] b=new byte[8192];int n,total=0;
                while((n=in.read(b))!=-1){total+=n;if(total>1_500_000)throw new IOException("Artwork too large");out.write(b,0,n);}
            }
        }catch(Exception e){dest.delete();throw e;}
        finally{if(c!=null)c.disconnect();}
    }
    synchronized void addPlaylist(String name,JSONArray songUids) throws Exception {
        addPlaylist(name,songUids,"","");
    }
    synchronized void addPlaylist(String name,JSONArray songUids,String origin,String coverUrl) throws Exception {
        if(name==null||name.isEmpty())name="Downloaded playlist";
        if(name.length()>160)name=name.substring(0,160);
        JSONArray pls=catalogue.getJSONArray("playlists"),next=new JSONArray();
        // Retain the same local ID for a refreshed playlist so its saved cover
        // and existing references stay stable across updates.
        JSONObject previous=null;
        for(int i=0;i<pls.length();i++){
            JSONObject candidate=pls.optJSONObject(i);
            if(candidate==null)continue;
            if(name.equals(candidate.optString("name")))previous=candidate;
            else next.put(candidate);
        }
        String id=previous==null?UUID.randomUUID().toString():previous.optString("id",UUID.randomUUID().toString());
        if(!pathId(id).equals(id))id=UUID.randomUUID().toString();
        JSONObject pl=new JSONObject();pl.put("id",id);pl.put("name",name);pl.put("songs",songUids);pl.put("savedAt",System.currentTimeMillis());
        // A playlist's own artwork is separate from the songs' covers. Never
        // fetch an unapproved peer origin, and never save a remote URL for offline use.
        if(origin!=null&&coverUrl!=null&&!coverUrl.isEmpty()&&sameOrigin(origin,coverUrl)){
            try{downloadArt(coverUrl,origin,id);}catch(Exception ignored){ /* mosaic fallback */ }
        }
        next.put(pl);catalogue.put("playlists",next);saveIndex();
    }
    /** Remove a downloaded playlist and only the encrypted songs exclusive to it.
     * Shared tracks remain available to other downloaded playlists. Neither
     * server-side playlists nor tracks are contacted or modified.
     * @return the number of exclusive song files removed.
     */
    synchronized int deletePlaylistAndExclusiveTracks(String playlistId){
        if(pathId(playlistId).isEmpty())return 0;
        JSONArray current=catalogue.optJSONArray("playlists");
        if(current==null)return 0;
        JSONArray remaining=new JSONArray();
        java.util.Set<String> candidates=new java.util.HashSet<>();
        java.util.Set<String> protectedSongs=new java.util.HashSet<>();
        boolean found=false;
        for(int i=0;i<current.length();i++){
            JSONObject playlist=current.optJSONObject(i);
            if(playlist==null)continue;
            JSONArray ids=playlist.optJSONArray("songs");
            boolean target=playlistId.equals(playlist.optString("id"));
            if(target)found=true;
            else remaining.put(playlist);
            if(ids!=null)for(int j=0;j<ids.length();j++){
                String uid=ids.optString(j,"");
                if(!pathId(uid).isEmpty()){
                    if(target)candidates.add(uid);
                    else protectedSongs.add(uid);
                }
            }
        }
        if(!found)return 0;
        // Remove only this playlist's cached cover, not song art used elsewhere.
        new File(root,playlistId+".cover").delete();
        for(int i=0;i<localPlaylistArray().length();i++){
            JSONObject owned=localPlaylistArray().optJSONObject(i);
            JSONArray entries=owned==null?null:owned.optJSONArray("songs");
            for(int j=0;entries!=null&&j<entries.length();j++)protectedSongs.add(entries.optString(j));
        }
        candidates.removeAll(protectedSongs);
        JSONArray allSongs=catalogue.optJSONArray("songs"),kept=new JSONArray();
        int removed=0;
        if(allSongs!=null)for(int i=0;i<allSongs.length();i++){
            JSONObject song=allSongs.optJSONObject(i);
            if(song==null)continue;
            String uid=song.optString("uid","");
            if(candidates.contains(uid)){
                removed++;
                new File(root,uid+".wasp").delete();
                new File(root,uid+".cover").delete();
            }else kept.put(song);
        }
        try{
            catalogue.put("playlists",remaining);
            catalogue.put("songs",kept);
        }catch(Exception e){throw new IllegalStateException("Could not update local playlist catalogue",e);}
        saveIndex();
        return removed;
    }
    synchronized void deleteTrack(String uid){
        if(pathId(uid).isEmpty())return;
        JSONArray songs=catalogue.optJSONArray("songs"),next=new JSONArray();
        for(int i=0;i<songs.length();i++){
            JSONObject x=songs.optJSONObject(i);if(x!=null&&!uid.equals(x.optString("uid")))next.put(x);
        }
        try{
            catalogue.put("songs",next);
            // Keep downloaded playlist membership accurate after removing one song.
            JSONArray playlists=catalogue.optJSONArray("playlists");
            if(playlists!=null)for(int i=0;i<playlists.length();i++){
                JSONObject playlist=playlists.optJSONObject(i);if(playlist==null)continue;
                JSONArray uids=playlist.optJSONArray("songs");if(uids==null)continue;
                JSONArray remaining=new JSONArray();
                for(int j=0;j<uids.length();j++){
                    String member=uids.optString(j,"");if(!uid.equals(member))remaining.put(member);
                }
                playlist.put("songs",remaining);
            }
            JSONArray owned=localPlaylistArray();
            for(int i=0;i<owned.length();i++){
                JSONObject playlist=owned.optJSONObject(i);if(playlist==null)continue;
                JSONArray members=playlist.optJSONArray("songs"),remaining=new JSONArray();
                for(int j=0;members!=null&&j<members.length();j++){
                    String member=members.optString(j,"");if(!uid.equals(member))remaining.put(member);
                }
                playlist.put("songs",remaining);
            }
        }catch(Exception e){throw new IllegalStateException("Cannot update local music catalogue",e);}
        new File(root,uid+".wasp").delete();new File(root,uid+".cover").delete();
        saveIndex();
    }
    private synchronized JSONObject byUid(String uid){
        JSONArray songs=catalogue.optJSONArray("songs");
        for(int i=0;i<songs.length();i++){JSONObject row=songs.optJSONObject(i);if(row!=null&&uid.equals(row.optString("uid")))return row;}
        return null;
    }
    private synchronized boolean hasPlaylistId(String id){
        JSONArray playlists=catalogue.optJSONArray("playlists");
        for(int i=0;playlists!=null&&i<playlists.length();i++){
            JSONObject p=playlists.optJSONObject(i);
            if(p!=null&&id.equals(p.optString("id","")))return true;
        }
        return false;
    }
    WebResourceResponse intercept(String url,Map<String,String> requestHeaders){
        Uri u=Uri.parse(url);String p=u.getPath();if(p==null||!p.startsWith(BASE))return null;
        String[] parts=p.substring(BASE.length()).split("/");
        if(parts.length!=2||pathId(parts[1]).isEmpty())return denied(404,"Not found");
        String uid=parts[1];JSONObject meta=byUid(uid);
        // Cached playlist covers use the same isolated local endpoint, but
        // their UUIDs must be present in the downloaded playlist catalogue.
        if(meta==null && !("cover".equals(parts[0])&&hasPlaylistId(uid)))
            return denied(404,"Not found");
        try{
            if("cover".equals(parts[0])){
                File image=new File(root,uid+".cover");if(!image.isFile())return denied(404,"No cached artwork");
                String imageMime="image/jpeg";
                try(FileInputStream probe=new FileInputStream(image)){
                    byte[] sig=new byte[12];int read=probe.read(sig);
                    if(read>=8 && sig[0]==(byte)0x89 && sig[1]=='P' && sig[2]=='N' && sig[3]=='G')imageMime="image/png";
                    else if(read>=12 && sig[0]=='R' && sig[1]=='I' && sig[8]=='W' && sig[9]=='E')imageMime="image/webp";
                }
                return res(imageMime,200,"OK",new FileInputStream(image),image.length(),null,null);
            }
            if(!"audio".equals(parts[0]))return denied(404,"Not found");
            long length=meta.optLong("bytes",0);if(length<=0)return denied(404,"Unavailable");
            long from=0,to=length-1;boolean partial=false;
            String range="";
            for(Map.Entry<String,String> e:requestHeaders.entrySet())if("range".equalsIgnoreCase(e.getKey()))range=e.getValue();
            if(range!=null&&range.matches("bytes=\\d+-\\d*")){
                String[] n=range.substring(6).split("-",-1);
                from=Long.parseLong(n[0]);if(!n[1].isEmpty())to=Math.min(to,Long.parseLong(n[1]));
                partial=true;
            }
            if(from>=length||from<0||to<from)return denied(416,"Range not satisfiable");
            EncryptedStream stream=new EncryptedStream(new File(root,uid+".wasp"),secret(),uid,from,to);
            Map<String,String> headers=new HashMap<>();headers.put("Accept-Ranges","bytes");
            headers.put("Content-Length",String.valueOf(to-from+1));headers.put("Cache-Control","no-store");
            if(partial)headers.put("Content-Range","bytes "+from+"-"+to+"/"+length);
            return new WebResourceResponse(meta.optString("mime","audio/mpeg"),null,partial?206:200,partial?"Partial Content":"OK",headers,stream);
        }catch(Exception e){return denied(500,"Unable to decrypt song");}
    }
    private static WebResourceResponse res(String mime,int code,String message,InputStream in,long size,String range,String extra){
        Map<String,String> headers=new HashMap<>();headers.put("Cache-Control","no-store");headers.put("Content-Length",String.valueOf(size));
        if(range!=null)headers.put("Content-Range",range);
        return new WebResourceResponse(mime,null,code,message,headers,in);
    }
    private static WebResourceResponse denied(int code,String message){
        return new WebResourceResponse("text/plain","UTF-8",code,message,new HashMap<>(),
                new ByteArrayInputStream(message.getBytes(StandardCharsets.UTF_8)));
    }
    private static final class EncryptedStream extends InputStream {
        private final RandomAccessFile file;
        private final SecretKey key;
        private final String uid;
        private long position,remaining;
        private byte[] plain=new byte[0];
        private long blockIndex=-1;
        EncryptedStream(File f,SecretKey key,String uid,long from,long to) throws IOException {
            this.file=new RandomAccessFile(f,"r");this.key=key;this.uid=uid;
            this.position=from;this.remaining=to-from+1;
        }
        private void readBlock(long index) throws IOException {
            if(index==blockIndex)return;
            try{
                plain=OfflineGcmBlocks.read(file,key,uid,index);
                blockIndex=index;
            }catch(Exception e){throw new IOException("Damaged or unauthenticated offline audio",e);}
        }
        @Override public int read() throws IOException {byte[] b=new byte[1];return read(b,0,1)<0?-1:(b[0]&255);}
        @Override public int read(byte[] out,int off,int len) throws IOException {
            if(off<0||len<0||off+len>out.length)throw new IndexOutOfBoundsException();
            if(len==0)return 0;if(remaining<=0)return -1;
            int count=0;
            while(len>0&&remaining>0){
                long index=position/BLOCK;readBlock(index);
                int at=(int)(position%BLOCK);int n=(int)Math.min(Math.min(len,plain.length-at),remaining);
                if(n<=0)throw new IOException("Corrupt block boundary");
                System.arraycopy(plain,at,out,off,n);off+=n;len-=n;count+=n;remaining-=n;position+=n;
            }
            return count;
        }
        @Override public void close() throws IOException {file.close();}
    }
}
