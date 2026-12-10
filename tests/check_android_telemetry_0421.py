#!/usr/bin/env python3
"""Static contract test: this build only pings from the native Android Activity."""
from pathlib import Path
import shutil
import subprocess
import tempfile
import re
root=Path(__file__).resolve().parents[1]
main=(root/'app/src/main/java/online/playy/waspslate/MainActivity.java').read_text()
tele=(root/'app/src/main/java/online/playy/waspslate/WaspTelemetry.java').read_text()
gradle=(root/'app/build.gradle').read_text()
manifest=(root/'app/src/main/AndroidManifest.xml').read_text()
worker=(root/'tests/telemetry_api_contract.txt').read_text()
assert "versionName '0.4.22'" in gradle and 'versionCode 27' in gradle
assert "applicationId 'online.playy.waspslate'" in gradle
assert main.count('WaspTelemetry.reportIfNeeded(this)')==1
assert main.index('WaspTelemetry.reportIfNeeded(this)')>main.index('setContentView(root)')
assert main.index('WaspTelemetry.reportIfNeeded(this)')<main.index('private int dp(')
assert 'https://playy.kirbydepaz1236834.workers.dev/api/wasp-android/telemetry' in tele
assert 'https://playy.online' not in tele and 'http://' not in tele
assert 'setInstanceFollowRedirects(false)' in tele
assert 'connection.setRequestMethod("POST")' in tele
assert 'connection.getResponseCode() != HttpURLConnection.HTTP_OK' in tele
assert 'ack.optBoolean("ok", false)' in tele
assert 'acknowledged_version_code' in tele and 'installation_uuid' in tele
assert 'UUID.randomUUID().toString()' in tele
assert 'versionCode <= prefs.getInt("acknowledged_version_code", 0)' in tele
assert 'android.permission.INTERNET' in manifest
for field in ('install_id','version_name','version_code'):
    assert 'payload.put("'+field+'"' in tele and field in worker
for forbidden in ('contacts','location','android_id','imei','getDeviceId','getAccounts','AdvertisingId','getLastKnownLocation'):
    assert not re.search(r'\b'+forbidden+r'\b',tele,re.I),forbidden
for f in (root/'app/src/main/assets/web').rglob('*.js'):
    assert 'WaspTelemetry.reportIfNeeded' not in f.read_text(errors='replace')

# Compile the actual new Java source against minimal Android/JSON API signatures.
# This catches Java errors without requiring the full Android SDK on this host.
STUBS={
    'android/content/Context.java': '''package android.content;
        import android.content.pm.PackageManager;
        public abstract class Context {
          public static final int MODE_PRIVATE=0;
          public Context getApplicationContext(){return this;}
          public abstract PackageManager getPackageManager();
          public abstract String getPackageName();
          public abstract SharedPreferences getSharedPreferences(String name,int mode);
        }''',
    'android/content/SharedPreferences.java': '''package android.content;
        public interface SharedPreferences {
          int getInt(String key,int def);
          String getString(String key,String def);
          Editor edit();
          interface Editor { Editor putString(String key,String val); Editor putInt(String key,int val); boolean commit(); }
        }''',
    'android/content/pm/PackageInfo.java': '''package android.content.pm;
        public class PackageInfo { public int versionCode; public String versionName; }''',
    'android/content/pm/PackageManager.java': '''package android.content.pm;
        public class PackageManager {
          public PackageInfo getPackageInfo(String pkg,int flags) throws NameNotFoundException{return null;}
          public static class NameNotFoundException extends Exception { }
        }''',
    'android/util/Log.java': '''package android.util;
        public class Log { public static int i(String tag,String msg){return 0;} public static int w(String tag,String msg){return 0;} }''',
    'org/json/JSONObject.java': '''package org.json;
        public class JSONObject {
          public JSONObject(){}
          public JSONObject(String json){}
          public JSONObject put(String key,Object value){return this;}
          public boolean optBoolean(String key,boolean def){return def;}
          public String toString(){return "{}";}
        }''',
}
if shutil.which('javac'):
    with tempfile.TemporaryDirectory(prefix='wasp0421-javac-') as d:
        tmp=Path(d)
        for name,contents in STUBS.items():
            file=tmp/name
            file.parent.mkdir(parents=True,exist_ok=True)
            file.write_text(contents)
        sources=list(tmp.rglob('*.java')) + [root/'app/src/main/java/online/playy/waspslate/WaspTelemetry.java']
        subprocess.run(['javac','-d',str(tmp/'classes')]+list(map(str,sources)),check=True,capture_output=True,text=True)
    print('PASS: native WaspTelemetry.java compiled with Android/JSON interface stubs')
else:
    print('SKIP: Javac not available; GitHub Actions will compile the full Android project')
print('PASS: v0.4.22 native-only workers.dev event, no redirects, ack and dedup, permission, payload contract')
