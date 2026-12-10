# WASP Android v0.4.24 — Offline Download Awareness & Shared Track Storage

**GitHub Release title:** `WASP v0.4.24 — Smart Offline Downloads & Shared Track Storage`

## Changes
- Shows **✓ Offline** on already-downloaded songs, artist catalogues, and playlists; partial artists/playlists show their local song counts.
- Disables a track download once its encrypted audio exists on the phone.
- Disables a playlist download once all songs are present **and that playlist is linked**; if every song is already saved from another collection, the action links them into the offline playlist without re-downloading any audio.
- Artist downloads only queue missing track IDs; already saved songs are reused regardless of which playlist or artist first saved them.
- Keeps artist credits for multi-artist recordings, and exposes them in Offline mode. On the artist page and playlist download, saved older songs can receive metadata-only artist credit updates, without downloading audio.
- Reuses an existing recording when a server changes its playback URL but preserves track identity. Different track IDs with **identical SHA-256 audio bytes** share one encrypted file and retain source aliases.
- Local playlists store shared audio references rather than copies. Deleting a downloaded playlist preserves recordings explicitly saved as tracks or via artists, as well as legacy recordings when ownership is unknown.
- Preserves the WASP lime/dark and light theme. No Cloudflare or database change.

## Compatibility / caveats
- `versionName 0.4.24`, `versionCode 29`, Android package `online.playy.waspslate`.
- Install over an existing app using the **same release signing key**. No data deletion, index migration, re-encryption or fresh installation required.
- Only existing saved encrypted files are recognized as already downloaded; incomplete or missing files remain downloadable.
- Bytewise duplicate IDs from different sources can be recognized only after fetching and hashing the new content once; no title-only guessing or potentially destructive audio substitution.
- Offline playlist membership is attached even if no network downloads were needed. No server-side playlist edits occur.
- Music playback, queue, encrypted file format, release telemetry (workers.dev), and updater have not been modified.
- Static source checks and the JVM queue harness were run; a signed APK build and physical-device UI/storage checks still require CI and a phone.
