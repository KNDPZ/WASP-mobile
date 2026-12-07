# WASP v0.4.8 — Deployment note

If the PowerShell apply script reports that only `HOTFIX_INSTRUCTIONS.md` has local changes, it backs that file up to the v0.4.8 archive automatically before applying the new source. It stops for all other modified or untracked working files.

See `DEPLOY_POWERSHELL.md` for the exact `cd`, extraction, review, commit and push commands. Do not delete the Git checkout or hard-reset it to work around dirty-file warnings.
