# WASP Mobile Slate v0.4.1 — Update Version Indicator

**GitHub Release title:** `WASP Mobile Slate v0.4.1 — Update Version Indicator`

## New
- Added an **Installed version: vX.Y.Z** indicator directly below **Check for updates** in General settings. It uses Android's installed package version, not a string copied from the website or release notes.
- Added a status indicator beside the installed version: **Not checked**, **Checking…**, **Up to date**, **vX.Y.Z available**, or **Check failed**. This reflects the existing GitHub Releases update check, including automatic daily checks.
- The previous hard-coded Android version in the Server settings description was removed to avoid contradicting the actual installed version.
- Version increased from **0.4.0 (code 4)** to **0.4.1 (code 5)** for an actual version-upgrade test.

## Unchanged
- Built-in WASP v18.8.0c offline interface, multi-server and per-domain account settings, optional setup, backend-only song access, and updater download/verification/install logic.
- Android application ID `online.playy.waspslate` and signing requirements.
- WASP servers, Docker, Cloudflare and music data are not modified.

## Upgrade / publishing
1. Apply the small patch to `KNDPZ/WASP-mobile` on `main`. This version bump is intended to trigger the existing signed release workflow.
2. **First configure all four signing secrets** documented in `UPDATE_SETUP.md`; the workflow cannot publish a signed APK without them.
3. Verify GitHub Actions publishes **v0.4.1** with `WASP-Mobile-Slate.apk` and SHA-256 digest. A debug APK artifact alone does not appear in the in-app update feed.
4. A previously installed signed v0.4.0 with the **same signing certificate** can discover v0.4.1 and update in place. A debug-signed v0.4.0 cannot upgrade to a differently signed release; a one-time reinstall may be necessary.
5. The GitHub release repository must be publicly accessible for users' unauthenticated update checks; Android requires user confirmation to install.

## Validation
- Standalone Java tests, bundled asset checks, updater workflow contract test and source assertions for this indicator passed locally.
- Android APK build, live GitHub Release publication and actual device upgrade were **not** run here; verify with GitHub Actions and an Android phone.
