param(
    [Parameter(Mandatory=$true)][string]$SourceZip,
    [string]$Workspace = 'D:\Project\WASP mobile 2',
    [string]$RepoUrl = 'https://github.com/KNDPZ/WASP-mobile.git'
)
$ErrorActionPreference = 'Stop'
$workspace = [IO.Path]::GetFullPath($Workspace)
$repo = Join-Path $workspace 'WASP-mobile-repo'
$staging = Join-Path $workspace 'WASP-v0.4.26-staging'
if (!(Test-Path -LiteralPath $SourceZip)) { throw "Source ZIP not found: $SourceZip" }
New-Item -ItemType Directory -Force -Path $workspace | Out-Null
if (!(Test-Path (Join-Path $repo '.git'))) {
    if (Test-Path $repo) { throw "Folder exists but is not a Git checkout: $repo" }
    git clone $RepoUrl $repo
    if ($LASTEXITCODE -ne 0) { throw 'git clone failed' }
}
$dirty = @(git -C $repo status --porcelain)
if ($LASTEXITCODE -ne 0) { throw 'git status failed' }
if ($dirty.Count -gt 0) {
    $names = @($dirty | ForEach-Object { $_.Substring(3).Trim() })
    # Preserve, then restore only the previous hotfix instructions. Never
    # discard changes to source code, workflows, tests or other documents.
    if ($names.Count -eq 1 -and $names[0] -eq 'HOTFIX_INSTRUCTIONS.md') {
        $archive = Split-Path -Parent $SourceZip
        $backup = Join-Path $archive ('HOTFIX_INSTRUCTIONS.backup.' + (Get-Date -Format 'yyyyMMdd-HHmmss') + '.md')
        Copy-Item -LiteralPath (Join-Path $repo 'HOTFIX_INSTRUCTIONS.md') -Destination $backup
        git -C $repo restore -- HOTFIX_INSTRUCTIONS.md
        if ($LASTEXITCODE -ne 0) { throw 'Could not restore backed-up documentation' }
        Write-Host "Backed up documentation change to $backup" -ForegroundColor Yellow
    } else {
        throw "Git checkout has unsaved changes. Commit or stash those changes first.\n$dirty"
    }
}
git -C $repo pull --ff-only origin main
if ($LASTEXITCODE -ne 0) { throw 'git pull --ff-only failed' }
if (Test-Path $staging) { Remove-Item -LiteralPath $staging -Recurse -Force }
Expand-Archive -LiteralPath $SourceZip -DestinationPath $staging -Force
$gradle = Join-Path $staging 'app\build.gradle'
if (!(Test-Path $gradle)) { throw 'ZIP must contain project files at root, not inside a nested folder' }
$gradleText = Get-Content $gradle -Raw
if ($gradleText -notmatch "applicationId 'online.playy.waspslate'" -or $gradleText -notmatch "versionName '0.4.26'") {
   throw 'Refusing to deploy: selected archive is not WASP v0.4.26'
}
# Copy each source file to its exact relative path. Never touch .git metadata.
Get-ChildItem -LiteralPath $staging -Recurse -Force -File | ForEach-Object {
    $relative = $_.FullName.Substring($staging.Length).TrimStart([char]'\',[char]'/')
    if ($relative -notin @('APPLY-TO-GITHUB.ps1','DEPLOY_POWERSHELL.md') -and
        !$relative.StartsWith('.git\')) {
        $target = Join-Path $repo $relative
        $parent = Split-Path $target -Parent
        New-Item -ItemType Directory -Path $parent -Force | Out-Null
        Copy-Item -LiteralPath $_.FullName -Destination $target -Force
    }
}
# Never leave Android Studio reference code in the Slate release tree.
$referencePath = Join-Path $repo 'app\src\main\java\online\playy\wasp'
if (Test-Path $referencePath) {
    throw "Detected Android Studio reference source in Slate checkout: $referencePath. Review it before committing; no files were deleted."
}
Write-Host "Applied WASP v0.4.26 sources into $repo" -ForegroundColor Green
$projectGradle = Get-Content (Join-Path $repo 'app\build.gradle') -Raw
$projectStrings = Get-Content (Join-Path $repo 'app\src\main\res\values\strings.xml') -Raw
$offlineAssets = Join-Path $repo 'app\src\main\assets\web\index.html'
$slateBridge = Join-Path $repo 'app\src\main\assets\web\slate.js'
$mobileNav = Join-Path $repo 'app\src\main\assets\web\slate-mobile.js'
if ($projectGradle -notmatch "applicationId 'online.playy.waspslate'" -or
    $projectStrings -notmatch '<string name="app_name">WASP</string>' -or
    !(Test-Path $offlineAssets) -or !(Test-Path $slateBridge) -or !(Test-Path $mobileNav)) {
    throw 'Slate identity verification failed; no source changes were committed or pushed.'
}
Write-Host 'Verified: WASP app branding, original package identity and bundled on-device website.' -ForegroundColor Green
git -C $repo diff --check
if ($LASTEXITCODE -ne 0) { throw 'Git whitespace check failed' }
git -C $repo status --short
Write-Host ''
Write-Host 'Review changes, then push WASP v0.4.26 Android pause/resume and safe cancellation:' -ForegroundColor Cyan
Write-Host ('cd "'+$repo+'"')
Write-Host 'git add app .github/workflows tests README.md RELEASE_NOTES.md TEST_REPORT.md UPDATE_SETUP.md HOTFIX_INSTRUCTIONS.md TELEMETRY_TEST.md'
Write-Host 'git diff --cached --stat'
Write-Host 'git diff --cached --check'
Write-Host 'git commit -m "feat(android): WASP v0.4.26 instant download feedback and crash-safe queue"'
Write-Host 'git push origin main'
