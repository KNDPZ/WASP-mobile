/* WASP v0.4.8 — local-only downloaded library. The page has no network APIs. */
(()=>{'use strict';
const $=id=>document.getElementById(id),content=$('content'),audio=$('offlineAudio');
const fallback='/wasp-icon.png',prefix='/__wasp_local/';
const safe=x=>String(x??'');
let snapshot={songs:[],playlists:[]},queue=[],index=-1;
const parse=()=>{try{snapshot=JSON.parse(window.WaspOffline?.list()||'{}')}catch{snapshot={}};snapshot.songs=Array.isArray(snapshot.songs)?snapshot.songs:[];snapshot.playlists=Array.isArray(snapshot.playlists)?snapshot.playlists:[];};
const find=uid=>snapshot.songs.find(x=>x.uid===uid);
const cover=s=>s?prefix+'cover/'+encodeURIComponent(s.uid):fallback;
const img=(s,cls='song-cover')=>{const i=document.createElement('img');i.className=cls;i.src=cover(s);i.alt='';i.onerror=()=>{i.onerror=null;i.src=fallback};return i;};
const node=(tag,cl,text)=>{const n=document.createElement(tag);if(cl)n.className=cl;if(text!=null)n.textContent=safe(text);return n;};
const action=(text,onclick,cl='secondary')=>{const b=node('button',cl,text);b.type='button';b.addEventListener('click',onclick);return b;};
const go=(v)=>{location.hash=v;};
function notify(message){const box=node('p','lead',message);content.prepend(box);setTimeout(()=>box.remove(),3500);}
function songRow(s,num=0){const row=node('div','song');row.append(img(s));const labels=node('div','song-details');const title=node('b','',safe(s.title)||'Unknown track');title.prepend(imgIcon());const artist=node('small','',safe(s.artist)||'Unknown artist');labels.append(title,artist);row.append(labels);
row.append(action('▶',()=>playUid(s.uid)));row.append(action('✕',()=>{if(confirm('Delete the encrypted download for '+s.title+'?')){window.WaspOffline?.removeTrack(s.uid);notify('Removing '+s.title+'…');}},'secondary'));
labels.addEventListener('click',()=>go('#artist/'+encodeURIComponent(s.artist||'')));return row;}
function imgIcon(){const i=node('img','sd');i.src='/micro-sd-card.png';i.alt='Stored on this device';return i;}
function showHome(){content.replaceChildren(node('h1','','Downloaded music'),node('p','lead','Music stored securely on this phone. This library never contacts your WASP servers. To get more music, switch to a server and download songs or playlists.'));
const row=node('div','toolbar');row.append(action('Downloaded songs',()=>go('#songs'),'action'),action('Downloaded playlists',()=>go('#playlists/downloaded')));content.append(row);
const info=node('div','card',snapshot.songs.length+' songs available offline · '+snapshot.playlists.length+' downloaded playlists');content.append(info);
if(!snapshot.songs.length)content.append(node('p','empty','No downloads yet. Connect to your own WASP server to download music.'));
else snapshot.songs.slice(0,12).forEach(s=>content.append(songRow(s)));
}
function showSongs(){content.replaceChildren(node('h1','','Downloaded songs'),node('p','lead',snapshot.songs.length+' local tracks · No Wi-Fi or mobile data required.'));
if(!snapshot.songs.length)content.append(node('div','empty','No songs downloaded. Open your WASP server and use the download button.'));
for(const s of snapshot.songs)content.append(songRow(s));}
function showPlaylists(){content.replaceChildren(node('h1','','Downloaded playlists'),node('p','lead','Offline copies of playlists downloaded from your WASP servers.'));
if(!snapshot.playlists.length)content.append(node('div','empty','No downloaded playlists yet. On a WASP playlist page, select Download playlist.'));
for(const p of snapshot.playlists){const coverSong=find(p.songs?.[0]);const row=node('div','card covercard');row.append(img(coverSong));const desc=node('div');desc.append(node('strong','',p.name||'Downloaded playlist'),node('p','lead',(p.songs||[]).filter(uid=>!!find(uid)).length+' local songs'));row.append(desc);row.addEventListener('click',()=>go('#playlist/'+encodeURIComponent(p.id)));content.append(row);}
}
function showPlaylist(id){const p=snapshot.playlists.find(p=>p.id===id);
if(!p){content.replaceChildren(node('p','empty','Downloaded playlist not found.'));return;}
const songs=(p.songs||[]).map(find).filter(Boolean);content.replaceChildren(node('h1','',p.name),node('p','lead',songs.length+' tracks stored on your device.'));
content.append(action('▶ Play all',()=>{queue=songs.map(t=>t.uid);index=0;start();},'action'));
songs.forEach(s=>content.append(songRow(s)));
}
function showArtist(name){const songs=snapshot.songs.filter(s=>s.artist===name),bio=songs.map(s=>s.bio).find(Boolean);
content.replaceChildren(node('h1','',name||'Unknown artist'),node('p','lead',songs.length+' downloaded songs'));
if(bio){const p=node('p','card profile',bio);content.append(p);const attribution=songs.find(s=>s.bioSource)?.bioSource;if(attribution)content.append(node('small','lead','Source: '+attribution));}
else content.append(node('p','empty','No artist biography was available when these tracks were downloaded. Connect to WASP to refresh the information.'));
for(const s of songs)content.append(songRow(s));}
function showNow(){const s=find(queue[index]);if(!s){content.replaceChildren(node('p','empty','Play a downloaded song to see its details.'));return;}
content.replaceChildren(img(s,'hero-art'));const h=node('h1','center',s.title),a=action(s.artist||'Unknown artist',()=>go('#artist/'+encodeURIComponent(s.artist||'')),'secondary');a.style.display='block';a.style.margin='auto';content.append(h,a);
const meta=node('div','offline-meta');for(const val of [s.album,s.year,s.genre,s.source])if(safe(val).trim())meta.append(node('span','',val));content.append(meta);
content.append(action('▶ Play / Pause',toggle,'action'),node('p','lead','Downloaded track · Encrypted on this phone'));
}
function draw(){parse();const hash=decodeURIComponent(location.hash.slice(1)||'home'),a=hash.split('/')[0];
for(const nav of document.querySelectorAll('[data-nav]')){if(nav.dataset.nav===(a==='playlists'||a==='playlist'?'playlists':a))nav.setAttribute('aria-current','page');else nav.removeAttribute('aria-current')}
if(a==='songs')showSongs();else if(a==='playlists')showPlaylists();else if(a==='playlist')showPlaylist(hash.slice(9));else if(a==='artist')showArtist(hash.slice(7));else if(a==='playing')showNow();else showHome();}
function start(){const s=find(queue[index]);if(!s)return;audio.src=prefix+'audio/'+encodeURIComponent(s.uid);audio.play().catch(()=>notify('This track cannot be played. Re-download it from your WASP server.'));
$('player').hidden=false;$('title').textContent=s.title;$('artist').textContent=s.artist;$('art').src=cover(s);publish();if(location.hash==='#playing')showNow();}
function playUid(uid){queue=snapshot.songs.map(s=>s.uid);index=queue.indexOf(uid);start();}
function toggle(){if(!audio.src)return;if(audio.paused)audio.play().catch(()=>{});else audio.pause();}
function step(n){if(!queue.length)return;index=(index+n+queue.length)%queue.length;start();}
function fmt(s){const t=Math.max(0,Math.floor(s||0));return Math.floor(t/60)+':'+String(t%60).padStart(2,'0');}
function publish(){const s=find(queue[index]);if(!s)return;
try{window.WaspNativeMedia?.update(JSON.stringify({title:s.title,artist:s.artist,album:s.album,artwork:location.origin+cover(s),position:audio.currentTime,duration:audio.duration||Number(s.duration)||0,playing:!audio.paused&&!!audio.src,queue:queue.slice(index+1,index+5).map(id=>find(id)?.title||'').join('\n')}))}catch{}
}
let last=0;audio.addEventListener('timeupdate',()=>{const d=audio.duration||0;$('seek').value=d?Math.round(audio.currentTime/d*1000):0;$('time').textContent=fmt(audio.currentTime)+' / '+fmt(d);if(Date.now()-last>3000){last=Date.now();publish();}});
for(const ev of ['play','pause','loadedmetadata','ended'])audio.addEventListener(ev,()=>{if(ev==='ended')step(1);$('play').textContent=audio.paused?'▶':'❚❚';publish();});
$('seek').addEventListener('input',()=>{if(Number.isFinite(audio.duration))audio.currentTime=Number($('seek').value)*audio.duration/1000;});
$('prev').onclick=()=>step(-1);$('play').onclick=toggle;$('next').onclick=()=>step(1);
$('servers').onclick=$('navServers').onclick=()=>location.href='waspslate://servers';$('navSettings').onclick=()=>location.href='waspslate://settings';
window.waspNativeCommand=command=>{if(command==='play')audio.play().catch(()=>{});else if(command==='pause')audio.pause();else if(command==='next')step(1);else if(command==='previous')step(-1);else if(/^seek:\d+$/.test(command))audio.currentTime=Number(command.slice(5))/1000;};
window.waspOfflineResult=(kind,success,message)=>{draw();notify(message);};
window.addEventListener('hashchange',draw);draw();
})();
