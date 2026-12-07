# WASP v0.4.4 — Validation

- Confirm Android version is **0.4.4**, version code **9**, and app ID `online.playy.waspslate`.
- Confirm the launcher name stays **WASP** and the GitHub update APK filename is unchanged.
- Confirm signed-release workflow rejects letter suffixes for future tags.
- Check version comparator order `0.4.3 < 0.4.3a < 0.4.4`.
- Run `bash tests/run-tests.sh`, `python tests/check_updater.py`, `python tests/check_offline_shell.py` and `python tests/check_slate_identity.py`.
- Verify GitHub Actions APK build, signing and actual phone installation after publication.
