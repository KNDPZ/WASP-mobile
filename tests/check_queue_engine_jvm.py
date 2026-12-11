#!/usr/bin/env python3
"""Compile and execute the real v0.4.20 queue engine with tiny JVM JSON/storage fixtures.
The Android Keystore and actual networking still require device validation.
"""
from pathlib import Path
from tempfile import TemporaryDirectory
from subprocess import run
root=Path(__file__).resolve().parents[1]
source=root/'app/src/main/java/online/playy/waspslate/OfflineDownloadQueue.java'
fixtures={
'org/json/JSONObject.java':'''package org.json;
import java.util.HashMap;
public class JSONObject implements java.io.Serializable {
  private final HashMap<String,Object> items=new HashMap<>();
  public JSONObject(){}
  @SuppressWarnings("unchecked")
  public JSONObject(String encoded){
    try{
      String body=encoded.substring("TEST-JOURNAL:".length(),encoded.indexOf("\\n"));
      byte[] bytes=java.util.Base64.getDecoder().decode(body);
      try(java.io.ObjectInputStream in=new java.io.ObjectInputStream(new java.io.ByteArrayInputStream(bytes))){
        items.putAll((HashMap<String,Object>)in.readObject());
      }
    }catch(Exception failure){throw new IllegalArgumentException("Invalid test checkpoint",failure);}
  }
  public JSONArray optJSONArray(String key){Object val=items.get(key);return val instanceof JSONArray?(JSONArray)val:null;}
  public long optLong(String key,long fallback){Object val=items.get(key);return val instanceof Number?((Number)val).longValue():fallback;}
  public JSONObject put(String key,Object value){items.put(key,value);return this;}
  public String optString(String key,String fallback){Object val=items.get(key);return val==null?fallback:val.toString();}
  public int optInt(String key){Object val=items.get(key);return val instanceof Number?((Number)val).intValue():0;}
  public int optInt(String key,int fallback){Object val=items.get(key);return val instanceof Number?((Number)val).intValue():fallback;}
  public long optLong(String key){Object val=items.get(key);return val instanceof Number?((Number)val).longValue():0;}
  public String toString(){
    // JVM-only adapter: snapshot remains greppable while the persisted data
    // round-trips through bytes on disk like real org.json on Android.
    try{
      java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();
      try(java.io.ObjectOutputStream objects=new java.io.ObjectOutputStream(out)){objects.writeObject(items);}
      return "TEST-JOURNAL:"+java.util.Base64.getEncoder().encodeToString(out.toByteArray())+"\\n"+items.toString();
    }catch(java.io.IOException failure){throw new AssertionError(failure);}
  }
}''',
'org/json/JSONArray.java':'''package org.json;
import java.util.ArrayList;
public class JSONArray implements java.io.Serializable {
  final ArrayList<Object> entries=new ArrayList<>();
  public JSONArray(){}
  public JSONArray(java.util.Collection<?> entries){this.entries.addAll(entries);}
  public JSONArray put(Object o){entries.add(o);return this;}
  public int length(){return entries.size();}
  public JSONObject optJSONObject(int idx){Object o=idx>=0&&idx<entries.size()?entries.get(idx):null;return o instanceof JSONObject?(JSONObject)o:null;}
  public String optString(int idx,String fallback){Object o=idx>=0&&idx<entries.size()?entries.get(idx):null;return o==null?fallback:o.toString();}
  public String optString(int idx){return optString(idx,"");}
  public String toString(){return entries.toString();}
}''',
'online/playy/waspslate/OfflineMusicStore.java':'''package online.playy.waspslate;
import org.json.JSONArray;import org.json.JSONObject;import java.io.IOException;
class OfflineMusicStore {
  int playlistWrites=0;
  java.util.Set<String> seen=new java.util.HashSet<>();
  java.util.Set<String> downloadedUids(){return new java.util.HashSet<>(seen);}
  int deleteUnreferencedJobTracks(java.util.Set<String> ids,java.util.Set<String> protectedIds){int count=0;for(String id:ids)if(!protectedIds.contains(id)&&seen.remove(id))count++;return count;}
  interface Progress{void report(long current,long total)throws IOException;}
  JSONObject download(JSONObject item,String origin,Progress listener,String kind)throws Exception{
    if(!"https://test.example".equals(origin))throw new IOException("Origin mismatch");
    listener.report(0,200);
    Thread.sleep(7);
    listener.report(100,200);
    Thread.sleep(7);
    listener.report(200,200);
    seen.add(item.optString("id",""));
    return new JSONObject().put("uid",item.optString("id",""));
  }
  void addPlaylist(String name,String ref,JSONArray ids,String origin,String coverUrl){playlistWrites++;if(ids.length()!=2)throw new AssertionError("Playlist IDs were lost");}
  void linkPlaylist(String name,String ref,String origin,JSONArray ids,String coverUrl){playlistWrites++;if(ids.length()!=2)throw new AssertionError("Playlist IDs were lost");}
}''',
'online/playy/waspslate/QueueHarness.java':'''package online.playy.waspslate;
import org.json.JSONArray;import org.json.JSONObject;
public class QueueHarness {
  static void ensure(boolean condition,String reason){if(!condition)throw new AssertionError(reason);}
  public static void main(String[] args)throws Exception{
    OfflineMusicStore store=new OfflineMusicStore();
    OfflineDownloadQueue queue=new OfflineDownloadQueue(store,s->{});
    JSONArray tracks=new JSONArray().put(new JSONObject().put("id","abc").put("title","First"))
      .put(new JSONObject().put("id","def").put("title","Second"));
    String token=queue.enqueue("playlist","playlist-1","My Playlist","https://test.example",tracks);
    ensure(token.length()>0,"No queue token");
    // Native deduplication must reject rapid repeat taps even before the worker runs.
    String duplicate=queue.enqueue("playlist","playlist-1","My Playlist","https://test.example",tracks);
    ensure(token.equals(duplicate),"Double tap created a second active download job");
    ensure(queue.snapshot().contains("active=1"),"Duplicate active queue entry");
    JSONArray otherBatch=new JSONArray().put(new JSONObject().put("id","another").put("title","Different batch"));
    String otherToken=queue.enqueue("playlist","playlist-1","My Playlist","https://test.example",otherBatch);
    ensure(!token.equals(otherToken),"Distinct batch with same playlist reference should be allowed");
    ensure(queue.cancel(otherToken),"Unable to cancel second batch");
    boolean completed=false;
    for(int i=0;i<300;i++){
      String status=queue.snapshot();
      if(status.contains("status=complete")){completed=true;break;}
      Thread.sleep(10);
    }
    ensure(completed,"Playlist did not finish");
    ensure(store.playlistWrites==1,"Playlist metadata not stored");
    ensure(queue.snapshot().contains("percent=100"),"Percentage not finished");
    JSONArray savedRefs=new JSONArray().put("abc").put("def");
    String linked=queue.enqueue("playlist","playlist-new","Playlist with existing songs",
      "https://test.example",new JSONArray(),"",savedRefs);
    boolean linkedOK=false;
    for(int i=0;i<300;i++){
      if(queue.snapshot().contains("status=complete")){
        if(store.playlistWrites==2){linkedOK=true;break;}
      }
      Thread.sleep(10);
    }
    ensure(linkedOK,"Zero-download playlist was not linked to existing song IDs");
    queue.clearFinished();ensure(queue.snapshot().contains("status=canceled")&&!queue.snapshot().contains("status=complete"),"Finished jobs not cleared or resumable canceled task lost");
    JSONArray lots=new JSONArray();for(int i=0;i<70;i++)lots.put(new JSONObject().put("id","track-"+i).put("title","Song "+i));
    String cancel=queue.enqueue("artist","artist-1","An Artist","https://test.example",lots);
    Thread.sleep(30);ensure(queue.cancel(cancel),"Cancel refused");
    boolean canceled=false;for(int i=0;i<300;i++){
      if(queue.snapshot().contains("status=canceled")){canceled=true;break;}Thread.sleep(10);
    }
    ensure(canceled,"Job never canceled");
    // A second queued job canceled before its worker turn must never start.
    JSONArray huge=new JSONArray();for(int i=0;i<75;i++)huge.put(new JSONObject().put("id","busy-"+i).put("title","Song "+i));
    String first=queue.enqueue("artist","busy","Slow","https://test.example",huge);
    String second=queue.enqueue("artist","waiting","Waiting","https://test.example",huge);
    ensure(queue.cancel(second),"Queued job refused cancellation");
    ensure(queue.snapshot().contains("status=canceled"),"Queued job was not marked canceled immediately");
    queue.cancel(first);
    queue.shutdown();
    // Pause must preserve all completed songs and Continue must not start
    // another active downloader for the same token.
    OfflineDownloadQueue resumed=new OfflineDownloadQueue(store,s->{});
    JSONArray items=new JSONArray();for(int i=0;i<24;i++)items.put(new JSONObject().put("id","resume-"+i).put("title","Resume "+i));
    String pausedToken=resumed.enqueue("artist","resume-artist","Resume Test","https://test.example",items);
    Thread.sleep(65);
    ensure(resumed.pause(pausedToken),"Could not pause an active download");
    ensure(resumed.snapshot().contains("status=paused"),"Paused job not shown");
    ensure(resumed.snapshot().contains("active=0"),"Paused job counted as actively downloading");
    ensure(resumed.resume(pausedToken),"Could not resume paused download");
    boolean resumedDone=false;
    for(int i=0;i<500;i++){
      if(resumed.snapshot().contains("status=complete")&&resumed.snapshot().contains("done=24")){resumedDone=true;break;}
      Thread.sleep(10);
    }
    ensure(resumedDone,"Resume did not preserve and complete the remaining songs");
    // Old reversible canceled task also gets a Continue action.
    String canceledToken=resumed.enqueue("artist","cancel-resume","Cancel Resume","https://test.example",items);
    Thread.sleep(35);ensure(resumed.cancel(canceledToken),"Could not cancel task");
    ensure(resumed.resume(canceledToken),"Previously canceled task cannot continue");
    boolean canceledDone=false;
    for(int i=0;i<500;i++){
      if(resumed.snapshot().contains("status=complete")&&resumed.snapshot().contains("active=0")){canceledDone=true;break;}
      Thread.sleep(10);
    }
    ensure(canceledDone,"Canceled job did not resume");
    JSONArray discardItems=new JSONArray();for(int i=0;i<35;i++)discardItems.put(new JSONObject().put("id","discard-"+i).put("title","Discard "+i));
    String discardToken=resumed.enqueue("artist","discard","Discard","https://test.example",discardItems);
    Thread.sleep(75);ensure(resumed.pause(discardToken),"Unable to pause discard candidate");
    ensure(resumed.discard(discardToken),"Unable to discard paused task after confirmation");
    Thread.sleep(200);
    ensure(resumed.snapshot().contains("status=discarded"),"Discarded task should stay historical");
    resumed.shutdown();
    // A real private journal survives a new queue instance (simulated process
    // restart); any actively transferring item must return as PAUSED.
    java.io.File dir=java.nio.file.Files.createTempDirectory("wasp-queue-restart").toFile();
    java.io.File checkpoint=new java.io.File(dir,"download-queue.json");
    OfflineDownloadQueue firstRun=new OfflineDownloadQueue(store,s->{},checkpoint);
    JSONArray pending=new JSONArray();
    for(int i=0;i<40;i++)pending.put(new JSONObject().put("id","recover-"+i).put("title","Track "+i));
    String restoredToken=firstRun.enqueue("artist","restart-artist","Restart catalogue","https://test.example",pending);
    Thread.sleep(70);
    ensure(firstRun.pause(restoredToken),"Active download failed to pause before simulated process death");
    firstRun.shutdown();
    for(int t=0;t<100 && (!checkpoint.isFile()||!OfflineQueueJournal.read(checkpoint).contains("status=paused"));t++)Thread.sleep(15);
    ensure(checkpoint.isFile(),"No durable checkpoint was written");
    OfflineDownloadQueue newProcess=new OfflineDownloadQueue(store,s->{},checkpoint);
    String after=newProcess.snapshot();
    ensure(after.contains("status=paused"),"Paused job missing after process recreation");
    ensure(after.contains(restoredToken),"Restored job lost its token");
    ensure(after.contains("active=0"),"Restarted job unexpectedly began downloading");
    ensure(newProcess.resume(restoredToken),"Could not continue a persisted job");
    boolean restoredCompleted=false;
    for(int t=0;t<350;t++){
      if(newProcess.snapshot().contains("status=complete") && newProcess.snapshot().contains("done=40")){
        restoredCompleted=true;break;
      }
      Thread.sleep(15);
    }
    ensure(restoredCompleted,"Restored queue did not complete remaining songs");
    newProcess.shutdown();
    System.out.println("PASS: real queue engine compiled; pause, resume, cancel, safe discard, and crash-recovery checkpoint");
  }
}'''
}
with TemporaryDirectory() as temporary:
    d=Path(temporary); paths=[source,root/'app/src/main/java/online/playy/waspslate/OfflineQueueJournal.java']
    for name,content in fixtures.items():
        file=d/name;file.parent.mkdir(parents=True,exist_ok=True);file.write_text(content);paths.append(file)
    cls=d/'classes';cls.mkdir()
    result=run(['javac','-d',str(cls),*[str(p) for p in paths]],capture_output=True,text=True)
    if result.returncode: print(result.stderr); raise RuntimeError('javac failed')
    try: result=run(['java','-cp',str(cls),'online.playy.waspslate.QueueHarness'],capture_output=True,text=True,timeout=8)
    except __import__('subprocess').TimeoutExpired as e:
        print('TIMEOUT OUTPUT',e.stdout,e.stderr); raise
    if result.returncode: print(result.stdout,result.stderr);raise SystemExit(result.returncode)
    print(result.stdout.strip())
