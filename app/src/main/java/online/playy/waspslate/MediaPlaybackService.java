package online.playy.waspslate;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.File;
import java.io.FileInputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Android's single, app-owned playback session; audio stays in WASP's WebView. */
public final class MediaPlaybackService extends Service {
    private static final String CHANNEL_MEDIA="wasp_media";
    private static final String CHANNEL_PREVIEWS="wasp_media_previews";
    private static final int MEDIA_ID=451, PREVIEW_ID=452;
    private static final String ACTION_STATE="online.playy.waspslate.MEDIA_STATE";
    private static final String ACTION_DETAILS="online.playy.waspslate.MEDIA_DETAILS";
    private static final String ACTION_CONTROL="online.playy.waspslate.MEDIA_CONTROL";
    private static final String EXTRA_PAYLOAD="payload", EXTRA_COMMAND="command";
    private static final String LYRICS="lyrics", QUEUE="queue";
    private static WeakReference<MainActivity> currentActivity=new WeakReference<>(null);
    private static boolean started;
    private final Handler ui=new Handler(Looper.getMainLooper());
    private final ExecutorService covers=Executors.newSingleThreadExecutor();
    private MediaSession session;
    private NotificationManager notifications;
    private Bitmap cover;
    private String coverUrl="",origin="";
    private String title="",artist="",album="",lyricsPreview="",queuePreview="";
    private String lastPreview="";
    private boolean playing=false,hasTrack=false;
    private long durationMs=0,positionMs=0;

    static void attach(MainActivity activity){currentActivity=new WeakReference<>(activity);}
    static void detach(MainActivity activity){if(currentActivity.get()==activity)currentActivity.clear();}

    static void submit(Context context,JSONObject state){
        Intent intent=new Intent(context,MediaPlaybackService.class).setAction(ACTION_STATE)
            .putExtra(EXTRA_PAYLOAD,state.toString());
        boolean active=state.optBoolean("playing",false);
        try{
            // Playback begins while the activity is visible; foreground service starts then.
            if(active && !started){
                if(Build.VERSION.SDK_INT>=26)context.startForegroundService(intent);
                else context.startService(intent);
            }else if(started){context.startService(intent);}
        }catch(IllegalStateException|SecurityException ignored){/* OS restricted a background start */}
    }
    static void details(Context context,JSONObject info){
        if(!started)return;
        try{context.startService(new Intent(context,MediaPlaybackService.class)
            .setAction(ACTION_DETAILS).putExtra(EXTRA_PAYLOAD,info.toString()));}
        catch(IllegalStateException|SecurityException ignored){}
    }
    static void stop(Context context){
        started=false;
        context.stopService(new Intent(context,MediaPlaybackService.class));
    }

    @Override public void onCreate(){
        super.onCreate();started=true;
        notifications=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
        if(Build.VERSION.SDK_INT>=26){
            NotificationChannel media=new NotificationChannel(CHANNEL_MEDIA,"WASP playback",NotificationManager.IMPORTANCE_LOW);
            media.setDescription("Music playback and lock-screen controls");media.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            notifications.createNotificationChannel(media);
            NotificationChannel previews=new NotificationChannel(CHANNEL_PREVIEWS,"WASP lyrics and queue",NotificationManager.IMPORTANCE_LOW);
            previews.setDescription("Optional expandable lyrics and Up Next notifications");
            previews.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            notifications.createNotificationChannel(previews);
        }
        session=new MediaSession(this,"WASP Media");
        session.setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS|MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS);
        session.setCallback(new MediaSession.Callback(){
            @Override public void onPlay(){dispatch("play");}
            @Override public void onPause(){dispatch("pause");}
            @Override public void onSkipToNext(){dispatch("next");}
            @Override public void onSkipToPrevious(){dispatch("previous");}
            @Override public void onSeekTo(long position){dispatch("seek:"+Math.max(0,position));}
            @Override public void onCustomAction(String action,android.os.Bundle extras){
                if(LYRICS.equals(action)||QUEUE.equals(action))preview(action);
            }
        });
        session.setSessionActivity(PendingIntent.getActivity(this,0,
            new Intent(this,MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
        session.setActive(true);
    }

    @Override public int onStartCommand(Intent intent,int flags,int startId){
        if(intent==null)return START_NOT_STICKY;
        String action=intent.getAction();
        if(ACTION_CONTROL.equals(action)){
            String command=intent.getStringExtra(EXTRA_COMMAND);
            if(LYRICS.equals(command)||QUEUE.equals(command))preview(command);
            else if(command!=null)dispatch(command);
        }else if(ACTION_STATE.equals(action)){
            try{applyState(new JSONObject(intent.getStringExtra(EXTRA_PAYLOAD)));}
            catch(Exception ignored){}
        }else if(ACTION_DETAILS.equals(action)){
            try{
                JSONObject data=new JSONObject(intent.getStringExtra(EXTRA_PAYLOAD));
                lyricsPreview=safe(data.optString(LYRICS,""),2100);
                queuePreview=safe(data.optString(QUEUE,""),1500);
                if(!lastPreview.isEmpty())showPreview(lastPreview);
            }catch(Exception ignored){}
        }
        return START_NOT_STICKY;
    }

    private static String safe(String text,int max){
        if(text==null)return "";
        text=text.replaceAll("[\\p{Cntrl}&&[^\\n\\t]]","").trim();
        return text.length()>max?text.substring(0,max)+"…":text;
    }
    private void applyState(JSONObject s){
        String nextTitle=safe(s.optString("title",""),150);
        if(nextTitle.isEmpty()){
            hasTrack=false;stopSelf();return;
        }
        boolean changed=!title.equals(nextTitle)||!artist.equals(s.optString("artist",""));
        title=nextTitle;artist=safe(s.optString("artist",""),140);
        album=safe(s.optString("album",""),140);origin=safe(s.optString("origin",""),220);
        playing=s.optBoolean("playing",false);hasTrack=true;
        durationMs=Math.max(0L,(long)(s.optDouble("duration",0)*1000));
        positionMs=Math.max(0L,(long)(s.optDouble("position",0)*1000));
        queuePreview=safe(s.optString("queue",""),1500);
        if(changed){lyricsPreview="";lastPreview="";notifications.cancel(PREVIEW_ID);}
        String art=safe(s.optString("artwork",""),900);
        if(changed||!art.equals(coverUrl)){
            coverUrl=art;cover=null;
            fetchCover(art,origin);
        }
        publish();
    }
    private void fetchCover(String url,String allowedOrigin){
        if(url.isEmpty()||allowedOrigin.isEmpty())return;
        final String localId=LocalMediaArtwork.localCoverId(url,allowedOrigin);
        final boolean localOrigin=LocalMediaArtwork.isLocalOrigin(allowedOrigin);
        // The WebView can serve appassets.androidplatform.net without network,
        // but HttpURLConnection cannot. Never network-fetch an offline cover.
        if(localOrigin&&localId==null)return;
        if(!localOrigin){
            try{
                android.net.Uri artwork=android.net.Uri.parse(url),allowed=android.net.Uri.parse(allowedOrigin);
                if(artwork.getHost()==null || allowed.getHost()==null ||
                   !artwork.getHost().equalsIgnoreCase(allowed.getHost()) ||
                   !TextUtils.equals(artwork.getScheme(),allowed.getScheme()) ||
                   artwork.getPort()!=allowed.getPort())return;
            }catch(Exception e){return;}
        }
        covers.execute(()->{
            HttpURLConnection connection=null;
            try{
                byte[] bytes;
                if(localId!=null){
                    File file=new OfflineMusicStore(this).cachedArtworkFile(localId);
                    if(file==null)return;
                    try(InputStream in=new FileInputStream(file)){
                        bytes=readCoverBytes(in);
                    }
                }else{
                    connection=(HttpURLConnection)new URL(url).openConnection();
                    connection.setInstanceFollowRedirects(false);
                    connection.setConnectTimeout(4000);connection.setReadTimeout(4000);
                    String cookie=android.webkit.CookieManager.getInstance().getCookie(allowedOrigin);
                    if(cookie!=null)connection.setRequestProperty("Cookie",cookie);
                    if(connection.getResponseCode()!=200 || connection.getContentLengthLong()>2_000_000)return;
                    try(InputStream in=connection.getInputStream()){
                        bytes=readCoverBytes(in);
                    }
                }
                if(bytes==null||bytes.length==0)return;
                BitmapFactory.Options options=new BitmapFactory.Options();options.inJustDecodeBounds=true;
                BitmapFactory.decodeByteArray(bytes,0,bytes.length,options);
                int max=Math.max(options.outWidth,options.outHeight),factor=1;
                if(max<=0)return;
                while(max/factor>512)factor*=2;
                options.inJustDecodeBounds=false;options.inSampleSize=factor;
                Bitmap bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.length,options);
                if(bitmap==null)return;
                ui.post(()->{if(hasTrack&&url.equals(coverUrl)){
                    cover=bitmap;publish();
                }});
            }catch(Exception ignored){}finally{if(connection!=null)connection.disconnect();}
        });
    }
    private static byte[] readCoverBytes(InputStream in) throws java.io.IOException{
        ByteArrayOutputStream result=new ByteArrayOutputStream();
        byte[] chunk=new byte[8192];int length;
        while((length=in.read(chunk))!=-1){
            if(result.size()+length>2_000_000)return null;
            result.write(chunk,0,length);
        }
        return result.toByteArray();
    }
    private void publish(){
        if(!hasTrack)return;
        MediaMetadata.Builder metadata=new MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE,title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST,artist)
            .putString(MediaMetadata.METADATA_KEY_ALBUM,album)
            .putLong(MediaMetadata.METADATA_KEY_DURATION,durationMs);
        if(cover!=null){
            metadata.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART,cover);
            metadata.putBitmap(MediaMetadata.METADATA_KEY_ART,cover);
        }
        session.setMetadata(metadata.build());
        PlaybackState.Builder state=new PlaybackState.Builder()
            .setActions(PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|
                PlaybackState.ACTION_PLAY_PAUSE|PlaybackState.ACTION_SKIP_TO_NEXT|
                PlaybackState.ACTION_SKIP_TO_PREVIOUS|PlaybackState.ACTION_SEEK_TO)
            .setState(playing?PlaybackState.STATE_PLAYING:PlaybackState.STATE_PAUSED,
                positionMs,playing?1f:0f,SystemClock.elapsedRealtime());
        state.addCustomAction(new PlaybackState.CustomAction.Builder(LYRICS,"Lyrics",android.R.drawable.ic_menu_info_details).build());
        state.addCustomAction(new PlaybackState.CustomAction.Builder(QUEUE,"Up next",android.R.drawable.ic_menu_sort_by_size).build());
        session.setPlaybackState(state.build());
        Notification.Builder n=Build.VERSION.SDK_INT>=26
            ? new Notification.Builder(this,CHANNEL_MEDIA):new Notification.Builder(this);
        n.setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(title).setContentText(artist)
            .setLargeIcon(cover).setVisibility(Notification.VISIBILITY_PUBLIC)
            .setCategory(Notification.CATEGORY_TRANSPORT).setOnlyAlertOnce(true)
            .setOngoing(playing).setContentIntent(PendingIntent.getActivity(this,0,
                new Intent(this,MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
        n.addAction(new Notification.Action.Builder(android.R.drawable.ic_media_previous,"Previous",commandIntent("previous",1)).build());
        n.addAction(new Notification.Action.Builder(playing?android.R.drawable.ic_media_pause:android.R.drawable.ic_media_play,
            playing?"Pause":"Play",commandIntent(playing?"pause":"play",2)).build());
        n.addAction(new Notification.Action.Builder(android.R.drawable.ic_media_next,"Next",commandIntent("next",3)).build());
        n.addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_info_details,"Lyrics",commandIntent(LYRICS,4)).build());
        n.addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_sort_by_size,"Up next",commandIntent(QUEUE,5)).build());
        n.setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken())
            .setShowActionsInCompactView(0,1,2));
        if(Build.VERSION.SDK_INT>=29)
            startForeground(MEDIA_ID,n.build(),ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        else startForeground(MEDIA_ID,n.build());
    }
    private PendingIntent commandIntent(String command,int id){
        Intent intent=new Intent(this,MediaPlaybackService.class).setAction(ACTION_CONTROL)
            .putExtra(EXTRA_COMMAND,command);
        return PendingIntent.getService(this,id,intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    }
    private void dispatch(String command){
        MainActivity activity=currentActivity.get();
        if(activity!=null)activity.mediaCommandFromSystem(command);
        else if(LYRICS.equals(command)||QUEUE.equals(command))showPreview(command);
    }
    private void preview(String section){
        lastPreview=section;
        dispatch(section);
        showPreview(section);
    }
    private void showPreview(String section){
        if(!hasTrack)return;
        boolean lyric=LYRICS.equals(section);
        String body=lyric?lyricsPreview:queuePreview;
        if(body.isEmpty())body=lyric?"Loading lyrics from your WASP server…":"No upcoming tracks in this queue.";
        Notification.Builder n=Build.VERSION.SDK_INT>=26
            ?new Notification.Builder(this,CHANNEL_PREVIEWS):new Notification.Builder(this);
        boolean publicPreview=getSharedPreferences("wasp_slate_prefs",MODE_PRIVATE)
            .getBoolean("public_media_previews",false);
        n.setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle((lyric?"Lyrics":"Up next")+" · "+title)
            .setContentText(body.replace('\n',' ').substring(0,Math.min(body.length(),90)))
            .setStyle(new Notification.BigTextStyle().bigText(body))
            .setVisibility(publicPreview?Notification.VISIBILITY_PUBLIC:Notification.VISIBILITY_PRIVATE)
            .setOnlyAlertOnce(true).setAutoCancel(true)
            .setContentIntent(PendingIntent.getActivity(this,lyric?78:79,
                new Intent(this,MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    .putExtra("media_open",section),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
        try{notifications.notify(PREVIEW_ID,n.build());}catch(SecurityException ignored){}
    }
    @Override public void onDestroy(){
        started=false;hasTrack=false;
        if(session!=null){session.setActive(false);session.release();}
        notifications.cancel(PREVIEW_ID);covers.shutdownNow();
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent){return null;}
}
