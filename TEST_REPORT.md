# WASP v0.4.5 — Validation report

## Source changes
- Native Android MediaSession foreground service + MediaStyle notification wired to WASP WebView playback.
- Play, pause, previous, next, seek, current track and optional cover art relay.
- Lyrics and Up Next actions show separate expandable preview notifications; the Android 13+ notification permission and lock-screen privacy still apply.
- `ACTION_MY_PACKAGE_REPLACED` receiver removes verified update APKs only after installation succeeds; cache is checked again on launch.
- New GitHub README with a direct latest release APK link.

## Checks run locally
- `python tests/check_slate_identity.py`: PASS
- `python tests/check_updater.py`: PASS
- `python tests/check_offline_shell.py`: PASS (55 bundled paths)
- `python tests/check_media_controls.py`: PASS
- `bash tests/run-tests.sh`: PASS (30 standalone Java checks)
- `node --input-type=module --check < app/src/main/assets/web/app.js`: PASS

**Not tested in this environment:** full Android/Gradle compilation, actual signing in GitHub Actions, device media notifications and long-duration screen-off playback. The repository CI must build the APK; physical Android tests must confirm playback and notification behavior.
