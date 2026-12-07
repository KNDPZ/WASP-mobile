package online.playy.waspslate;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Compare vX.Y.Z and vX.Y.Z[a-z] tags, without confusing 0.10 with 0.9.
 * A letter hotfix (v0.4.3a) is newer than its base version (v0.4.3),
 * but older than the next numeric patch (v0.4.4).
 */
public final class VersionOrder {
    private static final Pattern VERSION = Pattern.compile("v?([0-9]+)\\.([0-9]+)\\.([0-9]+)([a-z]?)");
    private VersionOrder() {}

    public static int compare(String a, String b) {
        int[] aa = parts(a), bb = parts(b);
        for (int i = 0; i < aa.length; i++) {
            if (aa[i] < bb[i]) return -1;
            if (aa[i] > bb[i]) return 1;
        }
        return 0;
    }

    private static int[] parts(String text) {
        if (text == null) throw new IllegalArgumentException("Invalid release version: null");
        Matcher m = VERSION.matcher(text);
        if (!m.matches()) throw new IllegalArgumentException("Invalid release version: " + text);
        String suffix = m.group(4);
        return new int[]{Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)),
                Integer.parseInt(m.group(3)), suffix.isEmpty() ? 0 : suffix.charAt(0) - 'a' + 1};
    }
}
