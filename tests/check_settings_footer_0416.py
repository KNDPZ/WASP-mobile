#!/usr/bin/env python3
"""Ensure v0.4.16 support footer stays after Back to WASP, General Settings only."""
from pathlib import Path
root = Path(__file__).resolve().parent.parent
src = (root / 'app/src/main/java/online/playy/waspslate/MainActivity.java').read_text()
section = src[src.index('    private void renderSection()'):src.index('    private void renderWelcome(')]
assert 'fullButton(page,"Back to WASP",false,this::closeSettings);' in section
assert section.index('fullButton(page,"Back to WASP"') < section.index('if(section==Section.GENERAL) addSupportFooter(page);')
assert 'if(section==Section.GENERAL) addSupportFooter(page);' in section
assert src.count('addSupportFooter(page)') == 1
footer = src[src.index('    private void addSupportFooter('):src.index('    private void renderWelcome(')]
for expected in ('Support independent projects and hosting','Buy me a coffee',
                 'https://buymeacoffee.com/kndpz','Intent.ACTION_VIEW',
                 'Gravity.CENTER_HORIZONTAL','outline.setStroke(dp(1),ACCENT)'):
    assert expected in footer, expected
for doc in ['README.md','RELEASE_NOTES.md','HOTFIX_INSTRUCTIONS.md','UPDATE_SETUP.md','DEPLOY_POWERSHELL.md']:
    contents=(root/doc).read_text().lower()
    assert 'buymeacoffee' not in contents and 'buy me a coffee' not in contents and 'support independent projects and hosting' not in contents, doc
assert "versionName '0.4.16'" in (root/'app/build.gradle').read_text()
assert 'versionCode 21' in (root/'app/build.gradle').read_text()
print('PASS: support footer placement, scope, URL, WASP theme and documentation omission')
