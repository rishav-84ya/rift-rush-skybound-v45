// Exercise two complete game clients against the local Worker. Only rewrite the socket destination.
const {chromium}=require('playwright')
const {pathToFileURL}=require('node:url'),{resolve}=require('node:path'),assert=require('node:assert/strict')
async function main(){
 const b=await chromium.launch({executablePath:process.env.CHROMIUM||'/usr/bin/chromium',args:['--no-sandbox','--disable-background-timer-throttling','--disable-renderer-backgrounding','--disable-backgrounding-occluded-windows']})
 const faults=[]
 try{
 async function tab(role){
  const page=await b.newPage({viewport:{width:844,height:390},hasTouch:true})
  page.on('pageerror',e=>{if(!faults.length)console.error(e);faults.push(e.message)})
  await page.route(/^https?:/,r=>r.abort())
  await page.addInitScript(live=>{
    window.opened=[];
    window.WebSocket=class extends WebSocket{
      constructor(url){
        const u=new URL(url);
        if(u.hostname!=='riftline-v44-sky-test-riftline-relay.officialtips527.workers.dev'||!u.pathname.startsWith('/v41/room/'))throw Error('Unexpected route')
        super(live?url:'ws://127.0.0.1:8741'+u.pathname);opened.push(this);
      }
    };
    window.Phone={token:()=>crypto.randomUUID(),host:()=>{throw Error('Unexpected mobile host')}}
  },process.env.V41_PREVIEW==='1')
  if(process.env.V41_PREVIEW==='1'){
    // Node forwards each preview WebSocket byte-for-byte for headless test
    // runners where Chromium has no independent network access.
    await page.routeWebSocket('wss://riftline-v44-sky-test-riftline-relay.officialtips527.workers.dev/**',client=>{
      const upstream=new WebSocket(client.url()),queued=[];
      const openedAt=Date.now();
      page.once('close',()=>upstream.close());
      upstream.onopen=()=>{console.log('Opened',role,Date.now()-openedAt,'ms');for(const s of queued)upstream.send(s)};
      upstream.onmessage=e=>client.send(e.data);
      upstream.onclose=e=>{console.log('Closed',role,e.code);client.close().catch(()=>{})};
      client.onClose(()=>upstream.close());
      client.onMessage(s=>upstream.readyState===1?upstream.send(s):queued.push(s));
    })
  }
  await page.goto(pathToFileURL(resolve('web','index.html')).href)
  if(process.env.V41_PREVIEW==='1')await page.evaluate(()=>{
    const Native=window.WebSocket;
    window.opened=[];
    window.WebSocket=new Proxy(Native,{construct(Target,args){
      const socket=new Target(...args);
      if(!opened.includes(socket))opened.push(socket);return socket;
    }});
  });
  await page.waitForFunction(()=>window.RiftRate,null,{timeout:12000})
  await page.evaluate(role=>{
    $('playOnline').click();friendMenu.querySelector('button').click();
    pickRule('teams');$('teamSize').value='1v1';$('name').value=role;$('voice').checked=false
  },role)
  return page
 }
 const [h,g]=await Promise.all([tab('Pioneer'),tab('Rook')])
 const id=await h.evaluate(async()=>{await enterRoom('create');return room?.code||$('roomError').textContent})
 assert.match(id,/^\d{6}$/)
 assert.equal(await g.evaluate(async(pin)=>{$('joinCode').value=pin;await enterRoom('join');return room?.code||$('roomError').textContent},id),id)
 await h.waitForFunction(()=>!$('launch').disabled,null,{timeout:8000})
 await h.evaluate(()=>$('launch').click())
 for(const p of [h,g]){
   await p.waitForFunction(()=>gameSession?.online&&room.latest&&!room.latest.countdown,null,{timeout:12000})
   assert.deepEqual(await p.evaluate(()=>[LocalMatch.path(),room.host,opened.length,room.latest.mode]),['Server',false,1,'teams'])
 }
 await g.evaluate(()=>{$('pause').click();$('settings44').click();$('cap42').value='45';$('cap42').onchange();$('close').click();$('resume').click()});assert(await g.evaluate(()=>RiftRate.getCap()===45&&!paused&&$('matchPreset').hidden));console.log('PASS online paused FPS, resume and no spawn picker');
 await g.evaluate(()=>{keys.KeyD=true;keys.KeyW=true;keys.KeyF=true;aim=-.8;urgentInput()})
 await h.waitForFunction(()=>state.players[1].shotSeq>0,null,{timeout:6000})
 for(const p of [h,g])console.log(await p.evaluate(()=>({shots:state.players.map(q=>q.shotSeq),frames:room.diag.frame.length,replies:room.diag.reply.length,timeouts:room.diag.timeouts})))
 console.log('PASS creator and joiner on server, synchronized firing')
 const key=await g.evaluate(()=>{keys={};opened[0].close();return room.key})
 await g.waitForFunction(()=>opened.length>=2&&opened.at(-1).readyState===1&&room&&performance.now()-room.lastOK<300,null,{timeout:8000})
 assert.equal(await g.evaluate(()=>room.key),key)
 console.log('PASS joiner reconnects to original seat')
 const t=await g.evaluate(()=>room.latest.time)
 await h.close()
 await g.waitForFunction(()=>room?.latest?.players.some(p=>p.bot)&&!$('takeover').hidden,null,{timeout:12000})
 assert((await g.evaluate(()=>room.latest.time))<t-3)
 assert.equal(await g.evaluate(()=>room.latest.players[0].name),'Rook')
 console.log('PASS creator app closed, clock continues, bot and notification visible')
 assert.deepEqual(faults,[])
 }finally{await b.close()}
}
main().catch(e=>{console.error(e);process.exitCode=1})
