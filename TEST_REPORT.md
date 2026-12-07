# WASP Mobile Slate v0.3.0 — Test report

## Source checks executed locally

- `./tests/run-tests.sh`: 15 URL/security checks; 3 HTTP probe integration tests; **6 semantic release-version tests** — passed.
- `python3 tests/check_offline_shell.py`: source/bundled frontend/multi-server/settings assertions — passed.
- `python3 tests/check_updater.py`: app version, updater wiring, SHA-256 validation, FileProvider handoff, matching app package checks, repository origin checks, stable signing inputs and release publishing workflow — passed.
- `node --check app/src/main/assets/web/app.js` and `node --check app/src/main/assets/web/slate.js` — passed.

## Not tested or verified here

- Android compilation and runtime (Android SDK unavailable in this environment).
- GitHub CI secret injection, signed APK build or publishing a public GitHub Release.
- Public GitHub Release availability or release asset digest returned by the user's repository.
- Android installer confirmation, permission screen, signature/key consistency or actual in-place upgrade.
- On-device state preservation, long-running download interruption, live WASP authentication/audio streaming.

## Device test checklist

1. Set up stable signing key and GitHub Action secrets per `UPDATE_SETUP.md`.
2. Publish signed `v0.3.0` release and install on an Android phone.
3. Check General → Check for updates. With v0.3.0 latest, should say up to date.
4. Publish signed `v0.4.0` with higher `versionCode` and same key.
5. Trigger check; verify prompt, version and release notes, progress, hash check, install-source permission and system installer prompt.
6. Accept install; confirm app version updates, saved server list/account context remains and WASP still plays.
7. Test offline check and malformed/unverified release; app must remain installed and functional.
8. Verify different signed APK is rejected by Android rather than replacing app.
9. Verify that GitHub repo/private release without public access produces a clear error (no hidden PAT in APK).
