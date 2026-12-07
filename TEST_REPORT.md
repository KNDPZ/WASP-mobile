# WASP Mobile Slate v0.4.3 — Test report

## Reviewed changes
- Added **Local storage** section to native General settings.
- Added native **Manage** storage page.
- Added storage reporting for app data, cache, and downloaded tracks.
- Added clear actions for each storage area.
- Updated download destination to an app-managed tracks folder.
- Bumped version to **0.4.3** / **7**.

## Static checks performed
- Verified `app/build.gradle` app ID remains `online.playy.waspslate`.
- Verified version is `0.4.3`.
- Verified bundled WASP shell asset references were updated to the new Slate version marker.
- Verified `tests/check_slate_identity.py` references the new Slate asset version string.

## Notes
- This environment did not run a full Android Gradle build or a device install.
- Final APK validation should still happen in GitHub Actions and on a real Android device.
