# WASP v0.4.12 — Android signed update setup

This release fixes the Android offline downloader's AES-GCM IV initialization. It does not change the hosted WASP webapp or music server.

- App display name: WASP
- Android package: `online.playy.waspslate` (unchanged)
- `versionName`: **0.4.12**
- `versionCode`: **17**
- Signed release APK name: `WASP-Mobile-Slate.apk` (unchanged)
- Keep the existing signing keystore and four GitHub Actions secrets unchanged.

Push this update to `KNDPZ/WASP-mobile` using `DEPLOY_POWERSHELL.md`. Watch the new debug and signed workflows. The signed release should publish tag `v0.4.12`; never use the debug APK for the in-app release updater.

After updating **without uninstalling**, retry a previously failing download. Verify download completes, switch to Offline mode with Wi-Fi and cellular data off, play and seek through the downloaded song, then restart the app and play it again. No new music upload or server migration is necessary.
