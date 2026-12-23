package online.playy.waspslate;

import android.content.Context;
import android.net.Uri;
import android.webkit.WebResourceResponse;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Serve the stable v18.8.0c-derived mobile frontend assets from the APK on the active server's origin.
 * APIs, images generated from media, uploads and audio are NOT intercepted and go
 * to that server through normal WebView same-origin networking and cookies.
 */
public final class StaticWaspAssets {
    // Reserved host used ONLY to render the locally bundled app before a server
    // is configured. No network request is allowed to leave this origin.
    public static final String OFFLINE_ORIGIN="https://appassets.androidplatform.net";
    private final Context context;
    private final OfflineMusicStore offlineMusic;
    private volatile boolean offlineLibraryEnabled=false;
    private final Set<String> paths;
    public StaticWaspAssets(Context context,OfflineMusicStore store){
        this.context=context.getApplicationContext();
        this.offlineMusic=store;
        Set<String> found=new HashSet<>();
        try{
            String[] names=context.getAssets().list("web");
            if(names!=null)for(String name:names)if(!"nav-icons".equals(name))found.add("/"+name);
            String[] icons=context.getAssets().list("web/nav-icons");
            if(icons!=null)for(String icon:icons)found.add("/nav-icons/"+icon);
        }catch(IOException ignored){}
        paths=Collections.unmodifiableSet(found);
    }
    public void setOfflineLibraryEnabled(boolean enabled){offlineLibraryEnabled=enabled;}
    private static String mime(String p){
        if(p.endsWith(".html"))return "text/html";
        if(p.endsWith(".css"))return "text/css";
        if(p.endsWith(".js")||p.endsWith(".mjs"))return "text/javascript";
        if(p.endsWith(".json"))return "application/json";
        if(p.endsWith(".svg"))return "image/svg+xml";
        if(p.endsWith(".webp"))return "image/webp";
        if(p.endsWith(".png"))return "image/png";
        if(p.endsWith(".gif"))return "image/gif";
        if(p.endsWith(".jpg")||p.endsWith(".jpeg"))return "image/jpeg";
        return "application/octet-stream";
    }
    public WebResourceResponse intercept(String activeOrigin,Uri req,String method){
        boolean offline=OFFLINE_ORIGIN.equals(activeOrigin);
        if(!"GET".equalsIgnoreCase(method))return null;
        if(!ServerAddress.isAllowedNavigation(activeOrigin,req.toString()))
            return offline ? response("text/plain",403,"Network disabled in offline Slate") : null;
        // Restrict mappings to the exact protocol, host and port; not all sites.
        Uri active=Uri.parse(activeOrigin);
        if(!String.valueOf(active.getScheme()).equalsIgnoreCase(req.getScheme()) ||
           !String.valueOf(active.getAuthority()).equalsIgnoreCase(req.getAuthority()))
            return offline ? response("text/plain",403,"Network disabled in offline Slate") : null;
        String path=req.getPath();
        if(path==null||path.isEmpty()||"/".equals(path))path="/index.html";
        if(offline && path.startsWith("/api/"))return offlineApi(path,req);
        if(!paths.contains(path))
            return offline ? response("text/plain",404,"Not bundled on this device") : null;
        try {
            Map<String,String> headers=new HashMap<>();
            // Static files are permanently installed inside the APK; WebView may
            // additionally cache versioned JS/CSS/image bytes locally.
            headers.put("Cache-Control",path.endsWith(".html")?"no-cache":"public, max-age=86400");
            headers.put("X-WASP-Slate","bundled-slate0.4.30");
            return new WebResourceResponse(mime(path),path.endsWith(".html")||path.endsWith(".js")||path.endsWith(".mjs")||path.endsWith(".css")||path.endsWith(".json")?"UTF-8":null,
                200,"OK",headers,context.getAssets().open("web"+path));
        }catch(IOException e){return offline?response("text/plain",404,"Missing bundled asset"):null;}
    }
    public static WebResourceResponse blockUnregistered(){
        return response("text/plain",403,"Only your registered WASP servers can provide remote resources.");
    }
    private static WebResourceResponse response(String mime,int status,String body){
        Map<String,String> h=new HashMap<>();h.put("Cache-Control","no-store");
        h.put("X-WASP-Slate","offline-local-response");
        return new WebResourceResponse(mime,"UTF-8",status,status==200?"OK":"Unavailable",h,
                new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8)));
    }
    // Local, empty, read-only responses: music, accounts and all real data stay
    // on the user's chosen server. No synthetic music, accounts or credentials.
    private WebResourceResponse offlineApi(String path,Uri request){
        if(offlineLibraryEnabled){
            if(path.equals("/api/tracks"))return response("application/json",200,offlineMusic.waspTracks());
            if(path.equals("/api/playlists"))return response("application/json",200,offlineMusic.waspPlaylists());
            if(path.equals("/api/bio"))return response("application/json",200,offlineMusic.artistBiography(request.getQueryParameter("name")));
        }
        if("/api/site".equals(path))return response("application/json",200,
                "{\"name\":\"WASP\",\"ad\":{\"enabled\":false,\"html\":\"\",\"height\":340}}");
        if("/api/catalog-version".equals(path))return response("application/json",200,"{\"revision\":\"0\"}");
        if("/api/entity-reactions".equals(path))return response("application/json",200,
                "{\"artist\":{},\"album\":{},\"playlist\":{}}");
        if("/api/delists".equals(path))return response("application/json",200,"{\"rules\":[],\"searchable\":true}");
        if("/api/me".equals(path))return response("application/json",200,"{\"authenticated\":false}");
        if(path.equals("/api/tracks") || path.equals("/api/playlists") ||
           path.equals("/api/network/peers") || path.equals("/api/user-playlists") ||
           path.equals("/api/peer-catalogue") || path.equals("/api/peer-plays") ||
           path.equals("/api/user/peer-tracks") || path.equals("/api/recreated-album-tracks") ||
           path.equals("/api/track-reaction-counts") || path.equals("/api/genres") ||
           path.equals("/api/requests") || path.equals("/api/requests/history"))
            return response("application/json",200,"[]");
        // All other APIs are unavailable until a server is explicitly selected.
        return response("application/json",503,"{\"error\":\"Add a WASP server to use this feature.\"}");
    }
}
