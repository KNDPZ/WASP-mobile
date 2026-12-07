# WASP v0.4.7 deployment safeguards

Use the PowerShell commands in `DEPLOY_POWERSHELL.md`.

- Always keep the downloaded ZIP in the version archive `D:\Project\WASP mobile 2\v.0.4.7`.
- The apply helper copies files to your Git-connected checkout, not the archive.
- Documentation-only conflicts in `HOTFIX_INSTRUCTIONS.md` are backed up before restoring that file. The helper still refuses to overwrite other dirty files.
- The app is WASP (`online.playy.waspslate`), not the reference Android Studio package (`online.playy.wasp`). Keep the same permanent signing key.
- Do not delete or hard-reset the working repository to work around a dirty checkout.
