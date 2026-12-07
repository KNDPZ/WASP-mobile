# WASP Mobile Slate v0.4.1 — Test report

**Baseline:** User's last corrected v0.4.0 repository archive (successful debug CI build).

- 24 standalone Java URL/probe/version tests passed locally.
- Bundled WASP offline-shell asset assertions passed.
- Updater release-workflow contract assertions passed.
- New v0.4.1 source checks: installed version reads `PackageInfo.versionName`; displayed directly beneath the Check for updates button; asynchronous updater status change hooks are wired to General settings; current code/name increase to 5 / 0.4.1.
- Android SDK is unavailable in this environment; the actual APK compilation and device UI have **not** been run here.

**Device acceptance:** Open General settings, check that `Installed version: v0.4.1` appears beneath Check for updates; tap the button and verify the right-hand status changes appropriately. If the GitHub Release is public and newer, expect an update prompt. Test the signature-matching in-place upgrade on a separate 0.4.0 signed installation.
