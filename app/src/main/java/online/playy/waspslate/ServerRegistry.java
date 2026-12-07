package online.playy.waspslate;

import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.UUID;

/** Local list of server addresses and last-seen identity labels. No passwords or tokens here. */
public final class ServerRegistry {
    public static final class Entry {
        public String id, url, label;
        public String username = "", role = "";
        public long checkedAt;
        Entry(String id, String url, String label) { this.id=id; this.url=url; this.label=label; }
        JSONObject toJson() {
            JSONObject o=new JSONObject();
            try { o.put("id",id);o.put("url",url);o.put("label",label);
                o.put("username",username);o.put("role",role);o.put("checkedAt",checkedAt);
            } catch(Exception ignored) {} return o;
        }
    }
    private static final String KEY="wasp_slate_registry_v1";
    private final SharedPreferences prefs;
    private final ArrayList<Entry> entries=new ArrayList<>();
    public String mainId="", fallbackId="", activeId="";

    public ServerRegistry(SharedPreferences prefs) {
        this.prefs=prefs;
        try {
            JSONObject root=new JSONObject(prefs.getString(KEY,"{}"));
            mainId=root.optString("mainId","");fallbackId=root.optString("fallbackId","");
            JSONArray rows=root.optJSONArray("entries");
            if(rows!=null)for(int i=0;i<rows.length();i++){
                JSONObject s=rows.optJSONObject(i);if(s==null)continue;
                String url=ServerAddress.normalize(s.optString("url",""));
                if(findByUrl(url)!=null)continue;
                Entry e=new Entry(s.optString("id",UUID.randomUUID().toString()),url,s.optString("label",""));
                e.username=s.optString("username","");e.role=s.optString("role","");e.checkedAt=s.optLong("checkedAt",0);
                entries.add(e);
            }
        } catch (Exception ignored) { entries.clear(); mainId="";fallbackId=""; }
        fixRoles();
    }
    public ArrayList<Entry> all(){return new ArrayList<>(entries);}
    public boolean isEmpty(){return entries.isEmpty();}
    public Entry find(String id) {for(Entry e:entries)if(e.id.equals(id))return e;return null;}
    public Entry findByUrl(String url){for(Entry e:entries)if(e.url.equals(url))return e;return null;}
    public Entry main(){return find(mainId);}
    public Entry fallback(){return find(fallbackId);}
    public Entry active(){return find(activeId);}
    public String kind(Entry e){return e.id.equals(mainId)?"Main":e.id.equals(fallbackId)?"Fallback":"Additional";}
    public Entry add(String url,String label){
        String normalized=ServerAddress.normalize(url);
        if(findByUrl(normalized)!=null)throw new IllegalArgumentException("This server is already listed.");
        Entry e=new Entry(UUID.randomUUID().toString(),normalized,label.trim());entries.add(e);
        if(mainId.isEmpty())mainId=e.id;
        else if(fallbackId.isEmpty())fallbackId=e.id;
        if(activeId.isEmpty())activeId=mainId;
        save();return e;
    }
    public void edit(Entry e,String url,String label){
        String normalized=ServerAddress.normalize(url);
        Entry collision=findByUrl(normalized);
        if(collision!=null && collision!=e)throw new IllegalArgumentException("This server is already listed.");
        if(!e.url.equals(normalized)){e.username="";e.role="";e.checkedAt=0;}
        e.url=normalized;e.label=label.trim();save();
    }
    public void makeMain(Entry e){mainId=e.id;if(mainId.equals(fallbackId))fallbackId="";save();}
    public void makeFallback(Entry e){if(mainId.equals(e.id))throw new IllegalArgumentException("Main and fallback must be different.");fallbackId=e.id;save();}
    public void activate(Entry e){activeId=e.id;save();}
    public void remove(Entry e){entries.remove(e);fixRoles();save();}
    public void setProfile(Entry e,String username,String role){
        e.username=username==null?"":username;e.role=role==null?"":role;
        e.checkedAt=System.currentTimeMillis();save();
    }
    private void fixRoles(){
        if(find(mainId)==null)mainId=entries.isEmpty()?"":entries.get(0).id;
        if(find(fallbackId)==null || fallbackId.equals(mainId))fallbackId="";
        if(find(activeId)==null)activeId=mainId;
    }
    public void save(){
        JSONObject o=new JSONObject();JSONArray arr=new JSONArray();for(Entry e:entries)arr.put(e.toJson());
        try{o.put("entries",arr);o.put("mainId",mainId);o.put("fallbackId",fallbackId);}catch(Exception ignored){}
        prefs.edit().putString(KEY,o.toString()).apply();
    }
}
