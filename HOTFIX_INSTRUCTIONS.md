# WASP v0.4.9 — Source update

If `APPLY-TO-GITHUB.ps1` finds only `HOTFIX_INSTRUCTIONS.md` modified, it backs up that document in your v0.4.9 archive before restoring and applying the new source. Any other Git modifications cause it to stop instead of overwriting work.

Keep the Android app and webapp repositories separate. The companion webapp patch is based on public assets from WASP v18.8.0c; apply using `git apply --check` before any webapp push.
