# WASP v0.4.18 — Validation

- Existing 39 standalone Java checks and Android source regressions included.
- New offline personal playlist regression checks: separate on-device catalogue collection, authenticated local-only playlist mutation, no login requirement in offline mode, menu visibility, playlist edit/delete/reorder, share-protection and version metadata.
- JavaScript syntax and archive integrity checked.
- Note: Browser harness cannot execute the Android Keystore or actual JavaScriptInterface implementation on a real device. Build, signing and physical-device smoke tests are still required.
