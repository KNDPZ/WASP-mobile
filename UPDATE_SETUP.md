# WASP Android updates — v0.4.6

The Android app uses GitHub Releases at https://github.com/KNDPZ/WASP-mobile/releases/latest and expects a published release containing the APK asset named `WASP-Mobile-Slate.apk` plus its SHA-256 checksum metadata. Keep the repository public if the app is meant to check updates without an authenticated GitHub session.

## Publishing v0.4.6
1. Apply and push the v0.4.6 source using `DEPLOY_POWERSHELL.md`.
2. Confirm the new debug and signed-release Actions runs pass, including `tests/check_mobile_navigation.py`.
3. If the signed release did not start automatically, run **Publish signed WASP Slate update** on the newest `main` commit, not a rerun on an older commit.
4. Verify GitHub Releases shows a published `v0.4.6` with `WASP-Mobile-Slate.apk` and checksum. A draft release is not visible to the installed app.
5. On the phone, use **General settings → Check for updates** and confirm installation with Android's installer.

## Compatibility
- `versionName '0.4.6'` and `versionCode 11`; numerical tags remain supported by all recent WASP versions.
- Package ID remains `online.playy.waspslate`; keep the same permanent signing key and all four existing signing secrets.
- v0.4.6 changes only Android UI assets and native Back handling; no WASP server upgrade needed.
- New mobile UI does not download songs via the disabled Download button in Playing; this is intentional.
- Android's MediaSession controls and APK installer cleanup remain from v0.4.5, subject to actual OS-device behavior.

## If signing fails on GitHub Actions
Check the first failed step, not only the final exit code. HTTP 429 from Maven Central means dependency requests were rate-limited; rerun a failed job later, keeping the same code. Errors in Java compilation, tests, app signing or package validation require a code fix instead.
