package online.playy.waspslate;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * v0.4.12: the fixed, seekable encrypted-block format for offline music.
 *
 * Each block remains [4-byte plaintext size][12-byte provider-generated IV]
 * [ciphertext][16-byte GCM authentication tag]. The block index and song UUID
 * are authenticated as AAD; this is the same on-disk format as v0.4.11.
 *
 * AndroidKeyStore rejects a caller-provided IV for GCM encryption under its
 * default randomized-encryption policy. Let the provider choose it and persist
 * the resulting IV. Decryption must still supply the stored IV.
 *
 * This utility deliberately depends only on Java crypto, so the exact codec
 * can also be exercised using a regular JVM in CI.
 */
final class OfflineGcmBlocks {
    static final int BLOCK = 262144;
    static final int IV_BYTES = 12;
    static final int TAG_BYTES = 16;
    static final int RECORD_OVERHEAD = 4 + IV_BYTES + TAG_BYTES;

    private OfflineGcmBlocks() {}

    static void write(RandomAccessFile output, SecretKey key, String uid, long index,
                      byte[] plain, int length) throws IOException, GeneralSecurityException {
        if (length < 1 || length > BLOCK || length > plain.length || index < 0) {
            throw new IllegalArgumentException("Invalid offline audio block");
        }
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        // IMPORTANT: no caller-supplied IV on ENCRYPT_MODE with AndroidKeyStore.
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] iv = cipher.getIV();
        if (iv == null || iv.length != IV_BYTES) {
            throw new GeneralSecurityException("Unexpected AES-GCM IV size");
        }
        cipher.updateAAD((uid + ":" + index).getBytes(StandardCharsets.UTF_8));
        byte[] encrypted = cipher.doFinal(plain, 0, length);
        if (encrypted.length != length + TAG_BYTES) {
            throw new GeneralSecurityException("Unexpected AES-GCM tag size");
        }
        output.writeInt(length);
        output.write(iv);
        output.write(encrypted);
    }

    static byte[] read(RandomAccessFile file, SecretKey key, String uid, long index)
            throws IOException, GeneralSecurityException {
        if (index < 0) throw new IOException("Invalid encrypted block index");
        file.seek(index * (BLOCK + RECORD_OVERHEAD));
        int length = file.readInt();
        if (length < 1 || length > BLOCK) throw new IOException("Invalid encrypted block size");
        byte[] iv = new byte[IV_BYTES];
        file.readFully(iv);
        byte[] encrypted = new byte[length + TAG_BYTES];
        file.readFully(encrypted);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
        cipher.updateAAD((uid + ":" + index).getBytes(StandardCharsets.UTF_8));
        return cipher.doFinal(encrypted);
    }
}
