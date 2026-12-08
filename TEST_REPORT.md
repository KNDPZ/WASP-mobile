# WASP v0.4.17 — Validation report

## Local checks completed
- 39 standalone Java checks passed: server/address, HTTP probe, release version-order and executable AES-GCM encryption codec.
- 17 Android Python/JVM source regression checks passed, including the new lock-screen media/navigation and artwork route check.
- 12 JVM artwork-source security assertions passed (offline origin, allowed image path, malicious paths, alternate hosts and query strings).
- Browser interaction check passed on the bundled Android mobile Playing UI: opening Lyrics or Up Next from a simulated notification and exiting to Home/Playlists.
- JavaScript syntax checks passed.
- Signed-release workflow retains the prior fix for test-only commits and the optional deployment document.

## Verification still required
- GitHub Actions debug and permanently signed APK builds.
- On-phone lock-screen notification taps followed by repeated Home/Playlists/Menu navigation and Android Back.
- On-phone offline music with Wi-Fi/mobile data disabled: correct track cover on lock screen; blank fallback if a downloaded cover is missing.
- Signed update over installed v0.4.16 without clearing downloads.
