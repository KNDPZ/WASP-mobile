#!/usr/bin/env python3
"""Local browser simulation of offline playlist UI (not an Android APK test)."""
from pathlib import Path
from playwright.sync_api import sync_playwright
assets=Path(__file__).resolve().parents[1]/'app/src/main/assets/web'
src=(assets/'app.js').read_text()
start=src.index('// User-created playlists live in Android')
end=src.index('let lastBrowseHash =',start)
feature=src[start:end]
# The same implementation functions are used in the APK. Dependencies are
# browser-faked, only Android's native JavaScript bridge is simulated.
start=src.index('function requireUserForPlaylist()')
end=src.index('async function addToPlaylist(',start)
open_add=src[start:src.index('$("#signinRequiredCancel")',start)] + src[src.index('async function openPlaylistAdd(',start):end]
start=src.index('$("#playlistSave").onclick=async()=>{')
end=src.index('$("#lregister").onclick=',start)
save=src[start:end]
html='''<!doctype html><html><body>
<div id="list"></div>
<dialog id="signinRequiredDlg"></dialog>
<dialog id="playlistDialog"><select id="playlistOptions"></select><label class="playlist-check"><input type="checkbox" id="newPlaylistPublic">Public</label>
<input id="newPlaylistName" type="text"><p id="playlistMessage"></p><button id="playlistSave">Add</button></dialog>
</body></html>'''
bootstrap='''
const $=(s)=>document.querySelector(s),arr=(v)=>Array.isArray(v)?v:[];
const esc=s=>String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const enc=encodeURIComponent,plural=(n,s)=>`${n} ${s}${n===1?'':'s'}`;
const empty=(t)=>`<div class="empty">${t}</div>`;
const byId={'uid-a':{id:'uid-a',title:'Track A',offline_download:true},'uid-b':{id:'uid-b',title:'Track B',offline_download:true}};
let view=null,lastPopup='';
const popup=(heading,msg)=>{lastPopup=heading+' '+msg;};
const isWaspOfflineMode=()=>true;
const renderNav=()=>{},renderSub=()=>{},noView=()=>{};
const ownedPlaylistCover=()=>'<div class="cover">Album mosaic</div>';
const row=(track)=>`<button class="row" data-id="${esc(track.id)}">${esc(track.title)}</button>`;
const store={playlists:[],songs:['uid-a','uid-b']};
window.WaspOffline={
 localPlaylists(){return JSON.stringify(store.playlists.map(p=>({...p,downloaded:true,offline_owned:true})));},
 editLocalPlaylist(json){let q=JSON.parse(json),p=store.playlists.find(v=>v.id===q.id);
   if(q.action==='create'){if(!store.songs.includes(q.uid))return JSON.stringify({error:'Track not downloaded'});
     store.playlists.push({id:'00000000-0000-0000-0000-'+String(store.playlists.length+1).padStart(12,'0'),name:q.name,tracks:[q.uid]});
     return JSON.stringify({ok:true,id:store.playlists.at(-1).id});}
   if(!p)return JSON.stringify({error:'Missing playlist'});
   if(q.action==='add')for(let uid of q.uids){if(!p.tracks.includes(uid))p.tracks.push(uid);}
   if(q.action==='rename')p.name=q.name;
   if(q.action==='delete')store.playlists.splice(store.playlists.indexOf(p),1);
   if(q.action==='remove')p.tracks=p.tracks.filter(i=>i!==q.uid);
   if(q.action==='move'){const i=p.tracks.indexOf(q.uid);const j=i+q.direction;[p.tracks[i],p.tracks[j]]=[p.tracks[j],p.tracks[i]];}
   return JSON.stringify({ok:true});
 }
};
let currentAccount=null;
async function load(){render();return true;}
function render(){let hash=location.hash.slice(1),id=hash.split('/')[1];
  if(hash.startsWith('userplaylist/'))renderMyOfflinePlaylist($('#list'),id);
  else if(hash==='user')renderMyOfflinePlaylists($('#list'));}
'''
with sync_playwright() as pw:
  browser=pw.chromium.launch(headless=True,executable_path='/usr/bin/chromium',args=['--no-sandbox','--disable-dev-shm-usage'])
  page=browser.new_page(viewport={'width':393,'height':850})
  page.set_content(html)
  page.add_script_tag(content=bootstrap+feature+open_add+save)
  page.evaluate("location.hash='#user'; render()")
  assert 'No offline playlists yet' in page.locator('#list').inner_text()
  assert page.evaluate('requireUserForPlaylist()') is False
  page.evaluate("openPlaylistAdd(['uid-a'])")
  assert page.locator('#playlistDialog').is_visible()
  assert page.locator('#newPlaylistPublic').is_hidden()
  page.locator('#newPlaylistName').fill('Punk Essentials')
  page.locator('#playlistSave').click()
  assert page.evaluate('store.playlists.length')==1
  assert page.evaluate('store.playlists[0].tracks')==['uid-a']
  page.evaluate('render()')
  assert page.locator('#list').get_by_text('Punk Essentials').count()>=1
  # Add a second downloaded track via the same picker, no account required.
  page.evaluate("openPlaylistAdd(['uid-b'])")
  page.locator('#playlistOptions').select_option(page.evaluate('store.playlists[0].id'))
  page.locator('#playlistSave').click()
  assert page.evaluate('store.playlists[0].tracks')==['uid-a','uid-b']
  page.evaluate("location.hash='#userplaylist/'+store.playlists[0].id; render()")
  assert page.get_by_text('Track A').count()==1
  assert page.get_by_text('Track B').count()==1
  page.get_by_role('button',name='Move Track A down').click()
  assert page.evaluate('store.playlists[0].tracks')==['uid-b','uid-a']
  page.get_by_role('button',name='Remove Track A from playlist').click()
  assert page.evaluate('store.playlists[0].tracks')==['uid-b']
  assert page.evaluate('store.songs')==['uid-a','uid-b']
  page.get_by_role('button',name='Rename').click()
  page.locator('#waspOfflineNewName').fill('Offline mix')
  page.locator('#waspOfflinePlaylistEdit [type=submit]').click()
  assert page.evaluate('store.playlists[0].name')=='Offline mix'
  page.get_by_role('button',name='Delete playlist').click()
  page.locator('#waspOfflinePlaylistEdit [type=submit]').click()
  assert page.evaluate('store.playlists.length')==0
  assert page.evaluate('store.songs')==['uid-a','uid-b']
  browser.close()
print('PASS: browser simulated offline playlist creation, no login, add, reorder, remove, rename, delete and saved track retention')
