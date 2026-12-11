# WASP Android v0.4.25 — Pause, Continue & Safe Cancellation

**Release title:** `WASP v0.4.25 — Pause, Continue & Safe Download Cancellation`

## Changes
- Changed the active download queue button from **Cancel download** to **Pause download**.
- A paused task shows two equal-width buttons: **Continue** on the left (lime) and **Cancel** on the right (dark).
- Previously canceled tasks still displayed in the current queue can be resumed directly with **Continue**, without browsing back to the artist or playlist page.
- Confirming **Cancel** removes recordings newly saved exclusively by that task; pre-existing downloads, songs belonging to other downloaded playlists, personal local playlists, and other active/finished job references are protected.
- Declining the confirmation keeps the download paused so it can continue.
- A paused or previously canceled task resumes from its next unsaved song, preserving completed encrypted tracks. An incomplete current track is retried from the beginning; completed songs aren't re-fetched.
- The **Clear finished jobs** action preserves paused and resumable canceled tasks.
- Updates the download queue bridge to treat legacy unconfirmed cancel requests as a reversible pause.
- Retains the v0.4.24 stable-ID/SHA-256 shared music storage and offline status indicators, hourly telemetry, and native share button.

## Compatibility
- `versionName 0.4.25`, `versionCode 30`, application ID `online.playy.waspslate`.
- Use the existing release signing key and install over the previous signed APK to preserve offline music.
- No Cloudflare website, D1, music server, storage-key, or offline index migration is required.
- Download jobs are managed in memory by the existing queue; a paused task will not survive a complete app process termination. Previously downloaded songs remain available, and a new download can reuse them.
- Cancellation cleanup cannot safely identify songs saved by tasks from an app version before this change, and will not guess-delete old downloads.
- In-progress encrypted files are not resumable from byte offset: the current interrupted song retries from byte zero.

## Validation
- Java queue harness covers pause, continue, canceled-task recovery, confirmed discard, playlist registration, and de-duplication.
- Java offline store harness covers shared playlist references and safe exclusive-track cleanup.
- Static regression tests validate the native button positions and confirmation flow.
- Actual signed APK compilation and physical-device testing remain to be verified by GitHub Actions and the phone.
