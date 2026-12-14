/* WASP Mobile v0.4.29 — bundled UI additions. No unauthorized remote origins. */
(()=>{'use strict';
const $=s=>document.querySelector(s);
const offline=()=>new URL(location.href).searchParams.has('offline')||location.origin==='https://appassets.androidplatform.net';
const home=()=>!location.hash||location.hash==='#home'||location.hash==='#';
const settings={enabled:false};
let marquee=null,marqueFetching=false,lastSiteAt=0;
function parseMarque(html){
 const m=String(html||'').match(/<!--\s*WASP_MARQUEE_V1895:([^\s<>]+)\s*-->/);
 if(!m)return null;
 try{const v=JSON.parse(decodeURIComponent(m[1]));return v&&typeof v==='object'?v:null;}catch{return null;}
}
function color(value,fallback){return /^#[0-9a-fA-F]{6}$/.test(String(value))?value:fallback;}
function marqueePaint(){
 const mount=$('.main > .stick');
 if(!mount)return;
 if(!marquee){marquee=document.createElement('section');marquee.className='wasp-mobile-marque';marquee.setAttribute('aria-label','Featured announcement');mount.after(marquee);}
 const show=!offline()&&home()&&settings.enabled;
 marquee.hidden=!show;
 if(!show)return;
 const msg=String(settings.message||'MESSAGE').trim()||'MESSAGE';
 const signature=JSON.stringify([msg,settings.background,settings.foreground,settings.speed]);
 if(marquee.dataset.signature===signature)return;
 marquee.dataset.signature=signature;
 marquee.style.setProperty('--mobile-marque-bg',color(settings.background,'#e9c804'));
 marquee.style.setProperty('--mobile-marque-ink',color(settings.foreground,'#000000'));
 marquee.replaceChildren();
 const track=document.createElement('div');track.dataset.marqueMotion='';
 // Exactly two identical groups; their measured width establishes readable px/s.
 const sample=(msg+'  -  ').toUpperCase();
 for(let i=0;i<2;i++){const span=document.createElement('span');span.dataset.marqueGroup='';span.textContent=sample;span.setAttribute('aria-hidden','true');track.append(span);}
 marquee.append(track);
 const measure=()=>{if(!marquee?.isConnected)return;const distance=track.firstElementChild?.getBoundingClientRect().width||400;
   const speed=Math.max(20,Math.min(200,Number(settings.speed)||55));
   marquee.style.setProperty('--mobile-marque-duration',Math.max(4,distance/speed).toFixed(2)+'s');};
 requestAnimationFrame(measure);
 if(document.fonts?.ready)document.fonts.ready.then(measure).catch(()=>{});
}
async function loadMarque(){
 if(offline()){settings.enabled=false;marqueePaint();return;}
 if(marqueFetching)return;
 marqueFetching=true;
 try{
  const response=await fetch('/api/site',{cache:'no-store',credentials:'same-origin'});
  if(!response.ok)throw Error('Site unavailable');
  const site=await response.json();const next=parseMarque(site.ad?.html);
  Object.assign(settings,next||{enabled:false});settings.enabled=next?.enabled===true;
 }catch{settings.enabled=false;}
 finally{marqueFetching=false;lastSiteAt=Date.now();marqueePaint();}
}

// Artist chart: confirmed HIVE events are read from the connected server only.
// Offline mode reads the last successful native cache, never making a network request.
const monthLabels=()=>{const d=new Date();return Array.from({length:12},(_,i)=>{
 const dt=new Date(Date.UTC(d.getUTCFullYear(),d.getUTCMonth()-11+i,1));return dt.toISOString().slice(0,7);
 });};
function chartData(artist,raw){
 if(!raw||raw.ok!==true||!Array.isArray(raw.days))return null;
 const months=monthLabels(),first=months[0]+'-01';
 const daily=new Map();for(const row of raw.days){
  const day=String(row.day||row.date||row.label||'');if(!/^\d{4}-\d{2}-\d{2}$/.test(day))continue;
  daily.set(day,Math.max(0,Number(row.plays)||0));
 }
 const all=[];let d=new Date(first+'T00:00:00Z');const end=new Date();
 while(d<=end){const day=d.toISOString().slice(0,10);all.push({day,plays:daily.get(day)||0});d.setUTCDate(d.getUTCDate()+1);}
 return {months,days:all,plays:all.reduce((t,x)=>t+x.plays,0),cachedAt:Number(raw.cachedAt)||Date.now(),artist};
}
function paintTrend(node,data,source){
 node.replaceChildren();const title=document.createElement('strong');title.textContent='Recent Listening Trend';node.append(title);
 if(!data){const p=document.createElement('p');p.textContent=offline()?'No saved HIVE history for this artist. Open the artist online to cache it.':'Listening trend temporarily unavailable.';node.append(p);return;}
 const max=Math.max(1,...data.days.map(x=>x.plays));const W=360,H=112;
 const points=data.days.map((v,i)=>[(i/Math.max(1,data.days.length-1))*W,107-(v.plays/max)*97]);
 const line=points.map(([x,y],i)=>(i?'L':'M')+x.toFixed(2)+' '+y.toFixed(2)).join(' ');
 const svg=document.createElementNS('http://www.w3.org/2000/svg','svg');svg.setAttribute('viewBox','0 0 360 112');svg.setAttribute('aria-label','Daily HIVE plays over last 12 months');svg.setAttribute('role','img');
 const rect=(x,opacity)=>{const el=document.createElementNS(svg.namespaceURI,'rect');for(const [k,v] of Object.entries({x,y:0,width:W/12,height:H,fill:'#ffffff','fill-opacity':opacity}))el.setAttribute(k,String(v));svg.append(el);};
 for(let i=0;i<12;i++)if(i%2===1)rect(i*W/12,.055);
 const shade=document.createElementNS(svg.namespaceURI,'path');shade.setAttribute('d',line+' L 360 110 L 0 110 Z');shade.setAttribute('fill','#fa8296');shade.setAttribute('fill-opacity','.16');svg.append(shade);
 const path=document.createElementNS(svg.namespaceURI,'path');path.setAttribute('d',line);path.setAttribute('stroke','#ff8194');path.setAttribute('stroke-width','2.5');path.setAttribute('fill','none');path.setAttribute('stroke-linecap','round');svg.append(path);node.append(svg);
 const months=document.createElement('div');months.className='months';for(const m of data.months){const e=document.createElement('span');e.textContent=new Date(m+'-01T00:00:00Z').toLocaleString('en',{month:'short',timeZone:'UTC'});months.append(e);}node.append(months);
 const foot=document.createElement('p');foot.textContent=data.plays+' confirmed HIVE plays · 12 months'+(source==='offline'?' · saved '+new Date(data.cachedAt).toLocaleDateString():'');node.append(foot);
}
let currentArtist='',trendPending=false;
async function updateTrend(){
 const banner=$('#list .artist-hero-banner');
 if(!banner){currentArtist='';return;}
 const name=banner.querySelector('h1')?.textContent?.trim();if(!name)return;
 let target=banner.querySelector('.wasp-mobile-trend');
 if(!target){target=document.createElement('div');target.className='wasp-mobile-trend';
  const counts=banner.querySelector('.artist-banner-counts');if(counts)counts.after(target);else banner.querySelector('.artist-banner-content')?.append(target);}
 if(!target)return;
 if(target.dataset.artist===name)return;target.dataset.artist=name;currentArtist=name;
 const dataFromCache=()=>{try{return JSON.parse(window.WaspOffline?.artistTrend(name)||'null');}catch{return null;}};
 if(offline()){paintTrend(target,chartData(name,dataFromCache()),'offline');return;}
 target.textContent='Loading listening trend…';
 try{
  const response=await fetch('/api/telemetry?artist='+encodeURIComponent(name),{cache:'no-store',credentials:'same-origin'});
  if(!response.ok)throw Error('Telemetry unavailable');const json=await response.json();
  // Reject ordinary dashboard summaries; never label general HIVE totals as artist plays.
  if(json.ok!==true||!Array.isArray(json.days)||String(json.artist||'').toLowerCase()!==name.toLowerCase())throw Error('Artist endpoint missing');
  if(!target.isConnected||target.dataset.artist!==name)return;
  const copy={...json,cachedAt:Date.now()};
  try{window.WaspOffline?.rememberArtistTrend(name,JSON.stringify(copy));}catch{}
  paintTrend(target,chartData(name,copy),'online');
 }catch{if(target.isConnected&&target.dataset.artist===name)paintTrend(target,chartData(name,dataFromCache()),'offline');}
}
function scheduleTrend(){if(trendPending)return;trendPending=true;requestAnimationFrame(()=>{trendPending=false;void updateTrend();});}

// Pull down from the absolute top of a page to open the WASP menu.
let gesture=null;
document.addEventListener('touchstart',e=>{
 if(e.touches.length!==1||e.target.closest('input,textarea,select,button,.wasp-mobile-tabs,.slate-server-dropdown')){gesture=null;return;}
 const scroller=e.target.closest('.wasp-playing-scroll,.wasp-playing-queue-list,.hrow,.wasp-now-playing');
 if(window.scrollY>3||(scroller&&scroller.scrollTop>3)){gesture=null;return;}
 gesture={x:e.touches[0].clientX,y:e.touches[0].clientY,at:Date.now()};
},{passive:true});
document.addEventListener('touchend',e=>{
 if(!gesture||e.changedTouches.length!==1)return;
 const deltaY=e.changedTouches[0].clientY-gesture.y,deltaX=e.changedTouches[0].clientX-gesture.x;gesture=null;
 if(deltaY<95||Math.abs(deltaY)<Math.abs(deltaX)*1.6||window.scrollY>3)return;
 if(!document.body.classList.contains('mobile-nav-open')){
  if(document.body.classList.contains('wasp-now-open'))window.waspMobileHandleBack?.();
  $('#mobileNavToggle')?.click();
 }
},{passive:true});

// Bottom jump controls for online and downloaded Songs/Artists/Albums/Playlists.
const jump=document.createElement('div');jump.className='wasp-mobile-jump';jump.hidden=true;
for(const [symbol,label,fn] of [['↑','Go to top',()=>window.scrollTo({top:0,behavior:'smooth'})],['↓','Go to bottom',()=>window.scrollTo({top:document.documentElement.scrollHeight,behavior:'smooth'})]]){
 const b=document.createElement('button');b.textContent=symbol;b.type='button';b.setAttribute('aria-label',label);b.addEventListener('click',fn);jump.append(b);
}document.body.append(jump);
function updateJump(){const route=decodeURIComponent(location.hash.slice(1)||'home').split('/')[0];
 jump.hidden=window.scrollY<150||!['songs','artists','artist','albums','album','playlists','playlist','user'].includes(route)||document.body.classList.contains('wasp-now-open');}
window.addEventListener('scroll',updateJump,{passive:true});
window.addEventListener('hashchange',()=>{marqueePaint();scheduleTrend();updateJump();});
const list=$('#list');if(list){new MutationObserver(scheduleTrend).observe(list,{childList:true,subtree:false});}
window.addEventListener('pageshow',()=>{void loadMarque();scheduleTrend();updateJump();});
setInterval(()=>{if(home()&&!offline()&&Date.now()-lastSiteAt>120000)void loadMarque();},120000);
void loadMarque();scheduleTrend();updateJump();
})();
