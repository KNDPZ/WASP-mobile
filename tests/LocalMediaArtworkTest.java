package online.playy.waspslate;

public final class LocalMediaArtworkTest {
    private static int count=0;
    private static void equal(String expected,String actual){
        if(expected==null ? actual!=null : !expected.equals(actual))
            throw new AssertionError("expected "+expected+", got "+actual);
        count++;
    }
    public static void main(String[] args){
        String base="https://appassets.androidplatform.net";
        String id="1c2411a6-bf6c-42e6-a0cd-30fb8caa0002";
        String uri=base+"/__wasp_local/cover/"+id;
        equal(id,LocalMediaArtwork.localCoverId(uri,base));
        equal(null,LocalMediaArtwork.localCoverId(uri,"https://s1.playy.online"));
        equal(null,LocalMediaArtwork.localCoverId("https://s1.playy.online/__wasp_local/cover/"+id,base));
        equal(null,LocalMediaArtwork.localCoverId(base+"/__wasp_local/audio/"+id,base));
        equal(null,LocalMediaArtwork.localCoverId(uri+"?file=anything",base));
        equal(null,LocalMediaArtwork.localCoverId(uri+"#fragment",base));
        equal(null,LocalMediaArtwork.localCoverId(base+"/__wasp_local/cover/../../secret",base));
        equal(null,LocalMediaArtwork.localCoverId(base+"/__wasp_local/cover/"+id+"/more",base));
        equal(null,LocalMediaArtwork.localCoverId("http://appassets.androidplatform.net/__wasp_local/cover/"+id,base));
        equal(null,LocalMediaArtwork.localCoverId(base+":443/__wasp_local/cover/"+id,base));
        equal(null,LocalMediaArtwork.localCoverId("https://appassets.androidplatform.net.evil.test/__wasp_local/cover/"+id,base));
        equal(null,LocalMediaArtwork.localCoverId(base+"/__wasp_local/cover/%2e%2e",base));
        System.out.println("PASS: "+count+" local media-artwork routing checks");
    }
}
