from pathlib import Path
root=Path(__file__).resolve().parents[1]
src=(root/'app/src/main/java/online/playy/waspslate/MainActivity.java').read_text()
gradle=(root/'app/build.gradle').read_text()
assert "versionName '0.4.23'" in gradle and 'versionCode 28' in gradle
assert 'fullIconButton(page,android.R.drawable.ic_menu_share,"Share WASP for Android",this::shareLatestApkRelease);' in src
assert 'https://github.com/KNDPZ/WASP-mobile/releases/latest/download/WASP-Mobile-Slate.apk' in src
assert 'Intent.ACTION_SEND' in src and 'Intent.createChooser(share,"Share WASP for Android")' in src
print('PASS: v0.4.22 adds native share button for latest APK link under Back to WASP')
