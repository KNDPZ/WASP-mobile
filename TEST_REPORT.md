# WASP v0.4.12 — Download Encryption Hotfix Test Report

## Source verified
- Patch is based on the last supplied v0.4.11 Android project; other playback and UI features are retained.
- Android Keystore key alias, AES-256-GCM, SHA-256 checksum, authenticated song/block AAD, and `.wasp` record format remain unchanged.
- Encryption no longer supplies an IV to `Cipher.init(ENCRYPT_MODE, key)`; the provider generates the IV and the record saves `Cipher.getIV()`.
- Decryption continues to pass the stored IV in `GCMParameterSpec`.

## Executable checks
- `bash tests/run-tests.sh`: server/address, HTTP probe, version comparator, plus 9 AES-GCM codec checks covering block roundtrips, random seek, IV uniqueness, authentication and v0.4.11 record compatibility.
- `python3 tests/check_keystore_iv.py`: verifies Android's download/read path uses the tested codec and rejects caller-supplied-IV regressions.
- Existing Python offline-library, UI, updater and media-source contract checks.

## Outstanding
- Android APK compilation, permanent signing, and end-to-end offline playback on the user's phone were not performed here; verify using GitHub Actions and the user's physical device.
- The JVM test exercises the crypto code with a standard Java AES key, not a hardware-backed Android Keystore key; a device test is still necessary.
