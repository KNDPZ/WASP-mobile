#!/usr/bin/env python3
"""Fast source-level update contract checks. Android compile/device tests are separate."""
from pathlib import Path
import re
import xml.etree.ElementTree as ET

root=Path(__file__).resolve().parents[1]
up=(root/'app/src/main/java/online/playy/waspslate/AppUpdater.java').read_text()
app=(root/'app/src/main/java/online/playy/waspslate/MainActivity.java').read_text()
gradle=(root/'app/build.gradle').read_text()
manifest=(root/'app/src/main/AndroidManifest.xml').read_text()
workflow=(root/'.github/workflows/publish-signed-release.yml').read_text()
assert re.search(r'(?m)^\s*versionCode\s+[1-9][0-9]*\s*$', gradle)
assert re.search(r"(?m)^\s*versionName\s+'[0-9]+\.[0-9]+\.[0-9]+'\s*$", gradle)
assert 'AppUpdater' in app and 'Check for updates' in app
# General settings must show the installed Android package version BELOW the button.
assert 'getPackageManager().getPackageInfo(getPackageName(),0)' in app
assert 'Installed version: v' in app
assert app.index('fullButton(page,"Check for updates"') < app.index('Installed version: v')
assert 'appUpdater.setStatusListener(' in app
assert 'reportStatus(' in up and 'setStatusListener(' in up
assert 'appUpdater.check(false)' in app and 'appUpdater.check(true)' in app
assert 'sha256:' in up and 'MessageDigest' in up
assert 'getPackageArchiveInfo' in up and 'candidate.packageName' in up
assert 'FileProvider.getUriForFile' in up
assert 'FLAG_GRANT_READ_URI_PERMISSION' in up
assert 'canRequestPackageInstalls' in up
assert 'github.com/KNDPZ/WASP-mobile/releases/download/' in up
assert 'UPDATE' not in manifest or 'REQUEST_INSTALL_PACKAGES' in manifest
ET.fromstring(manifest)
ET.parse(root/'app/src/main/res/xml/update_file_paths.xml')
for key in ('WASP_KEYSTORE_FILE','WASP_KEYSTORE_PASSWORD','WASP_KEY_ALIAS','WASP_KEY_PASSWORD'):
    assert key in gradle and key in workflow
assert 'Release tags must use numeric versions' in workflow
assert 'gh release create' in workflow and 'gh api -X PATCH' in workflow and '-f make_latest=true' in workflow
assert 'WASP-Mobile-Slate.apk.sha256' in workflow and 'apksigner' in workflow
assert 'repos/$GITHUB_REPOSITORY/releases/$RELEASE_ID' in workflow
assert 'gh api --paginate' in workflow and 'mode=resume' in workflow
assert 'sha256sum -c WASP-Mobile-Slate.apk.sha256' in workflow
assert 'EXPECTED_CERT' in workflow and 'ACTUAL_CERT' in workflow
assert 'releases/tags/$TAG' not in workflow
assert 'sha256:' in workflow and '--draft' in workflow and '-F draft=false' in workflow
for feature, fragment in (
    ('push-triggered release automation', 'push:'),
    ('release publication guard', 'steps.release.outputs.publish'),
):
    if fragment not in workflow:
        raise AssertionError(
            f'Missing {feature} in .github/workflows/publish-signed-release.yml. '
            'Upload BOTH the workflow and tests/check_updater.py from the same patch.'
        )
assert '--notes-file RELEASE_NOTES.md' in workflow
print('PASS: verified APK update checks and signed release workflow contract')
