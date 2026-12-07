# WASP for Android

**Your WASP music, your servers — online or offline, in one familiar player.**

[**Download the latest signed WASP APK**](https://github.com/KNDPZ/WASP-mobile/releases/latest/download/WASP-Mobile-Slate.apk) · [Releases and changelog](https://github.com/KNDPZ/WASP-mobile/releases)

WASP for Android ships with a bundled WASP player. Add your own server or explicitly choose a testing server. Download authorized music into encrypted app-local storage and use the same interface in Offline mode.

## v0.4.9 highlights

- **Floating track controls:** visible when the app opens with a current track. Dismissing hides them for the rest of the browsing session; after visiting **Playing** and leaving it, they reappear. The floating bar uses the existing player, not a second audio engine.
- **Instant song radio:** use the radio button in Now Playing, the floating bar, or the web player. It creates an ephemeral mix, starting with the currently playing song and selecting related available songs.
- **Inline album expansion:** selecting an album in the Artists discography or Albums grid inserts its track list immediately after the selected row of album cards. Select it again to collapse, or select another album to switch.
- **Album track playback fix:** tapping a song in expanded album details starts exactly that track with the release queue, rather than the artist's Popular queue.
- **Two opt-in testing server presets:** `https://wasp.playy.online` and `https://s1.playy.online`. The app recommends connecting your own server and asks before connecting to either test server.
- **Compact mobile navigation:** removes the extra space within the six-button bottom bar. Your phone's Android system navigation bar remains OS-controlled.

## Other features retained

Offline mode uses the same Home, Playing, Search, Artists, and Playlists UI as online mode. App-private AES-GCM encrypted downloads and cached artist details remain on-device. You can manage downloaded songs under **General settings**. Android MediaSession provides lock-screen/Quick Settings playback controls when supported by the device.

## Release and upgrade

- Android app: `online.playy.waspslate` (unchanged for updates)
- App display name: **WASP**
- Version: **0.4.9**, version code **14**
- Signed release asset name: `WASP-Mobile-Slate.apk` (unchanged)
- Minimum Android: 8.0
- Frontend baseline: WASP v18.8.0c, with Android adaptations

A matching standalone webapp patch for the album accordion and track-radio action is provided separately. Its known baseline is the supplied WASP v18.8.0c full-source archive; apply it to the **main WASP webapp** repo, not the Android repo. See `DEPLOY_POWERSHELL.md`.

Only stream or download recordings you are authorized to access. No music is bundled with this app.
