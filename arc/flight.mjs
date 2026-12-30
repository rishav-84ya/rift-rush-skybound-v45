import assert from 'node:assert/strict'
import '../web/binary.js';
import './server/match.js';
import {runtime} from './runtime.js';
const {SkyfallConfig,SkyfallLocal,ArenaPhysics}=runtime;
const A=ArenaPhysics,C=SkyfallConfig,E=SkyfallLocal.online;
const lane=[[0,800,1800,60]];
for(const hz of [30,60,120]){
 let p={weapon:150,vx:0,vy:0,x:190,y:777,fuel:100,ground:true}
 const advance=(frames,input)=>{while(frames--)A.step(p,input,1/hz,lane)}
 advance(hz*3,{})
 assert.equal(p.y,777);assert(!p.jet&&p.ground);
 advance(hz/2,{jet:true,thrust:1});assert(p.jet&&p.y<655&&p.y>610);
 const lift=p.y;advance(3,{});assert(!p.jet&&p.y<lift)
 advance(hz*2,{});assert(p.y===777&&p.ground&&!p.jet&&p.vy===0)
}
console.log('PASS idle, boot lift, release momentum, gravity and landing at 30/60/120 steps/s')
let verified=0
for(const id of C.activeIds){
 const w=C.weapons[id],span=w.rig.scale*(w.rig.end+(w.group==='Pistol'?7:24));
 assert(Math.abs(span-({AR:31,SMG:27,Pistol:16,Heavy:33,Shotgun:29,Sniper:36})[w.group])<1e-6)
 assert(w.life*w.velocity>=w.limit)
 for(let k=0;k<360;k++)for(let crouch of [false,true]){
  const p={aim:k*Math.PI/180,crouch,x:22,y:55}
  const m=A.mount(p.aim,crouch),t=A.muzzle(p,w)
  assert(Math.abs(t.x-(p.x+m.gripX+m.dx*w.rig.muzzle))<1e-8)
  assert(Math.abs(t.y-(p.y+m.gripY+m.dy*w.rig.muzzle))<1e-8);verified++
 }
}
console.log('PASS fixed ratios, socket and barrel alignment',verified,'poses')
const r=E.createOnline('212121',4,'solo',0,{guns:2});
const p=E.addPilot(r,{profile:{weapon:150,secondary:155}},'one',0);E.addPilot(r,{},'two',0);E.startRound(r,0)
let i=0
for(const command of ['dual','switch','switch']){
 i++;const t=2600+100*i
 E.advance(r,{one:{at:t,seq:i,round:1,command,commandId:i}},t+5)
 assert.equal(p.off,null);assert.equal(p.weapon,i===2?155:150)
}
console.log('PASS legacy pair request ignored and both single-gun switches')

