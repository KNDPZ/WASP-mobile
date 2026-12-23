/* WASP Mobile 0.4.30 — first-party startup diagnostics, no private data.
 * Fetches are observed without reading or cloning their response streams.
 * Live network errors can be shared without opening the browser console. */
(()=>{
 'use strict';
 const boot=document.getElementById('boot');if(!boot)return;
 const trace=document.createElement('section');trace.className='slate-boot-trace';
 trace.setAttribute('aria-label','Live startup diagnostics');
 trace.innerHTML='<div class="slate-boot-heading"><span>WASP // BOOT TRACE</span><time id="slateBootTime">00:00</time></div><div>REAL-TIME STARTUP LOG ▮</div><ol id="slateBootEntries" class="slate-boot-log" aria-live="off"></ol><div class="slate-boot-actions"><button type="button" id="slateBootCopy">Copy diagnostic report</button></div>';
 boot.insertBefore(trace,boot.firstChild);
 const entries=trace.querySelector('#slateBootEntries'),time=trace.querySelector('#slateBootTime');
 const start=performance.now(),reports=[];
 const stamp=()=>{const seconds=Math.max(0,Math.floor((performance.now()-start)/1000));return `${String(Math.floor(seconds/60)).padStart(2,'0')}:${String(seconds%60).padStart(2,'0')}`;};
 function log(level,area,status){
   if(boot.classList.contains('hide'))return;
   const message=`[${stamp()}] ${level.padEnd(5)} ${area} — ${status}`;
   reports.push(message);if(reports.length>180)reports.shift();
   const li=document.createElement('li');li.dataset.type=level.toLowerCase();li.textContent=message;
   entries.append(li);while(entries.children.length>100)entries.firstChild.remove();
   entries.scrollTop=entries.scrollHeight;time.textContent=stamp();
 }
 window.waspSlateBootLog=log;
 log('OK','HTML','Bundled WASP application loaded');
 const tracked=new Map([['/api/me','Account session'],['/api/site','Site settings'],['/api/tracks','Song catalogue'],['/api/catalog-version','Catalogue revision'],['/api/playlists','Playlists'],['/api/entity-reactions','Reactions'],['/api/network/peers','Peers'],['/api/delists','Delist policy']]);
 const baseFetch=window.fetch.bind(window);
 window.fetch=function(input,options){
   let path='';try{path=new URL(typeof input==='string'?input:input.url,location.href).pathname;}catch{}
   const label=tracked.get(path),started=performance.now();
   if(label)log('START',label,'Requesting '+path);
   let promise;try{promise=baseFetch(input,options);}catch(error){if(label)log('ERROR',label,error.name||'Request failed');throw error;}
   if(!label)return promise;
   return Promise.resolve(promise).then(response=>{
     log(response.ok?'OK':'ERROR',label,`HTTP ${response.status} after ${((performance.now()-started)/1000).toFixed(1)}s${path==='/api/tracks'?' · catalogue response received':''}`);
     return response;
   },error=>{log('ERROR',label,error?.name||'Network request failed');throw error;});
 };
 const ticker=setInterval(()=>{if(boot.classList.contains('hide')){clearInterval(ticker);return;}time.textContent=stamp();},1000);
 trace.querySelector('#slateBootCopy').addEventListener('click',async()=>{
   const report=['WASP Mobile startup report (paths and timing only)',...reports].join('\n');
   try{await navigator.clipboard.writeText(report);}catch{
     const field=document.createElement('textarea');field.value=report;document.body.append(field);field.select();document.execCommand('copy');field.remove();
   }
   log('OK','Report','Copied diagnostics to clipboard');
 });
})();
