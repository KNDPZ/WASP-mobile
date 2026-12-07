# WASP Mobile Slate v0.4.1 — draft-release 404 recovery

The 404 occurs because the workflow queries a draft via `/releases/tags/v0.4.1`, an endpoint that returns **published** releases. It leaves the signed release as a draft. This patch queries authenticated release listings and verifies assets using the numeric release ID.

## Apply safely

Replace exactly these two files in `KNDPZ/WASP-mobile` on `main`, keeping their folder paths:

1. `.github/workflows/publish-signed-release.yml`
2. `tests/check_updater.py`

Do not delete the v0.4.1 draft, regenerate your signing key, upload APKs by hand, or change application version numbers. Do not upload this patch as a nested folder.

After committing both files, open **Actions → Publish signed WASP Slate update → Run workflow** on `main`. The workflow detects the existing v0.4.1 draft, downloads its two assets, verifies GitHub's SHA-256 digest and checksum, the APK version/package and the signing certificate against your configured permanent keystore. Only then does it publish the existing draft by release ID. If verification fails the release remains unpublished; send the failing step log.

For new future versions the same workflow builds, signs, uploads and verifies the new draft before publishing. The app can detect only a published GitHub Release. A debug-signed installation may need a one-time replacement with a permanently signed APK.

This patch does not touch app code, secrets, the main WASP server, Android package version or UI.
