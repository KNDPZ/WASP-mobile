# WASP v0.4.9 — Verification

Local source checks:
- Existing WASP Android Java, offline shell, identity, updater, media, downloaded library, and mobile navigation checks.
- New v0.4.9 contract for floating control visibility and dismissal, instant radio hooks, inline album expansion, album-specific track queues, both optional server presets, and unique control IDs.
- JavaScript syntax checks for shared app.js and slate-mobile.js.
- Companion webapp patch tested with `git apply --check` against the supplied v18.8.0c archive.

Not verified here: built signed Android APK, physical device rendering, notification behavior, live server playback, and complete end-to-end instant-radio suggestions. GitHub Actions and device testing are still required.
