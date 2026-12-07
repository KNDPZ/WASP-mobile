# WASP v0.4.6 — Deployment safeguards

This package is the complete independent WASP Android source, based on v0.4.5. The Android Studio reference application is **not** included.

Use the commands in `DEPLOY_POWERSHELL.md`. The apply script refuses to overwrite uncommitted Git changes. If it reports a dirty checkout, inspect those files and either commit or preserve their differences before proceeding. Do not run `git reset --hard` or remove your entire Git checkout.

The old bottom song-control DOM remains mounted but is hidden on the Android mobile screen. Playback and notification controls still operate through that single existing player. The new Playing screen is a view, not a separate media engine.
