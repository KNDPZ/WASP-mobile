# WASP v0.4.25 — Update notes

Only use this update over the v0.4.24 Android project. VersionCode: 30. Application ID: `online.playy.waspslate`.

The queue is still in-process; reopening after process death does not restore a paused task, but previously completed encrypted recordings are preserved and automatically reused when the download is started again. Confirmed cancellation removes only files that the current queue can prove were newly saved by that task and are not used elsewhere. An existing canceled job from the prior app run cannot be reconstructed without persistent job history.

Use `DEPLOY_POWERSHELL.md` for copy-ready Windows commands. No website changes are required.
