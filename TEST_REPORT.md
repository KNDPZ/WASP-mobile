# WASP v0.4.16 — Validation report

## Local checks completed
- 39 standalone Java tests passed: server/address, HTTP probe, version-order and AES-GCM record codec.
- 16 Python source/regression checks passed, including the executable JVM download-queue harness.
- JavaScript syntax checks passed for the current bundled mobile scripts.
- Both GitHub Actions workflows include the new v0.4.16 regression check.

## Device verification still required
- Signed APK compilation and signing through GitHub Actions (Android SDK unavailable locally).
- Installation over a previously signed WASP v0.4.15 APK and device-level visual verification.
- Existing encrypted downloads and local music remain unchanged by this maintenance release.
