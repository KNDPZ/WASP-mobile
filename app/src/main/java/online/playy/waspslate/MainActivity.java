package online.playy.waspslate;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.StatFs;
import android.os.Looper;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.SslErrorHandler;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebStorage;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.util.LruCache;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.io.File;
import java.util.Locale;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * WASP: the current WASP frontend is bundled locally and served to the
 * WebView on the selected server's origin. The backend and media stay remote.
 * All server/account management screens are Android-native and work offline.
 */
public final class MainActivity extends Activity {
    private static final int BG = Color.rgb(18,18,20);
    private static final int SURFACE = Color.rgb(35,36,34);
    private static final int ELEVATED = Color.rgb(48,51,45);
    private static final int ACCENT = Color.rgb(206,243,120);
    private static final int WHITE = Color.rgb(245,245,241);
    private static final int MUTED = Color.rgb(166,168,161);
    private static final int DANGER = Color.rgb(244,154,148);
    private static final int PICK_FILE=4102;
    private static final String PREFS="wasp_slate_prefs";
    private final Handler ui=new Handler(Looper.getMainLooper());
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    // Cover art is already stored on-device by OfflineMusicStore. Decoding it
    // on separate threads keeps the Downloaded songs screen responsive.
    private final ExecutorService artworkWorker=Executors.newFixedThreadPool(2);
    private final LruCache<String,Bitmap> artworkCache=new LruCache<String,Bitmap>(5*1024*1024){
        @Override protected int sizeOf(String key,Bitmap value){return value.getByteCount();}
    };
    // Read and written only on the UI thread; one decode per artwork file.
    private final Map<String,List<ImageView>> pendingArtwork=new HashMap<>();

    private FrameLayout root, overlay;
    private LinearLayout base, banner;
    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private ServerRegistry servers;
    private StaticWaspAssets assets;
    private OfflineMusicStore offlineMusic;
    private OfflineDownloadQueue downloadQueue;
    private String downloadSort="songs";
    private boolean downloadAscending=true;
    // The Downloaded songs/Playlists view has only one expanded playlist at a
    // time. This UI-only reference is cleared on redraw; no user data changes.
    private LinearLayout expandedDownloadedPlaylistRows;
    private LinearLayout expandedDownloadedPlaylistHeading;
    private long lastQueuePageRefresh=0;
    private Button generalDownloadButton;
    private ProgressBar generalDownloadBar;
    private Section lastRenderedSection=null;
    private AppUpdater appUpdater;
    // These status fields are updated by the native release checker and survive
    // closing/reopening General settings within the current app session.
    private TextView updateStatusLabel;
    private String updateStatusText="Not checked";
    private boolean updateAvailable=false;
    private volatile String activeOrigin="";
    private boolean destroyed=false;
    private volatile boolean usingOfflineSlate=false;
    private volatile boolean usingLocalDownloads=false;
    private enum Section { HOME, GENERAL, STORAGE, DOWNLOADS, DOWNLOAD_QUEUE, SERVERS, ACCOUNTS }
    private Section section=Section.HOME;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        servers=new ServerRegistry(getSharedPreferences(PREFS,MODE_PRIVATE));
        offlineMusic=new OfflineMusicStore(this);
        downloadQueue=new OfflineDownloadQueue(offlineMusic,this::onDownloadQueueChanged,
            new File(getFilesDir(),"wasp-download-queue-v1.json"));
        assets=new StaticWaspAssets(this,offlineMusic);
        MediaPlaybackService.attach(this);
        appUpdater=new AppUpdater(this);
        appUpdater.setStatusListener((message, available) -> {
            updateStatusText=message;
            updateAvailable=available;
            if(updateStatusLabel!=null){
                updateStatusLabel.setText(message);
                updateStatusLabel.setTextColor(available?ACCENT:MUTED);
            }
        });
        root=new FrameLayout(this);root.setBackgroundColor(BG);
        if(Build.VERSION.SDK_INT>=30){
            root.setOnApplyWindowInsetsListener((v,insets)->{
                android.graphics.Insets b=insets.getInsets(WindowInsets.Type.systemBars());
                root.setPadding(b.left,b.top,b.right,b.bottom);return insets;
            });
        }else root.setFitsSystemWindows(true);
        setContentView(root);
        base=new LinearLayout(this);base.setOrientation(LinearLayout.VERTICAL);
        root.addView(base,new FrameLayout.LayoutParams(-1,-1));
        banner=new LinearLayout(this);banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setOrientation(LinearLayout.HORIZONTAL);banner.setPadding(dp(10),dp(6),dp(10),dp(6));
        banner.setBackgroundColor(ELEVATED);banner.setVisibility(View.GONE);
        base.addView(banner,new LinearLayout.LayoutParams(-1,-2));
        createWebView();
        overlay=new FrameLayout(this);overlay.setBackgroundColor(BG);
        overlay.setVisibility(View.GONE);root.addView(overlay,new FrameLayout.LayoutParams(-1,-1));
        // Cold starts prefer Main, even if a different server was used temporarily.
        ServerRegistry.Entry start=servers.main();
        if(getSharedPreferences(PREFS,MODE_PRIVATE).getBoolean("local_source_selected",false)){
            openLocalDownloads();
        }else if(start==null){
            if(getSharedPreferences(PREFS,MODE_PRIVATE).getBoolean("setup_deferred",false))openOfflineSlate();
            else showSection(Section.HOME);
        }else{servers.activate(start);openServer(start);}
        ui.postDelayed(() -> { if(!destroyed&&!usingLocalDownloads) appUpdater.check(false); }, 2200);
        ui.postDelayed(() -> openRequestedMediaPanel(getIntent()), 900);
        // Native-only installation/version report and network-constrained hourly
        // presence checks. Neither calls WebView or touches playback.
        WaspTelemetry.startHourlyCheckins(this);
        WaspTelemetry.reportIfNeeded(this);
    }

    private int dp(float value){return Math.round(value*getResources().getDisplayMetrics().density);}
    private GradientDrawable shape(int color,int radius){
        GradientDrawable s=new GradientDrawable();s.setColor(color);s.setCornerRadius(dp(radius));return s;
    }
    private TextView text(String value,float size,int color,boolean bold){
        TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(color);
        if(bold)v.setTypeface(Typeface.create("sans-serif-rounded",Typeface.BOLD));
        else v.setTypeface(Typeface.create("sans-serif-rounded",Typeface.NORMAL));
        return v;
    }
    private String installedAppVersion(){
        try {
            android.content.pm.PackageInfo info=getPackageManager().getPackageInfo(getPackageName(),0);
            if(info.versionName!=null && !info.versionName.trim().isEmpty()) return info.versionName.trim();
        } catch(android.content.pm.PackageManager.NameNotFoundException ignored) { }
        return "unknown";
    }
    private LinearLayout column(){LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.VERTICAL);return v;}
    private LinearLayout row(){LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.HORIZONTAL);v.setGravity(Gravity.CENTER_VERTICAL);return v;}
    private void space(LinearLayout parent,int size){View v=new View(this);parent.addView(v,new LinearLayout.LayoutParams(1,dp(size)));}
    private Button button(String label,boolean important){
        Button b=new Button(this);b.setAllCaps(false);b.setText(label);b.setTextSize(14);
        b.setTypeface(Typeface.create("sans-serif-rounded",Typeface.BOLD));
        b.setTextColor(important?BG:WHITE);b.setBackground(shape(important?ACCENT:SURFACE,16));
        b.setMinHeight(dp(48));b.setElevation(0);b.setPadding(dp(9),0,dp(9),0);
        return b;
    }
    private void fullButton(LinearLayout parent,String name,boolean important,Runnable action){
        Button b=button(name,important);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(55));lp.bottomMargin=dp(11);
        parent.addView(b,lp);b.setOnClickListener(v->action.run());
    }
    private void fullIconButton(LinearLayout parent,int iconRes,String contentDescription,Runnable action){
        ImageButton b=new ImageButton(this);
        b.setImageResource(iconRes);
        b.setImageTintList(ColorStateList.valueOf(WHITE));
        b.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        b.setBackground(shape(SURFACE,16));
        b.setPadding(dp(9),0,dp(9),0);
        b.setContentDescription(contentDescription);
        b.setAdjustViewBounds(false);
        b.setElevation(0);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(55));lp.bottomMargin=dp(11);
        parent.addView(b,lp);b.setOnClickListener(v->action.run());
    }
    private void smallButton(LinearLayout parent,String label,boolean important,Runnable action){
        Button b=button(label,important);b.setTextSize(12);b.setMinHeight(dp(39));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(43),1);p.rightMargin=dp(6);
        parent.addView(b,p);b.setOnClickListener(v->action.run());
    }
    private void heading(LinearLayout parent,String value){
        TextView h=text(value,25,WHITE,true);parent.addView(h,new LinearLayout.LayoutParams(-1,-2));space(parent,14);
    }
    private void subtitle(LinearLayout parent,String value){
        TextView t=text(value,13,MUTED,false);t.setLineSpacing(dp(3),1);
        parent.addView(t,new LinearLayout.LayoutParams(-1,-2));space(parent,20);
    }
    private LinearLayout card(LinearLayout parent){
        LinearLayout c=column();c.setPadding(dp(14),dp(15),dp(14),dp(14));c.setBackground(shape(SURFACE,17));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(12);
        parent.addView(c,lp);return c;
    }
    private void toast(String value){Toast.makeText(this,value,Toast.LENGTH_LONG).show();}
    private void showSection(Section newSection){
        section=newSection;renderSection();
        if(newSection==Section.ACCOUNTS)refreshAccounts();
    }
    private void closeSettings(){
        if(servers.isEmpty()&&!usingOfflineSlate){showSection(Section.HOME);return;}
        section=Section.HOME;overlay.setVisibility(View.GONE);
    }
    private void openMenuAfterPull(){
        if(section!=Section.HOME)closeSettings();
        if(web!=null)web.evaluateJavascript(
            "if(!document.body.classList.contains('mobile-nav-open'))document.getElementById('mobileNavToggle')?.click();",null);
    }
    private void installNativePullDown(ScrollView scroll){
        final float[] start={Float.NaN};
        scroll.setOnTouchListener((v,event)->{
            if(event.getActionMasked()==android.view.MotionEvent.ACTION_DOWN){
                start[0]=scroll.getScrollY()<=2?event.getY():Float.NaN;
            }else if(event.getActionMasked()==android.view.MotionEvent.ACTION_UP){
                if(!Float.isNaN(start[0])&&scroll.getScrollY()<=2&&event.getY()-start[0]>dp(94)){
                    start[0]=Float.NaN;openMenuAfterPull();return true;
                }
                start[0]=Float.NaN;
            }else if(event.getActionMasked()==android.view.MotionEvent.ACTION_CANCEL){start[0]=Float.NaN;}
            return false;
        });
    }
    private void installDownloadedJumpButtons(ScrollView scroll){
        LinearLayout controls=row();controls.setBackground(shape(ELEVATED,24));
        controls.setPadding(dp(4),dp(3),dp(4),dp(3));
        Button up=button("↑",false);up.setContentDescription("Go to first downloaded item");
        Button down=button("↓",false);down.setContentDescription("Go to last downloaded item");
        up.setTextColor(ACCENT);down.setTextColor(ACCENT);
        controls.addView(up,new LinearLayout.LayoutParams(dp(46),dp(47)));
        controls.addView(down,new LinearLayout.LayoutParams(dp(46),dp(47)));
        FrameLayout.LayoutParams at=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.RIGHT);
        at.rightMargin=dp(16);at.bottomMargin=dp(20);
        overlay.addView(controls,at);
        controls.setVisibility(View.GONE);
        scroll.setOnScrollChangeListener((v,x,y,oldx,oldy)->controls.setVisibility(y>dp(175)?View.VISIBLE:View.GONE));
        up.setOnClickListener(v->scroll.smoothScrollTo(0,0));
        down.setOnClickListener(v->scroll.post(()->scroll.smoothScrollTo(0,
            Math.max(0,scroll.getChildAt(0).getHeight()-scroll.getHeight()))));
    }
    private void renderSection(){
        updateStatusLabel=null;
        generalDownloadButton=null;
        generalDownloadBar=null;
        int previousY=0;
        if(section==lastRenderedSection && overlay.getChildCount()>0 && overlay.getChildAt(0) instanceof ScrollView)
            previousY=((ScrollView)overlay.getChildAt(0)).getScrollY();
        final int preserveY=previousY;
        overlay.removeAllViews();overlay.setVisibility(View.VISIBLE);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        overlay.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout page=column();page.setPadding(dp(22),dp(27),dp(22),dp(22));
        scroll.addView(page,new ScrollView.LayoutParams(-1,-2));
        installNativePullDown(scroll);
        if(section==Section.DOWNLOADS)installDownloadedJumpButtons(scroll);
        lastRenderedSection=section;
        if(preserveY>0)scroll.post(()->scroll.scrollTo(0,preserveY));
        if(section==Section.HOME){renderWelcome(page);return;}
        // Detail pages are standalone. The former General / Servers / Accounts
        // tab strip is deliberately hidden for future Slate navigation work.
        if(section==Section.GENERAL){
            TextView title=text("General settings",30,WHITE,true);page.addView(title);space(page,7);
            TextView slateIdentity=text("WASP  ·  ON-DEVICE PLAYER",11,ACCENT,true);
            page.addView(slateIdentity);space(page,23);
            renderGeneral(page);
        }else if(section==Section.STORAGE){
            renderStorage(page);
        }else if(section==Section.DOWNLOADS){
            renderDownloadedSongs(page);
        }else if(section==Section.DOWNLOAD_QUEUE){
            renderDownloadQueue(page);
        }else if(section==Section.SERVERS){
            renderServers(page);
        }else{
            renderAccounts(page);
        }
        space(page,14);
        if(section==Section.STORAGE||section==Section.SERVERS||section==Section.ACCOUNTS||section==Section.DOWNLOADS||section==Section.DOWNLOAD_QUEUE)
            fullButton(page,"Back to general settings",false,()->showSection(Section.GENERAL));
        fullButton(page,"Back to WASP",false,this::closeSettings);
        if(section==Section.GENERAL) fullIconButton(page,android.R.drawable.ic_menu_share,"Share WASP for Android",this::shareLatestApkRelease);
        // The optional support action belongs only to General settings, after Back to WASP.
        if(section==Section.GENERAL) addSupportFooter(page);
    }
    private void addSupportFooter(LinearLayout page){
        space(page,18);
        TextView message=text("Support independent projects and hosting",12,MUTED,false);
        message.setGravity(Gravity.CENTER);
        page.addView(message,new LinearLayout.LayoutParams(-1,-2));
        space(page,10);
        Button support=button("☕ Buy me a coffee",false);
        support.setTextColor(ACCENT);
        GradientDrawable outline=shape(SURFACE,22);
        outline.setStroke(dp(1),ACCENT);
        support.setBackground(outline);
        support.setMinWidth(dp(184));
        support.setPadding(dp(19),0,dp(19),0);
        LinearLayout.LayoutParams supportParams=new LinearLayout.LayoutParams(-2,dp(48));
        supportParams.gravity=Gravity.CENTER_HORIZONTAL;
        supportParams.bottomMargin=dp(12);
        page.addView(support,supportParams);
        support.setOnClickListener(v->{
            try{
                Intent open=new Intent(Intent.ACTION_VIEW,Uri.parse("https://buymeacoffee.com/kndpz"));
                startActivity(open);
            }catch(ActivityNotFoundException | SecurityException error){
                toast("No browser is available to open the support page.");
            }
        });
    }
    private void shareLatestApkRelease(){
        try{
            Intent share=new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_SUBJECT,"WASP for Android");
            share.putExtra(Intent.EXTRA_TEXT,"https://github.com/KNDPZ/WASP-mobile/releases/latest/download/WASP-Mobile-Slate.apk");
            startActivity(Intent.createChooser(share,"Share WASP for Android"));
        }catch(ActivityNotFoundException | SecurityException error){
            toast("No app is available to share the WASP Android link.");
        }
    }

    private void renderWelcome(LinearLayout page){
        space(page,25);
        ImageView icon=new ImageView(this);icon.setImageResource(R.mipmap.ic_launcher);
        LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(96),dp(96));ip.gravity=Gravity.CENTER_HORIZONTAL;
        page.addView(icon,ip);space(page,25);
        TextView title=text("WASP",35,WHITE,true);title.setGravity(Gravity.CENTER);page.addView(title);space(page,12);
        TextView desc=text("Your WASP music player lives on your phone. Add your own music server to stream songs, sync playlists and sign in.",15,MUTED,false);
        desc.setGravity(Gravity.CENTER);page.addView(desc);space(page,35);
        fullButton(page,"Add your first server",true,()->showSection(Section.SERVERS));
        fullButton(page,"Use wasp.playy.online (test)",false,()->showDefaultServerDisclaimer("https://wasp.playy.online","WASP public test server"));
        fullButton(page,"Use s1.playy.online (test)",false,()->showDefaultServerDisclaimer("https://s1.playy.online","WASP S1 test server"));
        fullButton(page,"Offline mode",false,()->openLocalDownloads("#home"));
        fullButton(page,"Set up later",false,()->{
            getSharedPreferences(PREFS,MODE_PRIVATE).edit().putBoolean("setup_deferred",true).apply();
            openOfflineSlate();
        });
        subtitle(page,"You can explore the installed WASP interface without adding a server. No bundled music, public catalogue, or default server.");
    }
    // Opt-in presets: users can test updates without repeatedly typing URLs.
    // Never connect automatically or silently replace an existing Main server.
    private void showDefaultServerDisclaimer(String url,String label){
        final String host=Uri.parse(url).getHost();
        new AlertDialog.Builder(this).setTitle("Use test WASP server?")
            .setMessage("WASP works best when you connect your own server with your own music collection. " +
                host + " is a public test server: it may go offline and is not your private library. " +
                "Only stream or download material you are authorized to access. Use this test server?")
            .setPositiveButton("Use " + host,(d,w)->{
                try{
                    final String normalized=ServerAddress.normalize(url);
                    ServerRegistry.Entry server=null;
                    for(ServerRegistry.Entry item:servers.all())if(item.url.equals(normalized)){server=item;break;}
                    if(server==null)server=servers.add(normalized,label);
                    servers.makeMain(server);openServer(server);closeSettings();verifyServer(server);
                }catch(Exception e){toast("Could not add server: "+e.getMessage());}
            })
            .setNegativeButton("Use my own server",(d,w)->showSection(Section.SERVERS))
            .setNeutralButton("Cancel",null).show();
    }
    private void openLocalDownloads(){openLocalDownloads("#home");}
    private void openLocalDownloads(String route){
        MediaPlaybackService.stop(this);
        usingLocalDownloads=true;usingOfflineSlate=true;
        getSharedPreferences(PREFS,MODE_PRIVATE).edit().putBoolean("local_source_selected",true).apply();
        assets.setOfflineLibraryEnabled(true);
        activeOrigin=StaticWaspAssets.OFFLINE_ORIGIN;
        banner.setVisibility(View.GONE);
        if(web!=null){
            web.stopLoading();
            String hash=route!=null&&route.startsWith("#")?route:"#home";
            web.loadUrl(StaticWaspAssets.OFFLINE_ORIGIN+"/?offline=1"+hash);
        }
        section=Section.HOME;overlay.setVisibility(View.GONE);
    }
    private void renderDownloadedSongs(LinearLayout page){
        // Every visit and redraw starts collapsed, matching the compact list.
        expandedDownloadedPlaylistRows=null;
        expandedDownloadedPlaylistHeading=null;
        heading(page,"Downloaded songs");
        subtitle(page,"Manage encrypted songs on your phone. Sorting or deleting here does not switch your current WASP source.");
        JSONObject index;
        try{index=new JSONObject(offlineMusic.snapshot());}catch(Exception e){index=new JSONObject();}
        JSONArray stored=index.optJSONArray("songs");
        List<JSONObject> songs=new ArrayList<>();
        if(stored!=null)for(int i=0;i<stored.length();i++){
            JSONObject item=stored.optJSONObject(i);if(item!=null)songs.add(item);
        }
        LinearLayout summary=card(page);
        summary.addView(text(songs.size()+" downloaded "+(songs.size()==1?"song":"songs"),18,WHITE,true));
        space(summary,4);
        summary.addView(text(formatBytes(offlineMusic.occupiedBytes())+" · encrypted on this phone",12,MUTED,false));
        LinearLayout toolbar=row();page.addView(toolbar);
        for(String sort:new String[]{"Songs","Albums","Artists","Size","Playlists"}){
            String key=sort.toLowerCase(Locale.ROOT);
            smallButton(toolbar,sort,key.equals(downloadSort),()->{downloadSort=key;renderSection();});
        }
        ImageView reverseSort=new ImageView(this);
        reverseSort.setImageResource(R.drawable.up_and_down_arrows);
        reverseSort.setScaleType(ImageView.ScaleType.FIT_CENTER);
        reverseSort.setPadding(dp(5),dp(6),dp(5),dp(6));
        reverseSort.setBackground(shape(SURFACE,12));
        reverseSort.setContentDescription(downloadAscending?"Reverse sort: descending":"Reverse sort: ascending");
        reverseSort.setOnClickListener(v->{downloadAscending=!downloadAscending;renderSection();});
        LinearLayout.LayoutParams reverseLayout=new LinearLayout.LayoutParams(dp(42),dp(43));
        toolbar.addView(reverseSort,reverseLayout);
        space(page,12);
        JSONArray lists=index.optJSONArray("playlists");
        if(songs.isEmpty()&&(lists==null||lists.length()==0)){
            subtitle(page,"No downloaded songs yet. Connect to a WASP server and use a song or playlist download button.");return;
        }
        Comparator<JSONObject> byName=Comparator.comparing((JSONObject v)->v.optString("title","").toLowerCase(Locale.ROOT));
        Comparator<JSONObject> order;
        if("artists".equals(downloadSort))
            order=Comparator.comparing((JSONObject v)->v.optString("artist","").toLowerCase(Locale.ROOT)).thenComparing(byName);
        else if("albums".equals(downloadSort))
            order=Comparator.comparing((JSONObject v)->{
                String album=v.optString("album","").trim();
                return (album.isEmpty()?"Unknown album":album).toLowerCase(Locale.ROOT);
            }).thenComparing((JSONObject v)->v.optString("artist","").toLowerCase(Locale.ROOT)).thenComparing(byName);
        else if("size".equals(downloadSort))
            order=Comparator.comparingLong((JSONObject v)->v.optLong("bytes",0)).thenComparing(byName);
        else order=byName;
        if(!downloadAscending)order=order.reversed();
        if(songs.isEmpty()&&!"playlists".equals(downloadSort)){
            subtitle(page,"No songs remain. Select Playlists to manage any empty downloaded playlists.");return;
        }
        if("playlists".equals(downloadSort)){
            // Sort only the playlist *names*. Never rearrange the songs in them.
            List<JSONObject> orderedPlaylists=new ArrayList<>();
            if(lists!=null)for(int i=0;i<lists.length();i++){
                JSONObject pl=lists.optJSONObject(i);if(pl!=null)orderedPlaylists.add(pl);
            }
            Comparator<JSONObject> playlistNames=Comparator.comparing(
                (JSONObject pl)->pl.optString("name","").toLowerCase(Locale.ROOT));
            orderedPlaylists.sort(downloadAscending?playlistNames:playlistNames.reversed());
            Map<String,JSONObject> byUid=new HashMap<>();
            for(JSONObject item:songs)byUid.put(item.optString("uid",""),item);
            java.util.Set<String> included=new java.util.HashSet<>();
            for(JSONObject playlist:orderedPlaylists){
                String id=playlist.optString("id","");
                String title=playlist.optString("name","Downloaded playlist");
                JSONArray uids=playlist.optJSONArray("songs");
                LinearLayout playlistHeading=row();page.addView(playlistHeading);
                // A plain clickable row: do not change its background on open.
                playlistHeading.setClickable(true);
                playlistHeading.setFocusable(true);
                playlistHeading.setContentDescription("Expand downloaded playlist " + title);
                playlistHeading.setTag(title);
                String playlistArtId=id;
                if(offlineMusic.cachedArtworkFile(id)==null && uids!=null){
                    // Earlier downloads may have no playlist cover. Reuse the
                    // first cached song cover; never request remote images.
                    for(int n=0;n<uids.length();n++){
                        String candidate=uids.optString(n,"");
                        if(byUid.containsKey(candidate)&&offlineMusic.cachedArtworkFile(candidate)!=null){
                            playlistArtId=candidate;break;
                        }
                    }
                }
                ImageView playlistArt=downloadedArtwork(playlistArtId,title);
                LinearLayout.LayoutParams artLayout=new LinearLayout.LayoutParams(dp(58),dp(58));
                artLayout.rightMargin=dp(11);
                playlistHeading.addView(playlistArt,artLayout);
                TextView label=text(title,14,ACCENT,true);
                label.setMaxLines(2);
                label.setEllipsize(android.text.TextUtils.TruncateAt.END);
                playlistHeading.addView(label,new LinearLayout.LayoutParams(0,-2,1));
                View deletePlaylist=trashButton("playlist "+title);
                deletePlaylist.setOnClickListener(v->confirmDeletePlaylist(id,title));
                LinearLayout.LayoutParams delParams=new LinearLayout.LayoutParams(dp(40),dp(40));
                playlistHeading.addView(deletePlaylist,delParams);
                // Keep the playlist header visible and track rows tucked away
                // until the user taps it. Lazy rows avoid decoding artwork for
                // hundreds of hidden songs when opening Downloaded songs.
                LinearLayout playlistTracks=column();
                playlistTracks.setVisibility(View.GONE);
                page.addView(playlistTracks);
                if(uids!=null)for(int i=0;i<uids.length();i++){
                    String uid=uids.optString(i,"");
                    if(byUid.containsKey(uid))included.add(uid);
                }
                final boolean[] rowsBuilt={false};
                playlistHeading.setOnClickListener(v->{
                    if(expandedDownloadedPlaylistRows==playlistTracks){
                        playlistTracks.setVisibility(View.GONE);
                        playlistHeading.setContentDescription("Expand downloaded playlist " + title);
                        expandedDownloadedPlaylistRows=null;
                        expandedDownloadedPlaylistHeading=null;
                        return;
                    }
                    if(expandedDownloadedPlaylistRows!=null){
                        expandedDownloadedPlaylistRows.setVisibility(View.GONE);
                        if(expandedDownloadedPlaylistHeading!=null){
                            expandedDownloadedPlaylistHeading.setContentDescription(
                                "Expand downloaded playlist " + expandedDownloadedPlaylistHeading.getTag());
                        }
                    }
                    if(!rowsBuilt[0]){
                        rowsBuilt[0]=true;
                        if(uids!=null)for(int i=0;i<uids.length();i++){
                            JSONObject song=byUid.get(uids.optString(i,""));
                            if(song!=null)renderDownloadedSongRow(playlistTracks,song);
                        }
                        if(playlistTracks.getChildCount()==0)
                            subtitle(playlistTracks,"No downloaded tracks in this playlist.");
                    }
                    expandedDownloadedPlaylistRows=playlistTracks;
                    expandedDownloadedPlaylistHeading=playlistHeading;
                    playlistTracks.setVisibility(View.VISIBLE);
                    playlistHeading.setContentDescription("Collapse downloaded playlist " + title);
                });
                space(page,8);
            }
            List<JSONObject> ungrouped=new ArrayList<>();
            for(JSONObject song:songs)if(!included.contains(song.optString("uid","")))ungrouped.add(song);
            if(!ungrouped.isEmpty()){
                TextView label=text("Not in a downloaded playlist",14,ACCENT,true);page.addView(label);space(page,7);
                // Independent songs remain alphabetical; the reverse toggle only orders playlist names.
                ungrouped.sort(byName);
                for(JSONObject song:ungrouped)renderDownloadedSongRow(page,song);
            }
        }else{
            songs.sort(order);
            String lastGroup="";
            for(JSONObject song:songs){
                String group="artists".equals(downloadSort)?song.optString("artist","Unknown artist"):
                    "albums".equals(downloadSort)?(song.optString("album","").trim().isEmpty()?"Unknown album":song.optString("album")):"";
                if(!group.isEmpty()&&!group.equals(lastGroup)){
                    TextView header=text(group,14,ACCENT,true);page.addView(header);space(page,7);lastGroup=group;
                }
                renderDownloadedSongRow(page,song);
            }
        }
    }
    /** A local-only thumbnail; never use the remote coverUrl in this screen.
     * Missing artwork keeps a stable, accessible placeholder. Playlist cover
     * selection is handled by renderDownloadedSongs before calling here.
     */
    private ImageView downloadedArtwork(String uid,String label){
        ImageView image=new ImageView(this);
        image.setContentDescription("Artwork for "+label);
        image.setBackground(shape(ELEVATED,9));
        image.setClipToOutline(true);
        image.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        image.setImageResource(android.R.drawable.ic_menu_gallery);
        image.setImageTintList(ColorStateList.valueOf(MUTED));
        image.setPadding(dp(13),dp(13),dp(13),dp(13));
        File local=offlineMusic.cachedArtworkFile(uid);
        if(local==null)return image;
        String key=uid+":"+local.lastModified()+":"+local.length();
        image.setTag(key);
        Bitmap cached=artworkCache.get(key);
        if(cached!=null){displayOfflineArtwork(image,cached);return image;}
        List<ImageView> waiting=pendingArtwork.get(key);
        if(waiting!=null){waiting.add(image);return image;}
        waiting=new ArrayList<>();waiting.add(image);pendingArtwork.put(key,waiting);
        int desired=Math.max(96,Math.min(256,dp(65)));
        artworkWorker.execute(()->{
            Bitmap bitmap=decodeOfflineArtwork(local,desired);
            ui.post(()->{
                List<ImageView> targets=pendingArtwork.remove(key);
                if(destroyed||targets==null)return;
                if(bitmap!=null)artworkCache.put(key,bitmap);
                for(ImageView target:targets){
                    if(key.equals(target.getTag())&&bitmap!=null)displayOfflineArtwork(target,bitmap);
                }
            });
        });
        return image;
    }
    private void displayOfflineArtwork(ImageView image,Bitmap bitmap){
        image.setImageTintList(null);
        image.setPadding(0,0,0,0);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setImageBitmap(bitmap);
    }
    private static Bitmap decodeOfflineArtwork(File local,int desired){
        try{
            if(!local.isFile()||local.length()<=0||local.length()>2_000_000)return null;
            BitmapFactory.Options options=new BitmapFactory.Options();
            options.inJustDecodeBounds=true;
            BitmapFactory.decodeFile(local.getAbsolutePath(),options);
            if(options.outWidth<=0||options.outHeight<=0)return null;
            int sample=1;
            while(options.outWidth/(sample*2)>=desired&&options.outHeight/(sample*2)>=desired){
                sample*=2;
            }
            options.inJustDecodeBounds=false;
            options.inSampleSize=sample;
            // Convert large source images into a small thumbnail before caching.
            Bitmap full=BitmapFactory.decodeFile(local.getAbsolutePath(),options);
            if(full==null)return null;
            int maxSide=Math.max(full.getWidth(),full.getHeight());
            if(maxSide<=desired)return full;
            float factor=(float)desired/maxSide;
            Bitmap thumb=Bitmap.createScaledBitmap(full,
                Math.max(1,Math.round(full.getWidth()*factor)),
                Math.max(1,Math.round(full.getHeight()*factor)),true);
            if(thumb!=full)full.recycle();
            return thumb;
        }catch(Exception ignored){return null;} // Corrupt or absent art uses placeholder.
    }
    /** WASP-themed native red trash icon shared by song and playlist rows. */
    private View trashButton(String description){
        View delete=new View(this){
            private final Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas canvas){
                super.onDraw(canvas);brush.setColor(Color.rgb(223,56,69));brush.setStyle(Paint.Style.STROKE);
                brush.setStrokeWidth(dp(2.7f));brush.setStrokeCap(Paint.Cap.ROUND);
                float x=getWidth()/2f,y=getHeight()/2f,d=dp(1);
                canvas.drawRoundRect(x-7*d,y-6*d,x+7*d,y+10*d,2*d,2*d,brush);
                canvas.drawLine(x-10*d,y-9*d,x+10*d,y-9*d,brush);
                canvas.drawLine(x-4*d,y-12*d,x+4*d,y-12*d,brush);
                canvas.drawLine(x-3*d,y-2*d,x-3*d,y+6*d,brush);
                canvas.drawLine(x+3*d,y-2*d,x+3*d,y+6*d,brush);
            }
        };
        delete.setContentDescription("Delete "+description);
        delete.setBackground(shape(Color.rgb(47,29,31),12));
        return delete;
    }
    private void confirmDeletePlaylist(String id,String name){
        new AlertDialog.Builder(this).setTitle("Delete downloaded playlist?")
            .setMessage("Remove '"+name+"' and its downloaded songs from this phone? Songs shared with other downloaded playlists are preserved. Nothing on your WASP server will be deleted.")
            .setPositiveButton("Delete",(dialog,which)->worker.execute(()->{
                int removed=offlineMusic.deletePlaylistAndExclusiveTracks(id);
                ui.post(()->{if(!destroyed){renderSection();toast("Playlist deleted · "+removed+" exclusive songs removed");}});
            })).setNegativeButton("Cancel",null).show();
    }
    private void renderDownloadedSongRow(LinearLayout page,JSONObject item){
        String uid=item.optString("uid","");
        LinearLayout entry=row();entry.setPadding(dp(11),dp(7),dp(10),dp(7));
        entry.setBackground(shape(SURFACE,13));
        LinearLayout.LayoutParams layout=new LinearLayout.LayoutParams(-1,-2);layout.bottomMargin=dp(7);
        page.addView(entry,layout);
        ImageView artwork=downloadedArtwork(uid,item.optString("title","Untitled song"));
        LinearLayout.LayoutParams artParams=new LinearLayout.LayoutParams(dp(65),dp(65));
        artParams.rightMargin=dp(10);
        entry.addView(artwork,artParams);
        LinearLayout detail=column();entry.addView(detail,new LinearLayout.LayoutParams(0,-2,1));
        TextView name=text(item.optString("title","Untitled song"),14,WHITE,true);
        name.setMaxLines(1);name.setEllipsize(android.text.TextUtils.TruncateAt.END);detail.addView(name);
        TextView description=text(item.optString("artist","Unknown artist")+
            (item.optString("album","").isEmpty()?"":" · "+item.optString("album","")),11,MUTED,false);
        description.setMaxLines(1);description.setEllipsize(android.text.TextUtils.TruncateAt.END);
        detail.addView(description);
        detail.addView(text(formatBytes(item.optLong("bytes",0)),11,MUTED,false));
        View delete=trashButton("song "+item.optString("title","download"));
        delete.setOnClickListener(v->new AlertDialog.Builder(this)
            .setTitle("Remove downloaded song?")
            .setMessage("Delete this encrypted local copy? The server copy remains available.")
            .setPositiveButton("Delete",(d,w)->worker.execute(()->{
                offlineMusic.deleteTrack(uid);
                ui.post(()->{if(!destroyed){renderSection();toast("Song deleted");}});
            })).setNegativeButton("Cancel",null).show());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(44),dp(44));p.leftMargin=dp(9);
        entry.addView(delete,p);
    }
    private void renderDownloadQueue(LinearLayout page){
        heading(page,"Downloading");
        subtitle(page,"Pause downloads and resume when ready. Cancel requires confirmation and removes only unshared songs newly saved by that task.");
        JSONObject snapshot;
        try{snapshot=new JSONObject(downloadQueue.snapshot());}catch(Exception e){snapshot=new JSONObject();}
        JSONArray items=snapshot.optJSONArray("items");
        int total=items==null?0:items.length();
        TextView summary=text(snapshot.optInt("active",0)+" active · "+total+" total",14,ACCENT,true);
        page.addView(summary);space(page,12);
        if(total==0)subtitle(page,"No download jobs yet. Start a track, playlist or artist download from WASP.");
        for(int i=total-1;i>=0;i--){
            JSONObject item=items.optJSONObject(i);if(item==null)continue;
            LinearLayout job=card(page);
            String status=item.optString("status","queued");
            // Retain canceled jobs as history until Clear finished jobs, but
            // make them unmistakable without introducing a new app color theme.
            if("canceled".equals(status))job.setBackground(shape(Color.rgb(78,18,24),17));
            job.addView(text(item.optString("title","Download"),15,WHITE,true));space(job,4);
            job.addView(text(status.toUpperCase(Locale.ROOT)+" · "+item.optInt("done")+"/"+item.optInt("count")+
                " songs"+(item.optInt("failed")>0?" · "+item.optInt("failed")+" failed":""),12,MUTED,false));
            String current=item.optString("currentTitle","");if(!current.isEmpty())job.addView(text(current,12,WHITE,false));
            ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
            bar.setMax(100);bar.setProgress(item.optInt("percent",0));
            bar.setProgressTintList(android.content.res.ColorStateList.valueOf(ACCENT));
            LinearLayout.LayoutParams progress=new LinearLayout.LayoutParams(-1,dp(7));progress.topMargin=dp(10);
            job.addView(bar,progress);space(job,6);
            job.addView(text(item.optInt("percent",0)+"% · "+formatBytes(item.optLong("bytes",0))+
                " received"+(item.optLong("currentTotal")>0?" · current file "+formatBytes(item.optLong("currentBytes"))+" / "+formatBytes(item.optLong("currentTotal")):""),11,MUTED,false));
            String error=item.optString("error","");if(!error.isEmpty())job.addView(text(error,11,DANGER,false));
            String token=item.optString("token","");
            if("queued".equals(status)||"downloading".equals(status)){
                fullButton(job,"Pause download",false,()->downloadQueue.pause(token));
            }else if("paused".equals(status)||"canceled".equals(status)){
                LinearLayout controls=row();
                LinearLayout.LayoutParams controlsParams=new LinearLayout.LayoutParams(-1,dp(55));
                controlsParams.bottomMargin=dp(11);job.addView(controls,controlsParams);
                Button continueButton=button("Continue",true);
                LinearLayout.LayoutParams left=new LinearLayout.LayoutParams(0,-1,1);left.rightMargin=dp(6);
                controls.addView(continueButton,left);
                continueButton.setOnClickListener(v->downloadQueue.resume(token));
                Button cancelButton=button("Cancel",false);
                LinearLayout.LayoutParams right=new LinearLayout.LayoutParams(0,-1,1);right.leftMargin=dp(6);
                controls.addView(cancelButton,right);
                cancelButton.setOnClickListener(v->confirmDiscardDownload(token,item.optString("title","download")));
            }
        }
        if(total>0)fullButton(page,"Clear finished jobs",false,()->downloadQueue.clearFinished());
    }
    private void confirmDiscardDownload(String token,String title){
        new AlertDialog.Builder(this)
            .setTitle("Cancel and remove this download?")
            .setMessage("Cancel '"+title+"' permanently? Songs downloaded only for this task will be removed from this phone. Songs saved earlier or shared with other playlists will stay. This cannot be undone.")
            .setPositiveButton("Cancel and remove",(dialog,which)->{
                if(downloadQueue.discard(token))toast("Download canceled; unshared new songs are being removed");
            })
            .setNegativeButton("Keep task",null).show();
    }
    private void updateGeneralDownloadControls(String snapshot){
        if(generalDownloadButton==null||generalDownloadBar==null)return;
        try{
            JSONObject data=new JSONObject(snapshot);JSONArray jobs=data.optJSONArray("items");
            int remaining=0,paused=0,total=0;double overall=0;
            if(jobs!=null)for(int i=0;i<jobs.length();i++){
                JSONObject j=jobs.optJSONObject(i);if(j==null)continue;
                String state=j.optString("status","");
                if("paused".equals(state)||"canceled".equals(state))paused++;
                if("queued".equals(state)||"downloading".equals(state)){
                    remaining++;int count=Math.max(1,j.optInt("count",1));total+=count;
                    overall+=j.optInt("percent")*count;
                }
            }
            String activeLabel=remaining>0?"Downloading · "+remaining+" job"+(remaining==1?"":"s"):"Downloading";
            generalDownloadButton.setText(paused>0?activeLabel+"    |    Paused · "+paused+" job"+(paused==1?"":"s"):activeLabel);
            generalDownloadBar.setVisibility(remaining>0?View.VISIBLE:View.GONE);
            generalDownloadBar.setProgress(total>0?(int)(overall/total):0);
        }catch(Exception ignored){}
    }
    private void onDownloadQueueChanged(String snapshot){
        ui.post(()->{
            if(destroyed)return;
            if(web!=null && activeOrigin!=null&&!activeOrigin.isEmpty())
                web.evaluateJavascript("window.waspAndroidDownloadUpdate&&window.waspAndroidDownloadUpdate("+snapshot+")",null);
            if(section==Section.GENERAL && overlay!=null && overlay.getVisibility()==View.VISIBLE)
                updateGeneralDownloadControls(snapshot);
            if(section==Section.DOWNLOAD_QUEUE && overlay!=null && overlay.getVisibility()==View.VISIBLE){
                long now=System.currentTimeMillis();
                if(now-lastQueuePageRefresh>800){lastQueuePageRefresh=now;renderSection();}
            }
        });
    }
    private void renderGeneral(LinearLayout page){
        heading(page,"Server settings");
        ServerRegistry.Entry active=servers.active();
        subtitle(page,"Current server: "+(active==null?"None":active.url)+"\nBundled WASP v18.8.0c");
        fullButton(page,"Server settings",true,()->showSection(Section.SERVERS));
        fullButton(page,"Account management",true,()->showSection(Section.ACCOUNTS));
        fullButton(page,"Reload WASP",true,()->{closeSettings();if(web!=null)web.reload();checkConnection();});
        space(page,12);heading(page,"Media controls");
        subtitle(page,"Play, pause, previous and next appear in Android lock-screen and Quick Settings controls while WASP is playing. Lyrics and Up Next can open as expandable notifications when your phone allows them.");
        CheckBox publicPreview=new CheckBox(this);
        publicPreview.setText("Show lyrics / Up Next previews on lock screen");
        publicPreview.setTextColor(WHITE);publicPreview.setTextSize(12);
        publicPreview.setButtonTintList(ColorStateList.valueOf(ACCENT));
        publicPreview.setChecked(getSharedPreferences(PREFS,MODE_PRIVATE).getBoolean("public_media_previews",false));
        page.addView(publicPreview);
        publicPreview.setOnCheckedChangeListener((button,enabled)->{
            getSharedPreferences(PREFS,MODE_PRIVATE).edit().putBoolean("public_media_previews",enabled).apply();
            if(enabled&&android.os.Build.VERSION.SDK_INT>=33&&
                checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED){
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},4881);
            }
        });
        space(page,12);heading(page,"Local storage");
        subtitle(page,"See how much phone storage WASP is using for app data, cache, and downloaded tracks. You can clear each section independently without touching your WASP servers.");
        fullButton(page,"Manage",true,()->showSection(Section.STORAGE));
        fullButton(page,"Downloaded songs",false,()->showSection(Section.DOWNLOADS));
        FrameLayout queueButton=new FrameLayout(this);
        LinearLayout.LayoutParams queueLayout=new LinearLayout.LayoutParams(-1,dp(55));queueLayout.bottomMargin=dp(11);
        page.addView(queueButton,queueLayout);
        generalDownloadButton=button("Downloading",false);
        generalDownloadButton.setOnClickListener(v->showSection(Section.DOWNLOAD_QUEUE));
        queueButton.addView(generalDownloadButton,new FrameLayout.LayoutParams(-1,-1));
        generalDownloadBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        generalDownloadBar.setMax(100);
        generalDownloadBar.setProgressTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        FrameLayout.LayoutParams queueProgress=new FrameLayout.LayoutParams(-1,dp(5),Gravity.BOTTOM);
        queueProgress.setMargins(dp(16),0,dp(16),dp(7));queueButton.addView(generalDownloadBar,queueProgress);
        updateGeneralDownloadControls(downloadQueue.snapshot());
        space(page,12);heading(page,"App updates");
        subtitle(page,"WASP checks the official GitHub Releases feed when opened (at most once daily). New versions download inside the app with a progress bar, then Android asks to confirm installation. No need to download an APK manually.");
        fullButton(page,"Check for updates",true,()->appUpdater.check(true));
        // Use the installed APK's package metadata, never a hard-coded version
        // string. The right-hand status reflects the latest GitHub check.
        LinearLayout versionRow=row();
        LinearLayout.LayoutParams versionRowParams=new LinearLayout.LayoutParams(-1,-2);
        versionRowParams.bottomMargin=dp(14);
        page.addView(versionRow,versionRowParams);
        TextView currentVersion=text("Installed version: v"+installedAppVersion(),13,WHITE,true);
        LinearLayout.LayoutParams currentParams=new LinearLayout.LayoutParams(0,-2,1.25f);
        versionRow.addView(currentVersion,currentParams);
        updateStatusLabel=text(updateStatusText,12,updateAvailable?ACCENT:MUTED,updateAvailable);
        updateStatusLabel.setGravity(Gravity.END);
        LinearLayout.LayoutParams statusParams=new LinearLayout.LayoutParams(0,-2,1);
        versionRow.addView(updateStatusLabel,statusParams);
        space(page,12);heading(page,"About");
        subtitle(page,"The interface and navigation are installed on your device. Your configured server provides live songs, artwork, playlists, sessions and music streams. Internet access is required to retrieve that information.\n\nUpdating the Android app doesn't modify any WASP server. Only signed updates from the official configured release repository should be installed.");
    }
    private void renderStorage(LinearLayout page){
        heading(page,"Local storage");
        subtitle(page,"The WASP shell and your saved device-side data live on this phone. Server music libraries stay on the remote WASP domains you connect to.");
        StorageStats stats=collectStorageStats();

        LinearLayout summary=card(page);
        summary.addView(text("Phone storage report",18,WHITE,true));
        space(summary,8);
        addInfoLine(summary,"Phone capacity",formatBytes(stats.phoneTotal));
        addInfoLine(summary,"Currently free",formatBytes(stats.phoneFree));
        addInfoLine(summary,"Tracked WASP storage",formatBytes(stats.totalTracked()));

        LinearLayout dataCard=card(page);
        dataCard.addView(text("App data",18,WHITE,true));
        space(dataCard,6);
        TextView dataDesc=text("Saved servers, per-domain sign-in state, offline shell data and on-device settings stored by WASP.",12,MUTED,false);
        dataDesc.setLineSpacing(dp(2),1);
        dataCard.addView(dataDesc);
        space(dataCard,8);
        addInfoLine(dataCard,"Used",formatBytes(stats.appData));
        addInfoLine(dataCard,"Share of phone",shareOfPhone(stats.appData,stats.phoneTotal));
        fullButton(dataCard,"Clear app data",false,this::confirmClearAppData);

        LinearLayout cacheCard=card(page);
        cacheCard.addView(text("Cache",18,WHITE,true));
        space(cacheCard,6);
        TextView cacheDesc=text("Temporary web cache, fetched pages and disposable files. Clearing this may help if the bundled shell needs a fresh reload.",12,MUTED,false);
        cacheDesc.setLineSpacing(dp(2),1);
        cacheCard.addView(cacheDesc);
        space(cacheCard,8);
        addInfoLine(cacheCard,"Used",formatBytes(stats.cache));
        addInfoLine(cacheCard,"Share of phone",shareOfPhone(stats.cache,stats.phoneTotal));
        fullButton(cacheCard,"Clear cache",false,this::confirmClearCache);

        LinearLayout tracksCard=card(page);
        tracksCard.addView(text("Downloaded tracks",18,WHITE,true));
        space(tracksCard,6);
        TextView tracksDesc=text("Tracks downloaded by WASP for offline keeping on this device. These are app-managed files only.",12,MUTED,false);
        tracksDesc.setLineSpacing(dp(2),1);
        tracksCard.addView(tracksDesc);
        space(tracksCard,8);
        addInfoLine(tracksCard,"Used",formatBytes(stats.downloadedTracks));
        addInfoLine(tracksCard,"Share of phone",shareOfPhone(stats.downloadedTracks,stats.phoneTotal));
        addInfoLine(tracksCard,"Encrypted WASP songs",formatBytes(offlineMusic.occupiedBytes()));
        addInfoLine(tracksCard,"Downloaded song count",String.valueOf(offlineMusic.count()));
        addInfoLine(tracksCard,"Folder",tracksDirectory().getAbsolutePath());
        fullButton(tracksCard,"Browse downloaded songs",true,()->showSection(Section.DOWNLOADS));
        fullButton(tracksCard,"Download queue",false,()->showSection(Section.DOWNLOAD_QUEUE));
        fullButton(tracksCard,"Clear downloaded tracks",false,this::confirmClearDownloadedTracks);
    }

    private static final class StorageStats {
        long phoneTotal, phoneFree, appData, cache, downloadedTracks;
        long totalTracked(){return appData+cache+downloadedTracks;}
    }

    private StorageStats collectStorageStats(){
        StorageStats stats=new StorageStats();
        try{
            StatFs stat=new StatFs(getFilesDir().getAbsolutePath());
            stats.phoneTotal=stat.getTotalBytes();
            stats.phoneFree=stat.getAvailableBytes();
        }catch(Exception ignored){}
        long cacheBytes=directorySize(getCacheDir())+directorySize(getCodeCacheDir());
        long totalData=directorySize(getDataDir());
        stats.cache=cacheBytes;
        stats.appData=Math.max(0L,totalData-cacheBytes-offlineMusic.occupiedBytes());
        stats.downloadedTracks=directorySize(tracksDirectory())+offlineMusic.occupiedBytes();
        return stats;
    }

    private void addInfoLine(LinearLayout parent,String label,String value){
        LinearLayout line=row();
        TextView left=text(label,12,MUTED,true);
        LinearLayout.LayoutParams leftParams=new LinearLayout.LayoutParams(0,-2,1f);
        line.addView(left,leftParams);
        TextView right=text(value,12,WHITE,true);
        right.setGravity(Gravity.END);
        LinearLayout.LayoutParams rightParams=new LinearLayout.LayoutParams(0,-2,1.2f);
        line.addView(right,rightParams);
        parent.addView(line,new LinearLayout.LayoutParams(-1,-2));
        space(parent,5);
    }

    private String shareOfPhone(long bytes,long total){
        if(bytes<=0||total<=0)return "0%";
        double pct=(bytes*100.0)/total;
        return String.format(Locale.US,"%.2f%%",pct);
    }

    private String formatBytes(long bytes){
        if(bytes<=0)return "0 B";
        final String[] units={"B","KB","MB","GB","TB"};
        double value=bytes;
        int index=0;
        while(value>=1024 && index<units.length-1){value/=1024.0;index++;}
        return String.format(Locale.US,index==0?"%.0f %s":"%.2f %s",value,units[index]);
    }

    private File tracksDirectory(){
        File base=getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        if(base==null)base=new File(getFilesDir(),"downloaded-tracks");
        File dir=new File(base,"WASP-Slate-Tracks");
        if(!dir.exists())dir.mkdirs();
        return dir;
    }

    private File uniqueFile(File dir,String name){
        String clean=(name==null||name.trim().isEmpty())?"downloaded-track":name.trim();
        File target=new File(dir,clean);
        if(!target.exists())return target;
        int dot=clean.lastIndexOf('.');
        String stem=dot>0?clean.substring(0,dot):clean;
        String ext=dot>0?clean.substring(dot):"";
        int i=2;
        while(true){
            File candidate=new File(dir,stem+" ("+i+")"+ext);
            if(!candidate.exists())return candidate;
            i++;
        }
    }

    private long directorySize(File file){
        if(file==null||!file.exists())return 0L;
        if(file.isFile())return file.length();
        long total=0L;
        File[] children=file.listFiles();
        if(children==null)return 0L;
        for(File child:children)total+=directorySize(child);
        return total;
    }

    private boolean deleteContents(File dir){
        if(dir==null||!dir.exists())return true;
        boolean ok=true;
        File[] children=dir.listFiles();
        if(children==null)return true;
        for(File child:children)ok=deleteRecursively(child)&&ok;
        return ok;
    }

    private boolean deleteRecursively(File file){
        if(file==null||!file.exists())return true;
        boolean ok=true;
        if(file.isDirectory()){
            File[] children=file.listFiles();
            if(children!=null)for(File child:children)ok=deleteRecursively(child)&&ok;
        }
        return file.delete()&&ok;
    }

    private void confirmClearCache(){
        new AlertDialog.Builder(this).setTitle("Clear cache?")
            .setMessage("This removes temporary cached files from WASP. Your saved servers, accounts and downloaded tracks stay intact.")
            .setPositiveButton("Clear",(d,w)->clearCacheData())
            .setNegativeButton("Cancel",null).show();
    }

    private void clearCacheData(){
        worker.execute(()->{
            deleteContents(getCacheDir());
            deleteContents(getCodeCacheDir());
            ui.post(()->{
                if(destroyed)return;
                if(web!=null)web.clearCache(true);
                toast("Cache cleared.");
                if(section==Section.STORAGE)renderSection();
            });
        });
    }

    private void confirmClearDownloadedTracks(){
        new AlertDialog.Builder(this).setTitle("Clear downloaded tracks?")
            .setMessage("This deletes tracks that WERE downloaded and stored locally by WASP on this phone. Server music libraries remain unchanged.")
            .setPositiveButton("Delete",(d,w)->clearDownloadedTracks())
            .setNegativeButton("Cancel",null).show();
    }

    private void clearDownloadedTracks(){
        worker.execute(()->{
            if(downloadQueue!=null){downloadQueue.shutdown();downloadQueue.awaitJournal();}
            deleteContents(tracksDirectory());
            offlineMusic.clear();
            ui.post(()->{
                if(destroyed)return;
                // Clearing the library deliberately invalidates its old queue.
                new File(getFilesDir(),"wasp-download-queue-v1.json").delete();
                downloadQueue=new OfflineDownloadQueue(offlineMusic,this::onDownloadQueueChanged,
                    new File(getFilesDir(),"wasp-download-queue-v1.json"));
                toast("Downloaded tracks cleared.");
                if(web!=null)web.evaluateJavascript("window.waspMobileRefreshOfflineAvailability&&window.waspMobileRefreshOfflineAvailability()",null);
                if(section==Section.STORAGE)renderSection();
            });
        });
    }

    private void confirmClearAppData(){
        new AlertDialog.Builder(this).setTitle("Clear app data?")
            .setMessage("This resets WASP on this phone: saved servers, selected main/fallback links, local sign-in sessions, and offline web data will be removed. Downloaded tracks are kept unless you clear them separately.")
            .setPositiveButton("Clear",(d,w)->clearAppData())
            .setNegativeButton("Cancel",null).show();
    }

    private void clearAppData(){
        worker.execute(()->{
            // Drain the old journal before clearing app data; otherwise an
            // asynchronous checkpoint could recreate a stale queue afterward.
            if(downloadQueue!=null){downloadQueue.shutdown();downloadQueue.awaitJournal();}
            deleteContents(getFilesDir());
            // Keep the encrypted user-downloaded library when resetting app data.
            // Only the separate Clear downloaded tracks action deletes it.
            deleteContents(new File(getApplicationInfo().dataDir,"shared_prefs"));
            deleteContents(new File(getApplicationInfo().dataDir,"databases"));
            ui.post(()->{
                if(destroyed)return;
                try{getSharedPreferences(PREFS,MODE_PRIVATE).edit().clear().commit();}catch(Exception ignored){}
                try{CookieManager manager=CookieManager.getInstance();manager.removeAllCookies(null);manager.flush();}catch(Exception ignored){}
                try{WebStorage.getInstance().deleteAllData();}catch(Exception ignored){}
                if(web!=null){
                    web.clearHistory();
                    web.clearFormData();
                    web.clearSslPreferences();
                    web.clearCache(true);
                }
                servers=new ServerRegistry(getSharedPreferences(PREFS,MODE_PRIVATE));
                offlineMusic=new OfflineMusicStore(this);
                downloadQueue=new OfflineDownloadQueue(offlineMusic,this::onDownloadQueueChanged,
            new File(getFilesDir(),"wasp-download-queue-v1.json"));
                assets=new StaticWaspAssets(this,offlineMusic);
                getSharedPreferences(PREFS,MODE_PRIVATE).edit().putBoolean("setup_deferred",true).apply();
                openOfflineSlate();
                showSection(Section.STORAGE);
                toast("App data cleared. WASP is back to local-only setup mode.");
            });
        });
    }

    private void renderServers(LinearLayout page){
        heading(page,"Server settings");
        subtitle(page,"Add as many WASP domains as you want. Main is the default every time the app opens. Fallback is available if Main is offline. You can switch to any server from the Server menu in the web player.");
        fullButton(page,"+ Add server",true,()->editServerDialog(null));
        fullButton(page,"Use wasp.playy.online (test)",false,()->showDefaultServerDisclaimer("https://wasp.playy.online","WASP public test server"));
        fullButton(page,"Use s1.playy.online (test)",false,()->showDefaultServerDisclaimer("https://s1.playy.online","WASP S1 test server"));
        if(servers.isEmpty()){subtitle(page,"No server addresses saved yet.");return;}
        for(ServerRegistry.Entry s:servers.all()){
            LinearLayout c=card(page);
            TextView name=text(s.label.isEmpty()?host(s.url):s.label,18,WHITE,true);c.addView(name);
            TextView domain=text(s.url,12,MUTED,false);c.addView(domain);space(c,7);
            String type=servers.kind(s);
            if(s.id.equals(servers.activeId))type+=" · ACTIVE";
            TextView kind=text(type,12,ACCENT,true);c.addView(kind);space(c,11);
            LinearLayout actions=row();c.addView(actions);
            smallButton(actions,"Connect",true,()->{openServer(s);closeSettings();});
            smallButton(actions,"Make main",false,()->{servers.makeMain(s);renderSection();updateWebMenu();});
            if(!s.id.equals(servers.mainId))smallButton(actions,"Fallback",false,()->{servers.makeFallback(s);renderSection();updateWebMenu();});
            space(c,7);
            LinearLayout more=row();c.addView(more);
            smallButton(more,"Edit",false,()->editServerDialog(s));
            smallButton(more,"Remove",false,()->removeServer(s));
        }
    }
    private String host(String url){Uri u=Uri.parse(url);return u.getAuthority()==null?url:u.getAuthority();}
    private EditText input(String hint,String current){
        EditText e=new EditText(this);e.setSingleLine(true);e.setTextColor(WHITE);
        e.setHintTextColor(MUTED);e.setHint(hint);e.setText(current);
        e.setTextSize(15);e.setPadding(dp(12),dp(9),dp(12),dp(9));
        e.setBackground(shape(ELEVATED,10));return e;
    }
    private void editServerDialog(ServerRegistry.Entry existing){
        LinearLayout form=column();form.setPadding(dp(19),dp(12),dp(19),dp(6));
        TextView info=text("Server address (HTTPS or IP:port)",13,WHITE,true);form.addView(info);space(form,7);
        EditText address=input("https://your-wasp.example",existing==null?"":existing.url);form.addView(address);
        space(form,14);form.addView(text("Optional label",13,WHITE,true));space(form,7);
        EditText label=input("Home, Bridge, Work…",existing==null?"":existing.label);form.addView(label);space(form,10);
        CheckBox permitHttp=new CheckBox(this);permitHttp.setText("Allow insecure HTTP for this server");
        permitHttp.setTextColor(MUTED);permitHttp.setTextSize(12);
        permitHttp.setButtonTintList(ColorStateList.valueOf(ACCENT));
        permitHttp.setChecked(existing!=null && ServerAddress.isHttp(existing.url));form.addView(permitHttp);
        AlertDialog dialog=new AlertDialog.Builder(this)
            .setTitle(existing==null?"Add WASP server":"Edit WASP server").setView(form)
            .setPositiveButton("Save",null).setNegativeButton("Cancel",null).create();
        dialog.setOnShowListener(x->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            final String url;
            try{url=ServerAddress.normalize(address.getText().toString());}
            catch(IllegalArgumentException e){address.setError(e.getMessage());return;}
            if(ServerAddress.isHttp(url)&&!permitHttp.isChecked()){
                address.setError("HTTP requires an explicit opt-in.");return;
            }
            Runnable save=()->{
                try{
                    if(existing==null){ServerRegistry.Entry added=servers.add(url,label.getText().toString());
                        if(servers.all().size()==1)openServer(added);
                        verifyServer(added);
                    }else{
                        boolean changedOrigin=!existing.url.equals(url);
                        servers.edit(existing,url,label.getText().toString());
                        if(changedOrigin&&existing.id.equals(servers.activeId))openServer(existing);
                        verifyServer(existing);
                    }
                    dialog.dismiss();renderSection();updateWebMenu();
                }catch(IllegalArgumentException e){address.setError(e.getMessage());}
            };
            if(ServerAddress.isHttp(url)){
                new AlertDialog.Builder(this).setTitle("Unencrypted server")
                    .setMessage("HTTP exposes passwords and session cookies to anyone who can observe this network. Avoid administrator logins. Continue?")
                    .setPositiveButton("Save anyway",(d,w)->save.run())
                    .setNegativeButton("Cancel",null).show();
            }else save.run();
        }));dialog.show();
    }
    private void verifyServer(ServerRegistry.Entry s){
        worker.execute(()->{
            ServerProbe.Result p=ServerProbe.check(s.url);
            ui.post(()->{if(destroyed||servers.find(s.id)==null)return;
                if(!p.reachable)toast(host(s.url)+" saved; unavailable for now.");
                else if(!p.waspDetected){
                    new AlertDialog.Builder(this).setTitle("Server not recognized as WASP")
                        .setMessage(s.url+" responded, but did not identify itself as WASP. Only enter credentials on servers you trust.")
                        .setPositiveButton("OK",null).show();
                }
            });
        });
    }
    private void removeServer(ServerRegistry.Entry s){
        new AlertDialog.Builder(this).setTitle("Remove server?")
            .setMessage("Remove "+s.url+" from this device? Its local session cookie will be cleared, but the server may retain its session until expiry. Songs and server accounts are not deleted.")
            .setPositiveButton("Remove",(d,w)->{
                ServerSessionClient.forgetLocalSession(s.url);boolean wasActive=s.id.equals(servers.activeId);
                servers.remove(s);
                if(wasActive){ServerRegistry.Entry next=servers.main();if(next!=null)openServer(next);else openOfflineSlate();}
                renderSection();updateWebMenu();
            }).setNegativeButton("Cancel",null).show();
    }
    private void renderAccounts(LinearLayout page){
        heading(page,"Account management");
        subtitle(page,"Each domain has its own WASP account session. Log in as a user on one server and as an administrator on another. Passwords aren't stored. Note: cookies are hostname-scoped, not port-scoped; use distinct hostnames when different ports require separate accounts.");
        fullButton(page,"Refresh account statuses",false,this::refreshAccounts);
        if(servers.isEmpty()){subtitle(page,"Add a domain under Server settings first.");return;}
        for(ServerRegistry.Entry s:servers.all()){
            LinearLayout c=card(page);
            c.addView(text(s.label.isEmpty()?host(s.url):s.label,18,WHITE,true));
            c.addView(text(s.url,12,MUTED,false));space(c,7);
            String status=s.username.isEmpty()?"Not signed in (or not yet checked)":s.username+" · "+s.role;
            c.addView(text(status,14,s.username.isEmpty()?MUTED:ACCENT,true));
            if(s.checkedAt>0)c.addView(text("Last checked: "+android.text.format.DateFormat.format("MMM d, HH:mm",s.checkedAt),11,MUTED,false));
            space(c,12);
            LinearLayout line=row();c.addView(line);
            smallButton(line,"Log in",true,()->loginDialog(s));
            smallButton(line,"Log out",false,()->logoutDialog(s));
            space(c,7);
            fullButton(c,"Create account",false,()->registerDialog(s));
            space(c,7);
            LinearLayout more=row();c.addView(more);
            smallButton(more,"Use server",false,()->{openServer(s);closeSettings();});
            smallButton(more,"Account options",false,()->openAccountWebsite(s));
        }
    }
    private void refreshAccounts(){
        ArrayList<ServerRegistry.Entry> list=servers.all();
        worker.execute(()->{
            for(ServerRegistry.Entry s:list){
                if(destroyed)break;
                ServerSessionClient.SessionResult result=ServerSessionClient.me(s.url);
                if(result.reachable&&result.success&&servers.find(s.id)!=null)
                    servers.setProfile(s,result.authenticated?result.username:"",result.authenticated?result.role:"");
            }
            ui.post(()->{if(destroyed)return;updateWebMenu();if(section==Section.ACCOUNTS&&overlay.getVisibility()==View.VISIBLE)renderSection();});
        });
    }
    private void loginDialog(ServerRegistry.Entry server){
        LinearLayout form=column();form.setPadding(dp(18),dp(8),dp(18),dp(5));
        form.addView(text(server.url,12,MUTED,false));space(form,10);
        form.addView(text("Username or admin ID",12,WHITE,true));space(form,6);
        EditText username=input("Username","");form.addView(username);space(form,12);
        form.addView(text("Password",12,WHITE,true));space(form,6);
        EditText password=input("Password","");
        password.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        form.addView(password);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Sign in · "+host(server.url))
            .setView(form).setPositiveButton("Log in",null).setNegativeButton("Cancel",null).create();
        dialog.setOnShowListener(shownDialog->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            String user=username.getText().toString().trim();String secret=password.getText().toString();
            if(user.isEmpty()||secret.isEmpty()){toast("Enter username and password.");return;}
            Runnable login=()->{
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
                worker.execute(()->{
                    ServerProbe.Result verified=ServerProbe.check(server.url);
                    ServerSessionClient.SessionResult r=verified.reachable && verified.waspDetected
                        ? ServerSessionClient.login(server.url,user,secret) : null;
                    ui.post(()->{
                        if(destroyed)return;
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                        if(r==null){toast(verified.reachable
                            ? "Login blocked: server was not recognized as WASP."
                            : "Login blocked: server is not reachable.");return;}
                        if(!r.success){toast(r.message);return;}
                        password.setText("");
                        servers.setProfile(server,r.username,r.role);
                        dialog.dismiss();toast("Signed in to "+host(server.url)+" as "+r.username);
                        if(server.id.equals(servers.activeId)&&!usingOfflineSlate){
                            closeSettings();notifyWebSessionChanged("login");
                        }
                        updateWebMenu();if(section==Section.ACCOUNTS)renderSection();
                    });
                });
            };
            if(ServerAddress.isHttp(server.url)){
                new AlertDialog.Builder(this).setTitle("Password over HTTP")
                    .setMessage("This server is not encrypted. Your login could be intercepted. Do not sign in as administrator on HTTP.")
                    .setPositiveButton("Continue anyway",(d,w)->login.run()).setNegativeButton("Cancel",null).show();
            }else login.run();
        }));dialog.show();
    }
    /** Sign-up is native, per-server and does not reload WebView or its audio player. */
    private void registerDialog(ServerRegistry.Entry server){
        LinearLayout form=column();form.setPadding(dp(18),dp(8),dp(18),dp(5));
        form.addView(text(server.url,12,MUTED,false));space(form,10);
        form.addView(text("Username (3–32 characters)",12,WHITE,true));space(form,6);
        EditText username=input("Username","");form.addView(username);space(form,12);
        form.addView(text("Password (at least 8 characters)",12,WHITE,true));space(form,6);
        EditText password=input("Password","");
        password.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        form.addView(password);space(form,12);
        form.addView(text("Confirm password",12,WHITE,true));space(form,6);
        EditText confirm=input("Confirm password","");
        confirm.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        form.addView(confirm);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Create WASP account · "+host(server.url))
            .setView(form).setPositiveButton("Register",null).setNegativeButton("Cancel",null).create();
        dialog.setOnShowListener(shown->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            String user=username.getText().toString().trim(),pass=password.getText().toString(),again=confirm.getText().toString();
            if(!user.matches("[A-Za-z0-9_-]{3,32}")||pass.length()<8||!pass.equals(again)){
                toast("Enter a valid username and matching passwords (8+ characters).");return;
            }
            Runnable register=()->{
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
                worker.execute(()->{
                    ServerProbe.Result verified=ServerProbe.check(server.url);
                    ServerSessionClient.SessionResult r=verified.reachable&&verified.waspDetected
                        ? ServerSessionClient.register(server.url,user,pass,again):null;
                    ServerSessionClient.SessionResult login=r!=null&&r.success
                        ? ServerSessionClient.login(server.url,user,pass):null;
                    ui.post(()->{
                        if(destroyed)return;
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                        if(r==null||!r.success){toast(r==null?"Server unreachable or not recognized as WASP.":r.message);return;}
                        password.setText("");confirm.setText("");dialog.dismiss();
                        if(login!=null&&login.success){
                            servers.setProfile(server,login.username,login.role);
                            toast("WASP account created and signed in.");
                            if(server.id.equals(servers.activeId)&&!usingOfflineSlate){closeSettings();notifyWebSessionChanged("login");}
                            updateWebMenu();
                        }else{
                            toast("Account created. Please sign in through Account management.");
                            if(section==Section.ACCOUNTS)renderSection();
                        }
                    });
                });
            };
            if(ServerAddress.isHttp(server.url)){
                new AlertDialog.Builder(this).setTitle("Password over HTTP")
                    .setMessage("Your password may be intercepted on this insecure connection. Prefer HTTPS.")
                    .setPositiveButton("Continue anyway",(d,w)->register.run())
                    .setNegativeButton("Cancel",null).show();
            }else register.run();
        }));dialog.show();
    }
    private void notifyWebSessionChanged(String reason){
        if(web!=null && !usingOfflineSlate && !destroyed){
            // Fixed internal action names only. Never inject usernames or passwords.
            final String action="logout".equals(reason)?"logout":"login";
            web.evaluateJavascript("window.waspSlateSessionChanged && window.waspSlateSessionChanged('"+action+"');",null);
        }
    }
    private void logoutDialog(ServerRegistry.Entry s){
        new AlertDialog.Builder(this).setTitle("Log out of "+host(s.url)+"?")
            .setMessage("This logs out only this server. Your other WASP account sessions remain signed in.")
            .setPositiveButton("Log out",(d,w)->{
                worker.execute(()->{
                    ServerSessionClient.SessionResult r=ServerSessionClient.logout(s.url);
                    ui.post(()->{
                        if(destroyed)return;
                        if(!r.success){
                            new AlertDialog.Builder(this).setTitle("Server unavailable")
                                .setMessage("Could not contact this server to revoke the session. Forget the local cookie anyway? The server session may remain valid until expiry.")
                                .setPositiveButton("Forget local cookie",(d2,w2)->{finishLogout(s);})
                                .setNegativeButton("Cancel",null).show();
                        }else finishLogout(s);
                    });
                });
            }).setNegativeButton("Cancel",null).show();
    }
    private void finishLogout(ServerRegistry.Entry s){
        ServerSessionClient.forgetLocalSession(s.url);servers.setProfile(s,"","");
        if(s.id.equals(servers.activeId)&&!usingOfflineSlate)notifyWebSessionChanged("logout");
        updateWebMenu();if(section==Section.ACCOUNTS)renderSection();
        toast("Local account cleared for "+host(s.url));
    }
    private void openAccountWebsite(ServerRegistry.Entry s){
        if(!s.id.equals(servers.activeId))openServer(s);
        closeSettings();
        if(web!=null&&!usingOfflineSlate){
            web.evaluateJavascript("window.location.hash='#profile/account';",null);
        }
    }

    /** JS bridge only accepts bounded playback metadata; never URLs or commands from a page. */
    private final class NativeMediaBridge {
        @JavascriptInterface public void update(String json){
            if(json==null||json.length()>6500)return;
            ui.post(()->{
                if(destroyed||web==null||activeOrigin.isEmpty())return;
                try{JSONObject state=new JSONObject(json);
                    // Only metadata is bridged; Android continues to own transport actions.
                    state.put("origin",activeOrigin);
                    MediaPlaybackService.submit(MainActivity.this,state);
                }catch(Exception ignored){}
            });
        }
        @JavascriptInterface public void details(String json){
            if(json==null||json.length()>11000)return;
            ui.post(()->{
                if(destroyed||web==null||activeOrigin.isEmpty())return;
                try{MediaPlaybackService.details(MainActivity.this,new JSONObject(json));}
                catch(Exception ignored){}
            });
        }
    }
    /** A bounded, same-origin bridge for downloaded music; no arbitrary file paths. */
    private final class OfflineMusicBridge {
        private String artistTrendKey(String name){
            String artist=String.valueOf(name).trim().toLowerCase(Locale.ROOT);
            return "artist_hive_0429_"+Integer.toHexString(artist.hashCode());
        }
        @JavascriptInterface public String artistTrend(String artist){
            if(artist==null||artist.trim().isEmpty()||artist.length()>200)return "null";
            return getSharedPreferences(PREFS,MODE_PRIVATE).getString(artistTrendKey(artist),"null");
        }
        @JavascriptInterface public void rememberArtistTrend(String artist,String json){
            if(usingOfflineSlate||usingLocalDownloads||activeOrigin==null||
               StaticWaspAssets.OFFLINE_ORIGIN.equals(activeOrigin)||
               artist==null||artist.trim().isEmpty()||artist.length()>200||json==null||json.length()>70000)return;
            try{
                JSONObject data=new JSONObject(json);
                JSONArray days=data.optJSONArray("days");
                if(!data.optBoolean("ok")||days==null||days.length()>400||
                   !artist.equalsIgnoreCase(data.optString("artist","")))return;
                getSharedPreferences(PREFS,MODE_PRIVATE).edit()
                    .putString(artistTrendKey(artist),json).apply();
            }catch(Exception ignored){}
        }
        @JavascriptInterface public String list(){return offlineMusic.snapshot();}
        // Offline playlists are local-only app metadata; no account or server calls.
        @JavascriptInterface public String localPlaylists(){
            return usingLocalDownloads?offlineMusic.localUserPlaylists():"[]";
        }
        @JavascriptInterface public String editLocalPlaylist(String payload){
            if(!usingLocalDownloads)return "{\"error\":\"Switch to Offline mode first.\"}";
            if(payload==null||payload.length()>100000)return "{\"error\":\"Invalid playlist request.\"}";
            try{return offlineMusic.changeLocalPlaylist(new JSONObject(payload));}
            catch(Exception e){return "{\"error\":\"Invalid playlist request.\"}";}
        }
        @JavascriptInterface public String downloadStatus(){return downloadQueue.snapshot();}
        // Exposes only this server's verified local track IDs/playlist links, no media bytes.
        @JavascriptInterface public String downloadAvailability(){
            return offlineMusic.availability(activeOrigin==null?"":activeOrigin);
        }
        @JavascriptInterface public void registerCredits(String payload){
            if(payload==null||payload.length()>350000||usingOfflineSlate||usingLocalDownloads)return;
            final String origin=activeOrigin;
            if(origin==null||origin.isEmpty())return;
            try{
                JSONArray items=new JSONArray(payload);
                if(items.length()>200)return;
                worker.execute(()->offlineMusic.registerCredits(origin,items));
            }catch(Exception ignored){}
        }
        @JavascriptInterface public void showDownloads(){ui.post(()->showSection(Section.DOWNLOAD_QUEUE));}
        @JavascriptInterface public void cancelDownload(String token){if(token!=null&&token.matches("[a-f0-9-]{36}"))downloadQueue.pause(token);}
        @JavascriptInterface public void clearDownloadHistory(){downloadQueue.clearFinished();}
        @JavascriptInterface public void downloadTrack(String json){
            if(json==null||json.length()>35000||usingOfflineSlate||usingLocalDownloads)return;
            try{
                JSONObject track=new JSONObject(json);JSONArray tracks=new JSONArray();tracks.put(track);
                downloadQueue.enqueue("track",track.optString("id",""),track.optString("title","Song"),activeOrigin,tracks);
            }catch(Exception e){reportOfflineResult("download",false,e.getMessage(),"");}
        }
        @JavascriptInterface public void downloadPlaylist(String json){enqueueBatch(json,"playlist");}
        @JavascriptInterface public void downloadArtist(String json){enqueueBatch(json,"artist");}
        private void enqueueBatch(String json,String kind){
            if(json==null||json.length()>3500000||usingOfflineSlate||usingLocalDownloads)return;
            try{
                JSONObject input=new JSONObject(json);JSONArray tracks=input.optJSONArray("tracks");
                JSONArray allIds=input.optJSONArray("allTrackIds");if(allIds==null)allIds=new JSONArray();
                if(tracks==null||tracks.length()>3000||
                    (tracks.length()==0&&!("playlist".equals(kind)&&allIds.length()>0)))
                    throw new IllegalArgumentException("Choose 1 to 3000 tracks or an offline playlist to link");
                downloadQueue.enqueue(kind,input.optString("ref",input.optString("name","")),input.optString("name","Download"),activeOrigin,tracks,input.optString("coverUrl",""),allIds);
            }catch(Exception e){reportOfflineResult(kind,false,e.getMessage(),"");}
        }
        @JavascriptInterface public void removeTrack(String uid){
            if(uid==null||!uid.matches("[a-f0-9-]{36}")||!usingLocalDownloads)return;
            worker.execute(()->{offlineMusic.deleteTrack(uid);reportOfflineResult("remove",true,"Downloaded track removed",uid);});
        }
    }
    private void reportOfflineResult(String kind,boolean good,String message,String id){
        ui.post(()->{
            if(destroyed||web==null)return;
            String payload="window.waspOfflineResult&&window.waspOfflineResult("+JSONObject.quote(kind)+","+good+","+
                JSONObject.quote(message==null?"Unknown error":message)+","+JSONObject.quote(id)+")";
            web.evaluateJavascript(payload,null);
            if(!good)toast(message==null?"Download failed":message);
        });
    }
    /** Called by the Android system MediaSession; only fixed built-in actions are accepted. */
    void mediaCommandFromSystem(String command){
        ui.post(()->{
            if(destroyed||web==null||activeOrigin.isEmpty())return;
            if(!command.matches("play|pause|next|previous|lyrics|queue|open-lyrics|open-queue|seek:[0-9]+"))return;
            web.evaluateJavascript("window.waspNativeCommand && window.waspNativeCommand("+
                JSONObject.quote(command)+")",null);
        });
    }
    private void openRequestedMediaPanel(Intent intent){
        if(intent==null)return;
        String mode=intent.getStringExtra("media_open");
        if(!"lyrics".equals(mode)&&!"queue".equals(mode))return;
        intent.removeExtra("media_open");
        closeSettings();
        mediaCommandFromSystem("open-"+mode);
    }
    @Override protected void onNewIntent(Intent intent){
        super.onNewIntent(intent);
        setIntent(intent);
        ui.postDelayed(()->openRequestedMediaPanel(intent),250);
    }
    @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults){
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if(requestCode==4881){
            boolean allowed=grantResults.length>0&&grantResults[0]==android.content.pm.PackageManager.PERMISSION_GRANTED;
            if(!allowed){getSharedPreferences(PREFS,MODE_PRIVATE).edit().putBoolean("public_media_previews",false).apply();
                toast("Grant notification access to display lyrics and Up Next previews.");}
            if(section==Section.GENERAL)renderSection();
        }
    }
    private void createWebView(){
        web=new WebView(this);web.setBackgroundColor(BG);web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        base.addView(web,new LinearLayout.LayoutParams(-1,0,1));
        WebSettings settings=web.getSettings();
        settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);
        // The actual website files come from packaged APK assets. Dynamic responses
        // may use WebView's standard per-origin HTTP cache when allowed by WASP.
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setDatabaseEnabled(true);settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setAllowFileAccess(false);settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);settings.setAllowContentAccess(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setSupportMultipleWindows(false);settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setUseWideViewPort(true);settings.setLoadWithOverviewMode(true);
        settings.setBuiltInZoomControls(false);settings.setGeolocationEnabled(false);
        if(Build.VERSION.SDK_INT>=26)settings.setSafeBrowsingEnabled(true);
        settings.setUserAgentString(settings.getUserAgentString()+" WASP/0.4.30");
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        web.addJavascriptInterface(new NativeMediaBridge(),"WaspNativeMedia");
        web.addJavascriptInterface(new OfflineMusicBridge(),"WaspOffline");
        web.setWebViewClient(new WebViewClient(){
            @Override public WebResourceResponse shouldInterceptRequest(WebView view,WebResourceRequest request){
                Uri requestUrl=request.getUrl();
                String scheme=requestUrl.getScheme();
                if("https".equalsIgnoreCase(scheme)||"http".equalsIgnoreCase(scheme)){
                    // Cached cover URLs are usable in both source modes, never networked.
                    if(requestUrl.getPath()!=null&&requestUrl.getPath().startsWith("/__wasp_local/")&&
                        ServerAddress.isAllowedNavigation(activeOrigin,requestUrl.toString()))
                        return offlineMusic.intercept(requestUrl.toString(),request.getRequestHeaders());
                    if(usingOfflineSlate){
                        return assets.intercept(StaticWaspAssets.OFFLINE_ORIGIN,requestUrl,request.getMethod());
                    }
                    // Only explicitly registered server origins may supply live
                    // network resources. Unregistered peer/CDN hosts are blocked;
                    // a server-side relay can expose them on an approved origin.
                    boolean registered=false;
                    for(ServerRegistry.Entry saved:servers.all()){
                        if(ServerAddress.isAllowedNavigation(saved.url,requestUrl.toString())){
                            registered=true;break;
                        }
                    }
                    if(!registered)return StaticWaspAssets.blockUnregistered();
                }
                return assets.intercept(activeOrigin,requestUrl,request.getMethod());
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){
                if(!request.isForMainFrame())return false;
                Uri link=request.getUrl();
                if("waspslate".equalsIgnoreCase(link.getScheme())){
                    ui.post(()->handleNativeRoute(link));return true;
                }
                if("blob".equalsIgnoreCase(link.getScheme()))return false;
                if(ServerAddress.isAllowedNavigation(activeOrigin,link.toString()))return false;
                String scheme=link.getScheme();
                if("https".equalsIgnoreCase(scheme)||"http".equalsIgnoreCase(scheme)||
                   "mailto".equalsIgnoreCase(scheme)||"tel".equalsIgnoreCase(scheme))openExternal(link);
                return true;
            }
            @Override public void onPageFinished(WebView view,String url){
                if(url!=null&&ServerAddress.isAllowedNavigation(activeOrigin,url)){
                    CookieManager.getInstance().flush();updateWebMenu();
                    ui.postDelayed(()->openRequestedMediaPanel(getIntent()),400);
                }
            }
            @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError err){
                if(r.isForMainFrame())ui.post(()->showOfflineBanner("The server is unavailable; offline settings remain accessible."));
            }
            @Override public void onReceivedSslError(WebView v,SslErrorHandler handler,SslError err){
                handler.cancel();ui.post(()->showOfflineBanner("Invalid TLS certificate. The app will not bypass HTTPS verification."));
            }
            @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail d){
                base.removeView(web);web.destroy();web=null;
                createWebView();ServerRegistry.Entry current=servers.active();
                if(current!=null)openServer(current);
                else if(usingOfflineSlate)openOfflineSlate();else showSection(Section.HOME);
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> callback,FileChooserParams params){
                if(fileCallback!=null)fileCallback.onReceiveValue(null);
                fileCallback=callback;
                try{startActivityForResult(params.createIntent(),PICK_FILE);return true;}
                catch(ActivityNotFoundException e){fileCallback=null;callback.onReceiveValue(null);toast("No document picker is available.");return true;}
            }
            @Override public void onPermissionRequest(PermissionRequest request){ui.post(request::deny);}
        });
        // Never save music through DownloadManager as a plaintext MP3. WASP's
        // explicit download controls use OfflineMusicStore for encrypted files.
        web.setDownloadListener((url,agent,disposition,type,length)->
                toast("Use the WASP song download button to save encrypted music for offline playback."));
    }
    private void handleNativeRoute(Uri uri){
        String action=uri.getHost();
        if("refresh".equals(action)){
            if(web!=null){web.reload();toast("Refreshing current WASP page");}
            return;
        }
        if("settings".equals(action)){showSection(Section.GENERAL);return;}
        if("accounts".equals(action)){showSection(Section.ACCOUNTS);return;}
        if("servers".equals(action)){showSection(Section.SERVERS);return;}
        if("storage".equals(action)){showSection(Section.STORAGE);return;}
        if("downloads".equals(action)){showSection(Section.DOWNLOAD_QUEUE);return;}
        if("local".equals(action)){
            String sub=uri.getPath();
            if(sub!=null&&sub.startsWith("/playlist/"))openLocalDownloads("#playlist/"+sub.substring("/playlist/".length()));
            else openLocalDownloads();
            return;
        }
        if("switch".equals(action)){
            String path=uri.getLastPathSegment();ServerRegistry.Entry next=servers.find(path);
            if(next!=null){openServer(next);closeSettings();}
        }
    }
    private void openOfflineSlate(){
        MediaPlaybackService.stop(this);
        usingLocalDownloads=false;usingOfflineSlate=true;
        getSharedPreferences(PREFS,MODE_PRIVATE).edit().putBoolean("local_source_selected",false).apply();
        assets.setOfflineLibraryEnabled(false);
        activeOrigin=StaticWaspAssets.OFFLINE_ORIGIN;
        banner.setVisibility(View.GONE);
        if(web!=null){
            web.stopLoading();
            web.loadUrl(StaticWaspAssets.OFFLINE_ORIGIN+"/#home");
        }
        section=Section.HOME;
        overlay.setVisibility(View.GONE);
    }
    private void openServer(ServerRegistry.Entry target){
        if(target==null)return;
        MediaPlaybackService.stop(this);
        usingLocalDownloads=false;usingOfflineSlate=false;
        getSharedPreferences(PREFS,MODE_PRIVATE).edit().putBoolean("local_source_selected",false).apply();
        assets.setOfflineLibraryEnabled(false);
        servers.activate(target);activeOrigin=target.url;
        banner.setVisibility(View.GONE);
        web.stopLoading();
        // Only origin + hash is used; all same-origin GET assets are loaded from the APK.
        web.loadUrl(target.url+"#home");
        updateWebMenu();checkConnection();
    }
    private void checkConnection(){
        final String origin=activeOrigin;
        if(origin.isEmpty()||usingOfflineSlate)return;
        worker.execute(()->{
            ServerProbe.Result probe=ServerProbe.check(origin);
            ui.post(()->{
                if(destroyed||!activeOrigin.equals(origin))return;
                if(probe.reachable&&probe.waspDetected)banner.setVisibility(View.GONE);
                else if(!probe.reachable)showOfflineBanner("Server offline — the installed WASP interface is still available.");
                else showOfflineBanner("Server is reachable but wasn't verified as WASP.");
            });
        });
    }
    private void showOfflineBanner(String message){
        if(servers.isEmpty())return;
        banner.removeAllViews();banner.setVisibility(View.VISIBLE);
        TextView messageView=text(message,11,WHITE,false);
        banner.addView(messageView,new LinearLayout.LayoutParams(0,-2,1));
        Button retry=button("Retry",false);retry.setTextSize(11);
        banner.addView(retry,new LinearLayout.LayoutParams(dp(65),dp(39)));
        retry.setOnClickListener(v->{if(web!=null)web.reload();checkConnection();});
        ServerRegistry.Entry fallback=servers.fallback();
        if(fallback!=null&&!fallback.id.equals(servers.activeId)){
            Button use=button("Fallback",true);use.setTextSize(10);
            LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(75),dp(39));bp.leftMargin=dp(6);
            banner.addView(use,bp);use.setOnClickListener(v->openServer(fallback));
        }
    }
    private void updateWebMenu(){
        if(web==null||activeOrigin.isEmpty())return;
        try{
            JSONObject payload=new JSONObject();JSONArray all=new JSONArray();
            for(ServerRegistry.Entry s:servers.all()){
                JSONObject entry=new JSONObject();entry.put("id",s.id);entry.put("label",s.label);
                entry.put("host",host(s.url));entry.put("kind",servers.kind(s));
                entry.put("username",s.username);entry.put("role",s.role);all.put(entry);
            }
            payload.put("servers",all);payload.put("active",usingOfflineSlate?"":servers.activeId);
            payload.put("offline",usingOfflineSlate);
            payload.put("offlineMode",usingLocalDownloads);
            web.evaluateJavascript("window.waspSlateUpdate && window.waspSlateUpdate("+payload.toString()+")",null);
        }catch(Exception ignored){}
    }
    private void openExternal(Uri uri){
        try{startActivity(new Intent(Intent.ACTION_VIEW,uri).addCategory(Intent.CATEGORY_BROWSABLE));}
        catch(ActivityNotFoundException e){toast("No application can open this link.");}
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==PICK_FILE&&fileCallback!=null){
            fileCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode,data));fileCallback=null;
        }
    }
    private void finishAndroidBack(){
        if(destroyed)return;
        if(web!=null&&web.canGoBack()&&!activeOrigin.isEmpty()){
            android.webkit.WebBackForwardList history=web.copyBackForwardList();
            int previous=history.getCurrentIndex()-1;
            android.webkit.WebHistoryItem item=previous>=0?history.getItemAtIndex(previous):null;
            String previousUrl=item==null?"":item.getUrl();
            if(ServerAddress.isAllowedNavigation(activeOrigin,previousUrl)){
                web.goBack();return;
            }
            // A server/offline source switch can leave an older origin in the
            // WebView history. Never navigate to a blocked main-frame response.
            // Go to the *current* WASP home rather than changing the source.
            String currentUrl=web.getUrl();
            if(ServerAddress.isAllowedNavigation(activeOrigin,currentUrl)){
                String currentRoute=Uri.parse(currentUrl).getFragment();
                if(currentRoute!=null&&!currentRoute.isEmpty()&&!"home".equals(currentRoute)){
                    web.evaluateJavascript("location.hash='#home'",null);return;
                }
                // Already at Home: fall through to the normal Exit dialog.
            } else {
                String suffix=usingOfflineSlate?"/?offline=1#home":"/#home";
                web.loadUrl(activeOrigin+suffix);return;
            }
        }
        new AlertDialog.Builder(this).setTitle("Close WASP?")
            .setMessage("Leaving the application may stop audio playback.")
            .setPositiveButton("Exit",(d,w)->finish()).setNegativeButton("Stay",null).show();
    }
    @Override public void onBackPressed(){
        if(overlay!=null && overlay.getVisibility()==View.VISIBLE){
            if(section!=Section.GENERAL && section!=Section.HOME){showSection(Section.GENERAL);return;}
            if(!servers.isEmpty()||usingOfflineSlate){closeSettings();return;}
        }
        // Dismiss the Android-only Playing, lyrics, queue or artist-info
        // overlay first. This does not change the audio player or page route.
        if(web!=null){
            web.evaluateJavascript("Boolean(window.waspMobileHandleBack && window.waspMobileHandleBack())", value -> {
                if(!"true".equals(value))finishAndroidBack();
            });
            return;
        }
        finishAndroidBack();
    }
    @Override protected void onResume(){super.onResume();if(appUpdater!=null)appUpdater.onResume();}
    @Override protected void onPause(){super.onPause();CookieManager.getInstance().flush();}
    @Override protected void onDestroy(){
        destroyed=true;
        if(appUpdater!=null)appUpdater.shutdown();
        MediaPlaybackService.detach(this);
        if(isFinishing())MediaPlaybackService.stop(this);
        if(fileCallback!=null){fileCallback.onReceiveValue(null);fileCallback=null;}
        if(web!=null){web.destroy();web=null;}
        if(downloadQueue!=null)downloadQueue.shutdown();
        worker.shutdownNow();artworkWorker.shutdownNow();pendingArtwork.clear();
        artworkCache.evictAll();super.onDestroy();
    }
}
