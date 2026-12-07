# WASP Mobile Slate — In-app Updates (GitHub-distributed builds)

## What users experience

WASP Slate checks the `KNDPZ/WASP-mobile` public GitHub Releases feed **on launch, at most once per 24 hours**, and offers **General → Check for updates** for a manual check. If a newer stable `vX.Y.Z` GitHub Release includes the file **`WASP-Mobile-Slate.apk`**, the app shows version and release notes. After the user taps **Update now**, it downloads the APK *inside the app*, displays download percentage, verifies GitHub's published SHA-256 asset digest and APK package name/version, then opens Android's installation confirmation. No browser download, file manager or manual APK transfer is needed.

Android will still require the user's approval to install the replacement APK, and may ask once for permission to install apps from WASP Slate. Regular third-party apps cannot silently install updates. The downloaded APK replaces the existing app **in place** when the Android package ID and signing certificate match, retaining app data and configured servers.

This is an **APK updater**, not an update of remote WASP servers. The WASP UI is still bundled with each APK. For future UI-only updates without even an APK download, a separately designed signed frontend-asset updater would be required. This implementation does not quietly download executable code or unverified remote web assets.

## Prerequisites — IMPORTANT

- `https://github.com/KNDPZ/WASP-mobile` must be a **public** repository, or an update-only public repository with a matching `AppUpdater.RELEASES_API` must be selected in source *before publishing*. A private release cannot be queried anonymously by end users; **do not embed a GitHub PAT** in an APK.
- The APK distributed as a GitHub Release **must always be signed with the same private signing key** and retain `applicationId = online.playy.waspslate`. Never commit a JKS file, password, personal access token or any secret to GitHub.
- Bump `versionCode` by at least one and `versionName` to the new semantic version each release (`0.4.0`, etc.), before triggering the publish workflow. Tag must be `v` + versionName.
- Keep the release asset filename **exactly** `WASP-Mobile-Slate.apk`. The workflow uploads this name.
- GitHub's Release API must expose the SHA-256 digest for the APK asset. If it is absent, the app rejects the download rather than installing unverified bytes.
- The app checks the official app release source, independent of whichever private music server the user has selected.

## 1. Create a persistent release signing key (ONCE)

On your **Windows PC**, open PowerShell and run (with JDK `keytool` on your PATH):

```powershell
keytool -genkeypair -v -keystore "$env:USERPROFILE\wasp-slate-release.jks" -alias wasp-slate -keyalg RSA -keysize 3072 -validity 10000
```

Pick and record a strong password. Keep a secure, offline backup of **both the key and its passwords**. If this signing identity is lost, Android will not install new APKs over existing installations and users may need to uninstall/reinstall. Never share the keystore in chat.

Create a Base64 representation **on your own PC** and copy it to your clipboard:

```powershell
[Convert]::ToBase64String([System.IO.File]::ReadAllBytes("$env:USERPROFILE\wasp-slate-release.jks")) | Set-Clipboard
```

In GitHub: **WASP-mobile → Settings → Secrets and variables → Actions → New repository secret**, add:

| Secret | Value |
| --- | --- |
| `WASP_KEYSTORE_BASE64` | Base64 key copied above |
| `WASP_KEYSTORE_PASSWORD` | keystore password from `keytool` |
| `WASP_KEY_ALIAS` | `wasp-slate` |
| `WASP_KEY_PASSWORD` | key password (often same as keystore password, depending on how created) |

The workflow reconstructs the keystore **temporarily on the GitHub runner**, signs the release, and does not publish the keystore.

## 2. Publish first in-app-update-capable release (v0.4.0)

1. Upload this project's **extracted contents** to the `main` branch of `KNDPZ/WASP-mobile`. Confirm `.github/workflows/publish-signed-release.yml` is present.
2. On a push to `main`, the new workflow **automatically checks and publishes** `v0.4.0` if all signing secrets are configured. You can also visit **Actions → Publish signed WASP Slate update → Run workflow** and optionally enter `v0.4.0`.
3. The workflow validates that the tag matches `app/build.gradle`, runs project tests, compiles a **signed release APK** with the GitHub secrets, and publishes GitHub Release `v0.4.0` with asset `WASP-Mobile-Slate.apk`.
4. Install that **signed release APK** once on your phone. Use the GitHub Release's APK, not the debug artifact from the usual build job.
5. To test **the next update**, publish `v0.5.0` or newer with a higher `versionCode`, using the **same signing secrets**. On the existing v0.4.0 installation, open **General settings → Check for updates**. A v0.4.0 install cannot update to v0.4.0 again.
6. After users press **Update now** and accept the Android installer, their existing app is upgraded; configured servers and their app data should remain, because package/signature match. Validate on a real device before wider rollout.

### Existing v0.2.0 debug APK users — one-time transition

APK updates require matching signing certificates. A v0.2.0 debug APK compiled on a different GitHub runner almost certainly uses a **different debug signing key** from the new durable release key. Android will refuse in-place updating between them. You may have to remove the old debug build and install v0.4.0 signed release **once**, which clears that old app's local settings/session unless separately preserved. Starting with the stable release, later updates should no longer need manual downloading.

For comparison testing, keep the original `WASP-Android` app untouched; its application ID differs from `online.playy.waspslate`.

### If the APK updater reports an error

- **HTTP 404**: no public GitHub Release, private repo, wrong repo name or missing latest release.
- **No `WASP-Mobile-Slate.apk`**: publish the exact asset filename in the latest release.
- **Missing digest**: GitHub Release API has not supplied a SHA-256 asset digest. Publishing a real release via GitHub Actions normally provides one; do not bypass verification.
- **APK install blocked**: allow installing from WASP Slate in Android settings. Expect a final Android system confirmation.
- **App not installed / conflicting package**: signature mismatch or versionCode not incremented. Rebuild with the *original release key* and bump both versions; do not force bypass signature verification.
- **Private repo**: host the update releases in a separate public repository and point `AppUpdater.RELEASES_API` and its release URL allowlist at that public source in a new signed build. Never embed a PAT or admin credentials.

## Google Play publication

**Do not ship this GitHub self-updater in the Play Store version.** Google's policy prohibits Play-distributed apps from replacing themselves outside Google Play. Before submitting, remove the GitHub APK installation flow and `REQUEST_INSTALL_PACKAGES`, and use the official **Play In-App Updates** API, preferably flexible updates with progress. Users who installed from Google Play receive native updates through Google Play. The offline UI bundle and multi-server functionality can remain unchanged.

## Not verified here

The updater's source-level tests run without Android SDK. Its real APK compilation, FileProvider/installer handoff, signing continuity, and signed v0.4.0→v0.5.0 upgrade **require GitHub CI and a real Android device**. No GitHub Release has been published by this package and no automatic installation has occurred here.


## Automatic release on version bump (new in v0.4.0)

With all four GitHub signing secrets configured, push an incremented `versionCode` and `versionName` (e.g., 0.4.0) to `main`. The `Publish signed WASP Slate update` workflow now also triggers on app source/Gradle/release-notes changes. It skips if the release tag for that app version is already published; a separate **new version number is mandatory** for every installable update. Do not reissue new APK contents under an old tag. Publishing is skipped if signing secrets are missing; the independent debug build still runs.

The app still checks GitHub **Releases**, not Git commits, and cannot silently bypass Android's installation confirmation.
