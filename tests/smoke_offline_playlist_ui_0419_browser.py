#!/usr/bin/env python3
"""Chromium/CSS smoke of v0.4.19 offline playlist form and touch Play actions."""
from pathlib import Path
from playwright.sync_api import sync_playwright
root=Path(__file__).resolve().parents[1]
web=root/'app/src/main/assets/web'
src=(web/'app.js').read_text()
css=(web/'style.css').read_text()
open_add=src[src.index('async function openPlaylistAdd(ids){'):src.index('async function addToPlaylist(',src.index('async function openPlaylistAdd(ids){'))]
tile=src[src.index('function playlistTile(p, subtext) {'):src.index('function playlistGrid(',src.index('function playlistTile(p, subtext) {'))]
pp=src[src.index('  const pp = e.target.closest("[data-playpl]");'):src.index('  if(e.target.matches(\'.artist-hero-photo\'))',src.index('  const pp = e.target.closest("[data-playpl]");'))]
html='''<!doctype html><html class="wasp-offline-source"><head></head><body>
<div id="list"></div>
<dialog id="playlistDialog" class="playlist-dialog"><div class="playlist-dialog-content"><h2>Add to playlist</h2><select id="playlistOptions"></select><label class="playlist-check"><input type="checkbox" id="newPlaylistPublic"> Public playlist</label><input id="newPlaylistName"><p id="playlistMessage"></p></div></dialog>
</body></html>'''
bootstrap='''
const $=s=>document.querySelector(s),arr=v=>Array.isArray(v)?v:[],enc=encodeURIComponent;
const esc=s=>String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const plural=(n,s)=>n+' '+s+(n===1?'':'s');
const byId={'offline-a':{id:'offline-a',title:'Track A'},'offline-b':{id:'offline-b',title:'Track B'}};
let offlineMode=true;
const isWaspOfflineMode=()=>offlineMode;
const requireUserForPlaylist=()=>false;
const mosaic=p=>'<div class="fake-cover" style="background:#222;width:100%;height:100%"></div>';
const playlists=[{id:'owned-1',name:'My Mix',tracks:['offline-b','offline-a'],downloaded:true,offline_owned:true},{id:'saved-1',name:'Downloaded Playlist',tracks:['offline-a'],downloaded:true}];
const peerPlaylists=[],userPublicPlaylists=[];
let lastPlayed=null;
const startQueue=(ids,first,label,id)=>{lastPlayed={ids,first,label,id}};
const popup=(...args)=>{throw Error(args.join(' '))};
const localOfflinePlaylists=()=>playlists.filter(p=>p.offline_owned);
window.fetch=async()=>({ok:true,json:async()=>[{id:'online-1',name:'Public online',is_public:true}]});
'''
with sync_playwright() as pw:
    browser=pw.chromium.launch(headless=True,executable_path='/usr/bin/chromium',args=['--no-sandbox','--disable-dev-shm-usage'])
    page=browser.new_page(viewport={'width':393,'height':852},has_touch=True,is_mobile=True)
    page.set_content(html)
    page.add_style_tag(content=css)
    page.add_script_tag(content=bootstrap+open_add+tile+'''document.getElementById('list').addEventListener('click',(e)=>{'''+pp+'''})''')
    page.evaluate('openPlaylistAdd(["offline-a"])')
    assert page.locator('#playlistDialog').is_visible()
    assert page.locator('#newPlaylistPublic').is_hidden(), 'Public playlist checkbox visible in Offline mode'
    assert page.evaluate('document.querySelector("#newPlaylistPublic").checked') is False
    page.evaluate("document.querySelector('#playlistDialog').close();offlineMode=false;document.documentElement.classList.remove('wasp-offline-source')")
    page.evaluate('openPlaylistAdd(["offline-a"])')
    assert page.locator('#newPlaylistPublic').is_visible(), 'Online public playlist setting wrongly hidden'
    page.evaluate("document.querySelector('#playlistDialog').close();offlineMode=true;document.documentElement.classList.add('wasp-offline-source')")
    page.evaluate('''document.querySelector('#list').innerHTML='<div id="offlineMyPlaylistCards">'+playlistTile(playlists[0])+'</div><div id="offlinePlaylistCards">'+playlistTile(playlists[1])+'</div><div class="my-playlists-grid">'+playlistTile(playlists[0])+'</div>';''')
    for selector in ['#offlineMyPlaylistCards .fab','#offlinePlaylistCards .fab','#list .my-playlists-grid .fab']:
        assert page.locator(selector).is_visible(),selector
        assert page.locator(selector).evaluate('(b)=>getComputedStyle(b).opacity')=='1',selector
        assert page.locator(selector).evaluate('(b)=>getComputedStyle(b).pointerEvents')=='auto',selector
    page.locator('#offlineMyPlaylistCards .fab').click()
    assert page.evaluate('lastPlayed.ids')==['offline-b','offline-a']
    assert page.evaluate('lastPlayed.first')=='offline-b'
    assert page.evaluate('lastPlayed.id')=='owned-1'
    page.locator('#offlinePlaylistCards .fab').click()
    assert page.evaluate('lastPlayed.ids')==['offline-a']
    browser.close()
print('PASS: Chromium verifies offline-only checkbox hidden, online visible, three touch-visible Play buttons and exact offline queue')
