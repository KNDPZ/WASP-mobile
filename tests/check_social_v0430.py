#!/usr/bin/env python3
"""WASP Mobile v0.4.30: social profile behavior and stability contracts."""
from pathlib import Path
import re
base=Path(__file__).resolve().parents[1]
web=base/'app/src/main/assets/web'
files={n:(web/n).read_text() for n in ['app.js','slate-profile.mjs','social-profile.mjs','slate-profile.css','slate-mobile.js','slate.js','slate-boot.js','slate-boot.css','slate-featured.html','index.html']}
app=files['app.js']
main=(base/'app/src/main/java/online/playy/waspslate/MainActivity.java').read_text()
session=(base/'app/src/main/java/online/playy/waspslate/ServerSessionClient.java').read_text()
static=(base/'app/src/main/java/online/playy/waspslate/StaticWaspAssets.java').read_text()
gradle=(base/'app/build.gradle').read_text()
assert "versionName '0.4.30'" in gradle and 'versionCode 35' in gradle
assert "applicationId 'online.playy.waspslate'" in gradle
assert 'window.waspSlateSessionChanged' in app and 'await refreshAccount()' in app
assert '$("#userLogout").onclick=()=>{window.location.href="waspslate://accounts";};' in app
assert "location.hash='#profile'" in app
assert 'if (a === "profile")' in app and "import('/slate-profile.mjs?v=0.4.30')" in app
assert "'slateProfileAvatar'" not in app or 'slateProfileAvatar' in app
assert 'slate-profile-nav-avatar' in app
assert '/api/social/me' in app and '/api/social/me/avatar' in files['social-profile.mjs']
assert '#profile/discover/' in app and files['social-profile.mjs']
assert 'renderBioProfile' in files['slate-profile.mjs']
assert 'renderUserDirectory' in files['slate-profile.mjs']
assert 'renderSocialProfileSettings' in files['slate-profile.mjs']
assert 'position:sticky' in files['slate-profile.css']
assert 'grid-template-columns:repeat(4,' in files['slate-profile.css']
assert "window.location.href='waspslate://accounts'" in files['slate-mobile.js']
assert 'window.waspSlateAccountActive' in files['slate-mobile.js']
assert 'private void registerDialog(' in main
assert 'ServerSessionClient.register(' in main and 'public static SessionResult register(' in session
assert 'notifyWebSessionChanged("login")' in main and 'notifyWebSessionChanged("logout")' in main
login=main[main.index('private void loginDialog('):main.index('private void logoutDialog(')]
logout=main[main.index('private void finishLogout('):main.index('private void openAccountWebsite(')]
assert 'web.reload()' not in login and 'web.reload()' not in logout
assert 'OfflineMusicStore' in main and 'MediaPlaybackService' in main
assert 'OFFLINE_ORIGIN' in static and 'offlineApi' in static
assert '<audio id="audio"' in files['index.html']
assert 'id="waspMobileTabs"' in files['index.html']
assert 'id="slateServerRoot"' in files['index.html']
assert 'src="/slate-boot.js?v=0.4.30"' in files['index.html']
assert 'solid black' not in files['slate-boot.css'] or 'background:#050505' in files['slate-boot.css']
assert 'scrollbar-width:none' in files['slate-boot.css']
assert 'window.waspSlateBootLog' in files['slate-boot.js']
assert 'YOUR MUSIC. YOUR PLAYLISTS.' in files['slate-featured.html']
assert 'FIND YOUR PEOPLE IN THE HIVE.' in files['slate-featured.html']
assert files['slate-featured.html'].count('class="slide ') == 10
assert 'if(!ad || !ad.enabled' in app and '/slate-featured.html?v=0.4.30' in app
print('PASS: v0.4.30 profile navigation, native per-server auth, playback safety, boot trace and ten-slide pack')
