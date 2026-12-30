package rush

import kotlin.math.*
import kotlin.random.Random

const val W=1800.0
const val H=850.0
const val STEP=1.0/60
const val INK=0x050918
const val PAPER=0xf4f9ff
const val LIME=0x59ff92
const val HOT=0xff544b
const val ICE=0x53c8ff
data class Platform(val x:Double,val y:Double,val end:Double){
 val mid=(x+end)/2
 fun spans(u:Double)=u in x..end
}
class Zone(val name:String,val hint:String,val tint:Int,val base:Int,val key:Int,vararg rows:String){
 val decks=rows.flatMap{r->
  val a=r.split(" ").map{it.toDouble()}
  a.drop(1).chunked(2).map{Platform(it[0],a[0],it[1])}
 }+Platform(0.0,808.0,W)
 val pads=listOf(decks[1],decks[decks.size-3])
 val traps=decks.filterIndexed{i,p->i%3==0 && p.end-p.x>135}.take(5)
}
val zones=listOf(
 Zone("Skybreak","Jet vents blast you upward",0xffc738,0x20567a,0,
 "164 150 460 735 1065 1340 1650","295 0 240 475 750 1050 1325 1560 1800","423 260 490 742 1058 1310 1540","555 32 325 540 786 1014 1260 1475 1768","688 282 580 800 1000 1220 1518"),
 Zone("Cinder Rift","Watch the lava warning lights",0xff7624,0x65313a,1,
 "126 770 1030","226 350 635 1165 1450","333 40 318 666 1134 1482 1760","450 274 588 1200 1526","565 40 210 515 762 1038 1285 1590 1760","687 220 476 704 1096 1324 1580"),
 Zone("Vinefall","Toxic blooms spit spores",0x93ec4c,0x24634e,2,
 "124 102 402 928 1290","227 490 862 1340 1780","327 22 345 925 1175","414 420 704 1190 1590","503 60 285 782 1060 1590 1790","608 350 580 1096 1360","696 46 272 654 976 1468 1700"),
 Zone("Night Market","Pulse gates electrify rooftops",0xff62c5,0x463b84,3,
 "135 0 344 1456 1800","236 420 725 1075 1380","328 90 328 755 1045 1472 1710","440 305 612 1188 1495","536 0 236 648 1152 1564 1800","634 324 596 1204 1476","708 0 218 745 1055 1582 1800"),
 Zone("Whiteout","Slick ice and falling shards",0x72faff,0x38699c,4,
 "132 387 692 1270 1530","246 30 315 800 1140 1533 1788","362 355 805 1170 1455","472 70 265 820 1186 1450 1675","577 272 660 1160 1410","696 65 260 730 1100 1490 1760"),
 Zone("Clockwork","Saw blades sweep the bridges",0xffbc57,0x654134,5,
 "152 100 372 528 868 1000 1240 1440 1710","284 0 150 312 554 839 1094 1270 1515","405 70 387 622 837 1125 1415 1603 1800","535 327 623 820 1160 1386 1602","670 24 265 656 915 1110 1330 1540 1770")) + listOf(
 Zone("Sunken Spire","Flooded terraces and steam",0x54ffcb,0x245477,6,"144 240 610 1200 1570","265 60 300 690 1070 1480 1770","392 308 719 1085 1405","525 12 284 653 941 1320 1720","655 300 536 900 1255 1500 1770"),
 Zone("Eclipse","Reactor pulse towers",0xc484ff,0x48266e,7,"118 555 1175","240 58 364 1398 1742","360 180 483 734 1055 1230 1610","500 325 678 1105 1498","617 10 290 710 1055 1530 1770","714 316 552 1176 1413"))
data class Hero(val name:String,val suit:Int,val trim:Int,val skill:String)
val heroes=listOf(
 Hero("Lynx",0xf85226,0xffd342,"DASH"),
 Hero("Atlas",0x0279cc,0x6dffff,"SHIELD"),
 Hero("Wraith",0x339946,0xceff45,"HEAL"),
 Hero("Solar",0x8141ec,0xff80ca,"RAPID"),
 Hero("Zephyr",0xd0e8ff,0x1ff0ff,"REFUEL"),
 Hero("Onyx",0xf79213,0xfff196,"REARM"),
 Hero("Koi",0x20e39c,0x88ffcf,"DASH"),
 Hero("Brick",0x3861ef,0x88bbff,"SHIELD"),
 Hero("Fern",0x71b932,0xefffa5,"HEAL"),
 Hero("Echo",0x43bbff,0xc0ffff,"RAPID"),
 Hero("Frost",0xccccff,0x8fffee,"REFUEL"),
 Hero("Rune",0x8f59dd,0xff93ca,"REARM"))
data class Gun(val name:String,val mag:Int,val dmg:Int,val delay:Double,val speed:Double,val len:Double,val pellets:Int=1)
val guns=listOf(Gun("Raptor",32,21,.115,890.0,31.0),Gun("Flux",48,13,.068,780.0,25.0),Gun("Shrike",6,101,.76,1340.0,36.0),Gun("Bison",8,17,.59,665.0,28.0,6),Gun("Sting",16,34,.22,835.0,19.0),Gun("Apex",80,18,.101,830.0,33.0),Gun("Kite",25,31,.16,940.0,30.0),Gun("Surge",36,16,.081,820.0,24.0),Gun("Nail",12,54,.33,1200.0,34.0),Gun("Shatter",10,14,.42,695.0,26.0,5),Gun("Viper",30,26,.13,860.0,29.0),Gun("Echo",6,68,.42,980.0,21.0)) + listOf(
 Gun("Draco",30,29,.13,960.0,32.0), Gun("Volt",54,12,.056,811.0,26.0),
 Gun("Atlas",4,134,.99,1510.0,39.0), Gun("Lotus",7,19,.71,700.0,29.0,7),
 Gun("Nyx",20,29,.16,900.0,18.0), Gun("Typhoon",96,17,.084,820.0,35.0),
 Gun("Saber",22,38,.18,1030.0,32.0), Gun("Swift",40,17,.078,820.0,22.0),
 Gun("Omen",9,76,.43,1250.0,35.0), Gun("Claw",12,18,.37,730.0,26.0,4),
 Gun("Prism",33,24,.105,922.0,28.0), Gun("Cobra",8,58,.31,960.0,21.0),
 Gun("Meteor",5,112,.82,1430.0,38.0), Gun("Aero",42,15,.064,840.0,24.0),
 Gun("Quartz",18,43,.221,1090.0,32.0), Gun("Hydra",6,16,.69,612.0,27.0,8),
 Gun("Lancer",27,32,.149,1010.0,31.0), Gun("Gale",66,20,.097,910.0,34.0),
 Gun("Blaze",14,44,.24,917.0,19.0), Gun("Nova",11,64,.381,1260.0,36.0)) + listOf(
 Gun("AK-47",30,34,0.12,870.0,31.0,1),
 Gun("M4A1",30,26,0.09,870.0,31.0,1),
 Gun("AKM",32,33,0.13,870.0,31.0,1),
 Gun("MP4",28,27,0.10,870.0,31.0,1),
 Gun("MK47",24,43,0.17,870.0,31.0,1),
 Gun("AUG",30,30,0.11,870.0,31.0,1),
 Gun("MP5",42,18,0.08,870.0,26.0,1),
 Gun("MP40",35,23,0.09,870.0,26.0,1),
 Gun("Uzi",55,14,0.06,870.0,26.0,1),
 Gun("M24",5,133,0.83,1550.0,37.0,1),
 Gun("M807",7,18,0.63,870.0,31.0,7),
 Gun("S12",12,14,0.35,870.0,31.0,7),
 Gun("MG44",85,22,0.10,870.0,37.0,1),
 Gun("MG249",96,20,0.09,870.0,37.0,1),
 Gun("Minigun",180,12,0.04,870.0,37.0,1),
 Gun("MachineGun",90,17,0.08,870.0,37.0,1),
 Gun("M79",3,106,0.84,540.0,37.0,1),
 Gun("P22",15,35,0.21,870.0,20.0,1),
 Gun("Desert Eagle",7,75,0.39,870.0,20.0,1),
 Gun("G88",21,28,0.15,870.0,20.0,1))
val inks=intArrayOf(0xffb332,0x23edf5,0xf575ed,0xff6044,0x9cef45,0xc099ff,0xffdf68,0x6cafff)
fun ink(i:Int)=mix(inks[i%8],PAPER,i/8*.09)
val actions=listOf("DASH","SHIELD","HEAL","RAPID","REFUEL","REARM","CLOAK","PULSE","MEND","BLINK","FREEZE","DRAIN")
val activeInfo=listOf("Dash 155 units","Block damage for 2.65s","Restore 82 HP","Rapid fire for 4s","Full fuel and brief guard","Ammo and a grenade","Invisible to enemies for 5s","Shockwave within 190 units","Heal nearby allies and self","Teleport 230 units back","Slow nearby enemies for 3s","Drain nearby enemies for HP")
val perks=listOf("10% faster running","15% damage reduction","Recover 2 HP each second","25% faster reloads","Half jet fuel cost","One extra frag if enabled","Faster crouch walk","Reduced blast damage","Heal 25 HP per KO","Faster fuel recovery","Ice grip","10% more bullet damage")
fun gunClass(i:Int)=when{
 i==48->"LAUNCHER"
 guns[i].pellets>1->"SHOTGUN"
 guns[i].mag>=60->"HEAVY"
 guns[i].len<22->"PISTOL"
 guns[i].speed>=1100->"SNIPER"
 guns[i].len<=26->"SMG"
 else->"RIFLE"
}
class Pad(var x:Double=0.0,var y:Double=0.0,var aim:Double=0.0,var fire:Boolean=false,var squat:Boolean=false,var cmd:Int=0,var seq:Int=0){
 fun tap(k:Int){cmd=k;seq++}
}
class Fighter(val id:Int,val hero:Int,var first:Int,var spare:Int,val bot:Boolean=false){
 var infected=false;var warning=0.0;var volley=0.0;var rest=0.0
 var chill=0.0
 val cloaked get()=look==6&&skill>7.0&&hp>0
 val look get()=hero+if(suit and (1 shl 30)!=0)6 else 0
 var suit=0;var evo=0;var wound=0.0
 fun part(n:Int)=suit.ushr(n*3) and 7
 var mood=0.0;var lift=0.0;var x=0.0;var y=0.0;var vx=0.0;var vy=0.0;var aim=0.0;var stride=0.0
 var hp=160;var fuel=100.0;var ground=true;var jet=false;var squat=false;var drop=0.0;var latch=false
 var dead=0.0;var shield=1.0;var hit=0.0;var flash=0.0;var reload=0.0;var cooldown=0.0;var skill=0.0;var rapid=0.0;var frags=2
 var slot=0;val ammo=intArrayOf(guns[first].mag,guns[spare].mag)
 var kills=0;var deaths=0;var side=id;var pad=Pad();var lastSeq=0;var think=0.0;var lastInput=0.0
 val gunId get()=if(slot==0)first else spare
 val gun get()=guns[gunId]
 val height get()=if(squat)30.0 else 46.0
 val handY get()=y-if(squat)16.0 else 29.0
 val dir get()=if(cos(aim)<0)-1 else 1
 val kick get()=flash*26
 val muzzleX get()=x+dir*3+(gun.len-kick)*cos(aim)
 val muzzleY get()=handY+(gun.len-kick)*sin(aim)
}
class Shot(val owner:Int,var x:Double,var y:Double,var vx:Double,var vy:Double,var life:Double,val dmg:Int,val frag:Boolean=false,var hue:Int=0)
class Burst(val x:Double,val y:Double,val n:Int,var age:Double=0.0)
class Match(val map:Int,val limit:Int=8,val teams:Boolean=false,val level:Int=1,val health:Int=160){
 var flags=0;var nades=2;var duration=300;var mode=0
 val zone=zones[map]
 val decks=zone.decks.toMutableList()
 val rails=decks.indices.filter{i->val r=decks[i]
  i%3==2&&r.x>=48&&r.end<=W-48&&r !in zone.pads&&decks.none{a->a!=r&&a.y==r.y&&min(abs(a.end-r.x),abs(r.end-a.x))<91}
 }
 fun slide(carry:Boolean){
  for(i in rails){
   val r=zone.decks[i];val old=decks[i];val dx=40*sin(t*1.84+i)
   decks[i]=Platform(r.x+dx,r.y,r.end+dx)
   if(carry)for(p in people)if(p.ground&&p.y==old.y&&old.spans(p.x))p.x+=decks[i].x-old.x
  }
 }
 val racks=zone.decks.filterIndexed{i,_ -> i%3==1}
 fun loot(j:Int)=(12+j*7+map*3+(t/15).toInt())%guns.size
 fun near(p:Fighter)=racks.indexOfFirst{abs(p.x-it.mid)<50&&abs(p.y-it.y)<40}
 ;val people=mutableListOf<Fighter>();val shots=mutableListOf<Shot>();val bursts=mutableListOf<Burst>()
 var t=0.0;var win=-2;val heal=doubleArrayOf(0.0,0.0);val points=IntArray(8)
 var sound:(Int)->Unit={}
 fun add(p:Fighter){
  require(p.id in 0..7 && people.none{it.id==p.id})
  p.side=if(teams)people.size%2 else p.id;people.add(p);spawn(p)
 }
 fun spawn(p:Fighter){
  val spot=decks.dropLast(1).maxBy{a->
   val d=people.filter{it!=p&&it.hp>0}.minOfOrNull{hypot(it.x-a.mid,it.y-a.y)}?:400.0
   (if(people.size==1)-hypot(a.mid-750,a.y-450) else min(d,if(p.bot)405.0 else 730.0))+Random.nextDouble(48.0)
  }
  p.infected=mode==4&&p.bot;p.warning=0.0;p.volley=0.0;p.rest=.8;p.pad.fire=false
  p.x=spot.mid;p.y=spot.y;p.hp=health;p.dead=0.0;p.shield=1.4;p.vx=0.0;p.vy=0.0;p.ground=true;p.squat=false;p.jet=false;p.fuel=100.0;p.drop=0.0;p.slot=0;p.cooldown=0.0;p.reload=0.0;p.wound=0.0;p.frags=if(p.look==5&&nades>0)min(4,nades+1) else nades;p.chill=0.0;p.rapid=0.0
  p.ammo[0]=guns[p.first].mag;p.ammo[1]=guns[p.spare].mag
 }
 fun hurt(p:Fighter,d:Int,by:Fighter?){
  if(win != -2||p.hp<=0||p.shield>0||by?.side==p.side)return
  p.wound=2.0;p.hp=max(0,p.hp-if(p.look==1)max(1,d*85/100) else d);p.hit=.17
  if(p.hp==0){
   p.deaths++;p.dead=2.4;p.jet=false;burst(p.x,p.y-18,2)
   if(by!=null){by.kills++;if(by.look==8)by.hp=min(health,by.hp+25);points[by.side]++
   if(mode==2){by.first=(by.first+1)%guns.size;by.slot=0;by.ammo[0]=by.gun.mag;by.reload=0.0}
   if(by.evo>0)burst(p.x,p.y-30,3+by.evo)}
  }
 }
 fun burst(x:Double,y:Double,n:Int){bursts.add(Burst(x,y,n));if(bursts.size>24)bursts.removeAt(0);if(n>0)sound(if(n==1)2 else 3)}
 fun phase(j:Int)=(t+j*1.49)%5.0
 fun trapX(a:Platform,j:Int)=a.mid+(if(map==5)sin(t*2.7+j)*(a.end-a.x)*.39 else 0.0)
 fun trapY(a:Platform,j:Int)=a.y-12-(if(map==4)max(0.0,4.6-phase(j))*210 else 0.0)
 fun hazard(p:Fighter){
  zone.traps.forEachIndexed{j,a->
   val u=phase(j)
   if(u>=3.6||map==5){
    val dx=abs(p.x-trapX(a,j));val dy=abs(p.y-p.height*.45-trapY(a,j))
    if(dx<(if(map==5)24 else 33)&&dy<(if(map==4)29 else 45)){
     if(map==0){p.vy=-460.0;p.ground=false}
     else if(p.hit<=0)hurt(p,if(map==5)16 else 21,null)
    }
   }
  }
  zone.pads.forEachIndexed{j,a->if(heal[j]<=0&&p.hp in 1 until health&&abs(p.x-a.mid)<25&&abs(p.y-a.y)<30){heal[j]=12.0;p.hp=min(health,p.hp+55);burst(p.x,p.y-20,3)}}
 }
 fun move(p:Fighter){
  val i=p.pad
  p.squat=p.ground&&(i.squat||i.y>.36)
  p.vx+=(i.x*184*(if(p.squat&&p.look==6).62 else if(p.squat).36 else if(p.look==0)1.10 else 1.0)*(if(p.chill>0).45 else 1.0)-p.vx)*(if(map==4&&p.ground&&p.look!=10).088 else .28)
  p.x=(p.x+p.vx*STEP).coerceIn(14.0,W-14)
  if(flags and 1!=0)p.fuel=100.0
  p.jet=i.y<-.32&&p.fuel>=1
  if(p.jet){p.vy+=(-262*max(.55,-i.y)-p.vy)*.22;p.fuel=max(0.0,p.fuel-STEP*(if(p.look==4)15.5 else 31.0));p.squat=false}
  else {p.vy=min(495.0,p.vy+STEP*982);if(i.y>=-.32||p.ground)p.fuel=min(100.0,p.fuel+STEP*(if(p.ground)49 else 12)*(if(p.look==9)1.6 else 1.0))}
  if(i.y>.64&&p.ground&&!p.latch&&p.y<805){p.drop=.18;p.vy=160.0}
  p.latch=i.y>.64;p.drop-=STEP
  val next=max(59.0,p.y+p.vy*STEP)
  val floor=if(p.drop>0||p.vy<0)null else decks.firstOrNull{it.spans(p.x)&&it.y>=p.y-.01&&it.y<=next}
  p.ground=floor!=null;p.y=floor?.y?:next
  if(p.ground){p.vy=0.0;p.stride+=p.vx*p.dir*STEP*.112}else p.squat=false
  hazard(p)
 }
 fun brain(p:Fighter){
  if(p.infected){
   val q=people.first()
   val dx=q.x-p.x;val dy=q.handY-p.handY
   val blocked=decks.any{cross(it,p.x,p.handY,q.x,q.handY)}
   val front=dx*q.dir<0
   p.pad.x=if(!front||blocked)sign(dx) else if(abs(dx)<125)-sign(dx)*.65 else if(abs(dx)>255)sign(dx)*.65 else 0.0
   p.pad.y=if(dy< -26)-.85 else if(dy>42)1.0 else 0.0
   p.pad.aim=atan2(dy,dx);p.pad.fire=false;p.rest-=STEP
   if(q.cloaked||!front||blocked||q.hp<=0||q.shield>0||hypot(dx,dy)>560||abs(dx)<55){
    p.warning=0.0;p.volley=0.0;return
   }
   if(p.rest>0)return
   if(p.volley>0){
    p.pad.fire=true;p.volley-=STEP
    if(p.volley<=0)p.rest=1.45-level*.24
   }else{
    p.warning+=STEP
    if(p.warning>=.7-level*.09){p.warning=0.0;p.volley=.26}
   }
   return
  }
  p.think-=STEP
  if(p.think>0)return
  p.think=.26-level*.065
  fun blocked(q:Fighter)=decks.any{cross(it,p.x,p.handY,q.x,q.handY)}
  val q=people.filter{it.side!=p.side&&it.hp>0&&!it.cloaked}.minByOrNull{
   hypot(it.x-p.x,it.y-p.y)+it.hp*.55+(if(blocked(it))420 else 0)+(if(it.shield>0)320 else 0)
  }
  if(q==null){p.pad.fire=false;p.pad.x=0.0;p.pad.y=0.0;return}
  val dx=q.x-p.x;val dy=q.handY-p.handY;val d=hypot(dx,dy);val lead=min(.43,d/p.gun.speed)
  val cover=decks.firstOrNull{cross(it,p.x,p.handY,q.x,q.handY)}
  val low=p.hp<health*.38
  val aid=if(low)zone.pads.filterIndexed{j,_->heal[j]<=0}.minByOrNull{hypot(it.mid-p.x,it.y-p.y)} else null
  val range=if(p.gun.pellets>1)108 else if(p.gun.speed>1100)375 else 218
  val edge=cover?.let{if(abs(it.x-p.x)<abs(it.end-p.x))it.x-24 else it.end+24}
  val goal=aid?.mid?:edge
  p.pad.x=when{
   goal!=null->((goal-p.x)/45).coerceIn(-1.0,1.0)
   abs(dx)>range+40->sign(dx)
   abs(dx)<range*.58-> -sign(dx)
   else->sin(t*3+p.id)*.73
  }
  val vertical=if(aid!=null)aid.y-p.y else dy
  val danger=shots.any{it.owner!=p.id&&abs(it.x-p.x)<142&&abs(it.y-p.handY)<25&&(p.x-it.x)*it.vx>0}
  p.pad.y=when{danger&&level>0-> -.95;vertical< -28-> -.86;vertical>55->1.0;else->0.0}
  p.pad.aim=atan2(dy+q.vy*lead,dx+q.vx*lead)+(Random.nextDouble()-.5)*(.25-level*.091)
  val reach=if(p.gun.pellets>1)405.0 else 850.0
  p.pad.fire=cover==null && q.shield<=0 && d < reach && Random.nextDouble()<.55+level*.21
  val spare=guns[if(p.slot==0)p.spare else p.first]
  when{
   p.cooldown<=0&&flags and 4==0&&p.ammo[1-p.slot]>0&&(p.ammo[p.slot]==0||d>430&&p.gun.pellets>1&&spare.pellets==1||d<130&&p.gun.pellets==1&&spare.pellets>1)->p.pad.tap(1)
   p.skill<=0&&when(p.look){2,8,9->low;4->p.fuel<30;5->p.ammo[p.slot]<5;7,10,11->d<175;else->cover==null&&d<330}->p.pad.tap(4)
   cover!=null&&p.reload<=0&&p.ammo[p.slot]<p.gun.mag*.45->p.pad.tap(2)
  }
 }

 fun shoot(p:Fighter){
  val i=p.pad;p.aim=i.aim
  val gun=p.gun
  if(p.lastSeq!=i.seq){
   p.lastSeq=i.seq
   when(i.cmd){
    1->if(flags and 4==0){p.slot=1-p.slot;p.reload=0.0;p.cooldown=.17;return}
    2->if(p.ammo[p.slot]<gun.mag&&p.reload<=0)p.reload=if(p.look==3).87 else 1.16
    5->p.mood=2.4
    6->if(flags and 2==0){val j=near(p);if(j>=0){
     val n=loot(j)
     if(n==p.first||n==p.spare)p.slot=if(n==p.first)0 else 1
     else if(p.slot==0)p.first=n else p.spare=n
     p.ammo[p.slot]=guns[n].mag;p.reload=0.0;p.lift=.44;p.cooldown=.32;burst(p.x,p.handY,3)
    }}
    3->if(p.frags>0){p.frags--;shots.add(Shot(p.id,p.x,p.handY,410*cos(p.aim),410*sin(p.aim)-100,1.26,120,true))}
    4->if(p.skill<=0){
     p.skill=12.0;burst(p.x,p.handY,3)
     when(p.look){
      0->{p.x=(p.x+155*p.dir).coerceIn(14.0,W-14);p.shield=.48}
      1->p.shield=2.65
      2->p.hp=min(health,p.hp+82)
      3->p.rapid=4.0
      4->{p.fuel=100.0;p.shield=1.1}
      6->Unit
      7,8,10,11->for(q in people){
       if(q.hp<=0||hypot(q.x-p.x,q.y-p.y)>190)continue
       if(p.look==8){if(p.side==q.side)q.hp=min(health,q.hp+55);continue}
       if(q.side==p.side||q.shield>0)continue
       when(p.look){
        7->hurt(q,55,p)
        10->q.chill=3.0
        11->{val before=q.hp;hurt(q,36,p);p.hp=min(health,p.hp+before-q.hp)}
       }
      }
      9->{p.x=(p.x-230*p.dir).coerceIn(14.0,W-14);p.shield=.45}
      5->{if(nades>0)p.frags=min(4,p.frags+1);p.reload=0.0;p.ammo[p.slot]=gun.mag}
     }
    }
   }
  }
  if(!i.fire||p.cooldown>0||p.reload>0)return
  if(p.ammo[p.slot]==0){p.reload=(if(gun.mag>=60)1.95 else 1.15)*(if(p.look==3).75 else 1.0);return}
  p.cooldown=gun.delay*if(p.rapid>0).62 else 1.0
  if(flags and 8==0)p.ammo[p.slot]--;p.flash=.085
  if(p.look!=1||p.skill<9.3)p.shield=0.0
  sound(10+p.gunId)
  for(a in decks)if(cross(a,p.x,p.handY,p.muzzleX,p.muzzleY)){burst(p.muzzleX,a.y,0);return}
  repeat(gun.pellets){
   val ang=p.aim+(Random.nextDouble()-.5)*if(gun.pellets>1).28 else if(gun.mag<14).006 else .033
   shots.add(Shot(p.id,p.muzzleX,p.muzzleY,gun.speed*cos(ang),gun.speed*sin(ang),(if(gun.pellets>1)430 else 1720)/gun.speed,(gun.dmg*(if(p.bot).49+level*.19 else 1.0)*(if(p.look==11)1.1 else 1.0)).roundToInt(),hue=p.gunId+p.evo*3))
  }
 }
 fun cross(a:Platform,x:Double,y:Double,u:Double,v:Double)=y!=v&&(y-a.y)*(v-a.y)<=0&&a.spans(x+(u-x)*(a.y-y)/(v-y))
 fun tick(){
  if(win != -2)return
  t+=STEP;slide(true);for(j in heal.indices)heal[j]-=STEP
  bursts.removeAll{it.age+=STEP;it.age>.43}
  for(p in people){
   p.skill=max(0.0,p.skill-STEP);p.chill=max(0.0,p.chill-STEP)
   if(p.hp<=0){p.dead-=STEP;if(p.dead<=0)spawn(p);continue}
   if(p.look==2&&t.toInt()!=(t-STEP).toInt())p.hp=min(health,p.hp+2)
   if(p.bot)brain(p)
   p.wound=max(0.0,p.wound-STEP);p.lift=max(0.0,p.lift-STEP);p.mood=max(0.0,p.mood-STEP);p.cooldown-=STEP;p.flash=max(0.0,p.flash-STEP);p.rapid-=STEP;p.shield-=STEP;p.hit-=STEP
   if(p.reload>0){p.reload-=STEP;if(p.reload<=0)p.ammo[p.slot]=p.gun.mag}
   move(p);if(p.hp>0)shoot(p)
  }
  val iter=shots.iterator()
  while(iter.hasNext()){
   val b=iter.next();val owner=people.find{it.id==b.owner}
   if(owner==null){iter.remove();continue}
   val x=b.x;val y=b.y;b.life-=STEP
   if(b.frag)b.vy+=STEP*690
   b.x+=b.vx*STEP;b.y+=b.vy*STEP
   val tile=decks.firstOrNull{cross(it,x,y,b.x,b.y)}
   if(b.frag){
    if(tile!=null&&b.vy>0){b.y=tile.y-.5;b.vy*=-.53;b.vx*=.74}
    if(b.life<=0){burst(b.x,b.y,1);for(q in people)if(hypot(q.x-b.x,q.y-20-b.y)<87)hurt(q,if(q.look==7)b.dmg/2 else b.dmg,owner)}
   }else if(tile!=null){burst(b.x,tile.y,0);b.life=0.0}
   else for(q in people){
    if(q.side==owner.side||q.hp<=0||q.shield>0)continue
    val dx=b.x-x;val dy=b.y-y
    val k=(((q.x-x)*dx+(q.y-q.height*.5-y)*dy)/(dx*dx+dy*dy)).coerceIn(0.0,1.0)
    val h=q.y-y-k*dy
    if(abs(q.x-x-k*dx)<12&&h in 0.0..q.height){
     hurt(q,if(h>q.height-12)b.dmg*3/2 else b.dmg,owner);burst(b.x,b.y,0);b.life=0.0;break
    }
   }
   if(b.life<=0||b.y>H||b.y<0||b.x !in 0.0..W)iter.remove()
  }

  if(t>=duration&&win == -2){
   val order=people.map{it.side}.distinct().sortedByDescending{points[it]}
   win=if(order.size>1&&points[order[0]]==points[order[1]])-1 else order.first()
  }
 }
}
