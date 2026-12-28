'use strict';
const playerPrefix='rift45.device.';
let pilotAlias='Sky'+(1000+Math.floor(Math.random()*9000));
async function enterWorld(){
 const access=document.getElementById('access');
 try{
   pilotAlias=localStorage.getItem(playerPrefix+'alias')||pilotAlias;
   localStorage.setItem(playerPrefix+'alias',pilotAlias)
 }catch{document.getElementById('diskError').hidden=false}
 for(const f of ['config','physics','engine','art','dam','operator','career','goals','landscapes','skygl','play','controls','predict','direct','binary','wire','cloud','lan','online','dashboard','interface']){
  await new Promise((ok,no)=>{
   const script=document.createElement('script');script.src='./'+f+'.js?v=290';script.onload=ok;script.onerror=()=>no(Error('Failed to load '+f));document.body.append(script)
  })
 }
 access.hidden=true;document.getElementById('lobby').hidden=false;resize()
}

enterWorld().catch(error=>{
 document.getElementById('loading45').textContent=error.message;
 document.getElementById('retry45').hidden=false;
 document.getElementById('retry45').onclick=()=>location.reload();
});
