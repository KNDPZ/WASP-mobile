# WASP v0.4.14 — AES-GCM Download Hotfix

This package fixes `Caller-provided IV not permitted` in the Android offline download flow. The change is isolated to Android's local encrypted-block handling and the accompanying tests; it does **not** modify the main WASP webapp.

Your signed Android app can update in place if the GitHub release is signed with the same permanent key as previous releases. **Do not uninstall WASP to fix this error**; doing so can delete local downloads and app preferences.

The included `APPLY-TO-GITHUB.ps1` helper refuses to overwrite uncommitted application changes and only automatically backs up/restores a modified `HOTFIX_INSTRUCTIONS.md` when that is the *sole* dirty file. See `DEPLOY_POWERSHELL.md` for complete copy-ready commands.
