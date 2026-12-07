package online.playy.waspslate;

import android.content.Context;
import android.net.Uri;
import android.webkit.WebResourceResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Serve exact v18.8.0c frontend assets from the APK on the active server's origin.
 * APIs, images generated from media, uploads and audio are NOT intercepted and go
 * to that server through normal WebView same-origin networking and cookies.
 */
public final class StaticWaspAssets {
    private final Context context;
    private final Set<String> paths;
    public StaticWaspAssets(Context context){
        this.context=context.getApplicationContext();
        Set<String> found=new HashSet<>();
        try{
            String[] names=context.getAssets().list("web");
            if(names!=null)for(String name:names)if(!"nav-icons".equals(name))found.add("/"+name);
            String[] icons=context.getAssets().list("web/nav-icons");
            if(icons!=null)for(String icon:icons)found.add("/nav-icons/"+icon);
        }catch(IOException ignored){}
        paths=Collections.unmodifiableSet(found);
    }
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
        if(!"GET".equalsIgnoreCase(method) || !ServerAddress.isAllowedNavigation(activeOrigin,req.toString()))return null;
        // Restrict the asset mappings to this exact protocol, host, and port.
        Uri active=Uri.parse(activeOrigin);
        if(!String.valueOf(active.getScheme()).equalsIgnoreCase(req.getScheme()) ||
           !String.valueOf(active.getAuthority()).equalsIgnoreCase(req.getAuthority()))return null;
        String path=req.getPath();
        if(path==null||path.isEmpty()||"/".equals(path))path="/index.html";
        if(!paths.contains(path))return null;
        try {
            Map<String,String> headers=new HashMap<>();
            headers.put("Cache-Control","no-store");
            headers.put("X-WASP-Slate","bundled-v18.8.0c");
            return new WebResourceResponse(mime(path),path.endsWith(".html")||path.endsWith(".js")||path.endsWith(".mjs")||path.endsWith(".css")||path.endsWith(".json")?"UTF-8":null,
                200,"OK",headers,context.getAssets().open("web"+path.substring(0)));
        }catch(IOException e){return null;}
    }
}
