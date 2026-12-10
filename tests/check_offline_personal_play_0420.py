#!/usr/bin/env python3
"""v0.4.20: personal offline playlist Play control is anchored, clickable and local.

This deliberately uses the actual card template, Play handler and style source,
not a separately re-created mock button. Real phone and APK builds remain needed.
"""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
web = root / 'app/src/main/assets/web'
src = (web / 'app.js').read_text()
css = (web / 'style.css').read_text()
gradle = (root / 'app/build.gradle').read_text()
assert "versionName '0.4.22'" in gradle and 'versionCode 27' in gradle
assert "personalOfflinePlaylistTile(p,plural(arr(p.tracks).length,'song'))" in src
assert "personalOfflinePlaylistTile(p,plural(arr(p.tracks).length,'downloaded song')+' · Edit playlist')" in src
assert 'data-offline-owned-play=' in src
assert '#list .offline-personal-card .offline-personal-play' in css
assert '#offlinePlaylistCards' in src
assert 'p=>playlistTile(p,plural(arr(p.tracks).length,\'downloaded song\'))' in src
for name in ('WASP_KEYSTORE_BASE64','WASP_KEY_ALIAS'):
    assert name in (root/'.github/workflows/publish-signed-release.yml').read_text()

try:
    from playwright.sync_api import sync_playwright
except ImportError:
    print('PASS: personal card source checks; browser test unavailable (install Playwright)')
    raise SystemExit(0)

# Exact source fragments, evaluated with fake playback for direct event verification.
personal = src[src.index('function personalOfflinePlaylistTile('):src.index('function renderMyOfflinePlaylists(')]
server = src[src.index('function playlistTile(p, subtext) {'):src.index('function playlistGrid(',src.index('function playlistTile(p, subtext) {'))]
handler = src[src.index('  const offlinePlay = e.target.closest(\'[data-offline-owned-play]\');'):src.index('  if(e.target.matches(\'.artist-hero-photo\'))',src.index('  const offlinePlay = e.target.closest(\'[data-offline-owned-play]\');'))]
bootstrap = '''
const enc=encodeURIComponent,arr=v=>Array.isArray(v)?v:[];
const plural=(n,s)=>n+' '+s+(n===1?'':'s');
const esc=s=>String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const ownedPlaylistCover=p=>'<span class="playlist-album-collage" style="width:100%;height:100%;background:#34322d;display:grid;place-items:center"><span style="font-size:20px;color:white">'+esc(p.name)+'</span></span>';
const mosaic=ownedPlaylistCover;
const personal={id:'local-1',name:'My Offline Mix',tracks:['saved-b','saved-a'],downloaded:true,offline_owned:true};
const server={id:'remote-downloaded-1',name:'Saved Server Playlist',tracks:['saved-a'],downloaded:true};
const playlists=[personal,server],peerPlaylists=[],userPublicPlaylists=[];
const byId={'saved-a':{id:'saved-a',title:'A'},'saved-b':{id:'saved-b',title:'B'}};
let offlineMode=true,lastPlayed=null,routeChanged=false;
const isWaspOfflineMode=()=>offlineMode;
const localOfflinePlaylists=()=>[personal];
const popup=(...args)=>{throw Error(args.join(' '))};
const startQueue=(ids,first,label,origin)=>{lastPlayed={ids,first,label,origin}};
const $=selector=>document.querySelector(selector);
'''
with sync_playwright() as pw:
    browser=pw.chromium.launch(headless=True,executable_path='/usr/bin/chromium',args=['--no-sandbox','--disable-dev-shm-usage'])
    for width,height in ((393,852),(1280,850)):
        page=browser.new_page(viewport={'width':width,'height':height},has_touch=width<600,is_mobile=width<600)
        page.set_content('<!doctype html><html class="wasp-offline-source"><body><main id="list"></main></body></html>')
        page.add_style_tag(content=css)
        page.add_script_tag(content=bootstrap+personal+server+'''document.querySelector('#list').addEventListener('click',e=>{'''+handler+'''})''')
        page.evaluate('''document.querySelector('#list').innerHTML =
            '<h2>My offline playlists</h2><div id="offlineMyPlaylistCards"><div class="grid s browse-page-grid">'
            +personalOfflinePlaylistTile(personal,'2 songs')+'</div></div>'
            +'<h2>Downloaded playlists</h2><div id="offlinePlaylistCards"><div class="grid s browse-page-grid">'
            +playlistTile(server,'1 downloaded song')+'</div></div>'
            +'<h2>My playlists</h2><div class="my-playlists-grid">'
            +personalOfflinePlaylistTile(personal,'2 songs · Edit playlist')+'</div>';
        ''')
        for selector in ('#offlineMyPlaylistCards .offline-personal-play','.my-playlists-grid .offline-personal-play'):
            play=page.locator(selector)
            assert play.count()==1 and play.is_visible(),f'Personal Play absent at {selector} on {width}px'
            rect=play.bounding_box();cover=play.locator('xpath=..').bounding_box()
            assert rect and cover,selector
            assert rect['x'] >= cover['x']+cover['width']*.5, ('not anchored at right',rect,cover)
            assert rect['y'] >= cover['y']+cover['height']*.5, ('not anchored at bottom',rect,cover)
            assert rect['x']+rect['width']<=cover['x']+cover['width']+2, ('play outside card',rect,cover)
            assert rect['y']+rect['height']<=cover['y']+cover['height']+2, ('play outside card',rect,cover)
            assert play.evaluate('el=>getComputedStyle(el).pointerEvents')=='auto'
        assert page.locator('#offlinePlaylistCards .fab').is_visible(), 'server playlist Play control regressed'
        before=page.evaluate('location.hash')
        page.locator('#offlineMyPlaylistCards .offline-personal-play').click()
        result=page.evaluate('lastPlayed')
        assert result['ids']==['saved-b','saved-a'],result
        assert result['first']=='saved-b',result
        assert result['origin']['offline_owned'] is True,result
        assert page.evaluate('location.hash')==before, 'Play button should not open detail page'
        page.evaluate('lastPlayed=null')
        page.locator('.my-playlists-grid .offline-personal-play').click()
        assert page.evaluate('lastPlayed.ids')==['saved-b','saved-a']
        page.evaluate('lastPlayed=null;offlineMode=false')
        page.locator('.my-playlists-grid .offline-personal-play').click()
        assert page.evaluate('lastPlayed') is None,'Personal offline Play should not operate online'
        page.evaluate('offlineMode=true;lastPlayed=null')
        page.locator('#offlinePlaylistCards .fab').click()
        assert page.evaluate('lastPlayed.ids')==['saved-a'],'Existing downloaded server playlist Play changed'
        page.close()
    browser.close()
print('PASS: personal offline Play is positioned inside both covers and plays saved queue on mobile/desktop; server playlists unchanged')
