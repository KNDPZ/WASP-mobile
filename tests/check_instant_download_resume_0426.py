#!/usr/bin/env python3
"""v0.4.26 contract: GIF appears immediately; queued metadata survives a crash."""
from pathlib import Path
from hashlib import sha256
import subprocess
r=Path(__file__).resolve().parents[1]
web=r/'app/src/main/assets/web'
java=r/'app/src/main/java/online/playy/waspslate'
assert (r/'app/build.gradle').read_text().find("versionName '0.4.27'") >= 0
assert 'versionCode 32' in (r/'app/build.gradle').read_text()
assert (web/'loading.gif').read_bytes()[:6]==b'GIF89a'
assert (web/'loading.gif').stat().st_size>100000
status=(web/'download-ui.js').read_text()
app=(web/'app.js').read_text()
mobile=(web/'slate-mobile.js').read_text()
css=(web/'slate.css').read_text()
queue=(java/'OfflineDownloadQueue.java').read_text()
activity=(java/'MainActivity.java').read_text()
assert "image.src='/loading.gif'" in status
assert "window.waspDownloadRequestStart=btn=>" in status
assert "window.waspDownloadRequestEnd=async pending=>" in status
assert "btn.disabled=true" in status
assert 'wasp-download-requesting' in css and 'Requesting......' in css
assert "window.waspDownloadRequestStart?.(artistDownload)" in app
assert "window.waspDownloadRequestStart?.(download)" in app
assert "window.waspDownloadRequestStart?.(button)" in mobile
assert 'OfflineQueueJournal.read(journalFile)' in queue
assert 'OfflineQueueJournal.write(journalFile,state)' in queue
assert '"nextIndex"' in queue and '"newlySaved"' in queue and '"songs"' in queue
assert '"queued".equals(status)||"downloading".equals(status)' in queue
assert '"wasp-download-queue-v1.json"' in activity
assert 'Paused · ' in activity
for js in (web/'download-ui.js',web/'app.js',web/'slate-mobile.js'):
    subprocess.run(['node','--check',str(js)],check=True,capture_output=True)
print('PASS: GIF request feedback, no repeat taps, crash-safe queue checkpoint and startup pause')
