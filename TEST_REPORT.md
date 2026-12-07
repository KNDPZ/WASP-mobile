# WASP Android v0.4.8 — Verification report

## Local checks

- Java URL, HTTP probe and version ordering tests: **30 passed**.
- Offline bundled-shell, application identity, updater workflow, media-session and APK cleanup checks: **passed**.
- Six-button mobile navigation, Now Playing, WASP theme and encrypted download checks: **passed**.
- **New v0.4.8 unified-source tests**: same WASP HTML shell in both modes, offline catalogue adapter, source dropdown, local selection persistence, downloaded-song management, cached biography, downloaded playlists and network blocking: **passed**.
- Offline catalogue/API adapter and encrypted store: **Java compilation against lightweight Android API stubs passed**. This is a source-level compile check, not a full Android Gradle build.
- Bundled JavaScript syntax checks: **passed**.

## Not verified yet

- A real signed Android APK compile on GitHub Actions.
- Android/WebView local media seeking and audio decoding, album-art rendering and artist bios on a physical device in airplane mode.
- Switching between an online server and Offline mode on a physical device, including queue continuity and notification/lock-screen controls.
- UI parity across all Android display sizes, because local browser preview was blocked by the environment's network policy.

## Recommended device acceptance test

1. In v0.4.7, download a track and a playlist from an authorized WASP server.
2. Install the v0.4.8 signed APK without uninstalling the existing app.
3. Disable Wi-Fi and mobile data; select **Server → Offline mode** and check the original WASP Home/Playing/Playlists/Artists UI loads with your local recordings.
4. Open a downloaded song, seek, pause/play, and open its cached artist biography.
5. Use **Playlists → Downloaded playlists** and open the downloaded playlist using the standard WASP detail page.
6. Re-enable networking; select a registered server from the **same selector**.
7. Open **General settings → Downloaded songs** and verify the management list opens without switching your active source.

Source package only; no live update, APK signing, or server deployment has occurred in this local environment.
