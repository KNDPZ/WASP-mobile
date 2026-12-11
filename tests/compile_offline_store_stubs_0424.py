#!/usr/bin/env python3
"""Compile the real OfflineMusicStore with minimal Android/JSON type signatures.
This does NOT substitute for an Android Gradle compile or real device tests.
"""
from pathlib import Path
from tempfile import TemporaryDirectory
from subprocess import run
r=Path(__file__).resolve().parents[1]
source=r/'app/src/main/java/online/playy/waspslate'
fixtures={
'android/content/Context.java':'''package android.content;import java.io.File;public class Context {private static final File ROOT=new File(System.getProperty("java.io.tmpdir"),"wasp-test-"+java.util.UUID.randomUUID());public Context getApplicationContext(){return this;}public File getNoBackupFilesDir(){ROOT.mkdirs();return ROOT;}}''',
'android/net/Uri.java':'''package android.net;public class Uri {public static Uri parse(String s){return new Uri();}public String getHost(){return "host";}public String getScheme(){return "https";}public int getPort(){return -1;}public String getPath(){return "/";}}''',
'android/security/keystore/KeyProperties.java':'''package android.security.keystore;public class KeyProperties {public static final String KEY_ALGORITHM_AES="AES",BLOCK_MODE_GCM="GCM",ENCRYPTION_PADDING_NONE="NoPadding";public static final int PURPOSE_ENCRYPT=1,PURPOSE_DECRYPT=2;}''',
'android/security/keystore/KeyGenParameterSpec.java':'''package android.security.keystore;public class KeyGenParameterSpec implements java.security.spec.AlgorithmParameterSpec {public static class Builder {public Builder(String key,int flags){}public Builder setKeySize(int x){return this;}public Builder setBlockModes(String... s){return this;}public Builder setEncryptionPaddings(String... s){return this;}public KeyGenParameterSpec build(){return new KeyGenParameterSpec();}}}''',
'android/webkit/CookieManager.java':'''package android.webkit;public class CookieManager {public static CookieManager getInstance(){return new CookieManager();}public String getCookie(String url){return null;}}''',
'android/webkit/WebResourceResponse.java':'''package android.webkit;import java.io.InputStream;import java.util.Map;public class WebResourceResponse {public WebResourceResponse(String a,String b,int c,String d,Map<String,String> m,InputStream i){}}''',
'org/json/JSONObject.java':'''package org.json;import java.util.HashMap;public class JSONObject{HashMap<String,Object> map=new HashMap<>();public JSONObject(){}public JSONObject(String value){} public JSONObject put(String key,Object val){map.put(key,val);return this;}public JSONArray optJSONArray(String key){return (JSONArray)map.get(key);}public JSONObject optJSONObject(String key){return (JSONObject)map.get(key);}public JSONArray getJSONArray(String key){return (JSONArray)map.get(key);}public JSONObject getJSONObject(String key){return (JSONObject)map.get(key);}public String optString(String key){return optString(key,"");}public String optString(String key,String d){Object v=map.get(key);return v==null?d:String.valueOf(v);}public long optLong(String key,long d){return d;}public long optLong(String key){return 0;}public double optDouble(String key,double d){return d;}public int optInt(String key,int d){return d;}public String toString(){return map.toString();}}''',
'org/json/JSONArray.java':'''package org.json;import java.util.ArrayList;public class JSONArray{ArrayList<Object> list=new ArrayList<>();public JSONArray(){}public JSONArray put(Object v){list.add(v);return this;}public int length(){return list.size();}public JSONObject optJSONObject(int i){return i>=0&&i<list.size()?(JSONObject)list.get(i):null;}public String optString(int i){return optString(i,"");}public String optString(int i,String d){return i>=0&&i<list.size()?String.valueOf(list.get(i)):d;}public JSONObject getJSONObject(int i){return (JSONObject)list.get(i);}public String toString(){return list.toString();}}''',
}
fixtures['online/playy/waspslate/OfflineStoreHarness.java']='''package online.playy.waspslate;
import org.json.JSONArray;
import org.json.JSONObject;
import android.content.Context;
import java.lang.reflect.Field;
import java.io.File;

public class OfflineStoreHarness {
 static void check(boolean truth,String label){if(!truth)throw new AssertionError(label);}
 public static void main(String[] ignored) throws Exception {
   OfflineMusicStore store=new OfflineMusicStore(new Context());
   String origin="https://wasp.example";
   String aUid="00000000-0000-4000-8000-000000000001";
   String bUid="00000000-0000-4000-8000-000000000002";
   JSONObject a=new JSONObject().put("uid",aUid).put("id","song-a").put("sourceOrigin",origin)
      .put("savedBy",new JSONArray().put("artist"));
   a.put("aliases",new JSONArray().put(new JSONObject().put("origin",origin).put("id","alternative-a")));
   JSONObject b=new JSONObject().put("uid",bUid).put("id","song-b").put("sourceOrigin",origin)
      .put("savedBy",new JSONArray().put("playlist"));
   Field data=OfflineMusicStore.class.getDeclaredField("catalogue");data.setAccessible(true);
   JSONObject catalogue=new JSONObject().put("songs",new JSONArray().put(a).put(b))
      .put("playlists",new JSONArray()).put("userPlaylists",new JSONArray());
   data.set(store,catalogue);
   for(String uid:new String[]{aUid,bUid})check(new File(store.directory(),uid+".wasp").createNewFile(),"test fixture");
   String available=store.availability(origin);
   check(available.contains("song-a")&&available.contains("song-b")&&available.contains("alternative-a"),"file-backed availability with alias");
   store.linkPlaylist("First","pl-1",origin,new JSONArray().put("alternative-a").put("song-b"),"");
   store.linkPlaylist("Second","pl-2",origin,new JSONArray().put("song-a"),"");
   JSONArray playlists=catalogue.getJSONArray("playlists");check(playlists.length()==2,"two playlist references");
   String first=playlists.getJSONObject(0).optString("id");
   int removed=store.deletePlaylistAndExclusiveTracks(first);
   check(removed==1,"Only playlist-exclusive track may be reclaimed");
   check(new File(store.directory(),aUid+".wasp").isFile(),"shared artist track deleted");
   check(!new File(store.directory(),bUid+".wasp").exists(),"unshared playlist file not removed");
   check(catalogue.getJSONArray("songs").length()==1,"shared track association lost");
   String cUid="00000000-0000-4000-8000-000000000003";
   JSONObject c=new JSONObject().put("uid",cUid).put("id","job-only").put("sourceOrigin",origin)
      .put("savedBy",new JSONArray().put("playlist"));
   catalogue.getJSONArray("songs").put(c);
   check(new File(store.directory(),cUid+".wasp").createNewFile(),"third test file");
   java.util.Set<String> candidates=new java.util.HashSet<>(java.util.Arrays.asList(aUid,cUid));
   int cleanup=store.deleteUnreferencedJobTracks(candidates,new java.util.HashSet<>());
   check(cleanup==1,"Canceled job cleanup should only remove its unshared new recording");
   check(new File(store.directory(),aUid+".wasp").isFile(),"Canceled cleanup removed a shared recording");
   check(!new File(store.directory(),cUid+".wasp").exists(),"Canceled cleanup retained exclusive track");
   System.out.println("PASS: local availability, shared playlist deletion, and safe canceled-job cleanup");
 }
}
'''
with TemporaryDirectory() as temp:
 d=Path(temp);paths=[]
 for name,content in fixtures.items():
  f=d/name;f.parent.mkdir(parents=True,exist_ok=True);f.write_text(content);paths.append(f)
 dst=d/'classes';dst.mkdir()
 p=run(['javac','-d',str(dst),*[str(x) for x in paths],str(source/'OfflineMusicStore.java'),str(source/'OfflineGcmBlocks.java')],capture_output=True,text=True)
 if p.returncode:
  print(p.stdout,p.stderr);raise SystemExit(p.returncode)
 result=run(['java','-cp',str(dst),'online.playy.waspslate.OfflineStoreHarness'],capture_output=True,text=True)
 if result.returncode:
  print(result.stdout,result.stderr);raise SystemExit(result.returncode)
 print('PASS: OfflineMusicStore and encrypted codec compiled against Android/JSON API stubs')
 print(result.stdout.strip())
