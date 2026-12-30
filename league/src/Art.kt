package rush
import kotlin.math.*
fun mix(a:Int,b:Int,t:Double):Int{
 fun ch(n:Int)=(((a shr n and 255)*(1-t)+(b shr n and 255)*t).toInt() shl n)
 return ch(0)+ch(8)+ch(16)
}
abstract class Art{
 abstract fun save()
 abstract fun restore()
 abstract fun at(x:Double,y:Double)
 abstract fun scale(x:Double,y:Double)
 abstract fun rotate(r:Double)
 abstract fun rect(x:Number,y:Number,w:Number,h:Number,c:Int,r:Number=0,alpha:Int=255)
 abstract fun dot(x:Number,y:Number,r:Number,c:Int,alpha:Int=255)
 abstract fun line(x:Number,y:Number,u:Number,v:Number,w:Number,c:Int)
 abstract fun poly(c:Int,vararg p:Number)
 abstract fun text(s:String,x:Number,y:Number,size:Number,c:Int=PAPER,align:Int=0,bold:Boolean=false)
 abstract fun clip(x:Double,y:Double,w:Double,h:Double)
 abstract fun sky(i:Int,x:Double,y:Double,w:Double,h:Double)
 fun panel(x:Double,y:Double,w:Double,h:Double,c:Int,k:Double=10.0){
  poly(c,x+k,y,x+w,y,x+w-k,y+h,x,y+h)
 }
 fun gun(id:Int,c:Int,k:Double=0.0){
  val g=guns[id];val l=g.len-k
  if(id>=32){rect(2,-5,l*.48,5,INK,1);rect(3,-5,l*.32,2,c);if(id in 44..47)dot(7,6,5,INK);if(id==41)rect(5,-9,14,5,INK,2)}
  val metal=0x657386
  rect(-6,-3,l+6,6,INK,1)
  rect(-4,-2,l-3,3,c)
  if(id!=4&&id!=11){
   poly(INK,-8,-4,-2,-2,-2,2,-9,5,-9,-2)
   line(-7,-2,-4,-1,1.4,metal)
   poly(INK,6,1,11,1,13,9,8,9)
   line(9,3,10.5,7,1.8,metal)
  }
  if(id==5||id==8){dot(10,5,4.8,INK);dot(10,5,2.9,metal);dot(10,5,1.1,c)}
  if(id==2||id==8||id==6){rect(2,-7,12,4,INK,1);rect(11,-6,2,2,c)}
  if(id==3||id==9){rect(11,0,l-11,3.8,INK);rect(11-k,1,9,2.3,0xde6135)}
  rect(l-6,-2,7,4,INK,.5);rect(l-5,-1,4,1.2,metal)
  for(i in 0..2)line(3+i*3,-2,2+i*3,0,.9,INK)
  rect(-2,0,4,6,INK);rect(-4,-3,l-9,.9,PAPER)
 }
 fun hero(p:Fighter,t:Double,focus:Boolean=false){
  val h=heroes[p.hero];val zombie=p.infected
  val c=if(zombie)0x7aba52 else if(p.part(0)==0)h.suit else inks[p.part(0)]
  val rim=mix(c,PAPER,.55);val shade=mix(c,INK,.62);val light=if(zombie)HOT else ink(p.gunId+p.evo*3)
  val phase=if(p.ground&&!p.squat&&abs(p.vx)>5)p.stride else 0.0
  val hip=if(p.squat)-10.0 else -20.0+abs(sin(phase))*1.5
  val hand=p.handY-p.y
  val neck=hand-5+sin(t*3+p.id)*.48
  val helm=if(p.part(1)==0)p.hero else p.part(1)-1
  save();at(p.x,p.y);scale(p.dir.toDouble(),1.0)
  if(p.ground)rect(-12,-1,25,2,INK,1,140)
  if(p.part(5)==1||p.hero==2){
   val tail=-17+sin(t*5)*3
   poly(shade,-4,neck,tail,hip,-21,-4,-11,-8,-4,-4)
   poly(c,-4,neck,tail,hip,-17,-8,-9,-15)
  }
  for(s in -1..1 step 2){
   val foot=if(p.squat)s*9.0 else if(p.jet)s*6.0-2 else s*(3+sin(phase)*9)
   val fy=if(p.jet)-6.0+s*2 else if(phase==0.0)-2.0 else -2-max(0.0,s*cos(phase))*6
   val knee=foot*.5+if(p.squat)7.0 else 3+(-fy-2)*.65
   val ky=(fy+hip)/2-1
   val plate=if(s==1)c else shade
   line(s*2,hip,knee,ky,7,INK);line(knee,ky,foot,fy,6,INK)
   line(s*2,hip,knee,ky,4.7,plate)
   poly(if(p.part(6)==0)plate else inks[p.part(6)],knee-2,ky,knee+3,ky-1,foot+2,fy,foot-2,fy)
   line(knee,ky,knee+2,ky-1,2,rim)
   rect(foot-3,fy-1,9,3,INK,1);rect(foot-2,fy,7,1,light)
   if(p.jet){val end=fy+11+sin(t*35+s)*4;poly(light,foot-3,fy+2,foot,end,foot+3,fy+2);poly(PAPER,foot-1,fy+2,foot,end-4,foot+1,fy+2)}
  }
  poly(INK,-8,neck,6,neck,8,hand+3,4,hip+3,-6,hip+2)
  poly(shade,-7,neck+1,5,neck+1,3,hip,-5,hip)
  poly(if(p.wound>0)0xb4233f else c,-6,neck+1,6,neck+1,6,hand+1,0,hand+5,-5,hand+2)
  poly(rim,-4,neck+2,5,neck+1,1,hand+1)
  line(-5,hip,4,hip,2,INK);rect(-2,hip-1,3,2,light)
  val wave=sin(t*6+p.id)*3
  poly(light,-3,neck,-13,neck+wave,-23,neck-2+wave,-18,neck+2+wave,-21,neck+5+wave,-4,neck+3)
  save();at(0.0,neck);rotate(sin(p.aim)*.28+if(p.hit>0)-.24 else 0.0)
  val metal=if(p.part(2)==0)c else inks[p.part(2)+2]
  poly(INK,-7,-8,-3,-13,5,-13,9,-8,7,0,2,2,-6,-1)
  poly(metal,-6,-8,-2,-12,5,-11,8,-7,2,-4,-5,-3)
  poly(rim,-5,-8,-2,-11,4,-10,0,-9)
  when(helm){
   0->poly(c,-6,-7,-12,-15,-2,-10,3,-15,3,-9)
   1->{rect(-8,-11,4,10,shade,1);line(-6,-8,-8,-18,1.3,light)}
   2->poly(shade,-9,-3,-7,-12,0,-16,10,-9,-1,-9,-4,1)
   3->for(i in 0..2)poly(light,-6+i*3,-10,-10+i*3,-17+i,-2+i*3,-11)
   4->{poly(rim,-5,-6,-15,-11,-8,-4);poly(c,-4,-3,-12,-5,-8,-1)}
   else->poly(light,-5,-10,-2,-17,2,-12,7,-16,5,-9)
  }
  poly(INK,-3,-8,9,-9,8,-4,2,-2,-3,-5)
  val eye=if(p.hit>0)HOT else if(p.part(4)==1)ICE else light
  if((t+p.id*.5)%3.7>.1)poly(eye,-2,-7,8,-8,6,-5,1,-4)
  if(p.mood>0)line(1,-6,6,-6,1,PAPER)
  poly(metal,-3,-4,2,-2,7,-4,6,0,2,1)
  if(p.part(3)>0)line(1,-2,5,-1,1.5,if(p.part(3)==1)INK else PAPER)
  if(p.wound>0)line(-2,-10,2,-5,1,HOT)
  restore()
  val angle=atan2(sin(p.aim),abs(cos(p.aim)))+sin(p.lift*7.14)*.75+if(p.reload>0).45*abs(sin(p.reload*2.72)) else 0.0
  val reach=min(12.0,p.gun.len*.46)
  val grip=3+reach*cos(angle)-3*sin(angle);val gy=hand+reach*sin(angle)+3*cos(angle)
  line(3,neck+2,grip,gy,5,INK);line(3,neck+2,grip,gy,3,shade)
  save();at(3.0,hand);rotate(angle)
  gun(p.gunId,light,p.kick);evolve(p.gunId,p.evo,t,light)
  rect(reach-2,1,5,4,INK,1);line(reach-1,2,reach+1,2,1.5,rim)
  if(p.flash>0){val x=p.gun.len-p.kick;dot(x,0,9,light,85);poly(light,x,-2,x+7,-5,x+5,-1,x+16,0,x+5,2,x+6,5,x,2);poly(PAPER,x,-2,x+10,0,x,2)}
  restore()
  val palm=3-3*sin(angle);val y=hand+3*cos(angle)
  val elbow=-7+sin(angle)*4
  line(-5,neck+3,elbow,y+3,6,INK);line(elbow,y+3,palm,y,6,INK)
  line(-5,neck+3,elbow,y+3,4,shade);line(elbow,y+3,palm,y,3.6,c)
  poly(c,-9,neck+4,-6,neck,-2,neck+1,-2,neck+5,-7,neck+7)
  line(-7,neck+2,-3,neck+1,1.3,rim);dot(palm,y,2.6,INK);dot(palm,y,1.3,light)
  restore()
 }
 fun deck(z:Zone,b:Platform,t:Double){
  val x=b.x;val y=b.y;val e=b.end;val w=e-x;val c=z.tint
  val rock=z.key in listOf(1,2,4)
  poly(INK,x,y,x+9,y+23,e-9,y+23,e,y)
  rect(x+4,y+4,w-8,13,z.base)
  var i=x+11
  while(i<e-27){
   if(rock){
    val d=25+10*sin(i*.15)
    poly(INK,i-6,y+11,i+5,y+d,i+22,y+d-2,i+32,y+13)
    poly(z.base,i-4,y+11,i+6,y+d-3,i+20,y+d-5,i+27,y+13)
    poly(mix(INK,z.base,.47),i-3,y+12,i+6,y+d-3,i+12,y+12)
    if(z.key==4)poly(ICE,i,y+14,i+4,y+d+5,i+8,y+14)
    if(z.key==2){val sway=sin(t*2+i)*4;line(i,y+14,i+sway,y+d+19,2,0x285444);poly(0x83b933,i+sway,y+d,i+9,y+d-3,i+sway,y+d+6)}
   }else{
    line(i,y+17,i+9,y+4,4,INK);line(i+9,y+4,i+19,y+17,4,INK)
    rect(i+18,y+11,7,2,if(sin(i+t*3)>-.35)c else INK)
   }
   i+=32
  }
  rect(x,y,w,6,INK);rect(x+1,y,w-2,3,c);rect(x+2,y,w-4,1,PAPER)
  for(j in listOf(x+4,e-12))rect(j,y+5,8,9,INK,2)
 }
 fun liveSky(i:Int,x:Double,y:Double,w:Double,h:Double,t:Double){
  save();clip(x,y,w,h)
  sky(i%6,x-w*.03+w*.019*sin(t*.39),y-h*.02,w*1.06,h*1.04)
  at(x,y);scale(w/768,h/341)
  if(i>=6)rect(0,0,768,341,if(i==6)0x035071 else 0x48158c,0,158)
  when(i){
   0,6->for(j in 0..99){
    val u=(j*128.3+26*t)%768;val v=219+j*43%121+sin(j+t*3)*2
    rect(u,v,7+6*sin(t+j),1.4,PAPER,1,154)
   }
   2->for(u in listOf(165,244,386,539,655)){
    for(j in 0..31)rect(u+j*7%16,119+(t*116+j*31)%159,2,13,0xbcffff,1,105)
   }
   1->for(j in 0..69){val u=j*115%765;val v=300-j%6*9
    poly(if(j%2==0)0xff6722 else 0xffb229,u,v,u+4,v-16-14*sin(t*8+j),u+11,v)}
   7->for(j in 1..11){val v=170+sin(t*2+j)*45;dot(j*66,v,8+6*sin(t*3+j),0xbb81ff,138);rect(j*66,v,2,341-v,ICE,1,82)}
   3,4->for(j in 0..75)dot(j*181%767,(j*51+t*48)%340,1.7,PAPER,160)
   else->for(j in 0..44)rect((j*163+t*94)%768,52+j*17%285,22,2,0xffec97,1,105)
  }
  restore()
 }
 fun backdrop(map:Int,w:Double,h:Double,t:Double,x:Double=0.0,y:Double=0.0,detail:Boolean=true){
  if(detail)liveSky(map,-w*.16*x,-h*.12*y,w*1.16,h*1.12,t) else sky(map%6,0.0,0.0,w,h)
  rect(0,0,w,h,INK,0,65)
  if(detail)for(i in 1..52){
   val a=(i*193+t*(if(map==1)24 else 13))%w
   val b=(i*491+t*when(map){1-> -48;3->302;else->36}+h*100000)%h
   if(map==3)line(a,b,a-3,b+15,.8,0x81a0d4)
   else dot(a,b,if(i%5==0)2.3 else 1.4,if(map==4||map==0)PAPER else zones[map].tint,155)
  }
 }
 fun arena(m:Match,me:Fighter,cx:Double,cy:Double,w:Double,h:Double,detail:Boolean){
  val z=m.zone;val t=m.t
  backdrop(m.map,w,h,t,(cx/W).coerceIn(0.0,1.0),(cy/H).coerceIn(0.0,1.0),detail)
  save();at(-cx,-cy)
  if(detail){
   when(m.map){
    0->for(j in 0..3){
     val x=200+j*483.0;val y=230.0+j%2*230
     line(x,y,x,y+119,6,0x8196a6)
     save();at(x,y);rotate(t*1.6+j)
     repeat(3){rotate(PI*2/3);poly(0xbdceda,-2,0,5,-18,0,-70,-4,-62)}
     dot(0,0,6,INK);restore()
    }
    1,2->for(j in 0..6){
     val x=60+j*276.0;val y=90+j*321%477
     val tint=if(m.map==1)0xff7818 else 0x77eae1
     rect(x,y,32,285,tint,12,84)
     for(i in 0..8){val r=(i*53+t*178)%235
      rect(x+4+(i*13)%21,y+r,3,28,tint,2,165)}
    }
    3->for(i in 0..13){
     val x=(t*65+i*273)%1900-50;val y=130+i*423%560+23*sin(t+i)
     line(x-47,y+2,x,y+2,2,0x945acb);rect(x-14,y-4,28,9,0x332353,3);dot(x+8,y,3,ICE)
    }
    4->for(i in 0..95)dot((i*79+t*75)%W,(i*61+t*57)%H,2,PAPER,140)
    5->for(i in 0..5){
     save();at(119+i*315.0,227.0+387*(i%2));rotate(t*(if(i%2==0).38 else -.4))
     repeat(14){rotate(PI/7);rect(-8,-102,16,22,0x794537)}
     dot(0,0,91,0x794537);dot(0,0,77,0xb46839)
     repeat(6){rotate(PI/3);line(0,0,0,79,11,0x794537)}
     dot(0,0,19,0x54232c);restore()
    }
   }
  }
  rect(-310,808,2420,400,z.base);rect(-310,832,2420,376,INK,0,155)
  for(edge in listOf(0.0,W)){
   rect(if(edge==0.0)-300.0 else W,-220,300,1300,INK,0,148)
   line(edge,0,edge,808,4,z.tint)
   for(i in 0..15)rect(edge-4,i*52,8,13,PAPER)
  }
  for(b in m.decks)if(b.end>=cx&&b.x<=cx+w&&b.y>=cy-60&&b.y<=cy+h)deck(z,b,t)
  for(i in m.rails){val r=m.decks[i];text("<  > ",r.mid,r.y+16,14,PAPER,1)}
  z.pads.forEachIndexed{j,a->if(m.heal[j]<=0){
   val x=a.mid;val y=a.y-24+sin(t*4)*3
   rect(x-13,y-12,26,24,INK,5);rect(x-11,y-10,22,20,0x18b583,4)
   rect(x-7,y-2,14,4,PAPER);rect(x-2,y-7,4,14,PAPER)
  }}
  z.traps.forEachIndexed{j,a->
   val phase=m.phase(j);val x=m.trapX(a,j);val y=m.trapY(a,j)
   rect(a.mid-32,a.y-5,64,6,INK)
   for(i in -2..2)rect(a.mid+i*11-4,a.y-4,8,4,if(phase<2.5)z.tint else HOT)
   if(m.map==5){
    save();at(x,y);rotate(7*t)
    repeat(10){rotate(PI/5);poly(PAPER,-6,-16,2,-24,7,-14)}
    dot(0,0,17,INK);dot(0,0,12,HOT);dot(0,0,6,INK);restore()
   }else if(phase>=3.6){
    if(m.map==4){poly(INK,x-18,y-23,x+17,y-23,x,y+18);poly(ICE,x-15,y-21,x+14,y-21,x,y+12)}
    else for(k in -2..2){
     val u=x+k*11;val v=y-29-13*sin(t*21+k*2)
     when(m.map){
      0->{line(u,v,u,y+6,3,ICE);line(u,v,u-4,v+6,2,PAPER)}
      1->{poly(HOT,u-10,y+10,u+2,v,u+10,y+10);poly(0xffd543,u-6,y+10,u+3,v+11,u+6,y+10)}
      2->dot(u,v+17,10,LIME,194)
      else->{line(u,y+11,u-6,v+13,4,ICE);line(u-6,v+13,u,v,3,PAPER)}
     }
    }
   }else if(phase>2.5){dot(x,a.y-23,13,HOT);text("!",x,a.y-16,21,PAPER,1)}
  }
  m.racks.forEachIndexed{j,r->
   val n=m.loot(j)
   save();at(r.mid,r.y-13+sin(t*4+j)*3);scale(.77,.77)
   dot(6,0,21,INK,142);gun(n,ink(n));restore()
   line(r.mid-14,r.y-3,r.mid+20,r.y-3,2,ink(n))
  }
  for(p in m.people)if(p.hp>0){
   val c=if(p==me)LIME else if(p.side==me.side)ICE else HOT
   val y=p.y-p.height-18
   if(p.shield>0)dot(p.x,p.y-22,34,ICE,58)
   hero(p,t)
   if(p.infected&&p.warning>0){
    text("!",p.x+29,y,28,HOT,1,true)
    for(j in 1..6)dot(p.x+j*13*cos(p.aim),p.handY+j*13*sin(p.aim),1.7,HOT)
   }
   if(m.teams){rect(p.x-10,p.handY-4,6,8,c,2);rect(p.x-21,y-32,42,15,INK,2)
    text(if(p==me)"YOU" else if(p.side==me.side)"ALLY" else "FOE",p.x,y-20,14,c,1)}
   if(p.mood>0){
    val u=p.x+33;val v=y-26+sin(t*7)*3
    dot(u,v,15,INK);dot(u,v,13,0xffdb40)
    dot(u-4,v-4,2,INK);dot(u+4,v-4,2,INK);poly(INK,u-8,v+1,u+8,v+1,u+3,v+8,u-3,v+8)
   }
   rect(p.x-21,y,42,6,INK,2);rect(p.x-20,y+1,40.0*p.hp/m.health,4,c,1)
   if(p==me)poly(c,p.x-6,y-12,p.x+6,y-12,p.x,y-4)
   else {rect(p.x-37,y-16,74,15,INK,2,196);text((if(p.infected)"ZED" else heroes[p.hero].name.uppercase())+" "+(p.id+1),p.x,y-4,13,PAPER,1)}
  }
  for(b in m.shots)if(b.frag){dot(b.x,b.y,7,INK);dot(b.x,b.y,4,HOT)}
  else {line(b.x,b.y,b.x-b.vx*.025,b.y-b.vy*.025,3,ink(b.hue));dot(b.x,b.y,2,PAPER)}
  for(b in m.bursts){
   if(b.n>=4){val r=b.age*155;for(i in 0..11){
    val angle=i*PI/6+b.age*b.n;val z=sin(angle)*r
    val k=200/(240+z)
    dot(b.x+cos(angle)*r*k,b.y-b.age*142+sin(angle*b.n)*r*.48,6*k,inks[b.n])
   }}
   val r=b.age*(if(b.n==1)205 else 95)
   if(b.n==1)dot(b.x,b.y,r,0xff7434,140)
   for(i in 1..10)dot(b.x+r*sin(i*6.91),b.y+r*cos(i*6.91),max(.3,5-b.age*11),if(b.n==3)ICE else if(i%2==0)PAPER else 0xffb42e)
  }
  restore()
 }
}

val themes=listOf("DRAGON","EMBER","TIGER","OX","CRIMSON")
fun Art.evolve(id:Int,e:Int,t:Double,c:Int){
 if(e==0)return
 val length=guns[id].len
 val count=3+id%4
 val beat=sin(t*(4+id*.08)+e)
 when(id%5){
  0->for(j in 0..4){val y=-4-sin(j+t*5);poly(c,4+j*3,y,2+j*3,y-e-2,7+j*3,y)}
  1->for(j in 1..5){val h=(j*3+t*10)%8;dot(5+j*2+beat,-3-h,1.2,0xff8239,(255-h*29).toInt())}
  2->for(j in 0..3)poly(INK,j*4+3,-4,j*4+5,-4,j*4+4+beat,2)
  3->for(q in listOf(-1,1))poly(c,6,0,1,q*4,-3,q*(6+beat),2,q*2)
  4->for(j in 0..3)dot(j*4+3,2+(t*6+j*2)%6,1.2,0xcf1837)
 }
 for(layer in 0..1)for(i in 0 until count){
  val angle=t*(1.6+id*.061+e*.7)*(if(e==2)-1 else 1)+i*2*PI/count
  val z=sin(angle)
  if((z>0)!=(layer==1))continue
  val radius=3+e+sin(t*5+i)*.65
  val k=55/(55-radius*z)
  val y=cos(angle)*radius*k
  val x=length*(.52+.07*sin(t*3+i)) 
  val edge=cos(angle+.55)*radius*k
  val color=mix(c,if(layer==1)PAPER else INK,.25+.22*z)
  poly(color,x-6*k,y,x+4*k,edge,x+7*k,edge+1,x-4*k,y+1.4)
  if(e>1)poly(c,x-5*k,y,x-10*k,y*1.42,x-1,y*.8)
  if(e==3)dot(x+7*k,edge,k,PAPER)
 }
}
