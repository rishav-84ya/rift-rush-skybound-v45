package rush
import android.app.*
import android.os.Bundle
import android.graphics.*
import android.view.*
import android.widget.*
import android.media.*
import android.text.InputType
import kotlin.math.*

class Surface(val activity:Activity):Art(){
 lateinit var g:Canvas
 val paint=Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
 val path=Path()
 val bg=activity.assets.open("world.png").use{BitmapFactory.decodeStream(it)}
 val fonts=listOf("Bold","BlackItalic").map{Typeface.createFromAsset(activity.assets,"BarlowCondensed-"+it+".ttf")}
 val dest=RectF();val src=Rect()
 override fun save(){g.save()}
 override fun restore(){g.restore()}
 override fun at(x:Double,y:Double)=g.translate(x.toFloat(),y.toFloat())
 override fun scale(x:Double,y:Double)=g.scale(x.toFloat(),y.toFloat())
 override fun rotate(r:Double)=g.rotate(Math.toDegrees(r).toFloat())
 override fun clip(x:Double,y:Double,w:Double,h:Double){g.clipRect(x.toFloat(),y.toFloat(),(x+w).toFloat(),(y+h).toFloat())}
 fun color(c:Int,a:Int=255){paint.color=c or (a shl 24)}
 override fun rect(x:Number,y:Number,w:Number,h:Number,c:Int,r:Number,alpha:Int){
  color(c,alpha);val u=x.toFloat();val v=y.toFloat()
  if(r.toFloat()==0f)g.drawRect(u,v,u+w.toFloat(),v+h.toFloat(),paint)
  else g.drawRoundRect(u,v,u+w.toFloat(),v+h.toFloat(),r.toFloat(),r.toFloat(),paint)
 }
 override fun dot(x:Number,y:Number,r:Number,c:Int,alpha:Int){color(c,alpha);g.drawCircle(x.toFloat(),y.toFloat(),r.toFloat(),paint)}
 override fun line(x:Number,y:Number,u:Number,v:Number,w:Number,c:Int){
  color(c);paint.strokeWidth=w.toFloat();paint.strokeCap=Paint.Cap.ROUND
  g.drawLine(x.toFloat(),y.toFloat(),u.toFloat(),v.toFloat(),paint)
 }
 override fun poly(c:Int,vararg p:Number){
  color(c);path.rewind();path.moveTo(p[0].toFloat(),p[1].toFloat())
  for(i in 2 until p.size step 2)path.lineTo(p[i].toFloat(),p[i+1].toFloat())
  path.close();g.drawPath(path,paint)
 }
 override fun text(s:String,x:Number,y:Number,size:Number,c:Int,align:Int,bold:Boolean){
  color(c);paint.typeface=fonts[if(bold)1 else 0];paint.textSize=size.toFloat()
  paint.textAlign=when(align){0->Paint.Align.LEFT;1->Paint.Align.CENTER;else->Paint.Align.RIGHT}
  g.drawText(s,x.toFloat(),y.toFloat(),paint)
 }
 override fun sky(i:Int,x:Double,y:Double,w:Double,h:Double){
  val a=i%2*768;val b=i/2*341
  src.set(a+2,b+3,a+766,b+339);dest.set(x.toFloat(),y.toFloat(),(x+w).toFloat(),(y+h).toFloat());g.drawBitmap(bg,src,dest,null)
 }
}
class Main:Activity(){
 lateinit var v:GameView
 override fun onCreate(b:Bundle?){
  super.onCreate(b)
  window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
  v=GameView(this);setContentView(v)
 }
 override fun onWindowFocusChanged(focus:Boolean){
  super.onWindowFocusChanged(focus)
  if(focus)window.decorView.systemUiVisibility=5894 else v.game.reset()
 }
 override fun onPause(){v.game.reset();if(v.game.screen=="play")v.game.paused=true;super.onPause()}
 override fun onResume(){super.onResume();v.last=0L;v.invalidate()}
 override fun onDestroy(){v.game.leave();v.sfx.release();super.onDestroy()}
 @Deprecated("API 23 navigation")
 override fun onBackPressed(){if(v.game.screen=="home")finish() else v.game.back()}
}
class GameView(val a:Main):View(a){
 val game=Game()
 val art=Surface(a)
 val prefs=a.getSharedPreferences("league",0)
 val sfx=SoundPool.Builder().setMaxStreams(6).setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build()).build()
 val samples=IntArray(6)
 var last=0L;var scale=1.0;var ox=0.0;var oy=0.0
 init{
  for(i in samples.indices)a.assets.openFd("sound"+i+".wav").use{samples[i]=sfx.load(it,1)}
  for(i in game.pref.indices)game.pref[i]=prefs.getInt("v"+i,game.pref[i])
  game.checkPrefs()
  game.save={val e=prefs.edit();for(i in game.pref.indices)e.putInt("v"+i,game.pref[i]);e.apply()}
  game.sound={k->
   if(k==0&&game.pref[19]==1)performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
   if(game.pref[14]==1){
    val n=when(k){0->0;2->1;3->2;else->3+k%3}
    val vol=if(k>=10).31f else .5f
    sfx.play(samples[n],vol,vol,1,0,if(k>=10).79f+.044f*(k-10) else 1f)
   }
  }
  game.ask={lan->
   val group=LinearLayout(a);group.orientation=LinearLayout.VERTICAL;group.setPadding(38,16,38,8)
   val pin=EditText(a);pin.hint="Six-digit PIN";pin.inputType=InputType.TYPE_CLASS_NUMBER
   val ip=EditText(a);ip.hint="Host IP shown in room";ip.inputType=InputType.TYPE_CLASS_PHONE
   if(lan)group.addView(ip)
   group.addView(pin)
   AlertDialog.Builder(a).setTitle(if(lan)"Join hotspot" else "Join online").setView(group)
    .setNegativeButton("Cancel",null).setPositiveButton("Join"){_,_->game.connect(false,pin.text.toString().trim(),ip.text.toString().trim())}.show()
   Unit
  }
 }
 // Gate the draw request, never a draw that Android has already started recording.
 private val frames=Choreographer.getInstance()
 private var nextFrame=0L
 private val framePulse=object:Choreographer.FrameCallback{
  override fun doFrame(time:Long){
   if(!isAttachedToWindow)return
   if(isShown&&windowVisibility==VISIBLE&&time+500000>=nextFrame){
    val period=if(game.pref[18]==0)33333333L else 16666667L
    nextFrame=if(time-nextFrame>=period)time+period else nextFrame+period
    invalidate()
   }
   frames.postFrameCallback(this)
  }
 }
 override fun onAttachedToWindow(){
  super.onAttachedToWindow()
  nextFrame=0L
  frames.postFrameCallback(framePulse)
 }
 override fun onDetachedFromWindow(){
  frames.removeFrameCallback(framePulse)
  super.onDetachedFromWindow()
 }
 override fun onDraw(c:Canvas){
  val now=System.nanoTime();val delta=if(last==0L)0.0 else (now-last)*1e-9
  last=now
  if(width<1||height<1)return
  scale=min(width/1136.0,height/640.0)
  val w=min(width/scale,1510.0)
  ox=(width-w*scale)*.5;oy=(height-640*scale)*.5
  c.drawColor(Color.BLACK);c.save();c.translate(ox.toFloat(),oy.toFloat());c.scale(scale.toFloat(),scale.toFloat());c.clipRect(0f,0f,w.toFloat(),640f)
  art.g=c;game.step(delta);game.render(art,w,640.0);c.restore()
 }
 override fun onTouchEvent(e:MotionEvent):Boolean{
  val idx=e.actionIndex
  fun send(i:Int,k:Int){game.touch(e.getPointerId(i),(e.getX(i)-ox)/scale,(e.getY(i)-oy)/scale,k)}
  when(e.actionMasked){
   MotionEvent.ACTION_DOWN,MotionEvent.ACTION_POINTER_DOWN->send(idx,0)
   MotionEvent.ACTION_MOVE->for(i in 0 until e.pointerCount)send(i,1)
   MotionEvent.ACTION_UP,MotionEvent.ACTION_POINTER_UP->send(idx,2)
   MotionEvent.ACTION_CANCEL->game.reset()
  }
  return true
 }
}
