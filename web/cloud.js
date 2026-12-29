'use strict';
// V41 test transport. A lobby leader has the same gameplay path as every other pilot.
const CloudMatch=(()=>{
 const storage='rift45-server-url';
 let link=null,id=0,pin='';
 function parse(raw){
   try{
     const u=new URL(raw.trim());
     if(!['https:','wss:','http:','ws:'].includes(u.protocol)||u.username||u.password||u.search||u.hash||u.pathname!=='/')return '';
     const local=/^(localhost|127\.0\.0\.1|\[::1\])$/.test(u.hostname);
     if((u.protocol==='http:'||u.protocol==='ws:')&&!local)return '';
     return (u.protocol==='wss:'||u.protocol==='https:'?'https://':'http://')+u.host;
   }catch{return ''}
 }
 function host(){return parse(localStorage.getItem(storage)||'')}
 function configure(raw){
   const name=parse(raw);
   if(!name)return false;
   if(link)dispose(link,error('Server address changed.'));
   localStorage.setItem(storage,name);return true
 }
 const error=(message,status=503)=>Object.assign(Error(message),{status});
 function dispose(c,why){
   if(link===c)link=null;
   for(const p of c.pending.values())p.reject(why);
   c.pending.clear();try{c.ws.close()}catch{}
 }
 function open(code,receive){
   const address=host();
   if(!address)throw error('Set the multiplayer server address first.',400);
   const ws=new WebSocket(address.replace(/^http/,'ws')+'/v41/room/'+code);
   ws.binaryType='arraybuffer';
   const c=link={ws,pending:new Map(),code};
   ws.onopen=()=>{
     c.heard=performance.now();
     // After a reconnect, transmit only the most recent movement. Retire
     // older tick promises when that snapshot arrives.
     let latest;
     for(const p of c.pending.values())if(p.tick)latest=p;else p.send();
     latest?.send()
   };
   ws.onmessage=e=>{
     c.heard=performance.now();
     let rid,frame;
     if(typeof e.data==='string'){
       const n=e.data.indexOf('\n');rid=Number(e.data.slice(0,n));frame=e.data.slice(n+1);
     }else{
       try{[rid,frame]=globalThis.Binary45.decode(e.data);c.binary=true}
       catch{return dispose(c,error('Invalid binary frame'))}
     }
     const p=c.pending.get(rid);
     if(!rid&&link===c){
       try{CloudMatch.push?.(receive(frame))}catch(e){console.warn('V41 snapshot',e.message)}
       return
     }
     if(!p)return;
     let v;
     try{v=receive(frame)}catch{p.reject(error('Invalid V41 frame'));return}
     if(v.error){p.reject(error(v.error,v.status));return}
     if(!v.ok&&v.protocol!==41){p.reject(error('Game server required.',403));return}
     // Resolve newest first. riftTick ignores superseded replies.
     p.resolve(v);
     if(p.tick)for(const [k,q] of c.pending)if(k<rid&&q.tick)q.resolve(v);
   };
   ws.onclose=e=>dispose(c,error(e.reason||'Game server unavailable. Check the server address.',[4001,4002].includes(e.code)?403:503));
   ws.onerror=()=>dispose(c,error('Multiplayer server unavailable. Check the server address.'));
   return c
 }
 async function request(action,data,receive){
   const fresh=action==='join'||action==='create';
   const code=action==='create'?String(100000+crypto.getRandomValues(new Uint32Array(1))[0]%900000):data.code;
   if(!/^\d{6}$/.test(code))throw error('Invalid PIN.',400);
   if(fresh&&link)dispose(link,error('Changed rooms.'));
   if(action==='leave'&&(!link||link.code!==code))return {ok:true};
   if(link&&link.code!==code)throw error('Room changed.',403);
   if(link&&link.ws.readyState>=2)dispose(link,error('Reconnecting.'));
   const c=link||open(code,receive),ws=c.ws,rid=++id,tick=!!data.riftTag;
   if(tick&&(ws.bufferedAmount>24576||c.pending.size>=28))throw error('Busy',429);
   const msg={...data,action,code,protocol:41,rid};
   const body=c.binary?globalThis.Binary45.encode(msg):JSON.stringify({...msg,binary45:true});
   try{
     const v=await new Promise((ok,no)=>{
       const finish=fn=>v=>{clearTimeout(timer);c.pending.delete(rid);fn(v)};
       // A late movement reply must not tear down a healthy room.
       const timer=setTimeout(()=>{
         const why=error('Game server timed out.');
         if(tick&&ws.readyState===1&&performance.now()-c.heard<4000)p.reject(why);
         else dispose(c,why)
       },tick?(ws.readyState===0?4800:1800):8000);
       const p={tick,resolve:finish(ok),reject:finish(no),send(){
         try{ws.send(body)}catch{dispose(c,error('Network interrupted.'))}
       }};
       c.pending.set(rid,p);
       if(ws.readyState===1)p.send()
     });
     pin=code;return v
   }catch(e){
     if(fresh||e.status===403||e.status===404)dispose(c,e);
     throw e
   }finally{if(action==='leave'){pin='';dispose(c,error('Left room.'))}}
 }
 return {binary:()=>!!link?.binary,request,host,configure,address:()=>pin}
})();
