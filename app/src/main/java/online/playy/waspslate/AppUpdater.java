package online.playy.waspslate;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.ClipData;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/** Sideload/GitHub-distributed updates. Google Play builds must replace this with Play In-App Updates. */
final class AppUpdater {
    static final String RELEASES_API = "https://api.github.com/repos/KNDPZ/WASP-mobile/releases/latest";
    static final String ASSET_NAME = "WASP-Mobile-Slate.apk";
    private static final String PREFS = "wasp_slate_updates";
    private static final String LAST_CHECK = "last_check";
    private static final long CHECK_INTERVAL_MS = 24L * 60 * 60 * 1000;
    private static final long MAX_APK_BYTES = 200L * 1024 * 1024;
    private final Activity activity;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final AtomicBoolean cancelled = new AtomicBoolean(false);
    private boolean destroyed = false;
    private boolean busy = false;
    private File pendingInstall;
    private boolean awaitingInstallPermission = false;
    interface StatusListener { void onStatus(String message, boolean updateAvailable); }
    private StatusListener statusListener;

    void setStatusListener(StatusListener listener) { statusListener = listener; }
    private void reportStatus(String text, boolean available) {
        if (statusListener != null && !destroyed) statusListener.onStatus(text, available);
    }

    AppUpdater(Activity activity) {
        this.activity = activity;
        // Remove installer payloads only after Android has installed that version.
        executor.execute(() -> cleanupInstalledApks(activity));
    }

    /** Safe after ACTION_MY_PACKAGE_REPLACED and on the first launch of an upgraded APK. */
    static void cleanupInstalledApks(Context context) {
        File dir=new File(context.getCacheDir(),"updates");
        if(!dir.isDirectory())return;
        File apk=new File(dir,ASSET_NAME);
        File part=new File(dir,"WASP-Mobile-Slate-part.apk");
        String pending=context.getSharedPreferences(PREFS,Context.MODE_PRIVATE)
            .getString("pending_version", "");
        try {
            PackageInfo installed=context.getPackageManager().getPackageInfo(context.getPackageName(),0);
            String installedVersion=installed.versionName;
            if(installedVersion==null)return;
            // Do not delete a newer installer the user may still be confirming.
            boolean canDelete=false;
            if(!pending.isEmpty())canDelete=VersionOrder.compare(installedVersion,pending)>=0;
            else if(apk.exists()){
                PackageInfo candidate=context.getPackageManager().getPackageArchiveInfo(apk.getAbsolutePath(),0);
                canDelete=candidate==null || candidate.versionName==null ||
                    VersionOrder.compare(installedVersion,candidate.versionName)>=0;
            }
            if(canDelete){
                if(apk.exists())apk.delete();
                if(part.exists())part.delete();
                context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit()
                    .remove("pending_version").apply();
            }
        }catch(Exception ignored){}
    }

    void check(boolean manual) {
        if (destroyed || busy) return;
        long now = System.currentTimeMillis();
        if (!manual && now - activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                 .getLong(LAST_CHECK, 0) < CHECK_INTERVAL_MS) return;
        activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putLong(LAST_CHECK, now).apply();
        busy = true;
        reportStatus("Checking…", false);
        executor.execute(() -> {
            try {
                Release release = queryRelease();
                ui.post(() -> {
                    busy = false;
                    if (destroyed) return;
                    if (release == null) {
                        reportStatus("Up to date", false);
                        if (manual) toast("WASP is up to date.");
                        return;
                    }
                    reportStatus(release.version + " available", true);
                    confirmUpdate(release);
                });
            } catch (Exception e) {
                ui.post(() -> {
                    busy = false;
                    if (destroyed) return;
                    reportStatus("Check failed", false);
                    if (manual) new AlertDialog.Builder(activity)
                        .setTitle("Unable to check updates")
                        .setMessage("GitHub Releases could not be checked. Your app still works offline.\n\n"
                            + e.getMessage() + "\n\nThe update repository must be public and have a published release with a signed APK.")
                        .setPositiveButton("OK", null).show();
                });
            }
        });
    }

    private Release queryRelease() throws Exception {
        JSONObject data = new JSONObject(readJson(RELEASES_API));
        String tag = data.optString("tag_name", "");
        String current = currentVersion();
        if (VersionOrder.compare(tag, current) <= 0) return null;
        JSONArray assets = data.optJSONArray("assets");
        if (assets == null) throw new IllegalStateException("New release has no APK assets.");
        for (int i=0; i<assets.length(); i++) {
            JSONObject a = assets.optJSONObject(i);
            if (a == null || !ASSET_NAME.equals(a.optString("name"))) continue;
            String digest = a.optString("digest", "");
            String download = a.optString("browser_download_url", "");
            long size = a.optLong("size", -1);
            if (!digest.matches("sha256:[0-9a-fA-F]{64}"))
                throw new IllegalStateException("Release is missing its SHA-256 asset digest.");
            if (!download.startsWith("https://github.com/KNDPZ/WASP-mobile/releases/download/"))
                throw new IllegalStateException("APK asset does not come from the configured release repository.");
            if (size <= 0 || size > MAX_APK_BYTES)
                throw new IllegalStateException("Release APK has an invalid size.");
            return new Release(tag, download, digest.substring(7), size, data.optString("body", ""));
        }
        throw new IllegalStateException("New release has no " + ASSET_NAME + " asset.");
    }

    private String currentVersion() throws Exception {
        PackageInfo info = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
        return info.versionName == null ? "0.0.0" : info.versionName;
    }

    private static String readJson(String url) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        try {
            conn.setConnectTimeout(12000); conn.setReadTimeout(15000);
            conn.setRequestProperty("Accept", "application/vnd.github+json");
            conn.setRequestProperty("User-Agent", "WASP-Mobile-Slate-Updater");
            if (conn.getResponseCode() != 200) throw new IllegalStateException("Release feed returned HTTP " + conn.getResponseCode());
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (InputStream in = conn.getInputStream()) {
                byte[] buffer = new byte[4096]; int n;
                while ((n = in.read(buffer)) != -1) {
                    if (bytes.size() + n > 1_000_000) throw new IllegalStateException("Release feed is too large.");
                    bytes.write(buffer, 0, n);
                }
            }
            return bytes.toString("UTF-8");
        } finally { conn.disconnect(); }
    }

    private void confirmUpdate(Release release) {
        String notes = release.notes.length() > 1300 ? release.notes.substring(0, 1300) + "..." : release.notes;
        String msg = "Installed: " + safeVersion() + "\nAvailable: " + release.version
            + "\nDownload size: " + String.format(Locale.US, "%.1f MB", release.bytes / 1048576.0)
            + "\n\n" + notes + "\n\nThe download runs inside WASP. Android will ask you to approve installing the update.";
        new AlertDialog.Builder(activity).setTitle("WASP update available")
            .setMessage(msg).setNegativeButton("Later", null)
            .setPositiveButton("Update now", (d,w) -> download(release)).show();
    }

    private String safeVersion() { try { return currentVersion(); } catch(Exception e) { return "unknown"; } }

    private void download(Release release) {
        if (destroyed || busy) return;
        busy = true; cancelled.set(false);
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = Math.round(22 * activity.getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);
        TextView status = new TextView(activity);
        status.setText("Connecting to GitHub…"); status.setTextSize(15);
        ProgressBar bar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100); bar.setIndeterminate(true);
        layout.addView(status); layout.addView(bar);
        AlertDialog dialog = new AlertDialog.Builder(activity)
            .setTitle("Installing WASP " + release.version)
            .setView(layout)
            .setNegativeButton("Cancel", (d,w) -> cancelled.set(true))
            .setCancelable(false).create();
        dialog.show();
        executor.execute(() -> {
            File file = null;
            try {
                file = downloadVerified(release, progress -> ui.post(() -> {
                    if (destroyed || cancelled.get()) return;
                    if (progress < 0) { bar.setIndeterminate(true); status.setText("Downloading update…"); }
                    else { bar.setIndeterminate(false); bar.setProgress(progress);
                        status.setText("Downloading and verifying… " + progress + "%"); }
                }));
                final File ready = file;
                ui.post(() -> {
                    busy = false;
                    if (destroyed) return;
                    dialog.dismiss();
                    if (cancelled.get()) return;
                    pendingInstall = ready;
                    launchInstallerIfAllowed();
                });
            } catch(Exception e) {
                ui.post(() -> {
                    busy = false;
                    if (destroyed) return;
                    dialog.dismiss();
                    if (!cancelled.get()) new AlertDialog.Builder(activity)
                        .setTitle("Update download failed")
                        .setMessage(e.getMessage() + "\n\nThe installed app has not been changed. You can retry later.")
                        .setPositiveButton("OK", null).show();
                });
            }
        });
    }

    private interface Progress { void update(int percent); }
    private File downloadVerified(Release release, Progress progress) throws Exception {
        File directory = new File(activity.getCacheDir(), "updates");
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IllegalStateException("Cannot create update cache.");
        File part = new File(directory, "WASP-Mobile-Slate-part.apk");
        File apk = new File(directory, "WASP-Mobile-Slate.apk");
        if (part.exists()) part.delete();
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(release.url).openConnection();
            conn.setConnectTimeout(15000); conn.setReadTimeout(30000);
            conn.setRequestProperty("User-Agent", "WASP-Mobile-Slate-Updater");
            if (conn.getResponseCode() != 200) throw new IllegalStateException("APK download returned HTTP " + conn.getResponseCode());
            long total = conn.getContentLengthLong();
            if (total > MAX_APK_BYTES) throw new IllegalStateException("APK exceeds the maximum permitted size.");
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            long downloaded = 0; int lastPct = -1;
            try (InputStream in = new BufferedInputStream(conn.getInputStream());
                 FileOutputStream out = new FileOutputStream(part)) {
                byte[] bytes = new byte[16 * 1024]; int n;
                while ((n = in.read(bytes)) != -1) {
                    if (cancelled.get() || destroyed) throw new IllegalStateException("Update cancelled.");
                    downloaded += n;
                    if (downloaded > MAX_APK_BYTES || downloaded > release.bytes)
                        throw new IllegalStateException("Unexpected APK length.");
                    out.write(bytes, 0, n); sha.update(bytes, 0, n);
                    int pct = (int)Math.min(100, downloaded * 100L / release.bytes);
                    if (pct != lastPct) { lastPct = pct; progress.update(pct); }
                }
                out.getFD().sync();
            }
            if (downloaded != release.bytes) throw new IllegalStateException("APK download was incomplete.");
            String actual = hex(sha.digest());
            if (!actual.equalsIgnoreCase(release.sha256)) throw new IllegalStateException("APK hash verification failed.");
            PackageInfo candidate = activity.getPackageManager().getPackageArchiveInfo(part.getAbsolutePath(), 0);
            if (candidate == null || !activity.getPackageName().equals(candidate.packageName))
                throw new IllegalStateException("Update package ID does not match WASP.");
            if (VersionOrder.compare(candidate.versionName, safeVersion()) <= 0)
                throw new IllegalStateException("Downloaded APK is not a newer app version.");
            if (!part.renameTo(apk)) { if (apk.exists()) apk.delete();
                if (!part.renameTo(apk)) throw new IllegalStateException("Cannot finalize APK download."); }
            activity.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit()
                .putString("pending_version",release.version).apply();
            return apk;
        } finally {
            if (conn != null) conn.disconnect();
            if (part.exists()) part.delete();
        }
    }
    private static String hex(byte[] bytes) {
        char[] symbols = "0123456789abcdef".toCharArray();
        char[] result = new char[bytes.length*2];
        for (int i=0;i<bytes.length;i++) { int v=bytes[i]&0xff;
            result[i*2]=symbols[v>>>4]; result[i*2+1]=symbols[v&15]; }
        return new String(result);
    }

    private void launchInstallerIfAllowed() {
        if (pendingInstall == null || !pendingInstall.isFile()) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !activity.getPackageManager().canRequestPackageInstalls()) {
            new AlertDialog.Builder(activity).setTitle("Allow app updates")
                .setMessage("Android requires you to allow WASP to install updates from this source. Return here after enabling the setting. This is only needed once per install source.")
                .setNegativeButton("Not now", null)
                .setPositiveButton("Open settings", (d,w) -> {
                    try { awaitingInstallPermission = true; activity.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + activity.getPackageName()))); }
                    catch (ActivityNotFoundException e) { toast("Couldn't open installation settings."); }
                }).show();
            return;
        }
        try {
            Uri content = FileProvider.getUriForFile(activity,
                activity.getPackageName() + ".fileprovider", pendingInstall);
            Intent install = new Intent(Intent.ACTION_VIEW);
            install.setDataAndType(content, "application/vnd.android.package-archive");
            install.setClipData(ClipData.newRawUri("WASP update", content));
            install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(install);
            pendingInstall = null;
        } catch (Exception e) {
            new AlertDialog.Builder(activity).setTitle("Android installer unavailable")
                .setMessage(e.getMessage()).setPositiveButton("OK", null).show();
        }
    }

    void onResume() {
        if (destroyed || !awaitingInstallPermission || pendingInstall == null) return;
        awaitingInstallPermission = false;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || activity.getPackageManager().canRequestPackageInstalls())
            launchInstallerIfAllowed();
    }

    void shutdown() { destroyed = true; cancelled.set(true); executor.shutdownNow(); }
    private void toast(String text) { Toast.makeText(activity, text, Toast.LENGTH_LONG).show(); }

    static final class Release {
        final String version, url, sha256, notes;
        final long bytes;
        Release(String version, String url, String sha256, long bytes, String notes) {
            this.version=version; this.url=url; this.sha256=sha256; this.bytes=bytes; this.notes=notes;
        }
    }
}
