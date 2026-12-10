# WASP v0.4.22 — GitHub Actions CI Hotfix

**Release title:** `WASP v0.4.22 — Share Latest APK Link (CI Hotfix)`

**What changed:** Updated `tests/check_slate_identity.py` to check the installed Android `versionName` and `versionCode` formats without hard-coding the previous v0.4.21 release. This fixes the failed `Verify WASP application identity` and `Run WASP project checks` steps shown in GitHub Actions.

**What did not change:** No Android code, interface, share button, telemetry, release signing, permissions, or package version changes. Remains v0.4.22 (`versionCode 27`). All existing Android playback, download, and personal music data behavior is preserved.

**Validation:** 22 Python check scripts passed; standalone JVM and URL-probe test suite passed. Full Android APK build and signed release are still to be verified by GitHub Actions.

**Deployment:** Extract this update-only ZIP into the root of `KNDPZ/WASP-mobile` and commit/push to `main`. Because the signed-release workflow watches `tests/**`, pushing the fix should rerun both workflows. The signed workflow should build and publish the already intended v0.4.22 release if it does not yet exist. Do not bump versionCode again just for this CI correction.
