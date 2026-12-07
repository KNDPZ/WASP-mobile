package online.playy.waspslate;

/** Compare vX.Y.Z tags, without confusing 0.10 with 0.9. */
public final class VersionOrder {
    private VersionOrder() {}
    public static int compare(String a, String b) {
        int[] aa = parts(a), bb = parts(b);
        for (int i=0; i<3; i++) {
            if (aa[i] < bb[i]) return -1;
            if (aa[i] > bb[i]) return 1;
        }
        return 0;
    }
    private static int[] parts(String text) {
        if (text == null || !text.matches("v?[0-9]+\\.[0-9]+\\.[0-9]+"))
            throw new IllegalArgumentException("Invalid release version: " + text);
        String value = text.startsWith("v") ? text.substring(1) : text;
        String[] s = value.split("\\.");
        return new int[]{Integer.parseInt(s[0]), Integer.parseInt(s[1]), Integer.parseInt(s[2])};
    }
}
