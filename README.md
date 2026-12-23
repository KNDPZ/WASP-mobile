# WASP Mobile Slate v0.4.30 - Profiles & Seamless Listening

Adds social profiles, native session-safe login, user avatars, mobile diagnostics and featured slides while retaining the v0.4.29 phone improvements. See RELEASE_NOTES.md.

## WASP Mobile v0.4.29

One-push mobile update: server-synchronized Home marque, 12-month HIVE artist listening trend with offline cached snapshots, refresh of selected server, top pull-down menu gesture, and jump controls for downloaded songs/albums/artists/playlists. See `RELEASE_NOTES.md`.

## v0.4.27 — Downloaded Songs Artwork

- On **General settings → Downloaded songs**, display saved local track-cover thumbnails in **Songs**, **Size**, and individual song rows in **Artists** (no artist photos).
- **Playlists** shows its cached playlist cover when available, otherwise reuses the first downloaded song cover, then a neutral placeholder.
- Thumbnails are read only from app-private offline `.cover` files using bounded background decoding. No remote image request and no playback interruption.
- Existing encrypted songs, download queue, sorting, trash confirmations, and crash-recovery records are preserved.

## v0.4.26 — Instant download feedback and crash-safe queue

A tap on any Android track, playlist or artist Download button now **immediately** displays the user-provided transparent animated `loading.gif` and blocks duplicate taps while preparing song metadata. Playlist buttons show **Requesting......** alongside the spinner. When accepted, normal encrypted-download progress takes over; no audio-player action is triggered.

The download queue now saves job metadata and each completed-song checkpoint into an app-private, atomic queue journal. When the process exits, is killed, or crashes, queued/in-progress jobs return as **Paused** on next launch. Open **General settings → Downloading → Continue** to finish the remaining tracks. The same storage ID and shared-download protection are preserved. Do not uninstall or clear app data. In-memory-only jobs from v0.4.25 cannot be reconstructed retroactively; persistence starts with jobs created under v0.4.26.

## v0.4.25 — Pause, Continue, Confirmed Cancel

Download Queue now offers Pause on active jobs and side-by-side Continue / Cancel on paused or canceled jobs. Cancel opens a confirmation and safely removes only task-exclusive newly saved tracks, while preserving shared music. A canceled task can resume without revisiting the playlist page. See `RELEASE_NOTES.md`.

# WASP for Android

WASP's familiar dark-and-lime music interface for Android, with private encrypted offline music, a multi-server switcher, and playback controls. This is the independent WASP app, not the Android Studio example project.

**[Download the latest signed WASP APK](https://github.com/KNDPZ/WASP-mobile/releases/latest/download/WASP-Mobile-Slate.apk)** · [GitHub Releases](https://github.com/KNDPZ/WASP-mobile/releases)

## v0.4.24 — Smart Offline Download Reuse

Tracks, playlists and artists now show accurate downloaded/partial indicators in the Android player. Downloaded items are disabled; playlist downloads link existing encrypted recordings and fetch only missing songs. Artist downloads fetch only missing songs. Multi-artist and byte-identical alternate-ID recordings share one encrypted file, preserving older on-device music without changes to the file encryption format. See `RELEASE_NOTES.md`.

## v0.4.23 — Network-constrained hourly presence (2026-12-10)

An app-private installation UUID is reported on first successful launch, then reused in **best-effort hourly network-connected check-ins** with the current app version. A same-version check-in never increases registered installation count. The website's D1 now distinguishes lifetime installations, seen in last 24h/7d/30d, and adoption of the latest **reported** version. Java HTTP runs outside audio/UI threads; Android may defer background jobs for Doze/battery restrictions. Deploy Cloudflare migration 0002 and the updated Worker before installing this APK. See `RELEASE_NOTES.md`.

## v0.4.22 — App-initiated telemetry on workers.dev

The Android APK reports its **first successful app launch** and the **first launch after a higher `versionCode` APK is installed** to `https://playy.kirbydepaz1236834.workers.dev/api/wasp-android/telemetry`. The website never requests device data. Repeated ordinary launches, music playback, and browsing do not generate new reports. On failure/offline, it retries at the next launch; the Worker deduplicates by installation and version. No account name, device/hardware ID, or music activity is included. This build is the first instrumented version, so earlier historical installs cannot be recovered.

See `TELEMETRY_TEST.md` for the one-device verification procedure and D1 requirements. The app release update checker still uses GitHub Releases; that is unrelated to the telemetry destination.

## v0.4.20 — Personal offline playlist Play button

Personal playlists made on the phone now have a dedicated, always-visible lime Play button anchored inside their artwork in **My Playlists** and **Playlists → Downloaded playlists**. The button starts that playlist's own saved track order; server-downloaded playlists and online mode are untouched.

## v0.4.19 — Offline playlist interface fixes

Offline mode hides the online-only Public playlist setting and shows the lower-right Play button on personal playlist covers, in both My Playlists and Downloaded playlists. Online accounts and playlists are unchanged.

## v0.4.18 — Personal playlists in Offline mode

- Create a local playlist from one downloaded song without creating or signing into a WASP server account.
- Add already downloaded tracks from different saved servers to the same playlist.
- Open **My playlists** from the Offline mode menu to rename playlists, change song order, remove entries or delete a playlist without deleting encrypted audio.
- Display user-created playlists alongside downloaded server playlists under **Playlists → Downloaded playlists**.
- Hide server-only Private/Public playlist tabs and Spotify/Deezer import in Offline mode; online behavior stays unchanged.
- All edits are stored in the Android app-private offline music catalogue; no account, network request, or server migration is needed.

## v0.4.17

Lock-screen Lyrics and Up Next notifications now return to the regular mobile Playing page, and switching tabs dismisses their expanded panels. Offline tracks can show their locally cached album cover in Android's lock-screen media card. Download, playlist, and theme behavior from previous versions is preserved.

Read `RELEASE_NOTES.md` for compatibility information.

## Requirements & safety
Android 8.0+; connect a WASP server to stream and save music. Offline mode uses only already-downloaded encrypted files. Download music only when authorized. The installed APK contains the WASP interface, not a bundled music catalogue.

## Updates
Settings → App updates checks published signed GitHub Releases. Android confirms each APK installation. Permanent signing credentials and the Android package ID remain unchanged to support in-place updates.

## Release files
- `DEPLOY_POWERSHELL.md`: commands for GitHub checkout on Windows PowerShell 5.1.
- `TEST_REPORT.md`: local validations and remaining device tests.
- `UPDATE_SETUP.md`: update and signing prerequisites.


## v0.4.28 — Compact downloaded playlists

The native Downloaded songs → Playlists tab starts with playlist-only rows. Tapping a row expands its songs, while opening another collapses the previous selection. Playlist headers remain visually unchanged. Existing offline files and playlist sharing are unaffected.
