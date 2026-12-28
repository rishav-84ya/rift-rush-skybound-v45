'use strict';
window.worldReady=()=>{
 if(!gameSession){selectMap(mapIndex);if(page==='fields')fieldsPage();if(page==='training')thumbnail('drillImage');if(page==='online')thumbnail('arenaPreview')}
};
function applyWorld(){
 document.body.classList.toggle('noMotion',!worldPrefs.motion);
 drawBudget=worldPrefs.quality==='eco'?320000:worldPrefs.quality==='sharp'?850000:360000;
 resize()
}
for(const el of all('[data-pref]')){
 const k=el.dataset.pref,t=typeof worldPrefs[k],attr=t==='boolean'?'checked':'value';
 el[attr]=worldPrefs[k];
 el.onchange=()=>{worldPrefs[k]=t==='number'?Number(el.value):el[attr];save('world',worldPrefs);applyWorld()}
}
$('userLabel').textContent='Saved on this device';
addEventListener('pagehide',flushCareer);
document.addEventListener('visibilitychange',()=>{if(document.hidden){if(gameSession&&state)trackCareer(state);flushCareer();clearInput()}});

applyWorld();worldReady();refreshGoal();

(()=>{
 let timer,index=mapIndex,active=false;
 const layer=$('weather44'),back=$('backdrop'),reduced=matchMedia('(prefers-reduced-motion: reduce)');
 const visible=()=>!document.hidden&&!$('home').hidden&&!$('lobby').hidden&&$('access').hidden&&!gameSession;
 function paint(){
   const m=maps[index],n=m.theme%8;
   back.style.backgroundImage='url(geo'+(1+(m.theme>>3))+'.png)';
   back.style.backgroundPosition=(n%2*100)+'% '+((n>>1)*100/3)+'%';
   $('homeLocation').textContent=m.region+'   /   '+m.country;
   $('locationName').textContent=m.name;
   layer.replaceChildren();
   if(!worldPrefs.motion||reduced.matches)return;
   const kind=['lantern','snow','leaf','sand','spark','sand','spark','spark','sand','leaf','sand','leaf','leaf','snow','snow','spark'][m.theme];
   layer.className=kind;
   const count={snow:24,leaf:12,lantern:6,sand:16,spark:8}[kind];
   for(let j=0;j<count;j++){
    const dot=document.createElement('i');
    dot.style.cssText='left:'+((j*37+9)%100)+'%;--d:'+(5+(j*3%7))+'s;--lag:-'+((j*2.73)%9)+'s;--size:'+(0.55+(j%4)*.18);
    if(kind==='sand')dot.style.top=(44+(j*13)%48)+'%';
    layer.append(dot)
   }
 }
 function next(){index=(index+1)%maps.length;paint()}
 function sync(){
  clearInterval(timer);active=visible();layer.replaceChildren();if(!active)return;
  paint();if(worldPrefs.motion&&!reduced.matches)timer=setInterval(next,8500)
 }
 window.wall44=i=>{index=i;sync()};
 $('next44').onclick=()=>{index=(index+1)%maps.length;sync()};
 const obs=new MutationObserver(sync);
 for(const el of [$('home'),$('lobby'),$('access')])obs.observe(el,{attributes:true,attributeFilter:['hidden']});
 document.addEventListener('visibilitychange',sync);reduced.addEventListener?.('change',sync);
 document.querySelector('[data-pref=motion]').addEventListener('change',sync);
 sync()
})();
