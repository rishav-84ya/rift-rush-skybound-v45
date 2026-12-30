import assert from 'node:assert/strict';
import '../web/binary.js';
import './server/match.js';
import {runtime} from './runtime.js';
const {SkyfallConfig,SkyfallLocal,ArenaPhysics}=runtime;
const E=SkyfallLocal.online;
assert.equal(new Set(SkyfallConfig.maps.map(m=>JSON.stringify(m.platforms))).size,16)
for(let i=0;i<16;i++){
 const r=E.createOnline('343434',i,'solo',0,{guns:2});
 const p=E.addPilot(r,{profile:{weapon:133,secondary:137}},'one',0);
 E.addPilot(r,{},'two',0);E.startRound(r,0);
 E.advance(r,{one:{at:2600,seq:1,fire:true,round:1}},2610);
 assert.equal(p.off.weapon,137);assert.equal(p.spareAmmo,53);assert.equal(p.ammo,37);
 assert.deepEqual(r.effects.filter(e=>e.kind==='shot').map(e=>e.hand),[0,1]);
 const kinds=new Set();
 for(let k=0;k<4;k++){
  r.time=r.duration-4-6*k-2.1;
  E.advance(r,{},2650+k*40);if(r.hazard?.active)kinds.add(r.hazard.kind)
 }
 assert.equal(kinds.size,i<12?4:0)
}
console.log('PASS 16 layouts, 12 hazard rotations, simultaneous dual fire and separate ammo')
assert.equal(SkyfallConfig.arsenal.length,28)
assert.equal(SkyfallConfig.activeIds.size,160)
for(const [i,w] of ['Raijin','Mistral','Longbow','Ragnarok'].entries()){
 const base=149+i*4
 assert.equal(SkyfallConfig.weapons[base].name,w)
 for(let tier=0;tier<4;tier++)assert.equal(SkyfallConfig.weapons[base+tier].evo,tier)
}
function regen(kills){
 const p={x:50,y:80,vx:0,vy:0,aim:0,fuel:20,weapon:149,ground:true,stride:0,kills};
 ArenaPhysics.step(p,{},1/120,[],0)
 return p.fuel-20
}
for(let k=1;k<=3;k++)assert(Math.abs(regen(2*k)/regen(0)-1-.05*k)<1e-9)
console.log('PASS four new families and fuel recovery at 2, 4 and 6 eliminations')
