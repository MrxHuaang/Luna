package co.luna.intercom;
import android.app.*;
import android.bluetooth.*;
import android.content.*;
import android.media.*;
import android.media.audiofx.*;
import android.os.*;
import java.util.*;
import java.io.*;

public class Monitor extends Service {
 static volatile boolean running,linked;
 static volatile String eqState="En espera",voiceState="Sin conexión";
 static final String UPDATE="co.luna.intercom.UPDATE";
 Handler h=new Handler(Looper.getMainLooper());
 SharedPreferences prefs;
 AudioManager audio;
 NotificationManager nm;
 Map<Integer,Equalizer> effects=new HashMap<>();
 Set<Integer> sessions=new HashSet<>();
 int device=-1;
 String previous="";
 volatile int generation;
 String selected="";
 Runnable sync=this::refresh;
 Runnable say=()->speak(generation);
 public IBinder onBind(Intent i){return null;}
 static boolean matches(String s){return s!=null && s.replaceAll("[^A-Za-z0-9]","").equalsIgnoreCase("Y12Pro");}
 Notification notice(String body){return notice(body,true);}
 Notification notice(String body,boolean active){
  PendingIntent change=PendingIntent.getForegroundService(this,active?2:3,new Intent(this,Monitor.class).setAction(active?"PAUSE":"START"),PendingIntent.FLAG_IMMUTABLE);
  PendingIntent open=PendingIntent.getActivity(this,1,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  return new Notification.Builder(this,"luna").setContentTitle("Luna  ·  Y12 Pro").setContentText(body)
   .setSmallIcon(R.drawable.moon).addAction(new Notification.Action.Builder(android.graphics.drawable.Icon.createWithResource(this,R.drawable.moon),active?"Pausar":"Activar",change).build()).setOngoing(active).setOnlyAlertOnce(true).setContentIntent(active?open:change).build();
 }
 void inform(){
  if(!running)return;
  String s=linked?"Conectado  ·  "+eqState:"Esperando al Y12 Pro";
  if(!s.equals(previous)){previous=s;nm.notify(11,notice(s));}
 }
 AudioDeviceCallback devices=new AudioDeviceCallback(){
  public void onAudioDevicesAdded(AudioDeviceInfo[] a){refresh();}
  public void onAudioDevicesRemoved(AudioDeviceInfo[] a){refresh();}
 };
 BroadcastReceiver events=new BroadcastReceiver(){
  public void onReceive(Context c,Intent i){
   int id=i.getIntExtra(AudioEffect.EXTRA_AUDIO_SESSION,-1);
   if(AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION.equals(i.getAction()) && id>0){sessions.add(id);}
   if(AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION.equals(i.getAction()) && id>0){
    sessions.remove(id);release(id);
   }
   refresh();h.removeCallbacks(sync);h.postDelayed(sync,1200);
  }
 };
 public void onCreate(){
  super.onCreate();
  prefs=getSharedPreferences("luna",0);
  nm=getSystemService(NotificationManager.class);
  audio=getSystemService(AudioManager.class);
  nm.createNotificationChannel(new NotificationChannel("luna","Conexión del intercom",NotificationManager.IMPORTANCE_LOW));
  startForeground(11,notice("Esperando al Y12 Pro"));
  running=true;
  IntentFilter f=new IntentFilter(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED);
  f.addAction(AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION);
  f.addAction(AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION);
  if(Build.VERSION.SDK_INT>=33)registerReceiver(events,f,Context.RECEIVER_EXPORTED);else registerReceiver(events,f);
  audio.registerAudioDeviceCallback(devices,h);
 }
 public int onStartCommand(Intent i,int flags,int id){
  if(i!=null && i.getAction()!=null)prefs.edit().putBoolean("auto","START".equals(i.getAction())).commit();
  if(!prefs.getBoolean("auto",false)){
   stopForeground(STOP_FOREGROUND_REMOVE);nm.notify(12,notice("En pausa · Toca para activar",false));stopSelf();return START_NOT_STICKY;}
  nm.cancel(12);
  refresh();return START_STICKY;
 }
 void release(int id){Equalizer e=effects.remove(id);if(e!=null)try{e.release();}catch(Exception ignored){}}
 void clear(){for(int id:new ArrayList<>(effects.keySet()))release(id);}
 static int gain(int hz,SharedPreferences p){
  double x=Math.log(Math.max(1,hz));
  double[] centers={100,1000,8000};
  int[] v={p.getInt("bass",2),p.getInt("mid",1),p.getInt("high",-2)};
  if(hz<=100)return v[0]*100;
  if(hz>=8000)return v[2]*100;
  int i=hz<1000?0:1;
  double t=(x-Math.log(centers[i]))/Math.log(centers[i+1]/centers[i]);
  return (int)Math.round(100*(v[i]+t*(v[i+1]-v[i])));
 }
 void apply(int id){
  Equalizer e=effects.get(id);
  try{
   if(e==null)e=new Equalizer(0,id);
   if(!e.hasControl()||e.getNumberOfBands()<1)throw new IllegalStateException();
   short[] r=e.getBandLevelRange();
   for(short b=0;b<e.getNumberOfBands();b++){
    int g=gain(e.getCenterFreq(b)/1000,prefs);
    e.setBandLevel(b,(short)Math.max(r[0],Math.min(r[1],g)));
   }
   if(e.setEnabled(true)!=0||!e.getEnabled())throw new IllegalStateException();
   effects.put(id,e);
  }catch(Exception ex){effects.remove(id);if(e!=null)try{e.release();}catch(Exception ignored){}}
 }
 void refresh(){
  if(!running)return;
  int found=-1,count=0;
  for(AudioDeviceInfo d:audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS)){
   if(d.getType()!=AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)continue;
   count++;
   String address=d.getAddress();
   boolean ok=matches(String.valueOf(d.getProductName()));
   if(!ok && BluetoothAdapter.checkBluetoothAddress(address))try{
    ok=matches(getSystemService(BluetoothManager.class).getAdapter().getRemoteDevice(address).getName());
   }catch(Exception ignored){}
   if(ok)found=d.getId();
  }
  if(count!=1)found=-1;
  if(found!=device){
   device=found;generation++;h.removeCallbacks(say);clear();
   linked=found>=0;voiceState=linked?"Saludo desactivado":"Sin conexión";
   if(linked && prefs.getBoolean("voice",true)){
    voiceState="Saludo pendiente";h.postDelayed(say,1000L*prefs.getInt("delay",4));
   }
  }
  if(!linked||!prefs.getBoolean("eq",true)){
   clear();eqState=linked?"EQ apagado":"En espera";
  }else{
   apply(0);
   if(effects.containsKey(0)){for(int id:new ArrayList<>(effects.keySet()))if(id!=0)release(id);}
   else for(int id:sessions)apply(id);
   eqState=effects.containsKey(0)?"EQ global activo":effects.isEmpty()?"Sin efecto compatible":"EQ por sesión activo";
  }
  inform();
 }
 void speak(int g){
  if(!prefs.getBoolean("voice",true)||g!=generation){voiceState="Saludo desactivado";return;}
  final int target=device;
  new Thread(()->{
   AudioTrack track=null;
   AudioAttributes attr=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build();
   AudioFocusRequest req=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK).setAudioAttributes(attr).setOnAudioFocusChangeListener(change->{if(change<0 && generation==g){generation++;voiceState="Saludo interrumpido";}},h).build();
   boolean focus=false;
   String msg="Saludo omitido";
   try(InputStream in=getResources().openRawResource(R.raw.saludo)){
    if(audio.getMode()!=AudioManager.MODE_NORMAL||audio.getStreamVolume(AudioManager.STREAM_MUSIC)==0)return;
    byte[] file=new byte[in.available()];new DataInputStream(in).readFully(file);
    int pos=12;
    while(pos+8<file.length && !(file[pos]=='d'&&file[pos+1]=='a'&&file[pos+2]=='t'&&file[pos+3]=='a')){
     int len=java.nio.ByteBuffer.wrap(file,pos+4,4).order(java.nio.ByteOrder.LITTLE_ENDIAN).getInt();pos+=8+len+(len&1);
    }
    pos+=8;
    int pre=26460;
    track=new AudioTrack.Builder().setAudioAttributes(attr).setAudioFormat(new AudioFormat.Builder().setSampleRate(44100).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build()).setBufferSizeInBytes(Math.max(17640,AudioTrack.getMinBufferSize(44100,4,2))).build();
    focus=audio.requestAudioFocus(req)==AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
    if(!focus)return;
    track.play();track.write(new byte[pre],0,pre);
    int bytes=pre;
    while(pos<file.length){
     AudioDeviceInfo route=track.getRoutedDevice();
     if(g!=generation||route==null||route.getId()!=target||audio.getMode()!=AudioManager.MODE_NORMAL)return;
     int wrote=track.write(file,pos,Math.min(2048,file.length-pos));
     if(wrote<=0)return;
     pos+=wrote;bytes+=wrote;
    }
    long end=SystemClock.elapsedRealtime()+1400;
    while(g==generation && track.getPlaybackHeadPosition()<bytes/2 && SystemClock.elapsedRealtime()<end)Thread.sleep(20);
    if(track.getPlaybackHeadPosition()>=bytes/2)msg="Saludo reproducido";
   }catch(Exception ignored){}finally{
    if(track!=null){try{track.pause();track.flush();}catch(Exception ignored){}track.release();}
    if(focus)audio.abandonAudioFocusRequest(req);
    if(g==generation)voiceState=msg;
   }
  },"Saludo").start();
 }
 public void onDestroy(){
  running=linked=false;generation++;h.removeCallbacksAndMessages(null);
  audio.unregisterAudioDeviceCallback(devices);unregisterReceiver(events);clear();
  voiceState="Sin conexión";eqState="En espera";super.onDestroy();
 }
}

