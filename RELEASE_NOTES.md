# WASP Mobile Slate v0.3.0 — In-app Updates & Signed Release Delivery

**Base:** WASP Mobile Slate v0.2.0, retaining the bundled WASP v18.8.0c frontend and independent Android package `online.playy.waspslate`.

## New features

- Automatically checks the official GitHub stable Releases feed for newer app versions when opened (at most once every 24 hours); works independently of the user's chosen WASP server.
- Adds **Mobile settings → General → App updates → Check for updates**.
- In-app **Update now** button with actual download progress, release notes, cancel option and an Android installation handoff, with no manual APK file download.
- Checks GitHub-provided SHA-256 asset digest, download size, package ID and version before passing the APK to Android's installer.
- Secure `FileProvider` URI, per-app APK installation permission prompt for sideloaded distribution, no credential/token storage for checking releases.
- New GitHub Actions **Publish signed WASP Slate update** workflow, signing from GitHub Actions secrets with a stable identity and publishing release asset `WASP-Mobile-Slate.apk`.
- Separate release key setup and verification guide, `UPDATE_SETUP.md`.

## Unchanged

- WASP v18.8.0c local offline frontend bundle, player and mobile menu.
- Multi-server Main/Fallback/Additional list, quick Server dropdown, independently managed WASP accounts and login/logout.
- All WASP backend APIs, streaming, live library, peer federation, Docker hosting and existing user repositories.

## Important upgrade requirements

- End users still have to approve Android's installation confirmation; silent system-level app installation is not supported for ordinary devices.
- The *APK downloads behind the scenes* to the app's protected cache. Users do not need a browser, file manager or manual APK download.
- The update repository must be publicly readable; this build targets `KNDPZ/WASP-mobile`.
- New releases must use a **stable, private release signing key** and increasing version codes. Earlier v0.2.0 debug APKs signed with ephemeral debug keys may require one-time uninstall/reinstall to transition.
- Publishing a signed release is a distinct GitHub Actions workflow from the existing debug build.
- This is an Android APK update feature, not a remote frontend-assets hot-update or a music-download feature.
- **Google Play distributed apps must instead use Play In-App Updates**; see `UPDATE_SETUP.md`.

## Tests

- Address/security and probe tests: 18 passed.
- Release version comparison tests: 6 passed.
- Static offline shell checks: passed.
- Static source updater/release-workflow checks: passed.
- Bundled WASP JavaScript syntax checks: passed.
- Android Gradle build, signed APK publishing, Android install flow and live device tests: **not run in this environment**.

## GitHub release

**Title:** `WASP Mobile Slate v0.3.0 — In-app Updates & Signed Release Delivery`

**Description:** Adds automatic GitHub Release update detection and a Settings update checker, in-app SHA-256-verified APK download with progress, and Android installer handoff. Includes a separately secured signed-release workflow so subsequent APK updates can be installed over an existing release without manually downloading files. Retains all Slate v0.2.0 multi-server, account and offline-shell functionality. Requires public update releases, stable signing credentials and an Android device acceptance test. Google Play builds must use Play In-App Updates instead of this sideload updater.
