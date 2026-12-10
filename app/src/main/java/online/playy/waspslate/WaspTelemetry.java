package online.playy.waspslate;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.util.Log;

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

/**
 * Native-only WASP Android install/version reporting. The site's WebView and
 * playy.online cannot trigger events or read this identifier.
 * The fixed workers.dev host survives expiry of the custom domain.
 */
final class WaspTelemetry {
    private static final String ENDPOINT =
        "https://playy.kirbydepaz1236834.workers.dev/api/wasp-android/telemetry";
    private static final String PREFS = "wasp_android_telemetry";
    private static final String LOG_TAG = "WaspTelemetry";
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    private WaspTelemetry() { }

    static void reportIfNeeded(Context context) {
        final Context app = context.getApplicationContext();
        IO.execute(() -> {
            try {
                PackageInfo installed = app.getPackageManager().getPackageInfo(app.getPackageName(), 0);
                final int versionCode = installed.versionCode;
                final String versionName = installed.versionName;
                if (versionCode <= 0 || versionName == null ||
                    !versionName.matches("[A-Za-z0-9][A-Za-z0-9.+_-]{0,63}")) return;

                SharedPreferences prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                if (versionCode <= prefs.getInt("acknowledged_version_code", 0)) return;

                String installId = prefs.getString("installation_uuid", null);
                if (installId == null) {
                    installId = UUID.randomUUID().toString();
                    // Persist before transmission; retries must reuse the same ID.
                    if (!prefs.edit().putString("installation_uuid", installId).commit()) return;
                }

                JSONObject payload = new JSONObject();
                payload.put("install_id", installId);
                payload.put("version_name", versionName);
                payload.put("version_code", versionCode);
                byte[] json = payload.toString().getBytes(StandardCharsets.UTF_8);

                HttpURLConnection connection = null;
                try {
                    connection = (HttpURLConnection) new URL(ENDPOINT).openConnection();
                    // A redirect must not send the event to another domain.
                    connection.setInstanceFollowRedirects(false);
                    connection.setRequestMethod("POST");
                    connection.setConnectTimeout(6000);
                    connection.setReadTimeout(6000);
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type", "application/json");
                    connection.setRequestProperty("Accept", "application/json");
                    connection.setFixedLengthStreamingMode(json.length);
                    try (OutputStream output = connection.getOutputStream()) {
                        output.write(json);
                    }
                    if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                        Log.w(LOG_TAG, "Report not accepted; will retry on next launch");
                        return;
                    }
                    // Validate the server acknowledgement before storing success.
                    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                    try (InputStream input = connection.getInputStream()) {
                        byte[] chunk = new byte[512];
                        int n;
                        while ((n = input.read(chunk)) != -1) {
                            if (buffer.size() + n > 4096) return;
                            buffer.write(chunk, 0, n);
                        }
                    }
                    JSONObject ack = new JSONObject(new String(buffer.toByteArray(), StandardCharsets.UTF_8));
                    if (ack.optBoolean("ok", false)) {
                        if (prefs.edit().putInt("acknowledged_version_code", versionCode).commit()) {
                            Log.i(LOG_TAG, "Version " + versionName + " acknowledged by workers.dev telemetry");
                        }
                    }
                } finally {
                    if (connection != null) connection.disconnect();
                }
            } catch (Exception e) {
                // No crash, no playback interruption, no periodic background traffic.
                Log.w(LOG_TAG, "Report unavailable; will retry on next app launch");
            }
        });
    }
}
