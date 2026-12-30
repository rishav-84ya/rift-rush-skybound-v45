'use strict';
globalThis.CircuitRoom=class CircuitRoom{
 constructor(code){this.code=code;this.seats=new Map();this.acc=0}
 remove(key){
  const p=this.seats.get(key);if(!p)return;
  this.seats.delete(key);const g=this.game;
  g.players=g.players.filter(q=>q!==p);g.shots=g.shots.filter(b=>b.id!==p.id);
  if(!this.seats.size){this.game=null;this.host=null;return}
  if(key===this.host)this.host=this.seats.keys().next().value;
  if(g.stage==='playing'&&new Set(g.players.map(a=>a.side)).size<2){g.win=g.players[0].side;g.stage='done'}
 }
 step(now){
  for(const [key,p] of this.seats)if(now-p.last>14000)this.remove(key);
  const delta=Math.min(200,Math.max(0,now-(this.time??now)));this.time=now;
  if(this.game?.stage!=='playing')return;
  this.acc+=delta;
  while(this.acc>=1000/60){RedCircuit.tick(this.game);this.acc-=1000/60}
 }
 handle(d,key,now){
  const R=globalThis.RedCircuit;this.step(now);
  if(!d||d.build!==4510||d.code!==this.code||!key)throw Error('Check PIN and install 45.0.0010 on all phones.');
  if(d.action==='create'){
   if(this.game)throw Error('PIN in use. Try again.');
   this.game=R.create({map:d.map,target:d.target,teams:d.teams===true});this.host=key
  }
  const g=this.game;
  if(!g)throw Error('Room not found');
  if(d.action==='join'||d.action==='create'){
   if(!this.seats.has(key))this.seats.set(key,R.add(g,d));
  }
  const p=this.seats.get(key);if(!p)throw Error('Rejoin the room');
  p.last=now;
  if(d.action==='leave'){this.remove(key);return {left:true}}
  if(d.action==='start'){
   if(key!==this.host)throw Error('Only the host can start');
   if(g.stage==='lobby')R.start(g)
  }
  if(d.action==='sync'&&g.stage==='playing')R.input(p,d.input);
  return this.view(key)
 }
 view(key){
  return {build:4510,code:this.code,host:this.host===key,id:this.seats.get(key)?.id,state:RedCircuit.snapshot(this.game)}
 }
}
