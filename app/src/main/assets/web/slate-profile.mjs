/* WASP Mobile v0.4.30 — independent social workspace. Never replaces #audio,
 * its playback queue or the stable mobile download/offline modules. */
import {renderBioProfile,renderUserDirectory,renderSocialProfileSettings,renderPublicUserProfile} from './social-profile.mjs';

let sequence=0;
const esc=value=>String(value??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const request=async(path,init)=>{const r=await fetch(path,{cache:'no-store',...init});const json=await r.json().catch(()=>({}));if(!r.ok)throw Error(json.error||'This WASP server does not support this feature.');return json;};
const signedIn=account=>!!(account?.authenticated&&account.role==='user');
const settingsUrl='waspslate://accounts';
function errorMessage(target,error){target.innerHTML='';const p=document.createElement('p');p.className='msg err';p.setAttribute('role','alert');p.textContent=error?.message||'Unable to load the profile.';target.append(p);}
const formReply=(parent,message,bad=false)=>{let p=parent.querySelector('[data-slate-feedback]');if(!p){p=document.createElement('p');p.className='msg';p.setAttribute('role','status');p.dataset.slateFeedback='';parent.append(p);}p.classList.toggle('err',bad);p.textContent=message;};
function loginPrompt(root){root.innerHTML=`<section class="slate-profile-guest"><h2>Make your WASP profile</h2><p>Sign in or register through the Android app's Account management. Your music keeps playing.</p><a href="${settingsUrl}" class="btn">Open Account management</a></section>`;}
async function settings(root,isCurrent){
  const account=await request('/api/me');if(!isCurrent())return;
  if(!signedIn(account)){loginPrompt(root);return;}
  root.innerHTML='<div id="slateSocialSettings">Loading profile settings…</div><section class="slate-security"><h3>Account security</h3><p class="muted">Account and sign-in sessions are managed per WASP server.</p><details><summary>Change username</summary><form id="slateUsernameForm"><label>New username<input name="username" type="text" minlength="3" maxlength="32" pattern="[A-Za-z0-9_-]{3,32}" autocomplete="username" required></label><label>Current password<input name="password" type="password" required autocomplete="current-password"></label><button class="btn" type="submit">Save username</button></form></details><details><summary>Change password</summary><form id="slatePasswordForm"><label>Current password<input name="current" type="password" required autocomplete="current-password"></label><label>New password<input name="password" type="password" minlength="8" required autocomplete="new-password"></label><label>Confirm password<input name="confirm" type="password" minlength="8" required autocomplete="new-password"></label><button class="btn" type="submit">Save password</button></form></details></section>';
  const mount=root.querySelector('#slateSocialSettings');
  renderSocialProfileSettings(mount,{isCurrent}).catch(e=>{if(isCurrent())errorMessage(mount,e)});
  root.querySelector('#slateUsernameForm input[name=username]').value=account.username||'';
  for(const [formId,url,method] of [['slateUsernameForm','/api/user/username','PUT'],['slatePasswordForm','/api/user/password','POST']]){
    const form=root.querySelector('#'+formId);
    form.addEventListener('submit',async event=>{
      event.preventDefault();const btn=form.querySelector('button');btn.disabled=true;
      try{
        const payload=Object.fromEntries(new FormData(form));
        await request(url,{method,headers:{'content-type':'application/json'},body:JSON.stringify(payload)});
        if(isCurrent()){
          formReply(form,'Account changes saved.');
          for(const input of form.querySelectorAll('input[type=password]'))input.value='';
          window.waspSlateSessionChanged?.('refresh');
        }
      }catch(error){if(isCurrent())formReply(form,error.message,true);}finally{btn.disabled=false;}
    });
  }
}
async function connections(root,isCurrent){
  root.innerHTML=`<section class="slate-connection-section"><h2>Publish & connection</h2><p>Manage your contributions to the WASP HIVE.</p><div id="slatePublishStatus">Checking publishing permissions…</div><div class="slate-account-quick"><a href="#user/private" class="btn ghost">Playlist settings</a><a href="waspslate://accounts" class="btn ghost">Account management · Log out</a></div></section>`;
  const place=root.querySelector('#slatePublishStatus');
  try{
    const response=await request('/api/user/publish');if(!isCurrent())return;
    // Never expose unpublished link URLs publicly; this page is owner-only.
    place.innerHTML=`<p class="muted">${response.enabled?'Publishing permission enabled.':'Publishing permission is not enabled for this account.'}</p>${response.enabled?'<form id="slatePublishForm"><label>Public WASP server URL<input name="url" type="url" maxlength="250" required placeholder="https://your-wasp.example.org"></label><button class="btn" type="submit">Publish link</button></form>':response.request_pending?'<p>Your publishing request is pending approval.</p>':'<button type="button" class="btn" id="slateRequestPublish">Request publishing permission</button>'}`;
    place.querySelector('#slateRequestPublish')?.addEventListener('click',async()=>{try{await request('/api/user/publish/request',{method:'POST',headers:{'content-type':'application/json'},body:'{}'});if(isCurrent())formReply(place,'Request sent.');}catch(error){formReply(place,error.message,true);}});
    place.querySelector('#slatePublishForm')?.addEventListener('submit',async event=>{event.preventDefault();try{await request('/api/user/publish',{method:'POST',headers:{'content-type':'application/json'},body:JSON.stringify({url:event.target.elements.url.value})});if(isCurrent())formReply(place,'Link submitted.');}catch(error){formReply(place,error.message,true);}});
  }catch(error){if(isCurrent())place.textContent=error.message||'Publishing settings are unavailable.';}
}
export async function renderMobileProfile(target,route,account){
  const token=++sequence;
  const isCurrent=()=>token===sequence&&target.isConnected&&location.hash.startsWith('#profile');
  const raw=String(route||'').split('/').filter(Boolean);
  const section=raw[0]==='account'||raw[0]==='connections'||raw[0]==='discover'?raw[0]:'bio';
  const id=section==='discover'?raw[1]||'':/^[0-9a-f-]{36}$/i.test(raw[0]||'')?raw[0]:'';
  const permitted=signedIn(account);
  const nav=[['bio','Bio','#profile'],['discover','Find users','#profile/discover'],['account','Account settings','#profile/account'],['connections','Publish & connection','#profile/connections']];
  target.innerHTML=`<section class="slate-profile-page" aria-label="WASP profile"><nav class="slate-profile-tabs" aria-label="Profile sections">${nav.map(([key,label,url])=>`<a href="${url}"${section===key?' aria-current="page"':''}>${label}</a>`).join('')}</nav><div id="slateProfileView" class="slate-profile-content" aria-live="polite">Loading profile…</div></section>`;
  const view=target.querySelector('#slateProfileView');
  try{
    if(section==='discover'){
      if(id){await renderUserDirectory(view,{isCurrent,selectedUserId:id});}
      else await renderUserDirectory(view,{isCurrent});
    }else if(section==='bio'){
      if(id){await renderUserDirectory(view,{isCurrent,selectedUserId:id});}
      else if(permitted)await renderBioProfile(view,{isCurrent});
      else loginPrompt(view);
    }else if(!permitted){loginPrompt(view);}
    else if(section==='account')await settings(view,isCurrent);
    else await connections(view,isCurrent);
  }catch(error){if(isCurrent())errorMessage(view,error);}
}
