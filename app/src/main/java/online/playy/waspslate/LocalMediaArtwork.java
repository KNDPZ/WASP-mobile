package online.playy.waspslate;

import java.net.URI;

/** Strict route policy for album art used in Android's media notification. */
final class LocalMediaArtwork {
    private static final String OFFLINE_ORIGIN="https://appassets.androidplatform.net";
    private static final String PREFIX="/__wasp_local/cover/";
    private LocalMediaArtwork(){}
    static boolean isLocalOrigin(String origin){
        return OFFLINE_ORIGIN.equals(origin);
    }
    static String localCoverId(String url,String origin){
        if(!isLocalOrigin(origin)||url==null)return null;
        try{
            URI uri=new URI(url);
            if(!OFFLINE_ORIGIN.equals(uri.getScheme()+"://"+uri.getHost())||
                uri.getPort()!=-1||uri.getRawQuery()!=null||uri.getRawFragment()!=null||
                uri.getRawUserInfo()!=null)return null;
            String path=uri.getRawPath();
            if(path==null||!path.startsWith(PREFIX))return null;
            String id=path.substring(PREFIX.length());
            return id.matches("[a-f0-9-]{36}")?id:null;
        }catch(Exception ignored){return null;}
    }
}
