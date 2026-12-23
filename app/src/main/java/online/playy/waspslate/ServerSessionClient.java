package online.playy.waspslate;

import android.webkit.CookieManager;
import org.json.JSONObject;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** WASP's existing cookie sessions; credentials are never stored by the Android app. */
public final class ServerSessionClient {
    public static final class SessionResult {
        public boolean success, reachable, authenticated;
        public String username="",role="",message="";
    }
    private ServerSessionClient(){}
    private static String responseBody(HttpURLConnection c) throws Exception {
        InputStream stream=c.getResponseCode()>=400?c.getErrorStream():c.getInputStream();
        if(stream==null)return "";
        try(InputStream in=stream;ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buf=new byte[4096];int size,total=0;
            while((size=in.read(buf))!=-1 && total<65536){out.write(buf,0,Math.min(size,65536-total));total+=size;}
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }
    private static SessionResult request(String origin,String path,String method,JSONObject data) {
        SessionResult result=new SessionResult();HttpURLConnection c=null;
        try {
            // No redirects: cookies and credentials must never be forwarded to a different origin.
            c=(HttpURLConnection)new URL(origin+path.substring(1)).openConnection();
            c.setInstanceFollowRedirects(false);c.setConnectTimeout(7000);c.setReadTimeout(9000);
            c.setRequestMethod(method);c.setRequestProperty("Accept","application/json");
            c.setRequestProperty("User-Agent","WASP/0.4.30");
            String cookie=CookieManager.getInstance().getCookie(origin);
            if(cookie!=null && !cookie.isEmpty())c.setRequestProperty("Cookie",cookie);
            if(data!=null){c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json; charset=utf-8");
                byte[] json=data.toString().getBytes(StandardCharsets.UTF_8);
                try(OutputStream out=c.getOutputStream()){out.write(json);}
            } else if("POST".equals(method)) {c.setDoOutput(true);c.getOutputStream().close();}
            int status=c.getResponseCode();String body=responseBody(c);
            JSONObject j;try{j=new JSONObject(body);}catch(Exception ignored){j=new JSONObject();}
            result.reachable=true;result.success=status>=200&&status<300;
            if(result.success){
                // Accept only cookies directly returned by the requested endpoint and original host.
                for(Map.Entry<String,List<String>> hdr:c.getHeaderFields().entrySet()){
                    if(hdr.getKey()!=null && hdr.getKey().equalsIgnoreCase("Set-Cookie")){
                        for(String setCookie:hdr.getValue())CookieManager.getInstance().setCookie(origin,setCookie);
                    }
                }
                CookieManager.getInstance().flush();
                result.authenticated=j.optBoolean("authenticated",false) || ("/api/login".equals(path)&&result.success);
                result.username=j.optString("username","");result.role=j.optString("role",j.optBoolean("admin",false)?"admin":"");
                result.message="OK";
            }else result.message=j.optString("error","Server returned HTTP "+status);
        } catch(Exception e){result.message="Unable to contact server: "+e.getClass().getSimpleName();}
        finally{if(c!=null)c.disconnect();}
        return result;
    }
    public static SessionResult me(String origin){return request(origin,"/api/me","GET",null);}
    public static SessionResult login(String origin,String username,String password){
        JSONObject j=new JSONObject();
        try{j.put("id",username);j.put("password",password);}catch(Exception ignored){}
        return request(origin,"/api/login","POST",j);
    }
    public static SessionResult register(String origin,String username,String password,String confirm){
        JSONObject data=new JSONObject();
        try{data.put("username",username);data.put("password",password);data.put("confirm",confirm);}catch(Exception ignored){}
        return request(origin,"/api/register","POST",data);
    }
    public static SessionResult logout(String origin){return request(origin,"/api/logout","POST",null);}
    public static void forgetLocalSession(String origin){
        CookieManager.getInstance().setCookie(origin,"sid=; Path=/; Max-Age=0");
        CookieManager.getInstance().flush();
    }
}
