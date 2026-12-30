import './arena.js'
import './rooms.js'
import assert from 'node:assert/strict'
const R=globalThis.RedCircuit
assert.equal(new Set(R.maps.map(m=>JSON.stringify(m.paths))).size,8)
let count=0
for(const [map,m] of R.maps.entries()){
 for(const r of m.rails)assert(r.x<r.u)
 for(const [x,y] of m.spawns){
  assert(Math.abs(R.floorAt(m,x,y-.3,y+.3)-y)<.3)
  count++
 }
 for(let run=0;run<20;run++){
  const g=R.create({map,bots:7,teams:!!(run%2)}),p=R.add(g)
  R.start(g)
  for(const a of g.players)for(const b of g.players)if(a!==b)assert(Math.hypot(a.x-b.x,a.y-b.y)>50)
  const y=p.y
  for(let i=0;i<15;i++)R.move(p,{my:-1},m)
  assert(p.jet&&p.y<y-10&&p.fuel<100)
  for(let i=0;i<100;i++)R.move(p,{},m)
  assert(p.ground&&p.y<=y+.2)
 }
}
console.log('PASS 8 maps,',count,'spawn heights, 160 eight-player starts and jet landings')
assert.equal(R.series.length,15)
for(const m of R.series){
 const make=()=>{const g=R.create(m);R.add(g);R.start(g);return g}
 const g=make(),[p,q]=g.players
 p.shield=999
 if(m.mode==='hold')g.elapsed=m.target-.001
 if(m.mode==='relay')for(let j=0;j<m.target;j++){
  ;[p.x,p.y]=g.beacon;g.capture=1.349;R.tick(g)
 }
 if(['duel','hunt','boss'].includes(m.mode))for(let j=0;j<m.target;j++){
  q.shield=0;R.damage(g,p,q,10000)
  if(j<m.target-1)for(let k=0;k<118;k++)R.tick(g)
 }
 R.tick(g);assert.equal(g.win,0,m.title)
 const loss=make();loss.time=.001;R.tick(loss);assert.equal(loss.win,1)
 const fail=make();fail.lives=1;fail.players[0].shield=0
 R.damage(fail,fail.players[1],fail.players[0],10000);assert.equal(fail.win,1)
}
console.log('PASS forced objectives, timeout and last life in all 15 rounds')
assert.equal(R.guns.length,12)
for(const w of R.guns){
 const g=R.create(),p=R.add(g,{gun:w.id});R.add(g);R.start(g)
 R.input(p,{seq:1,fire:true});R.tick(g);assert.equal(p.ammo[0],w.cap-1)
 assert.equal(p.ammo[1],R.guns[p.kit[1]].cap)
 R.input(p,{seq:2,cmd:1,action:'swap'});R.tick(g);assert.equal(p.slot,1)
 R.input(p,{seq:3,cmd:2,action:'grenade'});R.tick(g);assert.equal(p.grenades,1)
}
console.log('PASS single-gun fire, spare magazine, swaps, grenades')
const c=new globalThis.CircuitRoom('123456'),msg=(key,action,data={})=>c.handle({code:'123456',build:4510,action,...data},key,50)
msg('h','create',{teams:true})
assert.throws(()=>msg('h','start'))
assert.throws(()=>msg('z','join',{code:'123455'}))
for(let i=1;i<8;i++)msg('g'+i,'join')
assert.throws(()=>msg('extra','join'))
assert.throws(()=>msg('g1','start'))
msg('h','leave');msg('g1','start')
assert.equal(c.game.players.filter(p=>p.side).length,3)
assert(!JSON.stringify(c.view('g1')).includes('"last"'))
c.step(15100);assert.equal(c.game,null)
console.log('PASS room capacity, PIN, host handoff, team rebalance, expiry')
