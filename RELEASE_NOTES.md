# WASP v0.4.6 — Mobile Navigation & Now Playing Overhaul

## What changed
- Replace the old, fixed **mobile song-control bar** with a six-button navigation bar: **Home**, **Playing**, **Recently Listened**, **Playlists**, **Menu**, and **Settings**.
- Home opens `/#home` and Recently Listened opens `/#listened`.
- Playlists opens `/#playlists`.
- Menu opens the existing WASP sidebar rather than creating a second menu.
- Settings opens the native Android General settings page.
- Playing opens a dedicated, scrollable **Now Playing** view inspired by the supplied references, with artwork, song and artist names, artist information, rating stars, album/year/genre/source metadata, seek bar, transport controls, and lyrics/queue panels.
- The cover **i** button fetches available artist biography data from the configured WASP server. No artist biography is fabricated when unavailable.
- The artist name links to the existing WASP artist page. The heart, playlist, shuffle, repeat, seek, play/pause, previous, and next actions use the *original* WASP audio/queue controls.
- The **download** icon is visible but intentionally disabled; downloading from the Now Playing screen is not implemented in this release.
- Lyrics preview loads automatically when a track is opened in Playing; tapping the lyrics row expands to a full reading pane when lyrics are available. The **Up Next** button opens the existing queue's forthcoming songs.
- Android Back first closes the Playing/lyrics/Up Next/artist information overlay before navigating away from the page.
- Full version bump to **0.4.6** (`versionCode 11`).

## Preserved
- Existing WASP web player, remote song streams, queue, reactions, playlists, and song position; changing mobile navigation sections does not create another audio element or stop the existing playback.
- Existing native Android MediaSession / lock-screen media playback controls from v0.4.5.
- Permanent app package ID `online.playy.waspslate`, signing compatibility, and release asset name `WASP-Mobile-Slate.apk` for existing in-app updates.
- Offline shell, Set up later, multiple servers, account management, Local storage manager, and post-install APK cleanup.
- No changes to the WASP server, Cloudflare D1, Docker, or external music-hosting infrastructure.

## Validation and compatibility
- Passed 30 standalone Java tests, offline-shell checks, updater checks, WASP identity checks, media-service checks, mobile navigation checks, and JavaScript syntax checks.
- An intercepted offline/browser preview confirmed six visible tabs, a Playing screen, navigation to `/#listened`, and no page JavaScript errors in the isolated preview. Real song streaming, native Android Back, device notification behavior, and signed APK installation still need testing on a phone.
- Android 8.0+; keep the current permanent signing key. This is an app/UI update only.

**GitHub Release title:** `WASP v0.4.6 — Mobile Navigation & Now Playing Overhaul`
