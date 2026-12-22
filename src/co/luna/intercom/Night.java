package co.luna.intercom;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.Random;

/** Deterministic night landscape drawn at the size of the panel. */
final class Night extends View {
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 Night(Context context){super(context);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 protected void onMeasure(int w,int h){setMeasuredDimension(MeasureSpec.getSize(w),MeasureSpec.getMode(h)==MeasureSpec.EXACTLY?MeasureSpec.getSize(h):0);}
 protected void onDraw(Canvas c){
  int w=getWidth(),h=getHeight();
  if(w==0||h==0)return;
  c.scale(w/360f,h/244f);
  p.setShader(new LinearGradient(0,0,36,220,new int[]{0xff191831,0xff605d94,0xffc49ec0,0xfff1b498},new float[]{0,.47f,.76f,1},Shader.TileMode.CLAMP));
  c.drawRect(0,0,360,244,p);
  float x=273,y=81;
  p.setShader(new RadialGradient(x,y,104,new int[]{0xaaffddb0,0x53ffdedb,0x00ffecea},new float[]{0,.44f,1},Shader.TileMode.CLAMP));
  c.drawRect(0,0,360,244,p);p.setShader(null);
  Random random=new Random(78);
  for(int i=0;i<105;i++){
   p.setColor(Color.argb(75+random.nextInt(155),255,249,238));
   c.drawCircle(random.nextFloat()*360,random.nextFloat()*143,random.nextFloat()*.68f+.13f,p);
  }
  c.save();c.translate(x,y);c.scale(1,244f*w/(360*h));
  p.setShader(new LinearGradient(0,-36,6,36,0xfffff8e6,0xffffd7b6,Shader.TileMode.CLAMP));
  c.drawCircle(0,0,35,p);p.setShader(null);c.restore();
  int[] colors={0xff8a7191,0xff5d506e,0xff38344f,0xff201f35,0xff141522};
  for(int j=0;j<5;j++){
   Path ridge=new Path();ridge.moveTo(0,244);
   float n=0;
   for(int k=0;k<=360;k++){
    n=.87f*n+(random.nextFloat()-.5f)*1.6f;
    double a=147+19*j+16*Math.sin(k*.023+j*1.45)+8*Math.sin(k*.051-j)+3*Math.cos(.13*k)+n;
    ridge.lineTo(k,(float)a);
   }
   ridge.lineTo(360,244);ridge.close();p.setColor(colors[j]);c.drawPath(ridge,p);
  }
  p.setShader(new LinearGradient(0,95,0,244,0x00141522,0xec11121f,Shader.TileMode.CLAMP));
  c.drawRect(0,95,360,244,p);p.setShader(null);
 }
}
