/* WASP Android v0.4.26 — immediate request acknowledgement + native download status.
 * This module never downloads or caches bytes; Android owns all music storage.
 */
(()=>{
 'use strict';
 if(!window.WaspOffline?.downloadStatus)return;
 let jobs=[];
 let dismissed=new Set();
 let lastFinished=new Set();
 let floating=null;
 const pendingRequests=new WeakMap();
 // The visual acknowledgment is immediate, before any async artist biography,
 // playlist metadata, or native bridge call can delay the queued toast.
 window.waspDownloadRequestStart=btn=>{
   if(!btn||btn.disabled||pendingRequests.has(btn))return null;
   const pending={btn,started:Date.now(),previousDisabled:btn.disabled,
     originalLabel:btn.getAttribute('aria-label'),originalTitle:btn.title};
   pendingRequests.set(btn,pending);
   btn.disabled=true;
   btn.classList.add('wasp-download-requesting');
   btn.setAttribute('aria-busy','true');
   btn.setAttribute('aria-label','Requesting encrypted download');
   const image=document.createElement('img');
   image.className='wasp-download-loader';
   image.alt='';image.setAttribute('aria-hidden','true');
   image.src='/loading.gif'; // Exact GIF supplied by WASP project owner.
   image.dataset.waspRequestSpinner='1';
   btn.append(image);
   return pending;
 };
 window.waspDownloadRequestEnd=async pending=>{
   if(!pending)return;
   const remaining=500-(Date.now()-pending.started);
   if(remaining>0)await new Promise(resolve=>setTimeout(resolve,remaining));
   const {btn}=pending;
   if(pendingRequests.get(btn)!==pending)return;
   pendingRequests.delete(btn);
   btn.querySelector(':scope > img[data-wasp-request-spinner]')?.remove();
   btn.classList.remove('wasp-download-requesting');
   btn.removeAttribute('aria-busy');
   if(pending.originalLabel===null)btn.removeAttribute('aria-label');
   else btn.setAttribute('aria-label',pending.originalLabel);
   btn.title=pending.originalTitle;
   btn.disabled=pending.previousDisabled;
   window.waspMobileUpdateOfflineButtons?.(true);
   // If a queue job has started, the existing progress ring takes over.
   render();
 };
 const isRunning=x=>x.status==='queued'||x.status==='downloading';
 const pct=x=>Math.max(0,Math.min(100,Number(x.percent)||0));
 const make=(tag,cls,text)=>{const el=document.createElement(tag);if(cls)el.className=cls;if(text!==undefined)el.textContent=text;return el;};
 const showQueue=()=>{
   try{window.WaspOffline.showDownloads();}
   catch{location.href='waspslate://downloads';}
 };
 function init(){
   floating=make('div','wasp-download-float');floating.hidden=true;
   floating.setAttribute('role','status');floating.setAttribute('aria-live','polite');
   const open=make('button','wasp-download-float-open');open.type='button';open.addEventListener('click',showQueue);
   const title=make('strong','wasp-download-float-title','Downloading');
   const subtitle=make('span','wasp-download-float-subtitle');
   const meter=make('span','wasp-download-meter');meter.append(make('span','wasp-download-meter-fill'));
   open.append(title,subtitle,meter);
   const dismiss=make('button','wasp-download-float-close','×');dismiss.type='button';dismiss.title='Dismiss notice (downloads continue)';
   dismiss.setAttribute('aria-label','Dismiss download progress notice');
   dismiss.addEventListener('click',()=>{for(const j of jobs.filter(isRunning))dismissed.add(j.token);floating.hidden=true;});
   floating.append(open,dismiss);document.body.append(floating);
 }
 function setIndicator(btn,job,mode){
   if(btn.classList.contains('wasp-download-requesting'))return;
   const active=!!job&&isRunning(job);
   const previous=btn.querySelector(':scope > .wasp-download-ring, :scope > .wasp-download-under');
   if(!active){
     if(previous)previous.remove();btn.classList.remove('wasp-download-active');
     if(btn.dataset.waspOriginalLabel!==undefined){
       btn.setAttribute('aria-label',btn.dataset.waspOriginalLabel);
       btn.title=btn.dataset.waspOriginalTitle||'';
       delete btn.dataset.waspOriginalLabel;delete btn.dataset.waspOriginalTitle;
     }
     return;
   }
   if(btn.dataset.waspOriginalLabel===undefined){
     btn.dataset.waspOriginalLabel=btn.getAttribute('aria-label')||'';
     btn.dataset.waspOriginalTitle=btn.title||'';
   }
   btn.classList.add('wasp-download-active');
   const cls=mode==='line'?'wasp-download-under':'wasp-download-ring';
   let el=previous;
   if(el&&el.className!==cls){el.remove();el=null;}
   if(!el){el=make('span',cls);el.setAttribute('aria-hidden','true');btn.append(el);}
   el.style.setProperty('--download-progress',Math.max(5,pct(job))+'%');
   btn.title='Downloading '+pct(job)+'% · '+(job.currentTitle||job.title||'');
   btn.setAttribute('aria-label','Downloading '+pct(job)+' percent');
 }
 function find(kind,ref){
   const matching=jobs.filter(x=>x.kind===kind&&String(x.ref)===String(ref));
   return matching.filter(isRunning).slice(-1)[0]||null;
 }
 function render(){
   if(!floating)init();
   const active=jobs.filter(isRunning);
   const visible=active.filter(j=>!dismissed.has(j.token));
   if(visible.length){
     const current=visible.find(x=>x.status==='downloading')||visible[0];
     floating.hidden=false;
     floating.querySelector('.wasp-download-float-title').textContent='Downloading · '+active.length+' job'+(active.length===1?'':'s');
     floating.querySelector('.wasp-download-float-subtitle').textContent=(current.currentTitle||current.title)+' · '+pct(current)+'% · '+current.done+'/'+current.count+' songs';
     floating.querySelector('.wasp-download-meter-fill').style.width=pct(current)+'%';
   }else floating.hidden=true;
   const track=window.waspMobileCurrentTrack?.();
   const playButton=document.getElementById('waspPlayingDownload');
   if(playButton)setIndicator(playButton,track?find('track',track.id):null,'circle');
   document.querySelectorAll('[data-download-playlist]').forEach(btn=>setIndicator(btn,find('playlist',btn.dataset.downloadPlaylist),'line'));
   document.querySelectorAll('[data-download-artist]').forEach(btn=>setIndicator(btn,find('artist',btn.dataset.downloadArtist),'circle'));
   window.waspMobileUpdateOfflineButtons?.();
 }
 function receive(data){
   if(!data||!Array.isArray(data.items))return;
   const before=jobs;
   jobs=data.items;
   const nowTokens=new Set(jobs.map(x=>x.token));
   for(const token of dismissed)if(!nowTokens.has(token))dismissed.delete(token);
   for(const job of jobs){
     if(isRunning(job))lastFinished.delete(job.token);
     else if(!lastFinished.has(job.token)){
       lastFinished.add(job.token);
       if(before.some(old=>old.token===job.token&&isRunning(old))){
         // Update the WASP downloaded-playlist catalogue without interfering with playback.
         if(job.status==='complete'||job.status==='partial'){
           window.waspMobileRefreshOfflineAvailability?.();
           window.waspOfflineResult?.(job.kind,true,
             `${job.done} song${job.done===1?'':'s'} saved${job.failed?' · '+job.failed+' failed':''}.`,true);
         }else if(job.status==='failed'){
           window.waspOfflineResult?.(job.kind,false,job.error||'Download failed.');
         }
       }
     }
   }
   render();
   document.dispatchEvent(new CustomEvent('wasp:downloads',{detail:data}));
 }
 window.waspAndroidDownloadUpdate=receive;
 try{receive(JSON.parse(window.WaspOffline.downloadStatus()||'{}'));}catch{}
 setInterval(render,800);
 document.addEventListener('visibilitychange',()=>{if(document.visibilityState==='visible'){
   try{receive(JSON.parse(window.WaspOffline.downloadStatus()||'{}'));}catch{}
 }});
})();
