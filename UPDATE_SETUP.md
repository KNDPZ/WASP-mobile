# WASP v0.4.11 — Android update setup

This version preserves the same Android package ID (`online.playy.waspslate`), release APK filename (`WASP-Mobile-Slate.apk`), and permanent signing certificate setup. The new Android `versionCode` is **16** and `versionName` is **0.4.11**.

Keep the four signing secrets already configured in GitHub Actions. Push the source with the included `DEPLOY_POWERSHELL.md` instructions. The signed-release workflow should publish `v0.4.11`; verify it in GitHub Releases before using the in-app updater.

The queue-history change is **mobile-only**. Nothing needs to be uploaded to `KNDPZ/WASP` or deployed to a WASP server.
