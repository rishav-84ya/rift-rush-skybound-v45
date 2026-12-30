package rush
import kotlin.math.*
import java.io.File

// Reproducible inputs for a short silent preview with the real Practice physics.
fun main(){
 File("out/reel").mkdirs()
 val d=Desktop(768,384)
 var frame=0
 for(i in listOf(0,2,3)){
  val a=Game()
  a.pref[27]=3;a.map=i;a.hero=i;a.pref[2]=listOf(0,3,1,5)[i];a.pref[3]=6
  a.pref[6]=3;a.pref[7]=0;a.practice()
  a.render(d,1280.0,640.0)
  repeat(48){k->
   val p=a.state.people[0]
   val u=when(k){in 0..11->.86;in 12..30-> -.88;else->.74}
   val v=if(k in 10..18||k in 39..44)-.95 else 0.0
   a.touch(1,a.left+u*a.radius,a.place(0).second+v*a.radius,if(k==0)0 else 1)
   val rival=a.state.people.drop(1).filter{it.hp>0}.minByOrNull{hypot(it.x-p.x,it.handY-p.handY)}
   val angle=if(rival!=null)atan2(rival.handY-p.handY,rival.x-p.x) else 0.0
   a.touch(2,a.right+a.radius*.6*cos(angle),a.place(1).second+a.radius*.6*sin(angle),if(k==0)0 else 1)
   if(k==22)a.pad.tap(1)
   if(k==33)a.pad.tap(4)
   a.pad.squat=k in 4..8
   repeat(4){a.step(STEP)}
   d.save();d.scale(.6,.6);a.render(d,1280.0,640.0);d.restore()
   d.write("out/reel/"+(frame++).toString().padStart(3,'0')+".png")
  }
 }
}
