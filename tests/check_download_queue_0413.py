#!/usr/bin/env python3
"""Regression contract for v0.4.20: real byte-progress hooks and unified download UI."""
from pathlib import Path
r=Path(__file__).resolve().parents[1]
a=(r/'app/src/main/java/online/playy/waspslate/MainActivity.java').read_text()
q=(r/'app/src/main/java/online/playy/waspslate/OfflineDownloadQueue.java').read_text()
s=(r/'app/src/main/java/online/playy/waspslate/OfflineMusicStore.java').read_text()
js=(r/'app/src/main/assets/web/download-ui.js').read_text()
app=(r/'app/src/main/assets/web/app.js').read_text()
css=(r/'app/src/main/assets/web/slate.css').read_text()
html=(r/'app/src/main/assets/web/index.html').read_text()
assert "versionName '0.4.30'" in (r/'app/build.gradle').read_text()
assert 'versionCode 35' in (r/'app/build.gradle').read_text()
assert 'interface Progress' in s and 'progress.report(total,declared)' in s
assert 'setInstanceFollowRedirects(false)' in s and '.wasp' in s
assert 'Executors.newSingleThreadExecutor()' in q
assert 'store.download(input,job.origin,(bytes,total)->' in q
assert 'store.linkPlaylist(job.title,job.ref,job.origin,job.allTrackIds,job.coverUrl)' in q
for x in ['"queued"','"downloading"','"complete"','"partial"','"canceled"','"failed"','snapshot()','cancel(String token)']:
    assert x in q, x
assert 'downloadQueue.enqueue("track"' in a and 'private void enqueueBatch' in a
assert 'downloadQueue.enqueue(kind' in a and 'downloadArtist(String json)' in a
assert 'onDownloadQueueChanged' in a and 'Section.DOWNLOAD_QUEUE' in a
for x in ['renderDownloadQueue(page)','Download queue','Downloading','downloadQueue.clearFinished()','downloadQueue.pause(token)']:
    assert x in a, x
for x in ['"Songs","Albums","Artists","Size","Playlists"','renderDownloadedSongRow(page,song)','Comparator.comparingLong','setContentDescription("Delete','Color.rgb(223,56,69)']:
    assert x in a, x
for x in ['window.waspAndroidDownloadUpdate','wasp-download-float','wasp-download-ring','wasp-download-under','showDownloads()', 'Dismiss notice (downloads continue)']:
    assert x in js, x
for x in ['.wasp-download-float','.wasp-download-ring','.wasp-download-under','animation:wasp-download-counterspin']:
    assert x in css, x
assert '/download-ui.js?v=0.4.26' in html
assert 'data-download-artist=' in app and 'waspMobileDownloadArtist=async name' in app
assert 'downloadPlaylist(JSON.stringify({name:p.name' in app
assert 'window.waspMobileDownloadTrack=async t' in app
print('PASS: v0.4.20 download queue, native progress, compact management, artist and playlist UI')
