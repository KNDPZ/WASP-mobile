# WASP v0.4.10 — Signed update setup

Keep all four permanently configured `WASP_*` GitHub Actions signing secrets unchanged. The app package ID is still `online.playy.waspslate` and version code is 14.

After the source push, check **Build WASP debug APK** and **Publish signed WASP Slate update** in GitHub Actions. A successful published `v0.4.10` release with the signed `WASP-Mobile-Slate.apk` asset is required for the installed app to offer an update. If the signed workflow fails due to Maven HTTP 429, you can rerun its failed jobs, but do not publish a debug APK as a release.

The companion webapp patch is independent; deploying an Android APK does not deploy WASP to Cloudflare/Docker/EC2. Apply it to the existing webapp source and deploy through your normal environment-specific process.
