# Deploy WASP Android v0.4.16 (PowerShell 5.1)

Create the version archive `D:\Project\WASP mobile 2\v.0.4.16` and place `WASP-v0.4.16-source.zip` inside.

```powershell
cd "D:\Project\WASP mobile 2\v.0.4.16"
$zip = "D:\Project\WASP mobile 2\v.0.4.16\WASP-v0.4.16-source.zip"
Expand-Archive -LiteralPath $zip -DestinationPath ".\source" -Force
powershell -ExecutionPolicy Bypass -File ".\source\APPLY-TO-GITHUB.ps1" -SourceZip $zip
```

After the apply script succeeds, review and push:

```powershell
cd "D:\Project\WASP mobile 2\WASP-mobile-repo"
git status --short
git add app .github/workflows tests README.md RELEASE_NOTES.md TEST_REPORT.md UPDATE_SETUP.md HOTFIX_INSTRUCTIONS.md
git -c core.pager=cat diff --cached --stat
git -c core.pager=cat diff --cached --check
git commit -m "release: WASP v0.4.16 general settings polish"
git push origin main
```

The apply script refuses to overwrite uncommitted application source changes and safely backs up an isolated modified `HOTFIX_INSTRUCTIONS.md`.
