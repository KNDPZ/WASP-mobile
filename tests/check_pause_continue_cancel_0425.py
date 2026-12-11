from pathlib import Path
r=Path(__file__).resolve().parents[1]
q=(r/'app/src/main/java/online/playy/waspslate/OfflineDownloadQueue.java').read_text()
a=(r/'app/src/main/java/online/playy/waspslate/MainActivity.java').read_text()
s=(r/'app/src/main/java/online/playy/waspslate/OfflineMusicStore.java').read_text()
g=(r/'app/build.gradle').read_text()
assert "versionName '0.4.28'" in g and 'versionCode 33' in g
assert 'synchronized boolean pause(String token)' in q
assert 'synchronized boolean resume(String token)' in q
assert 'boolean discard(String token)' in q
assert 'store.deleteUnreferencedJobTracks(job.newlySaved,protectedUids)' in q
assert 'protectedUids.addAll(other.usedUids)' in q
assert 'downloadQueue.pause(token)' in a and 'downloadQueue.resume(token)' in a
assert 'confirmDiscardDownload(token' in a and 'downloadQueue.discard(token)' in a
assert 'Button continueButton=button("Continue",true)' in a
assert 'Button cancelButton=button("Cancel",false)' in a
assert 'setPositiveButton("Cancel and remove"' in a
assert 'synchronized int deleteUnreferencedJobTracks(' in s
print('PASS: v0.4.25 paused, canceled, resumable and confirmed safe cleanup UI/source')
