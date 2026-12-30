import './arena.js';
import './rooms.js';
// Each six-digit PIN uses an isolated Durable Object instance.
export class CupRoom {
 peers=new Map()
 fetch(req){
  if(this.peers.size>=12)return new Response('Full',{status:429});
  this.core??=new globalThis.CircuitRoom(new URL(req.url).pathname.split('/').pop());
  const [client,sock]=Object.values(new WebSocketPair());sock.accept();
  const key=crypto.randomUUID();this.peers.set(key,{ws:sock,since:Date.now()});
  let last=Date.now(),budget=90;
  const close=()=>{
   this.peers.delete(key);this.core.remove(key);
   if(!this.peers.size){clearInterval(this.timer);this.timer=null}
  };
  sock.addEventListener('close',close);sock.addEventListener('error',close);
  sock.addEventListener('message',e=>{
   if(!this.peers.has(key))return;const now=Date.now();budget=Math.min(90,budget+(now-last)*.065)-1;last=now;
   if(typeof e.data!=='string'||e.data.length>1200||budget<0){close();sock.close(1008,'Bad request');return}
   try{
    const msg=JSON.parse(e.data);
    const response=this.core.handle(msg,key,now);
    if(msg.action!=='sync')sock.send(JSON.stringify(response));
    if(response.left){close();sock.close(1000,'Left')}
   }catch(err){try{sock.send(JSON.stringify({error:err.message}))}catch{close()}}
  });
  this.timer??=setInterval(()=>{
   const t=Date.now();this.core.step(t);
   const playing=this.core.game?.stage==='playing';
   if(!playing&&t-(this.lastPush||0)<400)return;
   this.lastPush=t;
   for(const [token,{ws,since}] of this.peers){
    if(!this.core.seats.has(token)){if(t-since>15000){this.peers.delete(token);try{ws.close(1000,'Idle')}catch{}}continue}
    try{if(!(ws.bufferedAmount>28000))ws.send(JSON.stringify(this.core.view(token)))}catch{this.core.remove(token);this.peers.delete(token)}
   }
   if(!this.peers.size){clearInterval(this.timer);this.timer=null}
  },1000/30);
  return new Response(null,{status:101,webSocket:client})
 }
}
