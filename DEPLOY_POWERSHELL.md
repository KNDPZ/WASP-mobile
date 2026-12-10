# WASP v0.4.22 — Windows PowerShell 5.1 deployment

Save `WASP-v0.4.22-source.zip` in `D:\Project\WASP mobile 2\v.0.4.22`.

```powershell
cd "D:\Project\WASP mobile 2\v.0.4.22"
$zip = "D:\Project\WASP mobile 2\v.0.4.22\WASP-v0.4.22-source.zip"
Expand-Archive -LiteralPath $zip -DestinationPath ".\source" -Force
powershell -ExecutionPolicy Bypass -File ".\source\APPLY-TO-GITHUB.ps1" -SourceZip $zip
cd "D:\Project\WASP mobile 2\WASP-mobile-repo"
git status --short
git add app .github/workflows tests README.md RELEASE_NOTES.md TEST_REPORT.md UPDATE_SETUP.md HOTFIX_INSTRUCTIONS.md
git diff --cached --check
git diff --cached --stat
git commit -m "fix(android): WASP v0.4.22 workers.dev installation telemetry ping"
git push origin main
```

The apply script stops if the Git checkout contains uncommitted changes other than the handled HOTFIX_INSTRUCTIONS.md case. Keep deployment-only instructions out of release tests (the file is not copied by the updater script).
