package rush
import kotlin.math.*
fun main(){
 check(zones.size==8&&heroes.size==12&&guns.size==52)
 var total=0
 for((i,z) in zones.withIndex()){
  val m=Match(i);val p=Fighter(0,i%6,0,3)
  m.add(p)
  for(a in z.decks){
   check(a.x>=0&&a.end<=W&&a.x<a.end)
   p.x=a.x+40;p.y=a.y-5;p.vy=340.0;p.pad=Pad();p.ground=false;p.drop=0.0
   m.move(p);check(p.ground&&p.y==a.y)
   p.pad.squat=true;m.move(p);check(p.squat&&p.height==30.0&&p.handY==a.y-16)
   p.pad.y= -1.0;m.move(p);check(!p.squat&&p.jet&&p.y<a.y)
   check(m.cross(a,a.mid,a.y-4,a.mid+1,a.y+6))
   total++
  }
  if(i==0){val vent=z.traps.first();p.x=vent.mid;p.y=vent.y;p.ground=true;m.t=4.0;m.hazard(p);check(p.vy<0&&!p.ground)}
  for(j in 0..7){
   val g=Match(i,5,j%2==0,j%3);g.add(Fighter(0,i%6,j,j+1))
   for(k in 1..7)g.add(Fighter(k,k%6,k,k+1,true))
   check(g.people.map{it.x to it.y}.distinct().size==8)
   repeat(1300){
    g.tick()
    for(q in g.people)check(q.y.isFinite()&&q.x in 0.0..W&&q.y in 0.0..H)
    if(it%60==0){val v=snapshot(g,true).read();check(v.readByte().toInt()==5&&v.readBoolean());val r=decode(v);check(r.people.size==8&&r.shots.size==g.shots.size&&r.points.contentEquals(g.points))}
   }
  }
 }
 println("PASS $total platform landings, crouch, launch and projectile checks, 64 eight-player runs")
 for(i in guns.indices){
  val g=Match(0);val p=Fighter(0,0,i,(i+1)%32);g.add(p)
  for(k in -180..180){
   p.aim=Math.toRadians(k.toDouble());p.squat=k%2==0;p.flash=.04
   check(abs(hypot(p.muzzleX-p.x-3*p.dir,p.muzzleY-p.handY)-p.gun.len+p.kick)<.001)
  }
  p.pad.fire=true;g.shoot(p);check(g.shots.size==guns[i].pellets)
  check(p.ammo[1]==guns[p.spare].mag)
  p.pad.tap(1);g.shoot(p);check(p.slot==1)
 }
 println("PASS 18772 crouch/standing muzzle transforms, fire and spare ammo")
 for(i in heroes.indices){
  val g=Match(0);val p=Fighter(0,i%6,0,1);g.add(p)
  p.pad.tap(4);g.tick();check(p.skill>0)
  val q=Fighter(1,1,1,2);g.add(q);q.shield=0.0;g.hurt(q,999,p)
  check(q.hp==0&&g.points[0]==1)
  repeat(160){g.tick()};check(q.hp>0)
 }
 for(e in 0..3){
  val m=Match(7,3,true);m.flags=15;m.duration=600;m.nades=4
  val p=Fighter(0,2, guns.indexOfFirst{it.name=="Minigun"},51);p.suit=12345;p.evo=e;m.add(p)
  val q=Fighter(1,3,1,2);m.add(q);q.shield=0.0;m.hurt(q,500,p)
  p.pad.fire=true;m.shoot(p);check(p.ammo[0]==180)
  val d=snapshot(m,true).read();d.readByte();d.readBoolean();val r=decode(d)
  check(r.people[0].suit==12345&&r.people[0].evo==e&&r.flags==15&&r.duration==600&&r.people[0].ammo[0]==180)
 }
 println("PASS EVO elimination, outfit, 180 rounds and room rules round trip")
 val art=Desktop(1510,640)
 run {
  val m=Match(0,8,true);m.mode=4
  val q=Fighter(0,0,0,1);val z=Fighter(1,1,2,3,true)
  m.add(q);m.add(z);q.x=700.0;q.y=400.0;q.shield=0.0;z.y=q.y;z.x=675.0
  repeat(150){m.brain(z);m.shoot(z);check(!z.pad.fire&&q.hp==160)}
  z.x=550.0;repeat(150){m.brain(z);check(!z.pad.fire)}
  val deck=m.decks.first();z.y=deck.y-20;q.y=deck.y+70
  q.x=deck.mid-70;z.x=deck.mid+70
  repeat(150){m.brain(z);check(!z.pad.fire)}
  q.y=400.0;z.y=q.y
  repeat(28){m.brain(z);check(!z.pad.fire)}
  check(z.warning>0)
  repeat(18){m.brain(z);m.shoot(z)}
  check(m.shots.isNotEmpty())
  val app=Game()
  fun tap(x:Double,y:Double){
   app.render(art,1280.0,640.0)
   app.touch(1,x,y,0);app.touch(1,x,y,2)
  }
  tap(950.0,451.0);check(app.screen=="armory")
  tap(741.0,201.0);check(app.pref[181]==1)
  app.practice();tap(app.left,595.0);check(app.bag)
  tap(812.0,245.0);app.step(.04);check(!app.bag&&app.state.people.first().slot==1)
  println("PASS zombie cover, rear safety, warning and shooting, weapon pin and inventory switch")
 }
 for(w in listOf(1136.0,1280.0,1510.0)){
  val a=Game()
  for(name in listOf("home","armory","heroes","practice","multiplayer","settings","join","rules","studio","play")){
   if(name=="play")a.practice()else a.nav(name)
   a.render(art,w,640.0)
   for(b in a.buttons)check(b.x>=0&&b.x+b.w<=w+.001&&b.y+b.h<=641){name}
  }
  a.touch(1,a.left+33,a.bottom,0);a.touch(2,a.right+17,a.bottom,0)
  check(a.pad.fire&&a.pad.x>0)
  a.touch(1,0.0,0.0,2);a.touch(2,0.0,0.0,2);check(!a.pad.fire&&a.pad.x==0.0)
 }
 println("PASS six abilities, KO and respawn, 3 screen widths and dual touch release")
 for(i in zones.indices){
  val a=Match(i);val p=Fighter(0,0,0,1);a.add(p)
  check(a.rails.isNotEmpty()){"no movable platform $i"}
  val b=a.decks[a.rails.first()]
  p.x=b.mid;p.y=b.y;a.t=1.0;a.slide(true)
  check(abs(p.x-a.decks[a.rails.first()].mid)<.001)
  val r=a.racks.first();p.x=r.mid;p.y=r.y;p.pad.tap(6);a.shoot(p)
  check(p.gunId==a.loot(0)&&p.lift>0)
  p.pad.tap(5);a.shoot(p);check(p.mood>0)
  val d=snapshot(a,true).read();d.readByte();d.readBoolean();check(decode(d).people.first().gunId==p.gunId)
 }
 for(mode in 0..4){
  val app=Game();app.drill=mode;app.minutes=1;app.pref[4]=1;app.practice()
  val m=app.state;check(m.teams==(mode==1||mode==4))
  val p=m.people[0]
  for(q in m.people.filter{it.side==1}){q.shield=0.0;m.hurt(q,999,p)}
  if(mode==2)check(p.gunId==1)
  m.points[0]=16;m.tick();check(m.win == -2);m.t=59.999
  m.tick();check(m.win==0)
  for(dir in listOf(-1,1)){
   app.touch(2,app.right+1,app.place(1).second+dir*45,0);check(abs(app.pad.aim-dir*PI/2)<.01);app.touch(2,0.0,0.0,2)
  }
 }
 println("PASS platform riders on eight maps, pickups, emotes, timers, ladder, zombies, team sizes and vertical aim")
 val a=Game();val b=Game();a.online=false;b.online=false
 a.practice();repeat(100){a.step(STEP)};java.io.File("out/test.bin").writeBytes(snapshot(a.state,true));a.leave()
 fun waitFor(test:()->Boolean){repeat(380){a.step(.02);b.step(.02);if(test())return;Thread.sleep(9)};error("Timed out "+a.notice+" "+b.notice)}
 try{
  a.connect(true);waitFor{!a.pending};b.connect(false,a.link!!.code,"127.0.0.1")
  waitFor{a.state.people.size==2&&b.state.people.size==2}
  a.enter();waitFor{b.screen=="play"};b.pad.tap(1);b.pad.fire=true
  waitFor{a.state.people[1].slot==1&&b.state.people[1].ammo[1]<8}
  b.leave();waitFor{a.screen=="result"}
  println("PASS two native Kotlin sessions over loopback TCP, join, host, swap, fire, disconnect and result")
 }finally{a.leave();b.leave()}
}
