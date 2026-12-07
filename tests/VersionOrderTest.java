import online.playy.waspslate.VersionOrder;

public final class VersionOrderTest {
    public static void main(String[] args) {
        check(VersionOrder.compare("v0.3.0", "0.2.0") > 0);
        check(VersionOrder.compare("0.10.0", "0.9.99") > 0);
        check(VersionOrder.compare("v0.3.0", "v0.3.0") == 0);
        check(VersionOrder.compare("v0.2.9", "v0.3.0") < 0);
        check(VersionOrder.compare("v1.0.0", "v0.999.999") > 0);
        try { VersionOrder.compare("untrusted", "0.3.0"); throw new AssertionError("accepted malformed tag"); }
        catch (IllegalArgumentException expected) { }
        System.out.println("PASS: 6 release version-order tests");
    }
    private static void check(boolean assertion) { if (!assertion) throw new AssertionError(); }
}
