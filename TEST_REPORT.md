# WASP Android v0.4.24 — Smart Offline Downloads Test Report

Source inspected: v0.4.23 hourly-presence full-source ZIP (preserved as the update baseline).

## Locally verified
- All 25 Python regression check scripts pass, including v0.4.24 static integration and simulated JavaScript bridge flows.
- The actual `OfflineDownloadQueue.java` compiles and runs in the JVM fixture. Playlist linking works with zero audio download jobs; queuing, progress, history, and cancellation remain checked.
- The actual `OfflineMusicStore.java` and `OfflineGcmBlocks.java` compile with Android/JSON API stubs and pass a fixture proving two downloaded playlists share one file, alternate source IDs resolve to one file, artist-saved content survives playlist removal, and exclusive playlist files can be reclaimed.
- `node --check` passes for the modified app.js and download-ui.js scripts.
- `tests/run-tests.sh` passes: server URL/HTTP tests, release version comparison, authenticated GCM encrypted block tests.

## Not yet verified
- Full Android Gradle APK build: the local runtime does not include the Android SDK. GitHub Actions must compile and sign the release.
- A physical-device test with an existing v0.4.23 offline library, native Android Keystore, current selected server, and live same-origin music streaming is required.

## Manual phone verification
1. Install the signed v0.4.24 APK over v0.4.23 (same signing key); do not uninstall/clear data.
2. Open a server playlist that contains a previously downloaded track; verify a partial indicator and that the download job fetches only missing tracks.
3. Create/download another playlist containing that same track; verify only one local encrypted recording and that both playlists play it in Offline mode.
4. Open an artist whose existing songs were downloaded through playlists; verify a local indicator and download only missing artist tracks.
5. Open a previously downloaded track in Playing; verify the download button is disabled and displays a check. Test Offline mode too.
6. Add a new track to that artist's live catalogue; verify the artist download button becomes available for the new track.
7. Remove a downloaded playlist containing a shared track; verify the remaining playlist and artist still play their retained encrypted recordings.
8. Verify ongoing music remains uninterrupted while starting downloads and switching between collection pages.
