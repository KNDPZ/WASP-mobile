/* WASP Android v0.4.12 — six-button navigation + full Now Playing screen.
 * UI-only bridge. The existing WASP audio element is the sole playback engine.
 * No server credentials, music files or network URLs are persisted here.
 */
(()=>{
 'use strict';
 const $=id=>document.getElementById(id);
 const tabs=$('waspMobileTabs'),screen=$('waspNowPlaying'),audio=$('audio'),floating=$('waspFloatingPlayer');
 if(!tabs||!screen||!audio||!floating)return;
 document.body.classList.add('wasp-mobile-shell');
 const eligible=()=>window.matchMedia('(max-width:760px)').matches;
 const buttons=[...tabs.querySelectorAll('[data-wasp-tab]')];
 // The three-column browse menu opens native sign-in for guests. Signed-in
 // users open the in-page Bio, using the menu thumbnail from /api/social/me.
 document.addEventListener('click',event=>{
   const bio=event.target.closest('#nav a[href="#profile"]');
   if(!bio)return;
   if(!window.waspSlateAccountActive?.()){
     event.preventDefault();event.stopImmediatePropagation();
     if(document.body.classList.contains('mobile-nav-open'))$('mobileNavClose')?.click();
     window.location.href='waspslate://accounts';
   }
 },true);

 const albumCard=$('waspPlayingArtCard'),art=$('waspPlayingCover'),stars=$('waspPlayingStars');
 const bio=$('waspPlayingBiography'),bioTitle=$('waspPlayingBioTitle'),bioText=$('waspPlayingBioText'),bioSource=$('waspPlayingBioSource');
 const lyricsBox=$('waspPlayingLyricsBody'),lyricsPreview=$('waspPlayingLyricsPreview');
 const lyricsToggle=$('waspPlayingLyricsToggle'),queueBox=$('waspPlayingQueue'),queueList=$('waspPlayingQueueList');
 const seek=$('waspPlayingSeek');
 let activeView='home',currentId='',lastStars='',lyricsId='',lyricsData=null,lyricsToken=0,bioToken=0,infoArtist='';
 let lastState=null;
 let seekEditing=false, syncQueued=false, bioCache=new Map(),floatingDismissed=false;
 let lastQueueSignature='',lastQueueIndex=-1;
 const call=id=>$(id)?.click();
 const state=()=>typeof window.waspMobileCurrentState==='function'?window.waspMobileCurrentState():null;
 const cleanText=value=>String(value==null?'':value);
 const formatTime=seconds=>{const n=Math.max(0,Math.floor(Number(seconds)||0));return Math.floor(n/60)+':'+String(n%60).padStart(2,'0');};
 const nowOpen=()=>!screen.hidden&&eligible();
 function syncFloating(){
   const data=state();
   const show=eligible()&&!nowOpen()&&!floatingDismissed&&!!data?.id;
   floating.hidden=!show;
   if(!show)return;
   $('waspFloatTitle').textContent=data.title||'Unknown song';
   $('waspFloatArtist').textContent=[data.artist,Number.isFinite(audio.duration)?' · '+formatTime(audio.duration):''].join('');
   const playing=!!audio.src&&!audio.paused&&!audio.ended;
   $('waspFloatPlayIcon').innerHTML=playing?'<path d="M6 4h4v16H6zM14 4h4v16h-4z"/>':'<path d="M7 4v16l13-8z"/>';
   $('waspFloatPlay').setAttribute('aria-label',playing?'Pause':'Play');
   $('waspFloatHeart').classList.toggle('is-on',!!$('bh')?.classList.contains('on'));
   $('waspFloatShuffle').classList.toggle('is-on',!!$('shuf')?.classList.contains('on'));
   $('waspFloatRepeat').classList.toggle('is-on',!!$('rep')?.classList.contains('on'));
   const count=$('repT')?.textContent?.trim()||'';
   $('waspFloatRepeatCount').textContent=count;
   $('waspFloatRepeatCount').hidden=!count;
 }

 const sourceName=value=>{
   if(!value)return 'YOUR SERVER';
   if(!value.startsWith('PEER · '))return value;
   try{return 'PEER · '+new URL(value.slice(7)).host;}catch{return value;}
 };
 function markTab(value){
   activeView=value;
   for(const b of buttons){
     if(b.dataset.waspTab===value)b.setAttribute('aria-current','page');
     else b.removeAttribute('aria-current');
   }
 }
 function syncTab(){
   if(nowOpen())return markTab('playing');
   if(document.body.classList.contains('mobile-nav-open'))return markTab('menu');
   const hash=location.hash.replace(/^#/, '').split('/')[0]||'home';
   if(hash==='home'||hash==='listened'||hash==='playlists')markTab(hash);
   else if(activeView==='menu')markTab('home');
   else markTab('home');
 }
 function closeInfo(){bio.hidden=true;$('waspPlayingArtistInfo').setAttribute('aria-expanded','false');bioToken++;}
 function closePlaying(){
   // A notification opened on a pre-v0.4.17 build may have left a legacy
   // fullscreen lyrics or queue overlay active. Dismiss that too.
   window.waspCloseLegacyPanels?.();
   const wasPlayingScreen=nowOpen();
   screen.hidden=true;screen.setAttribute('aria-hidden','true');document.body.classList.remove('wasp-now-open');
   closeInfo();queueBox.hidden=true;$('waspPlayingUpNext').setAttribute('aria-expanded','false');
   lyricsBox.hidden=true;$('waspPlayingLyrics').classList.remove('expanded');
   lyricsToggle.setAttribute('aria-expanded','false');
   syncTab();
   if(wasPlayingScreen)floatingDismissed=false;
   syncFloating();
 }
 function showPlaying(){
   if(!eligible())return;
   if(document.body.classList.contains('mobile-nav-open'))call('mobileNavClose');
   screen.hidden=false;screen.setAttribute('aria-hidden','false');document.body.classList.add('wasp-now-open');
   screen.querySelector('.wasp-playing-scroll').scrollTop=0;
   markTab('playing');floating.hidden=true;refresh(true);
 }
 function go(tab){
   if(tab==='playing'){showPlaying();return;}
   closePlaying();
   if(tab==='menu'){
     call('mobileNavToggle');
     if(document.body.classList.contains('mobile-nav-open'))markTab('menu');
     else syncTab();
     return;
   }
   if(document.body.classList.contains('mobile-nav-open'))call('mobileNavClose');
   if(tab==='settings'){
     markTab('settings');
     window.location.href='waspslate://settings';return;
   }
   if(['home','listened','playlists'].includes(tab)){
     const url=tab==='playlists' && new URL(location.href).searchParams.has('offline') ? '#playlists/downloaded' : '#'+tab;
     if(location.hash!==url)location.hash=url;
     else window.scrollTo({top:0,behavior:'auto'});
     markTab(tab);
   }
 }
 tabs.addEventListener('click',event=>{const b=event.target.closest('[data-wasp-tab]');if(b)go(b.dataset.waspTab);});
 $('waspPlayingHome').addEventListener('click',()=>go('home'));
 $('waspPlayingBack').addEventListener('click',closePlaying);
 window.addEventListener('hashchange',()=>{if(nowOpen())closePlaying();syncTab();});
 document.addEventListener('keydown',event=>{if(event.key==='Escape'&&nowOpen()){
   event.preventDefault();closePlaying();}});
 // Called by Android's Back button; returns true only when a Slate overlay was closed.
 window.waspMobileHandleBack=()=>{
   if(!nowOpen())return Boolean(window.waspCloseLegacyPanels?.());
   if(!queueBox.hidden){closeQueue();return true;}
   if(!bio.hidden){closeInfo();return true;}
   if(!lyricsBox.hidden){lyricsToggle.click();return true;}
   closePlaying();return true;
 };
 function metaChip(value){
   if(value===null||value===undefined||String(value).trim()==='')return null;
   const s=document.createElement('span');s.textContent=String(value);return s;
 }
 function setCover(src){
   albumCard.classList.remove('has-art');
   art.style.visibility='hidden';
   art.onload=()=>{art.style.visibility='visible';albumCard.classList.add('has-art');};
   art.onerror=()=>{art.style.visibility='hidden';albumCard.classList.remove('has-art');};
   if(src)art.src=src;
   else art.removeAttribute('src');
 }
 function updateStars(){
   const source=$('playerStars')?.innerHTML||'';
   if(source===lastStars)return;
   lastStars=source;stars.innerHTML=source;
 }
 function updateHeart(){
   const real=$('bh');
   const target=$('waspPlayingHeart');
   target.classList.toggle('is-on',!!real?.classList.contains('on'));
   target.setAttribute('aria-pressed',String(!!real?.classList.contains('on')));
 }
 function updateControls(){
   const playing=!!audio.src&&!audio.paused&&!audio.ended;
   // Use the supplied vinyl animation only during active playback.
   // Paused, ended or no-track states retain the original tab icon.
   const vinyl=$('waspPlayingVinyl'),staticIcon=$('waspPlayingTabIcon');
   if(vinyl)vinyl.hidden=!playing;
   if(staticIcon){if(playing)staticIcon.setAttribute('hidden','');else staticIcon.removeAttribute('hidden');}
   $('waspPlayingPPIcon').innerHTML=playing?'<path d="M6 4h4v16H6zM14 4h4v16h-4z"/>':'<path d="M7 4v16l13-8z"/>';
   $('waspPlayingPlayPause').setAttribute('aria-label',playing?'Pause':'Play');
   $('waspPlayingRepeat').classList.toggle('is-on',!!$('rep')?.classList.contains('on'));
   const count=$('repT')?.textContent?.trim()||'';
   const repeatBadge=$('waspRepeatBadge');
   repeatBadge.hidden=!count;
   repeatBadge.textContent=count;
   $('waspPlayingRepeat').title=count?'Repeat each song '+count+' times':'Repeat off';
   $('waspPlayingShuffle').classList.toggle('is-on',!!$('shuf')?.classList.contains('on'));
   updateHeart();
   syncFloating();
 }
 function refreshProgress(){
   const duration=Number.isFinite(audio.duration)?audio.duration:(Number(lastState?.duration)||0);
   const position=Math.max(0,Number(audio.currentTime)||0);
   $('waspPlayingCurrent').textContent=formatTime(position);
   $('waspPlayingDuration').textContent=formatTime(duration);
   if(!seekEditing)seek.value=duration>0?Math.min(100,position*100/duration):0;
   seek.disabled=duration<=0;
   syncLyricsLine(position);
 }
 function updateQueue(data,{focusCurrent=false}={}){
   // The webapp owns the actual playback queue. Never rotate it around the
   // current track: a played song must keep its position in this mobile list.
   const snapshot=window.waspMobileQueueSnapshot?.();
   const items=Array.isArray(snapshot?.items)?snapshot.items:(Array.isArray(data?.queue)?data.queue:[]);
   const activeIndex=Number.isInteger(snapshot?.currentIndex)?snapshot.currentIndex:-1;
   const signature=items.map(item=>String(item?.id??'')).join('\u001f');
   const rebuilt=signature!==lastQueueSignature||queueList.querySelectorAll('.wasp-playing-queue-row').length!==items.length;
   if(rebuilt){
     lastQueueSignature=signature;
     queueList.replaceChildren();
     if(!items.length){
       const empty=document.createElement('p');empty.textContent='No tracks in your queue yet.';
       queueList.append(empty);lastQueueIndex=-1;return;
     }
     const fragment=document.createDocumentFragment();
     for(let i=0;i<items.length;i++){
       const item=items[i];
       const row=document.createElement('button');row.type='button';
       row.className='wasp-playing-queue-row';row.dataset.queueIndex=String(i);
       if(item.available===false){row.disabled=true;row.title='This song is no longer available';}
       const number=document.createElement('span');number.className='wasp-playing-queue-number';number.textContent=String(i+1);
       const thumb=document.createElement('img');thumb.alt='';thumb.loading='lazy';
       thumb.src=item.cover||'/wasp-icon.png';
       thumb.onerror=()=>{thumb.onerror=null;thumb.src='/wasp-icon.png';};
       const labels=document.createElement('span');labels.className='wasp-playing-queue-labels';
       const name=document.createElement('b');name.textContent=cleanText(item.title);
       const artist=document.createElement('small');artist.textContent=cleanText(item.artist);
       labels.append(name,artist);
       const badge=document.createElement('span');badge.className='wasp-playing-queue-status';
       row.append(number,thumb,labels,badge);
       row.addEventListener('click',()=>{
         if(window.waspMobileQueueSelect?.(item.id,i)){refresh(true);}
       });
       fragment.append(row);
     }
     queueList.append(fragment);
   }
   if(rebuilt||activeIndex!==lastQueueIndex||focusCurrent){
     for(const row of queueList.querySelectorAll('.wasp-playing-queue-row')){
       const i=Number(row.dataset.queueIndex);
       const current=i===activeIndex,played=activeIndex>=0&&i<activeIndex;
       row.classList.toggle('is-current',current);
       row.classList.toggle('is-played',played);
       row.classList.toggle('is-upcoming',!current&&!played);
       if(current)row.setAttribute('aria-current','true');
       else row.removeAttribute('aria-current');
       row.querySelector('.wasp-playing-queue-status').textContent=current?'Playing':played?'Played':'Up next';
     }
     lastQueueIndex=activeIndex;
   }
   if(focusCurrent){
     requestAnimationFrame(()=>{
       const current=queueList.querySelector('.wasp-playing-queue-row.is-current');
       if(current){
         // Show a few songs from the history above the current track.
         queueList.scrollTop=Math.max(0,current.offsetTop-queueList.offsetTop-
           Math.min(queueList.clientHeight*.34,current.offsetHeight*2));
       }else queueList.scrollTop=0;
     });
   }
 }

 function refresh(force=false){
   if(!eligible())return;
   const data=state();lastState=data;const nextId=data?.id||'';
   if(force||currentId!==nextId){
     const changed=nextId!==currentId;currentId=nextId;
     $('waspPlayingTitle').textContent=data?.title||'Nothing playing';
     const artist=$('waspPlayingArtist');artist.textContent=data?.artist||'Choose a song to start listening';
     artist.href=data?.artistHref||'#artists';
     setCover(data?.cover||'');
     const chips=[data?.album,data?.year||'',data?.genre,sourceName(data?.source)].map(metaChip).filter(Boolean);
     $('waspPlayingMetadata').replaceChildren(...chips);
     lastStars='';updateStars();
     if(changed){closeInfo();infoArtist='';
       lyricsId='';lyricsData=null;lyricsToken++;
       lyricsPreview.textContent='Looking for lyrics…';lyricsBox.replaceChildren();
       lyricsBox.hidden=true;$('waspPlayingLyrics').classList.remove('expanded');
     lyricsToggle.setAttribute('aria-expanded','false');
       if(data?.id)void loadLyrics(data.id);
       else lyricsPreview.textContent='Play a track to see its lyrics';
     }
   }
   if(!queueBox.hidden)updateQueue(data);
   updateStars();updateControls();refreshProgress();
 }
 function scheduleSync(){if(syncQueued)return;syncQueued=true;requestAnimationFrame(()=>{syncQueued=false;refresh(false);});}
 // Markup is updated by the existing WASP player on track changes / votes.
 const original=$('player');
 if(original){
   const observer=new MutationObserver(()=>scheduleSync());
   observer.observe(original,{subtree:true,childList:true,characterData:true,attributes:true,
     attributeFilter:['class','aria-pressed']});
 }
 window.addEventListener('wasp:player-ready',()=>refresh(true));
 document.addEventListener('DOMContentLoaded',()=>{refresh(true);syncTab();syncFloating();});
 window.addEventListener('resize',()=>{if(!eligible()&&!screen.hidden)closePlaying();});
 audio.addEventListener('timeupdate',refreshProgress);
 for(const event of ['play','pause','playing','ended','loadedmetadata','durationchange'])audio.addEventListener(event,()=>{updateControls();refreshProgress();});
 seek.addEventListener('pointerdown',()=>{seekEditing=true;});
 seek.addEventListener('input',()=>{const d=Number(audio.duration);if(d>0)$('waspPlayingCurrent').textContent=formatTime((Number(seek.value)/100)*d);});
 const performSeek=()=>{const d=Number(audio.duration);if(d>0)audio.currentTime=d*Number(seek.value)/100;seekEditing=false;refreshProgress();};
 seek.addEventListener('change',performSeek);seek.addEventListener('pointerup',()=>{seekEditing=false;});
 for(const [id,source] of [['waspPlayingPlayPause','pp'],['waspPlayingPrev','prev'],['waspPlayingNext','next'],
     ['waspPlayingHeart','bh'],['waspPlayingAddPlaylist','playlistAdd'],['waspPlayingRepeat','rep']]){
   $(id).addEventListener('click',()=>{call(source);scheduleSync();});
 }
 $('waspPlayingShuffle').addEventListener('click',()=>{call('sAll');scheduleSync();});
 $('waspFloatClose').addEventListener('click',()=>{floatingDismissed=true;floating.hidden=true;});
 $('waspFloatOpen').addEventListener('click',showPlaying);
 for(const [id,source] of [['waspFloatAdd','playlistAdd'],['waspFloatHeart','bh'],['waspFloatShuffle','sAll'],
   ['waspFloatPrev','prev'],['waspFloatPlay','pp'],['waspFloatNext','next'],['waspFloatRepeat','rep']]){
   $(id).addEventListener('click',()=>{call(source);scheduleSync();syncFloating();});
 }
 // Download is intentionally offered on the full Playing screen, not in floating controls.
 const startSongRadio=()=>{void window.waspMobileTrackRadio?.();};
 $('waspFloatRadio').addEventListener('click',startSongRadio);
 $('waspPlayingRadio').addEventListener('click',startSongRadio);
 $('waspPlayingDownload').addEventListener('click',async()=>{
   const track=window.waspMobileCurrentTrack?.();
   const button=$('waspPlayingDownload');
   if(!track||button.disabled)return;
   const pending=window.waspDownloadRequestStart?.(button);
   try{await window.waspMobileDownloadTrack?.(track);}
   finally{await window.waspDownloadRequestEnd?.(pending);}
 });
 function closeQueue(){queueBox.hidden=true;$('waspPlayingUpNext').setAttribute('aria-expanded','false');}
 function openQueue(){
   queueBox.hidden=false;
   $('waspPlayingUpNext').setAttribute('aria-expanded','true');
   updateQueue(state(),{focusCurrent:true});
   requestAnimationFrame(()=>{if(nowOpen()&&!queueBox.hidden)queueBox.scrollIntoView({block:'start',behavior:'smooth'});});
 }
 $('waspPlayingUpNext').addEventListener('click',()=>queueBox.hidden?openQueue():closeQueue());
 // Floating Up Next opens the existing Playing view and its real playback queue.
 $('waspFloatUpNext').addEventListener('click',()=>{showPlaying();openQueue();});
 $('waspPlayingQueueClose').addEventListener('click',closeQueue);
 // The Android notification's PendingIntent opens the same native Playing
 // page users already know. Do not open the hidden legacy #lyrics/#upnext.
 window.waspMobileOpenMediaPreview=(kind)=>{
   if(!eligible()||(kind!=='lyrics'&&kind!=='queue'))return false;
   window.waspCloseLegacyPanels?.();
   showPlaying();
   if(kind==='queue'){
     if(!lyricsBox.hidden)lyricsToggle.click();
     openQueue();
   }else{
     closeQueue();
     if(lyricsBox.hidden)lyricsToggle.click();
     requestAnimationFrame(()=>{
       if(nowOpen()&&!lyricsBox.hidden)
         $('waspPlayingLyrics').scrollIntoView({block:'start',behavior:'auto'});
     });
   }
   return true;
 };
 $('waspPlayingArtist').addEventListener('click',()=>{closePlaying();});
 $('waspPlayingArtistInfo').addEventListener('click',async()=>{
   if(!bio.hidden){closeInfo();return;}
   const artist=state()?.mainArtist||'';if(!artist)return;
   infoArtist=artist;const token=++bioToken;
   bioTitle.textContent=artist;bioText.textContent='Looking for artist information…';bioSource.textContent='';
   bio.hidden=false;$('waspPlayingArtistInfo').setAttribute('aria-expanded','true');
   try{
     let info=bioCache.get(artist);
     if(!info){info=await window.waspMobileArtistBio?.(artist);if(info)bioCache.set(artist,info);}
     if(token!==bioToken||artist!==state()?.mainArtist)return;
     bioText.textContent=info?.text||'Artist information is not available from this WASP server.';
     bioSource.textContent=info?.source?'Source: '+info.source:'';
   }catch{if(token===bioToken)bioText.textContent='Artist information could not be loaded.';}
 });
 async function loadLyrics(id){
   if(id===lyricsId)return;lyricsId=id;const token=++lyricsToken;
   try{const value=await window.waspMobileReadLyrics?.();
     if(token!==lyricsToken||state()?.id!==id)return;
     lyricsData=value;
     if(!value){lyricsPreview.textContent='No lyrics available for this track';return;}
     if(value.instrumental&&!value.plain&&!value.synced?.length){lyricsPreview.textContent='Instrumental track';return;}
     const first=value.synced?.find(x=>x[1]?.trim())?.[1]||value.plain?.split(/\r?\n/).find(x=>x.trim());
     lyricsPreview.textContent=first||'No lyrics available for this track';
     renderLyrics();
   }catch{if(token===lyricsToken)lyricsPreview.textContent='Lyrics unavailable right now';}
 }
 function renderLyrics(){
   lyricsBox.replaceChildren();
   const value=lyricsData;
   if(!value){lyricsBox.textContent='Lyrics are not available for this track.';return;}
   if(Array.isArray(value.synced)&&value.synced.length){
     for(const [seconds,line] of value.synced){
       const b=document.createElement('button');b.type='button';b.textContent=line||'♪';
       b.dataset.time=String(seconds);b.addEventListener('click',()=>{if(Number.isFinite(audio.duration))audio.currentTime=Number(seconds)||0;});
       lyricsBox.append(b);
     }
   }else{lyricsBox.textContent=value.plain||'No lyrics found.';}
 }
 function syncLyricsLine(seconds){
   if(!lyricsData?.synced?.length)return;
   let current=-1;
   lyricsData.synced.forEach((entry,i)=>{if(entry[0]<=seconds+.2)current=i;});
   const buttons=[...lyricsBox.children];
   buttons.forEach((node,i)=>node.classList.toggle('now',i===current));
   if(current>=0&&buttons[current]?.textContent?.trim())lyricsPreview.textContent=buttons[current].textContent;
 }
 lyricsToggle.addEventListener('click',()=>{
   const open=lyricsBox.hidden;
   lyricsBox.hidden=!open;$('waspPlayingLyrics').classList.toggle('expanded',open);
   lyricsToggle.setAttribute('aria-expanded',String(open));
   if(open&&lyricsId!==state()?.id&&state()?.id)void loadLyrics(state().id);
   if(open){renderLyrics();syncLyricsLine(audio.currentTime);}
 });
})();
