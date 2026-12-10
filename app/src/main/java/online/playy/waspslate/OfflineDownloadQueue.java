package online.playy.waspslate;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * In-process, serialized, cancellable encrypted-download queue.
 * No plaintext song data or encryption keys are passed to JavaScript.
 * Cancelling the app or a job does not delete previously completed downloads.
 */
final class OfflineDownloadQueue {
    interface Listener { void onQueueChanged(String snapshot); }

    private static final int MAX_HISTORY=80;
    private final OfflineMusicStore store;
    private final Listener listener;
    private final ExecutorService runner=Executors.newSingleThreadExecutor();
    private final LinkedHashMap<String,Job> jobs=new LinkedHashMap<>();

    static final class Job {
        final String token=UUID.randomUUID().toString();
        final String kind,ref,title,origin,coverUrl;
        final JSONArray songs,allTrackIds;
        volatile boolean canceled;
        String status="queued",currentTitle="",error="";
        int completed,failed;
        long currentBytes,currentTotal,downloadedBytes,lastEmission;
        Job(String kind,String ref,String title,String origin,JSONArray songs,String coverUrl,JSONArray allTrackIds){
            this.kind=kind;this.ref=ref;this.title=title;this.origin=origin;this.songs=songs;this.coverUrl=coverUrl;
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
            "failed".equals(status)||"canceled".equals(status);}
    }

    OfflineDownloadQueue(OfflineMusicStore store,Listener listener){
        this.store=store;this.listener=listener;
    }
    synchronized String snapshot(){
        JSONArray list=new JSONArray();int active=0;
        for(Job job:jobs.values()){
            list.put(job.json());if(!job.finished())active++;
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
            if(job.finished())remove.add(job.token);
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
            jobs.put(job.token,job);trimHistory();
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
        synchronized(this){
            // A queued job may be canceled before the serialized worker reaches it.
            if(job.canceled)return;
            job.status="downloading";
        }
        notifyListener();
        JSONArray savedIds=new JSONArray();
        for(int i=0;i<job.songs.length();i++){
            if(job.canceled)break;
            JSONObject input=job.songs.optJSONObject(i);
            if(input==null){synchronized(this){job.failed++;job.error="Invalid track metadata";}notifyListener();continue;}
            synchronized(this){
                job.currentTitle=input.optString("title","Song "+(i+1));
                job.currentBytes=0;job.currentTotal=0;
            }
            notifyListener();
            try{
                JSONObject saved=store.download(input,job.origin,(bytes,total)->{
                    if(job.canceled||Thread.currentThread().isInterrupted())throw new IOException("Download canceled");
                    boolean emit;
                    synchronized(OfflineDownloadQueue.this){
                        job.currentBytes=Math.max(0,bytes);job.currentTotal=Math.max(0,total);
                        long now=System.currentTimeMillis();
                        emit=now-job.lastEmission>230;
                        if(emit)job.lastEmission=now;
                    }
                    if(emit)notifyListener();
                },job.kind);
                savedIds.put(saved.optString("uid",""));
                synchronized(this){job.downloadedBytes+=job.currentBytes;job.completed++;job.currentBytes=0;job.currentTotal=0;}
            }catch(Exception ex){
                if(job.canceled||Thread.currentThread().isInterrupted())break;
                synchronized(this){job.failed++;job.error=ex.getMessage()==null?"Download failed":ex.getMessage();job.currentBytes=0;job.currentTotal=0;}
            }
            notifyListener();
        }
        if("playlist".equals(job.kind)&&!job.canceled){
            try{
                if(job.allTrackIds.length()>0)store.linkPlaylist(job.title,job.ref,job.origin,job.allTrackIds,job.coverUrl);
                else store.addPlaylist(job.title,job.ref,savedIds,job.origin,job.coverUrl);
            }catch(Exception error){
                synchronized(this){job.error="Could not link downloaded playlist: "+error.getMessage();job.failed++;}
            }
        }
        synchronized(this){
            if(job.canceled)job.status="canceled";
            else if(job.failed==0)job.status="complete";
            else job.status=job.completed>0?"partial":"failed";
            job.currentTitle="";
        }
        notifyListener();
    }
    synchronized boolean cancel(String token){
        Job job=jobs.get(token);
        if(job==null||job.finished())return false;
        job.canceled=true;
        // Immediately mark a waiting job as canceled. It must never start
        // downloading when an earlier playlist finishes.
        if("queued".equals(job.status))job.status="canceled";
        notifyListener();return true;
    }
    synchronized void clearFinished(){
        jobs.entrySet().removeIf(e->e.getValue().finished());notifyListener();
    }
    void shutdown(){
        synchronized(this){for(Job job:jobs.values())if(!job.finished())job.canceled=true;}
        runner.shutdownNow();
    }
}
