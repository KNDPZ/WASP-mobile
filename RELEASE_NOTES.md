# WASP v0.4.11 — Full Mobile Playback Queue

## What's new
- **Up Next now shows the complete queue on Android:** previously played tracks, the current song, and all upcoming songs in their original positions.
- **Current track indicator:** the song playing is highlighted with the existing WASP lime-green accent. Earlier entries are subtly dimmed; later entries remain readable.
- **No queue rotation:** advancing to another song changes the highlighted position, not the track list order. You can scroll back through earlier entries or forward to upcoming music.
- **Scroll-to-current on opening:** the queue initially centers near the active track, with earlier songs visible above it where possible. Manually scrolling the list does not interrupt playback.
- **Correct repeated track slots:** when a song ID occurs more than once in a queue, next/previous and list selection use its actual queue position.
- Retains the same six-button navigation, floating player, offline library, vinyl animation, media controls and original WASP theme.

## Compatibility
- App name: WASP; package ID: `online.playy.waspslate` (unchanged).
- Android version: **0.4.11**, version code **16**.
- Signed APK asset remains `WASP-Mobile-Slate.apk` with the existing permanent signing keys.
- All changes are inside the Android-bundled frontend. **No main WASP webapp, Docker, Worker, D1 schema or server update is needed.**

## Testing and installation
- 30 standalone Java assertions and prior source checks passed.
- Browser interaction test passed using a 10-track queue: verifies previous/current/upcoming rows, stable order when changing tracks and selecting historical rows.
- GitHub Actions still needs to build and sign the APK. Physical phone playback testing is still recommended.
- After publication, use **WASP → Settings → Check for updates**, or the latest GitHub signed APK.

**GitHub Release title:** `WASP v0.4.11 — Full Mobile Queue & Playback History`
