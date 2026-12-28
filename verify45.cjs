const {chromium}=require('playwright'),{resolve}=require('node:path'),assert=require('node:assert/strict')
;(async()=>{
const browser=await chromium.launch({executablePath:process.env.CHROMIUM,args:['--no-sandbox','--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader']})
try{
 const p=await browser.newPage({viewport:{width:740,height:360},hasTouch:true});
 const errors=[];p.on('pageerror',e=>{errors.push(e.message);console.error(e.message)});
 p.on('console',m=>{if(m.type()==='warning')console.log(m.text().slice(0,140))});
 await p.addInitScript(()=>window.Phone={token:()=>crypto.randomUUID()});
 if(process.env.SOFTWARE_GL)await p.addInitScript(()=>{
  const original=HTMLCanvasElement.prototype.getContext;
  HTMLCanvasElement.prototype.getContext=function(type,opts){
   return original.call(this,type,type==='webgl2'?{...opts,failIfMajorPerformanceCaveat:false}:opts)
  }
 });
 await p.goto('file://'+resolve('web/index.html'));
 const tap=s=>p.locator(s).tap({timeout:24000}),shot=name=>p.screenshot({path:'results/'+name+'.png'});
 await p.waitForFunction(()=>!$('lobby').hidden);
 assert.equal(await p.locator('input[type=password],#switchPilot').count(),0);
 await p.evaluate(()=>{save('profile',{...avProfile(),name:'Comet45'});save('check45',125)});
 await p.reload();await p.waitForFunction(()=>!$('lobby').hidden);
 assert.equal(await p.textContent('#callsign'),'Comet45');
 assert.equal(await p.evaluate(()=>read('check45')),125);
 console.log('PASS login-free boot, local profile after reload');
 await p.evaluate(()=>{selectMap(1);$('next44').click()});assert.equal(await p.evaluate(()=>mapIndex),1);
 assert.equal(await p.evaluate(()=>$('weather44').className),'leaf');
 await tap('#inventory44');assert.equal(await p.evaluate(()=>$('weather44').childElementCount),0);
 await tap('[data-page=guns]');await tap('#tabs44 [data-page=kit]');await tap('#close');
 console.log('PASS wallpapers isolated from match, inventory tabs')
 await p.evaluate(()=>{soloPick=map.name;showDrill()});
 assert.equal(await p.locator('[data-drill]').count(),10);await shot('modes45');
 const results=await p.evaluate(()=>{
  const rows=[];
  for(const button of all('[data-drill]')){
   button.click();$('goBot').click();
   const m=state;rows.push([drill,m.mode,m.players.length,m.players[0].maxHp,m.rules.ammo,m.rules.fly,m.rules.allGuns,m.rules.bombs,m.time]);
   if(drill!=='night'){leave();showDrill()}
  }return rows
 });
 console.log(results);assert(results.every(r=>r[3]===250));assert.equal(results[3][2],2);assert.equal(results[4][2],8);assert(results[5][5]&&results[6][4]&&results[7][7]&&results[8][6]&&results[9][8]<=120);
 await p.waitForFunction(()=>SkyGL.mode()!=='idle');
 console.log('Renderer',await p.evaluate(()=>SkyGL.mode()));
 if(process.env.SOFTWARE_GL){
   assert.equal(await p.evaluate(()=>SkyGL.mode()),'webgl2');
   await p.evaluate(()=>document.querySelector('#game').previousElementSibling.getContext('webgl2').getExtension('WEBGL_lose_context').loseContext());
   await p.waitForFunction(()=>SkyGL.mode()==='canvas',null,{timeout:3000});
   console.log('PASS GL context loss fallback');
 }
 await tap('#pause');await shot('paused45');await tap('#settings44');
 await p.selectOption('#fps','30');await tap('[data-pane=tune42]');
 await p.locator('#tune-speed').evaluate(el=>{el.value=85;el.oninput()});
 await tap('#close');await tap('#resume');
 assert(await p.evaluate(()=>!paused&&!!gameSession&&$('fps').value==='30'&&read('tuning42',{}).speed===85));
 console.log('PASS practice settings, close and resume');
 await p.evaluate(()=>{leave();drill='teams';start();gameSession.online=true;pause(true);$('settings44').click()});
 await p.selectOption('#cap42','45');await tap('#close');await p.evaluate(()=>{gameSession.online=false;$('resume').click()});
 assert(await p.evaluate(()=>RiftRate.getCap()===45&&!paused));
 await p.evaluate(()=>{state.practice=false;state.players[0].deaths++;matchPreset(state.players[0]);paused=true});
 assert(await p.isHidden('#matchPreset'));assert.deepEqual(errors,[]);
 console.log('PASS network settings UI and multiplayer spawn picker disabled')
}finally{await browser.close()}
})().catch(e=>{console.error(e);process.exitCode=1})
