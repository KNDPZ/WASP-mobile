package online.playy.waspslate;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.util.Log;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Anonymous presence/install reporting, independent of the player/WebView.
 * One app-private random installation UUID; never use Android hardware IDs.
 * The browser/site never submits or reads the installation UUID.
 * Hourly WorkManager jobs are best-effort, network-constrained and inexact.
 */
final class WaspTelemetry {
    private static final String ENDPOINT =
        "https://playy.kirbydepaz1236834.workers.dev/api/wasp-android/telemetry";
    private static final String PREFS = "wasp_android_telemetry";
    private static final String LOG_TAG = "WaspTelemetry";
    private static final long HOUR_MS = TimeUnit.HOURS.toMillis(1);
    private static final long FAILED_RETRY_MS = TimeUnit.MINUTES.toMillis(5);
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    private WaspTelemetry() { }

    static void startHourlyCheckins(Context context) {
        // Does not create a perpetual foreground service or acquire wake locks.
        // Android may defer work during Doze or while offline.
        try {
            Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED).build();
            PeriodicWorkRequest periodic = new PeriodicWorkRequest.Builder(
                WaspPresenceWorker.class, 1, TimeUnit.HOURS)
                .setConstraints(constraints).build();
            WorkManager.getInstance(context.getApplicationContext()).enqueueUniquePeriodicWork(
                "wasp_anonymous_presence_hourly", ExistingPeriodicWorkPolicy.KEEP, periodic);
        } catch (Exception e) {
            Log.w(LOG_TAG, "Could not schedule network-constrained hourly check-ins");
        }
    }

    static void reportIfNeeded(Context context) {
        final Context app = context.getApplicationContext();
        // Called only from native Activity. Network I/O is never on the UI or audio thread.
        IO.execute(() -> reportNow(app));
    }

    /** Synchronous entry point used only from WorkManager's background worker. */
    static synchronized boolean reportNow(Context context) {
        final Context app = context.getApplicationContext();
        try {
            PackageInfo installed=app.getPackageManager().getPackageInfo(app.getPackageName(),0);
            final int versionCode=installed.versionCode;
            final String versionName=installed.versionName;
            if(versionCode<=0||versionName==null||
                !versionName.matches("[A-Za-z0-9][A-Za-z0-9.+_-]{0,63}"))return true;

            SharedPreferences prefs=app.getSharedPreferences(PREFS,Context.MODE_PRIVATE);
            final long now=System.currentTimeMillis();
            final boolean versionPending=versionCode>prefs.getInt("acknowledged_version_code",0);
            // Respect an hourly limit for successful reports; version changes bypass it.
            if(!versionPending&&now-prefs.getLong("last_success_ms",0)<HOUR_MS)return true;
            // Prevent rapid repeated requests during an outage; WorkManager will retry.
            if(now-prefs.getLong("last_attempt_ms",0)<FAILED_RETRY_MS)return false;

            String installId=prefs.getString("installation_uuid",null);
            if(installId==null){
                installId=UUID.randomUUID().toString();
                if(!prefs.edit().putString("installation_uuid",installId).commit())return false;
            }
            if(!prefs.edit().putLong("last_attempt_ms",now).commit())return false;

            JSONObject payload=new JSONObject();
            payload.put("install_id",installId);
            payload.put("version_name",versionName);
            payload.put("version_code",versionCode);
            payload.put("event_type","presence");
            byte[] json=payload.toString().getBytes(StandardCharsets.UTF_8);

            HttpURLConnection connection=null;
            try {
                connection=(HttpURLConnection)new URL(ENDPOINT).openConnection();
                connection.setInstanceFollowRedirects(false);
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(6000);
                connection.setReadTimeout(6000);
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type","application/json");
                connection.setRequestProperty("Accept","application/json");
                connection.setFixedLengthStreamingMode(json.length);
                try(OutputStream output=connection.getOutputStream()){output.write(json);}
                final int status=connection.getResponseCode();
                if(status!=HttpURLConnection.HTTP_OK){
                    Log.w(LOG_TAG,"Presence report HTTP "+status+"; retry later");
                    return false;
                }
                ByteArrayOutputStream buffer=new ByteArrayOutputStream();
                try(InputStream input=connection.getInputStream()){
                    byte[] chunk=new byte[512];int len;
                    while((len=input.read(chunk))!=-1){
                        if(buffer.size()+len>4096)return false;
                        buffer.write(chunk,0,len);
                    }
                }
                JSONObject ack=new JSONObject(new String(buffer.toByteArray(),StandardCharsets.UTF_8));
                if(!ack.optBoolean("ok",false))return false;
                if(!prefs.edit().putInt("acknowledged_version_code",versionCode)
                    .putLong("last_success_ms",System.currentTimeMillis()).commit())return false;
                Log.i(LOG_TAG,"Presence acknowledged; version "+versionName+
                    "; kind="+ack.optString("kind","unknown"));
                return true;
            }finally {
                if(connection!=null)connection.disconnect();
            }
        }catch(Exception e){
            // Best effort: no audio control calls, no UI updates, no crash.
            Log.w(LOG_TAG,"Presence report unavailable; retry later");
            return false;
        }
    }
}
