const {chromium}=require('playwright'),assert=require('node:assert/strict'),{resolve}=require('node:path');
(async()=>{
 const browser=await chromium.launch({executablePath:process.env.CHROMIUM,args:['--no-sandbox']});
 try{
 const h=await browser.newPage(),g=await browser.newPage();
 await g.exposeFunction('bridge',raw=>h.evaluate(s=>window.receiveLan(s),raw));
 for(const page of [h,g]){
  await page.addInitScript(()=>{
   window.WebSocket=class{constructor(){throw Error('Unexpected internet access')}};
   window.RTCPeerConnection=undefined;
   window.Phone={host:()=>'192.168.1.20',stopHost(){},token:()=>crypto.randomUUID(),
    request:(id,ip,raw)=>window.bridge(raw).then(result=>window.lanReply(id,result))};
  });
  await page.goto('file://'+resolve('web/index.html'));
  await page.waitForFunction(()=>!$('lobby').hidden);
  await page.evaluate(()=>LocalMatch.setMode('local'));
 }
 const a=await h.evaluate(()=>LocalMatch.request('create',{mode:'solo',mapIndex:0,rules:{},name:'Host',profile:{}}));
 const b=await g.evaluate(code=>LocalMatch.request('join',{code,name:'Friend',profile:{}}),a.code);
 assert.equal(b.roster.length,2);
 const start=await h.evaluate(a=>LocalMatch.request('start',auth(a)),a);
 assert.equal(start.phase,'playing');
 const frame=await g.evaluate(b=>LocalMatch.request('sync',{...auth(b),input:{seq:1,move:1}}),b);
 assert.equal(frame.state.players.length,2);
 console.log('PASS two WebViews simulated with Chromium, mock Java LAN transport, no WebSocket, create/join/start/sync');
 }finally{await browser.close()}
})().catch(e=>{console.error(e);process.exitCode=1})
