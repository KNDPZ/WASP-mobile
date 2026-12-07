# WASP Mobile Slate v0.4.0 — Release workflow sync hotfix

## Fix for GitHub Actions

GitHub Actions fails at `python3 tests/check_updater.py`, asserting it cannot find `push:` or `steps.release.outputs.publish` in `.github/workflows/publish-signed-release.yml`.
The release-automation source ZIP contains both. The error indicates the repository likely contains a mixture of old and new files.

Replace these two files TOGETHER on the `main` branch, preserving paths:

- `.github/workflows/publish-signed-release.yml`
- `tests/check_updater.py`

The updated test gives a clear error message if these files are ever mismatched again.

Then open GitHub Actions > Build WASP Mobile Slate debug APK. A push to main runs the debug workflow automatically if its triggers remain configured.

This hotfix does NOT generate or sign an APK and does NOT change the app version. Signing secrets still must be configured to publish release APKs. Keep signing credentials out of Git.
