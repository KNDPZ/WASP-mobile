# WASP v0.4.26 — Instant Download Feedback & Crash-Safe Queue

**Release title:** `WASP v0.4.26 — Instant Download Feedback & Crash-Safe Queue`

## New
- Immediate, animated `loading.gif` acknowledgment on **track**, **playlist** and **artist** download buttons, following WASP's existing dark/lime theme. Playlist button shows **Requesting......** while preparation runs.
- Prevent repeated download taps while requests are being prepared; normal download progress takes over afterward.
- Persist queue state in an app-private atomic JSON checkpoint after each saved song and on pause/continue/cancel.
- On relaunch after an app exit or crash, jobs that were downloading or queued return **Paused**, not automatically downloading. User chooses **Continue** from Settings → Downloading.
- Restore each job's original track list, source server, saved-song count and next remaining track, so already-stored music is reused.
- General Settings shows the number of paused jobs even after a relaunch.
- Intentional Clear app data / Clear downloaded tracks clears the corresponding queue journal rather than restoring orphan jobs.

## Unchanged
- Player, themes, radio, playlists, encrypted audio format and shared-song ownership rules.
- GitHub updater, signed application identity, and Cloudflare telemetry.
- The supplied `loading.gif` is bundled as-is, not reconstructed.

## Compatibility and limits
- Android app version **0.4.26**; `versionCode 31`, application ID `online.playy.waspslate`.
- Update in place using the existing signing key; do not uninstall, clear app data, or erase downloaded files.
- **Important:** Jobs created under v0.4.25 or earlier were never saved to disk. Installing v0.4.26 cannot bring those already-lost job records back. Any songs they already downloaded remain available and will be reused when re-queued. New jobs created under v0.4.26 are recoverable.
- A file being transferred when the process dies may restart from the beginning on Continue; completed files are reused. Signed URLs or server sessions that expire while the app is closed may require a new request.
- This is queue restoration, **not** automatic unattended background downloading; the user taps Continue after relaunch.

## Test results
Local Java queue/JVM crash-recreation fixture, existing source regressions, and JS syntax checks passed. The signed APK build and a physical-phone force-stop/reboot test require GitHub Actions/device verification.

**GitHub release description:**
Adds instant WASP-themed loading animations for all Android download controls and preserves in-progress/paused download queues across app closure or crashes. Restored jobs wait paused for the user to continue, reuse already-downloaded tracks, and do not interrupt media playback. In-place signed upgrade; no server or database changes.
