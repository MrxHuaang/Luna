package co.luna.intercom;

import android.content.Context;
import android.graphics.*;
import android.widget.SeekBar;

/** Keeps Android's touch, keyboard and accessibility behavior. */
final class Dial extends SeekBar {
 final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 final float d=getResources().getDisplayMetrics().density;
 Dial(Context context){
  super(context);setThumb(null);setProgressDrawable(null);setBackground(null);
  setPadding((int)(10*d),0,(int)(10*d),0);
 }
 protected synchronized void onDraw(Canvas canvas){
  float left=getPaddingLeft(),width=getWidth()-left-getPaddingRight(),mid=getHeight()/2f;
  float thumb=left+width*getProgress()/getMax();
  p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(2*d);
  p.setColor(0xffd6d6dd);canvas.drawLine(left,mid,left+width,mid,p);
  p.setColor(0xff24232a);canvas.drawLine(left,mid,thumb,mid,p);
  for(int i=0;i<=getMax();i++){
   float x=left+width*i/getMax();p.setColor(i<=getProgress()?0xff24232a:0xffb8b8c1);
   float dy=(i*2==getMax()?5:2)*d;canvas.drawLine(x,mid-dy,x,mid+dy,p);
  }
  p.setColor(0xff1b1b20);canvas.drawCircle(thumb,mid,(isPressed()?10:8)*d,p);
  p.setColor(Color.WHITE);canvas.drawCircle(thumb,mid,2.6f*d,p);
 }

 public synchronized void setProgress(int value){super.setProgress(value);invalidate();}
}
