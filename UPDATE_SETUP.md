# WASP v0.4.26 — Upgrade and rollback notes

- Version name `0.4.26`; version code `31`. Sign with the existing permanent keystore.
- Install over the current app without uninstalling or clearing app data. Saved encrypted music and settings remain on the phone.
- New download requests immediately show the bundled animated GIF. Existing audio playback is not paused or stopped.
- Queue records made by v0.4.26 survive process death and resume only on user action.
- Jobs from older builds were never persisted and cannot be recovered retroactively; existing saved tracks remain available for deduplicated re-download requests.
- Full ZIP contains the complete app. Update-only ZIP is overlaid on a clean v0.4.25 checkout, preserving file paths.
- There are no D1 migrations, Cloudflare Worker changes, server changes or new permissions.
