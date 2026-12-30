package rush
import java.awt.*
import java.awt.image.BufferedImage
import java.awt.geom.*
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.*
class Desktop(val width:Int,val height:Int):Art(){
 val im=BufferedImage(width,height,BufferedImage.TYPE_INT_RGB)
 val bg=ImageIO.read(File("assets/world.png"))
 var g=im.createGraphics().apply{
  setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON)
  setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR)
  setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,RenderingHints.VALUE_FRACTIONALMETRICS_ON)
 }
 val fonts=listOf("Bold","BlackItalic").map{Font.createFont(Font.TRUETYPE_FONT,File("assets/BarlowCondensed-"+it+".ttf"))}
 val stack=java.util.Stack<Graphics2D>()
 override fun save(){stack.push(g);g=g.create() as Graphics2D}
 override fun restore(){g.dispose();g=stack.pop()}
 override fun at(x:Double,y:Double)=g.translate(x,y)
 override fun scale(x:Double,y:Double)=g.scale(x,y)
 override fun rotate(r:Double)=g.rotate(r)
 override fun clip(x:Double,y:Double,w:Double,h:Double){g.clip(Rectangle2D.Double(x,y,w,h))}
 fun color(c:Int,a:Int=255){g.color=Color(c or (a shl 24),true)}
 override fun rect(x:Number,y:Number,w:Number,h:Number,c:Int,r:Number,alpha:Int){
  color(c,alpha);g.fill(RoundRectangle2D.Double(x.toDouble(),y.toDouble(),w.toDouble(),h.toDouble(),r.toDouble()*2,r.toDouble()*2))
 }
 override fun dot(x:Number,y:Number,r:Number,c:Int,alpha:Int){
  color(c,alpha);val a=r.toDouble();g.fill(Ellipse2D.Double(x.toDouble()-a,y.toDouble()-a,a*2,a*2))
 }
 override fun line(x:Number,y:Number,u:Number,v:Number,w:Number,c:Int){
  color(c);g.stroke=BasicStroke(w.toFloat(),1,1);g.draw(Line2D.Double(x.toDouble(),y.toDouble(),u.toDouble(),v.toDouble()))
 }
 override fun poly(c:Int,vararg p:Number){
  color(c);val a=Path2D.Double();a.moveTo(p[0].toDouble(),p[1].toDouble())
  for(i in 2 until p.size step 2)a.lineTo(p[i].toDouble(),p[i+1].toDouble())
  a.closePath();g.fill(a)
 }
 override fun text(s:String,x:Number,y:Number,size:Number,c:Int,align:Int,bold:Boolean){
  color(c);g.font=fonts[if(bold)1 else 0].deriveFont(size.toFloat())
  g.drawString(s,x.toFloat()-g.fontMetrics.stringWidth(s)*.5f*align,y.toFloat())
 }
 override fun sky(i:Int,x:Double,y:Double,w:Double,h:Double){
  val a=(i%2)*768;val b=i/2*341
  g.drawImage(bg,x.toInt(),y.toInt(),(x+w).toInt(),(y+h).toInt(),a+2,b+3,a+766,b+339,null)
 }
 fun write(s:String){ImageIO.write(im,"png",File(s))}
}
fun main(){
 val a=Game();a.clock=1.0
 val d=Desktop(1280,640)
 for(s in listOf("home","settings","heroes","armory","practice","multiplayer","studio","rules","join")){
  a.nav(s);a.clock+=1.2;if(s=="armory")a.pref[27]=3;a.render(d,1280.0,640.0);d.write("out/"+s+".png")
 }
 for(i in 0..7){
  a.map=i;a.hero=i%6;a.practice()
  repeat(42){a.step(STEP)}
  val p=a.state.people.first()
  a.pad.fire=true;a.pad.squat=i==2;a.pad.y=if(i==4)-.95 else 0.0
  repeat(4){a.step(STEP)}
  a.render(d,1280.0,640.0);d.write("out/arena"+i+".png")
 }
 a.bag=true;a.render(d,1280.0,640.0);d.write("out/bag.png")
 val icon=Desktop(512,512)
 with(icon){rect(0,0,512,512,INK);dot(256,256,226,LIME)
  at(260.0,980.0);scale(20.0,20.0);hero(Fighter(0,0,0,1),.4,true);write("res/drawable-nodpi/icon.png")}
}
