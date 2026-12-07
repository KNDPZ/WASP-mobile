package online.playy.waspslate;

import java.io.File;
import java.io.RandomAccessFile;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** JVM integration tests of the exact codec used by Android's OfflineMusicStore. */
public final class OfflineGcmBlocksTest {
    private static int checks;
    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
        checks++;
    }
    private static void mustFail(Throwing task, String label) throws Exception {
        try { task.run(); } catch (java.security.GeneralSecurityException | java.io.IOException expected) {
            checks++; return;
        }
        throw new AssertionError(label);
    }
    private interface Throwing { void run() throws Exception; }

    private static SecretKey key() throws Exception {
        KeyGenerator g = KeyGenerator.getInstance("AES");
        g.init(256);
        return g.generateKey();
    }

    public static void main(String[] args) throws Exception {
        SecretKey key = key();
        String uid = "a1b2c3d4-aaaa-bbbb-cccc-123456789abc";
        byte[] a = new byte[OfflineGcmBlocks.BLOCK];
        byte[] b = new byte[OfflineGcmBlocks.BLOCK];
        byte[] c = new byte[777];
        new SecureRandom().nextBytes(a);
        System.arraycopy(a, 0, b, 0, a.length); // identical plaintext; IVs must differ
        new SecureRandom().nextBytes(c);
        File f = File.createTempFile("wasp-gcm-blocks-", ".bin");
        try (RandomAccessFile raf = new RandomAccessFile(f, "rw")) {
            OfflineGcmBlocks.write(raf, key, uid, 0, a, a.length);
            OfflineGcmBlocks.write(raf, key, uid, 1, b, b.length);
            OfflineGcmBlocks.write(raf, key, uid, 2, c, c.length);
            long expected = 2L * (a.length + OfflineGcmBlocks.RECORD_OVERHEAD)
                    + c.length + OfflineGcmBlocks.RECORD_OVERHEAD;
            check(raf.length() == expected, "on-disk record layout has not changed");

            raf.seek(4); byte[] iv0 = new byte[OfflineGcmBlocks.IV_BYTES]; raf.readFully(iv0);
            raf.seek(OfflineGcmBlocks.BLOCK + OfflineGcmBlocks.RECORD_OVERHEAD + 4);
            byte[] iv1 = new byte[OfflineGcmBlocks.IV_BYTES]; raf.readFully(iv1);
            check(!Arrays.equals(iv0, iv1), "separate provider-generated IVs");

            // Read last block first to validate random seek, then verify both full blocks.
            check(Arrays.equals(c, OfflineGcmBlocks.read(raf, key, uid, 2)), "random-seek last block");
            check(Arrays.equals(b, OfflineGcmBlocks.read(raf, key, uid, 1)), "second block");
            check(Arrays.equals(a, OfflineGcmBlocks.read(raf, key, uid, 0)), "first block");
            mustFail(() -> OfflineGcmBlocks.read(raf, key, uid + "x", 0), "AAD song ID protected");
            mustFail(() -> OfflineGcmBlocks.read(raf, key, "another-song", 2), "AAD other block protected");
            raf.seek(OfflineGcmBlocks.BLOCK + OfflineGcmBlocks.RECORD_OVERHEAD + 4
                    + OfflineGcmBlocks.IV_BYTES + 10);
            long tamperedAt = raf.getFilePointer();
            int original = raf.readUnsignedByte();
            raf.seek(tamperedAt); raf.writeByte(original ^ 0x10);
            mustFail(() -> OfflineGcmBlocks.read(raf, key, uid, 1), "tampered audio detected");
        } finally { f.delete(); }

        // Files written by the old implementation have the same layout and
        // must remain readable: decryption legitimately receives the saved IV.
        File legacy = File.createTempFile("wasp-gcm-v0411-", ".bin");
        try (RandomAccessFile raf = new RandomAccessFile(legacy, "rw")) {
            byte[] manualIv = new byte[OfflineGcmBlocks.IV_BYTES];
            new SecureRandom().nextBytes(manualIv);
            Cipher old = Cipher.getInstance("AES/GCM/NoPadding");
            old.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, manualIv));
            old.updateAAD((uid + ":0").getBytes(java.nio.charset.StandardCharsets.UTF_8));
            byte[] oldCiphertext = old.doFinal(c);
            raf.writeInt(c.length); raf.write(manualIv); raf.write(oldCiphertext);
            check(Arrays.equals(c, OfflineGcmBlocks.read(raf, key, uid, 0)), "v0.4.11 record compatibility");
        } finally { legacy.delete(); }
        System.out.println("PASS: " + checks + " AES-GCM codec checks (roundtrip, seek, IV, AAD, tamper, legacy)");
    }
}
