# WASP v0.4.27 — Offline Artwork in Downloaded Songs

**Release title:** WASP v0.4.27 — Offline Artwork in Downloaded Songs

## What's new
- **Songs:** local album/track artwork beside every downloaded song where cached.
- **Size:** show the same artwork while keeping size sorting unchanged.
- **Artists:** group by artist and show track artwork in song rows; no artist images.
- **Playlists:** show cached playlist art, with first downloaded song cover as fallback.
- Neutral icon placeholder for tracks/playlists without cached art.
- Background decode with 5 MiB bounded thumbnail memory cache, keeping scrolling and playback responsive.

## Compatibility & deployment
- Android v0.4.27 (`versionCode 32`, application ID `online.playy.waspslate`).
- In-place signed upgrade from v0.4.26 using the same signing key. Do not uninstall or clear app data.
- Existing offline audio encryption, downloaded catalog, playlist references, download queue, telemetry, and WASP web assets stay unchanged.
- No Cloudflare website or database migration required.
- Artwork is only displayed if already cached on the device; this release does not backfill missing artwork over the internet.

## Testing
- Static regression assertions and existing Python/JVM source checks run locally.
- Full signed Android APK build and physical-phone visuals require GitHub Actions/device verification.
