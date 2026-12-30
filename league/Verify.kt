package rush
fun main(){
 val a=Game();val d=Desktop(1280,640)
 for(i in 0..11){
  val u=Game();u.hero=i;u.practice();val m=u.state;val p=m.people[0];val q=m.people[1]
  p.hp=50;p.x=850.0;p.y=808.0;p.fuel=0.0;p.frags=0;q.x=905.0;q.y=808.0;q.shield=0.0
  p.pad.tap(4);m.shoot(p);check(p.skill==12.0)
  check(when(i){
   0->p.x==1005.0;1->p.shield>2;2->p.hp==132;3->p.rapid==4.0;4->p.fuel==100.0;5->p.frags==1
   6->p.cloaked;7->q.hp==m.health-55;8->p.hp==105;9->p.x==620.0;10->q.chill==3.0;else->p.hp==86
  }){"power $i"}
  p.skill=11.0;p.pad.tap(4);m.shoot(p);check(p.skill==11.0)
  if(i==6){
   m.people.retainAll(listOf(p,q));m.brain(q);check(!q.pad.fire)
   p.skill=12.0;q.pad=Pad();m.people.remove(q);repeat(299){m.tick()};check(p.cloaked);repeat(2){m.tick()};check(!p.cloaked)
  }
 }
 for(i in 0..7){val u=Game();u.drill=i;u.practice();repeat(180){u.state.tick()};if(i==5||i==6)check(u.state.people.all{gunClass(it.gunId)==if(i==5)"SNIPER" else "SHOTGUN"})}
 println("PASS 12 powers, cooldown lock, five-second cloak, 8 practice modes")
 for(i in 0..11){
  val u=Game();u.hero=i;u.map=i%8;u.nav("studio");u.clock=1.0
  val original=u.style
  for(j in 0..8){
   u.render(d,1280.0,640.0)
   u.touch(4,1228.0,128.0+48*j,0);u.touch(4,0.0,0.0,2)
   check(u.style ushr (j*3) and 7==1){"editor $i $j"}
  }
  check(u.style!=original);u.practice()
  val m=u.state;val p=m.people.first()
  check(p.look==i)
  p.x=500.0;p.y=808.0;p.ground=true;p.pad.squat=true;p.pad.x=1.0
  repeat(28){m.move(p);check(p.squat&&p.ground&&p.y==808.0&&p.height==30.0)}
  check(p.x>520&&p.stride>0)
  p.pad.fire=true;m.shoot(p);check(p.flash>0)
  val bytes=snapshot(m,true).read();bytes.readByte();bytes.readBoolean()
  val q=decode(bytes).people.first()
  check(q.look==i&&q.squat&&q.suit==u.style)
  q.pad.y= -1.0;m.move(q);check(!q.squat&&q.jet)
 }
 check(zones.indices.map{landscape(it).contentHashCode()}.distinct().size==8)
 println("PASS 12 heroes, 108 editor interactions, 8 distinct landscapes, kneel-walk, fire, sync and jet release")
 check(a.tier==3)
 a.nav("armory")
 for(k in 0..3){
  a.clock+=.5;a.render(d,1280.0,640.0)
  a.touch(1,705.0+k*145,145.0,0);a.touch(1,0.0,0.0,2);check(a.tier==k)
  for(i in guns.indices){
   a.pref[2]=i
   val p=a.player();check(p.evo==k)
   p.x=190.0;p.y=240.0
   p.suit=6 shl 3
   d.hero(p,1.0);p.squat=true;p.aim=-1.57;d.hero(p,1.6)
   val m=Match(1);m.add(p);val r=m.racks.first();p.x=r.mid;p.y=r.y;p.pad.tap(6);m.shoot(p)
   check(p.evo==k&&p.gunId==m.loot(0))
   val packet=snapshot(m,true).read();packet.readByte();packet.readBoolean()
   val q=decode(packet).people.first();check(q.evo==k&&q.gunId==p.gunId)
  }
 }
 println("PASS 208 weapon/tier combinations, tap selection, pickup and network snapshots")
}
