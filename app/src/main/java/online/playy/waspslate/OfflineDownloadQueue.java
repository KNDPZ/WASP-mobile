package online.playy.waspslate;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.File;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Serialized encrypted-download queue with persistent, crash-safe job records.
 * No plaintext song data or encryption keys are passed to JavaScript.
 * Active tasks are restored paused after process death, so the user may continue
 * from the last saved song without restarting the entire request.
 */
final class OfflineDownloadQueue {
    interface Listener { void onQueueChanged(String snapshot); }

    private static final int MAX_HISTORY=80;
    private final OfflineMusicStore store;
    private final Listener listener;
    private final ExecutorService runner=Executors.newSingleThreadExecutor();
    // All disk writes run on a separate serial worker. Never block the music/UI
    // thread while persisting a large playlist or album track list.
    private final ExecutorService journal=Executors.newSingleThreadExecutor();
    private final File journalFile;
    private long journalRevision=0;
    private final LinkedHashMap<String,Job> jobs=new LinkedHashMap<>();

    static final class Job {
        final String token;
        final String kind,ref,title,origin,coverUrl;
        final JSONArray songs,allTrackIds;
        volatile boolean canceled,paused;
        volatile int generation;
        String status="queued",currentTitle="",error="";
        int completed,failed,nextIndex;
        final Set<String> newlySaved=new HashSet<>();
        final Set<String> usedUids=new HashSet<>();
        long currentBytes,currentTotal,downloadedBytes,lastEmission;
        Job(String kind,String ref,String title,String origin,JSONArray songs,String coverUrl,JSONArray allTrackIds){
            this(UUID.randomUUID().toString(),kind,ref,title,origin,songs,coverUrl,allTrackIds);
        }
        Job(String token,String kind,String ref,String title,String origin,JSONArray songs,String coverUrl,JSONArray allTrackIds){
            this.token=token;this.kind=kind;this.ref=ref;this.title=title;this.origin=origin;this.songs=songs;this.coverUrl=coverUrl;
            this.allTrackIds=allTrackIds;
        }
        int percent(){
            if("complete".equals(status)||"partial".equals(status)||"failed".equals(status))return 100;
            int count=songs.length();if(count<1)return 0;
            double fractional=currentTotal>0?Math.min(1.0,(double)currentBytes/currentTotal):0.0;
            return Math.min(99,(int)Math.floor(100.0*(completed+failed+fractional)/count));
        }
        JSONObject json(){
            JSONObject obj=new JSONObject();
            try{
                obj.put("token",token).put("kind",kind).put("ref",ref).put("title",title)
                    .put("status",status).put("currentTitle",currentTitle).put("done",completed)
                    .put("failed",failed).put("count",songs.length()).put("percent",percent())
                    .put("bytes",downloadedBytes+currentBytes).put("currentBytes",currentBytes)
                    .put("currentTotal",currentTotal).put("error",error);
            }catch(Exception ignored){}
            return obj;
        }
        boolean finished(){return "complete".equals(status)||"partial".equals(status)||
            "failed".equals(status)||"canceled".equals(status)||"discarded".equals(status);}
        JSONObject persistent(){
            JSONObject obj=new JSONObject();
            try{
                obj.put("token",token).put("kind",kind).put("ref",ref).put("title",title)
                    .put("origin",origin).put("coverUrl",coverUrl).put("songs",songs)
                    .put("allTrackIds",allTrackIds).put("status",status)
                    .put("nextIndex",nextIndex).put("completed",completed).put("failed",failed)
                    .put("downloadedBytes",downloadedBytes).put("error",error)
                    .put("newlySaved",new JSONArray(newlySaved)).put("usedUids",new JSONArray(usedUids));
            }catch(Exception ignored){}
            return obj;
        }
    }

    OfflineDownloadQueue(OfflineMusicStore store,Listener listener){
        this(store,listener,null);
    }
    OfflineDownloadQueue(OfflineMusicStore store,Listener listener,File journalFile){
        this.store=store;this.listener=listener;this.journalFile=journalFile;
        restore();
    }
    private void restore(){
        if(journalFile==null)return;
        try{
            String serialized=OfflineQueueJournal.read(journalFile);
            if(serialized==null)return;
            JSONObject root=new JSONObject(serialized);
            if(root.optInt("schema")!=1)return;
            JSONArray entries=root.optJSONArray("jobs");
            if(entries==null||entries.length()>500)return;
            for(int i=0;i<entries.length();i++){
                JSONObject item=entries.optJSONObject(i);if(item==null)continue;
                String token=item.optString("token","");
                String kind=item.optString("kind","");
                JSONArray songs=item.optJSONArray("songs");
                JSONArray ids=item.optJSONArray("allTrackIds");
                if(!token.matches("[a-f0-9-]{36}")||
                   !("track".equals(kind)||"playlist".equals(kind)||"artist".equals(kind))||
                   songs==null||songs.length()>3000)continue;
                if(ids==null)ids=new JSONArray();
                if(ids.length()>3000)continue;
                Job job=new Job(token,kind,item.optString("ref",""),item.optString("title","Download"),
                    item.optString("origin",""),songs,item.optString("coverUrl",""),ids);
                String status=item.optString("status","paused");
                // The process may have died mid-file or mid-batch. Never
                // auto-start the network after the user relaunches WASP.
                job.status=("queued".equals(status)||"downloading".equals(status))?"paused":status;
                if(!("paused".equals(job.status)||"canceled".equals(job.status)||
                    "complete".equals(job.status)||"partial".equals(job.status)||
                    "failed".equals(job.status)||"discarded".equals(job.status)))job.status="paused";
                job.paused="paused".equals(job.status);
                job.canceled="canceled".equals(job.status)||"discarded".equals(job.status);
                job.nextIndex=Math.max(0,Math.min(songs.length(),item.optInt("nextIndex",0)));
                job.completed=Math.max(0,Math.min(job.nextIndex,item.optInt("completed",0)));
                job.failed=Math.max(0,Math.min(job.nextIndex-job.completed,item.optInt("failed",0)));
                job.downloadedBytes=Math.max(0L,item.optLong("downloadedBytes",0));
                job.error=item.optString("error","");
                JSONArray created=item.optJSONArray("newlySaved"),used=item.optJSONArray("usedUids");
                if(created!=null)for(int j=0;j<created.length();j++){
                    String id=created.optString(j,"");if(id.matches("[a-f0-9-]{36}"))job.newlySaved.add(id);
                }
                if(used!=null)for(int j=0;j<used.length();j++){
                    String id=used.optString(j,"");if(id.matches("[a-f0-9-]{36}"))job.usedUids.add(id);
                }
                jobs.put(token,job);
            }
        }catch(Exception e){
            // A damaged checkpoint must not crash or reset the offline music
            // library. Leave the last valid file intact for diagnosis.
            System.err.println("WASP download queue restore failed: "+e.getClass().getSimpleName());
        }
    }
    private synchronized JSONObject serializedQueue(){
        JSONObject root=new JSONObject();JSONArray entries=new JSONArray();
        try{
            root.put("schema",1);
            for(Job job:jobs.values())entries.put(job.persistent());
            root.put("jobs",entries);
        }catch(Exception ignored){}
        return root;
    }
    /** Enqueue an ordered checkpoint. The executor coalesces obsolete writes,
     * ensuring a slower older checkpoint cannot overwrite a newer state. */
    private synchronized void persist(){
        if(journalFile==null)return;
        final long revision=++journalRevision;
        try{journal.execute(()->{
            String state;
            synchronized(OfflineDownloadQueue.this){
                if(revision!=journalRevision)return;
                state=serializedQueue().toString();
            }
            try{OfflineQueueJournal.write(journalFile,state);}
            catch(IOException e){System.err.println("WASP download queue save failed: "+e.getClass().getSimpleName());}
        });}catch(RejectedExecutionException ignored){}
    }
    synchronized String snapshot(){
        JSONArray list=new JSONArray();int active=0;
        for(Job job:jobs.values()){
            list.put(job.json());if("queued".equals(job.status)||"downloading".equals(job.status))active++;
        }
        JSONObject out=new JSONObject();
        try{out.put("items",list).put("active",active);}catch(Exception ignored){}
        return out.toString();
    }
    private void notifyListener(){listener.onQueueChanged(snapshot());}
    private synchronized void trimHistory(){
        if(jobs.size()<=MAX_HISTORY)return;
        List<String> remove=new ArrayList<>();
        for(Job job:jobs.values()){
            if(jobs.size()-remove.size()<=MAX_HISTORY)break;
            // Preserve reversible canceled jobs so Continue is still usable.
            if(job.finished()&&!"canceled".equals(job.status))remove.add(job.token);
        }
        for(String token:remove)jobs.remove(token);
    }
    String enqueue(String kind,String ref,String title,String origin,JSONArray songs){
        return enqueue(kind,ref,title,origin,songs,"");
    }
    String enqueue(String kind,String ref,String title,String origin,JSONArray songs,String coverUrl){
        return enqueue(kind,ref,title,origin,songs,coverUrl,new JSONArray());
    }
    String enqueue(String kind,String ref,String title,String origin,JSONArray songs,String coverUrl,JSONArray allTrackIds){
        if(!"track".equals(kind)&&!"playlist".equals(kind)&&!"artist".equals(kind))
            throw new IllegalArgumentException("Unknown download type");
        if(songs==null||songs.length()>3000||
            (songs.length()==0&&!("playlist".equals(kind)&&allTrackIds!=null&&allTrackIds.length()>0)))
            throw new IllegalArgumentException("Download must contain tracks or an existing offline playlist to link");
        if(allTrackIds==null||allTrackIds.length()>3000)
            throw new IllegalArgumentException("Playlist track list is too large");
        String safeRef=ref==null?"":ref;
        String safeOrigin=origin==null?"":origin;
        Job job;
        // The Android JS bridge is called from a separate thread. Native-level
        // deduplication, while holding the queue lock, handles simultaneous taps.
        synchronized(this){
            for(Job current:jobs.values()){
                if(current.finished()||current.canceled)continue;
                // Same artist/playlist identity can legitimately have multiple
                // different batches, e.g. a catalogue larger than 3000 songs.
                if(current.kind.equals(kind)&&current.origin.equals(safeOrigin)&&current.ref.equals(safeRef)
                    &&sameTracks(current.songs,songs)&&sameIds(current.allTrackIds,allTrackIds))return current.token;
            }
            job=new Job(kind,safeRef,title==null?"Download":title,safeOrigin,songs,coverUrl==null?"":coverUrl,allTrackIds);
            jobs.put(job.token,job);trimHistory();persist();
        }
        notifyListener();
        runner.execute(()->run(job));
        return job.token;
    }
    private static boolean sameIds(JSONArray a,JSONArray b){
        if(a.length()!=b.length())return false;
        for(int i=0;i<a.length();i++)if(!a.optString(i).equals(b.optString(i)))return false;
        return true;
    }
    private static boolean sameTracks(JSONArray a,JSONArray b){
        if(a.length()!=b.length())return false;
        for(int i=0;i<a.length();i++){
            JSONObject x=a.optJSONObject(i),y=b.optJSONObject(i);
            if(x==null||y==null)return false;
            if(!x.optString("id","").equals(y.optString("id","")) ||
               !x.optString("url","").equals(y.optString("url","")))return false;
        }
        return true;
    }
    private void run(Job job){
        final int generation;
        synchronized(this){
            if(job.canceled||job.paused||"discarded".equals(job.status))return;
            generation=job.generation;
            job.status="downloading";persist();
        }
        notifyListener();
        for(int i=job.nextIndex;i<job.songs.length();i++){
            if(stopped(job,generation))break;
            JSONObject input=job.songs.optJSONObject(i);
            if(input==null){
                synchronized(this){if(stopped(job,generation))break;job.failed++;job.nextIndex=i+1;job.error="Invalid track metadata";persist();}
                notifyListener();continue;
            }
            synchronized(this){
                job.currentTitle=input.optString("title","Song "+(i+1));
                job.currentBytes=0;job.currentTotal=0;
            }
            notifyListener();
            try{
                // Compare the local catalogue before/after. Existing recordings
                // belong to their previous owner and must never be reclaimed by
                // cancellation of this job.
                Set<String> before=store.downloadedUids();
                JSONObject saved=store.download(input,job.origin,(bytes,total)->{
                    if(stopped(job,generation)||Thread.currentThread().isInterrupted())
                        throw new IOException("Download paused or canceled");
                    boolean emit;
                    synchronized(OfflineDownloadQueue.this){
                        job.currentBytes=Math.max(0,bytes);job.currentTotal=Math.max(0,total);
                        long now=System.currentTimeMillis();
                        emit=now-job.lastEmission>230;
                        if(emit)job.lastEmission=now;
                    }
                    if(emit)notifyListener();
                },job.kind);
                String uid=saved.optString("uid","");
                synchronized(this){
                    if(!uid.isEmpty())job.usedUids.add(uid);
                    if(!before.contains(uid)&&!uid.isEmpty())job.newlySaved.add(uid);
                    job.downloadedBytes+=job.currentBytes;
                    job.completed++;job.nextIndex=i+1;
                    job.currentBytes=0;job.currentTotal=0;persist();
                }
            }catch(Exception ex){
                if(stopped(job,generation)||Thread.currentThread().isInterrupted())break;
                synchronized(this){job.failed++;job.nextIndex=i+1;
                    job.error=ex.getMessage()==null?"Download failed":ex.getMessage();
                    job.currentBytes=0;job.currentTotal=0;persist();}
            }
            notifyListener();
        }
        if(!stopped(job,generation)&&"playlist".equals(job.kind)){
            try{
                if(job.allTrackIds.length()>0)store.linkPlaylist(job.title,job.ref,job.origin,job.allTrackIds,job.coverUrl);
                else {
                    // Resolve all saved track IDs (including those from before a
                    // pause) instead of only IDs from this particular run.
                    JSONArray ids=new JSONArray();
                    for(int i=0;i<job.songs.length();i++){
                        JSONObject input=job.songs.optJSONObject(i);
                        if(input!=null)ids.put(input.optString("id",""));
                    }
                    store.linkPlaylist(job.title,job.ref,job.origin,ids,job.coverUrl);
                }
            }catch(Exception error){
                synchronized(this){job.error="Could not link downloaded playlist: "+error.getMessage();job.failed++;persist();}
            }
        }
        synchronized(this){
            // A newer pause/cancel/resume command owns the displayed state.
            if(job.generation!=generation)return;
            if(job.paused)job.status="paused";
            else if(job.canceled)job.status="canceled";
            else if(job.failed==0)job.status="complete";
            else job.status=job.completed>0?"partial":"failed";
            job.currentTitle="";job.currentBytes=0;job.currentTotal=0;persist();
        }
        notifyListener();
    }
    private boolean stopped(Job job,int generation){
        return job.generation!=generation||job.paused||job.canceled;
    }
    synchronized boolean pause(String token){
        Job job=jobs.get(token);
        if(job==null||!("queued".equals(job.status)||"downloading".equals(job.status)))return false;
        job.paused=true;job.generation++;job.status="paused";
        job.currentTitle="";job.currentBytes=0;job.currentTotal=0;persist();
        notifyListener();return true;
    }
    synchronized boolean resume(String token){
        Job job=jobs.get(token);
        if(job==null||!("paused".equals(job.status)||"canceled".equals(job.status)))return false;
        job.paused=false;job.canceled=false;job.generation++;job.status="queued";
        job.currentTitle="";job.currentBytes=0;job.currentTotal=0;
        persist();notifyListener();runner.execute(()->run(job));return true;
    }
    /** Legacy cancellation stays reversible; the UI asks for confirmation
     * before destructive discard. It is not the same as deleting downloads. */
    synchronized boolean cancel(String token){
        Job job=jobs.get(token);
        if(job==null||job.finished())return false;
        job.canceled=true;job.paused=false;job.generation++;
        job.status="canceled";job.currentTitle="";
        job.currentBytes=0;job.currentTotal=0;persist();
        notifyListener();return true;
    }
    /** Permanently discard a paused/canceled job after UI confirmation.
     * Newly created files are reclaimed only if unreferenced and not used
     * by another job. The on-disk catalogue is the final authority. */
    boolean discard(String token){
        final Job job;
        synchronized(this){
            job=jobs.get(token);
            if(job==null||!("paused".equals(job.status)||"canceled".equals(job.status)))return false;
            job.canceled=true;job.paused=false;job.generation++;
            job.status="discarded";job.currentTitle="";job.currentBytes=0;job.currentTotal=0;persist();
        }
        notifyListener();
        runner.execute(()->{
            Set<String> protectedUids=new HashSet<>();
            synchronized(OfflineDownloadQueue.this){
                for(Job other:jobs.values()){
                    if(other==job||"discarded".equals(other.status))continue;
                    protectedUids.addAll(other.usedUids);
                }
            }
            store.deleteUnreferencedJobTracks(job.newlySaved,protectedUids);
            synchronized(OfflineDownloadQueue.this){persist();}
            notifyListener();
        });
        return true;
    }
    synchronized void clearFinished(){
        jobs.entrySet().removeIf(e->e.getValue().finished()&&
            !"canceled".equals(e.getValue().status));persist();notifyListener();
    }
    void shutdown(){
        synchronized(this){
            for(Job job:jobs.values()){
                if("queued".equals(job.status)||"downloading".equals(job.status)){
                    job.paused=true;job.generation++;job.status="paused";
                    job.currentTitle="";job.currentBytes=0;job.currentTotal=0;
                }
            }
            persist();
        }
        runner.shutdownNow();
        // The serial writer drains its last checkpoint without requiring the
        // Android activity or music player to remain alive.
        journal.shutdown();
    }
    /** Used only by explicit app-data/library wipes, never on the UI thread. */
    void awaitJournal(){
        journal.shutdown();
        try{journal.awaitTermination(3,TimeUnit.SECONDS);}
        catch(InterruptedException e){Thread.currentThread().interrupt();}
    }
}
