# WASP v0.4.10 — Floating Controls & Playing Indicator Polish

## What's new
- **Centered floating header actions:** the Up Next, Add to playlist and Close buttons use a shared, vertically aligned action group.
- **Floating Up Next:** a new button beside Add to playlist opens the existing Now Playing screen with the current real queue expanded and scrolled into view. This does not create another queue or audio engine.
- **Cleaner floating playback row:** removed Download song *only from the floating control*. The Download button remains available on the full Playing screen for locally stored encrypted music.
- **Radio icon:** updated the floating radio and full Playing radio action to use the supplied radio artwork, tinted by the existing WASP theme, with the bundled radio SVG fallback.
- **Animated Playing tab:** the user's supplied `vinyl.gif` is shown while audio is actively playing. When audio is paused, ended or empty, the original Playing SVG icon appears instead.
- All existing WASP theme colors and six-button navigation remain unchanged.

## Compatibility
- App name: **WASP**; package: `online.playy.waspslate` (unchanged).
- `versionName 0.4.10`; `versionCode 15`.
- GitHub release APK filename remains `WASP-Mobile-Slate.apk`, preserving the current signed update process.
- Bundled WASP player, offline music library, radio engine, song downloading, artist details, and Android MediaSession are retained.
- No WASP server or webapp source changes are required.

## Testing / deployment
- Local standalone Java and source-regression checks passed. JavaScript syntax and bundled animation verification passed.
- GitHub Actions must still compile and sign the Android release; device checks should confirm artwork positioning, floating Up Next scroll, and playback-sensitive animation.
- If an old debug APK was installed with a different signing certificate, Android cannot install the permanent signed release in place.

**GitHub Release title:** `WASP v0.4.10 — Floating Controls & Playing Indicator Polish`
