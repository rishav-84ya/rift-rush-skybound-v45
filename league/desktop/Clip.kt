package rush
import java.io.File
fun main(){
 val d=Desktop(960,480);val app=Game()
 File("out/movie").mkdirs()
 for(i in 0 until 216){
  d.save();d.scale(.75,.75)
  if(i<120){
   app.clock=i/18.0
   if(i>=27)app.screen="heroes"
   if(i>=45){
    app.screen="studio";app.hero=6;app.pose=if(i<62)1 else if(i<93)2 else 4
    app.pref[app.styleIndex(6)]=if(i in 72..92)2 shl 24 else if(i>=93)1 shl 24 else 0
   }
  }else{
   if(i==120||i==168){
    app.map=if(i==120)3 else 2;app.hero=if(i==120)6 else 0
    app.practice()
    val p=app.state.people.first()
    val b=app.state.decks.dropLast(1).maxBy{it.end-it.x}
    p.x=b.x+40;p.y=b.y;p.ground=true;app.pad.squat=true
   }
   app.pad.x=.78;app.pad.fire=true;app.targetAim=-.1
   repeat(3){app.step(STEP)}
  }
  app.render(d,1280.0,640.0)
  d.restore();d.write("out/movie/"+i.toString().padStart(3,'0')+".png")
 }
}
