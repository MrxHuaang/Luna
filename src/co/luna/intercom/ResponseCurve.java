package co.luna.intercom;

import android.graphics.*;
import android.view.View;
import java.io.*;

/** A logarithmic plot of the requested EQ, not a microphone measurement. */
final class ResponseCurve extends View {
    final Main owner;
    final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
    ResponseCurve(Main app){
        super(app);owner=app;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    protected void onDraw(Canvas canvas){
        int w=getWidth(),h=getHeight();
        float d=getResources().getDisplayMetrics().density;
        float start=22*d,end=w-22*d,mid=h*.44f,unit=(h*.34f)/6f;
        boolean on=owner.p.getBoolean("eq",true);
        int accent=on?0xff6542be:0xff827d91;
        float[] x={start,start+(end-start)*.52546f,end};
        float[] y={mid,mid,mid};
        pen.setStrokeWidth(d);
        for(int j=-1;j<=1;j++){
            pen.setColor(j==0?0xffc8bedf:0xffd9d2ec);
            canvas.drawLine(0,mid+j*6*unit,w,mid+j*6*unit,pen);
        }
        Path path=new Path();
        for(int i=0;i<3;i++){
            if(on)y[i]-=unit*Monitor.gain(new int[]{100,1000,8000}[i],owner.p)/100f;
            pen.setColor(0xffd3cce6);
            canvas.drawLine(x[i],mid-6*unit,x[i],mid+6*unit,pen);
        }
        path.moveTo(0,y[0]);
        for(int i=0;i<3;i++)path.lineTo(x[i],y[i]);
        path.lineTo(w,y[2]);
        Path fill=new Path(path);fill.lineTo(w,h*.8f);fill.lineTo(0,h*.8f);fill.close();
        pen.setShader(new LinearGradient(0,0,0,h*.8f,0x746644bf,0x006644bf,Shader.TileMode.CLAMP));
        canvas.drawPath(fill,pen);pen.setShader(null);
        pen.setColor(accent);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(2.4f*d);
        pen.setStrokeJoin(Paint.Join.ROUND);canvas.drawPath(path,pen);
        pen.setStyle(Paint.Style.FILL);pen.setTypeface(owner.body);pen.setTextSize(12*d);
        pen.setTextAlign(Paint.Align.CENTER);
        for(int i=0;i<3;i++){
            pen.setColor(accent);canvas.drawCircle(x[i],y[i],5.7f*d,pen);
            pen.setColor(Color.WHITE);canvas.drawCircle(x[i],y[i],2.7f*d,pen);
            pen.setColor(0xff504961);canvas.drawText(new String[]{"100 Hz","1 kHz","8 kHz"}[i],x[i],h-3*d,pen);
        }
    }
}

final class VoicePrint extends View {
    final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
    final float[] peaks=new float[76];
    VoicePrint(Main app){
        super(app);
        try(InputStream in=app.getResources().openRawResource(R.raw.saludo)){
            byte[] samples=new byte[in.available()];
            new DataInputStream(in).readFully(samples);
            int offset=12;
            while(offset+8<samples.length && !(samples[offset]=='d'&&samples[offset+1]=='a'&&samples[offset+2]=='t'&&samples[offset+3]=='a')){
                int len=java.nio.ByteBuffer.wrap(samples,offset+4,4).order(java.nio.ByteOrder.LITTLE_ENDIAN).getInt();
                offset+=8+len+(len&1);
            }
            offset+=8;
            for(int j=offset;j+1<samples.length;j+=2){
                int i=(j-offset)*peaks.length/(samples.length-offset);
                short v=(short)((samples[j]&255)|(samples[j+1]<<8));
                peaks[i]=Math.max(peaks[i],Math.abs((int)v)/32768f);
            }
        } catch(IOException ignored){}
    }
    protected void onDraw(Canvas c){
        float step=(float)getWidth()/peaks.length,mid=getHeight()*.52f;
        pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeWidth(step*.61f);pen.setColor(0xff6746bb);
        for(int i=0;i<peaks.length;i++){
            float v=(float)Math.sqrt(peaks[i])*mid*.8f+1;
            c.drawLine((i+.5f)*step,mid-v,(i+.5f)*step,mid+v,pen);
        }
    }
}
