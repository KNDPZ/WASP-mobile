# WASP v0.4.5 — Android Media Controls & Release Cleanup

## New in v0.4.5

- **Android media controls:** expose the existing WASP WebView player's title, artist, playback state, progress, artwork (from the configured server where available), and previous/play-pause/next commands via an Android MediaSession.
- **Lock-screen and Quick Settings:** provide a foreground media-playback notification so Android can show standard media controls when WASP is playing. Exact placement and styling depend on Android version and device.
- **Lyrics & Up Next:** provide optional actions from the playback notification. These produce **separate expandable preview notifications** from the active track and queue, rather than an unsupported custom dropdown in the system media card. A privacy option controls whether preview contents may show on the lock screen; permissions and device settings may limit display.
- **Automatic APK cleanup:** remove completed update installer APK files from the app's private cache after Android successfully installs that release. Never remove an APK that is still awaiting installer confirmation.
- **GitHub README:** refreshed homepage, feature overview, requirements, install guidance, and a prominent direct APK download link.

## Preserved

- Bundled WASP frontend, multi-server selector, server-specific accounts, offline setup, and local storage management.
- Android package ID `online.playy.waspslate`, release APK asset name `WASP-Mobile-Slate.apk`, and the existing permanent signing key for in-place updates.
- In-app SHA-256 verification and mandatory Android installation approval.

## Compatibility and limitations

- Android version `0.4.5`; `versionCode 10` (requires Android 8.0+).
- Media transport commands depend on the WebView player remaining alive. The foreground service helps playback remain visible, but Android device power management and background WebView behavior may still interrupt playback on some devices.
- Lyrics require the configured WASP server's lyrics endpoint. Large/full lyrics cannot be embedded as a system media-card dropdown; the optional expanded notification provides a text preview.
- The app has no rights to override device lock-screen notification privacy or show media information on a locked phone if the OS suppresses it.
- No server-side WASP, D1, Docker or web deployment changes are part of this release.

## Release verification

- Source-level Java checks, offline-shell checks, updater checks and media-service integration checks should pass.
- GitHub Actions must build and verify the signed APK, and actual lock-screen/Quick Settings behavior must be tested on a physical Android device.

**GitHub Release title:** `WASP v0.4.5 — Android Media Controls & Release Cleanup`
