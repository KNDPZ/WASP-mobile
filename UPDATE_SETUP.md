# WASP v0.4.19 — Install / upgrade

Save WASP-v0.4.19-source.zip under `D:\Project\WASP mobile 2\v.0.4.19`. Extract it, then run its `APPLY-TO-GITHUB.ps1 -SourceZip` script and review the Git diff before committing and pushing. GitHub Actions will test, sign, and publish the APK when the required signing secrets are configured.

Package `online.playy.waspslate`, versionName `0.4.19`, versionCode `24`. Keep the original signing keystore and package identity. Install in place over v0.4.18 (matching signature). Offline user playlists are local to this device; uninstalling or clearing app data can erase them.
