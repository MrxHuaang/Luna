package co.luna.intercom;
import android.app.*;
import android.os.*;
import android.content.*;
import android.bluetooth.*;
import android.media.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.Manifest;
import java.util.*;
public class Main extends Activity {
 final int ink=0xff121318,sub=0xff535665,blue=0xff27262c,line=0xffd8dae4,white=0xffffffff;
 SharedPreferences p;
 Handler h=new Handler(Looper.getMainLooper());
 MediaPlayer player;
 LinearLayout content,nav;
 ResponseCurve curve;
 ScrollView scroll;
 TextView status,heading,caption,action,info,play;
 Typeface display,body;
 int page;
 LinearLayout presets; java.util.List<SeekBar> bars=new ArrayList<>();
 int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 GradientDrawable box(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 LinearLayout stack(boolean vertical){LinearLayout l=new LinearLayout(this);l.setOrientation(vertical?1:0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 LinearLayout row(){LinearLayout l=stack(false);content.addView(l,-1,-2);return l;}
 void gap(int n){content.addView(new View(this),-1,dp(n));}
 void rule(){View v=new View(this);v.setBackgroundColor(line);content.addView(v,-1,dp(.6f));}
 TextView label(LinearLayout a,String s,int size,int weight,int color,boolean grow){
  TextView v=new TextView(this);v.setText(s);v.setTextColor(color);v.setTextSize(size);
  v.setTypeface(size>=21?display:body);v.setFontVariationSettings("'wght' "+weight);v.setIncludeFontPadding(false);
  v.setLetterSpacing(size>=21?-.029f:0);v.setGravity(Gravity.CENTER_VERTICAL);
  a.addView(v,new LinearLayout.LayoutParams(grow?0:-2,-2,grow?1:0));return v;
 }
 TextView link(String text,View.OnClickListener on){
  TextView v=label(content,text,16,550,ink,false);
  v.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(60)));v.setCompoundDrawablesWithIntrinsicBounds(0,0,R.drawable.next,0);v.setOnClickListener(on);return v;
 }
 void toggle(String name,String key){
  LinearLayout l=row();label(l,name,23,550,ink,true);Switch s=new Switch(this){
   final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
   protected void onDraw(Canvas canvas){
    float x=getWidth()/2f,y=getHeight()/2f;
    paint.setColor(isChecked()?ink:0xffb1b2bc);
    canvas.drawRoundRect(x-dp(22),y-dp(13),x+dp(22),y+dp(13),dp(14),dp(14),paint);
    paint.setColor(white);canvas.drawCircle(x+dp(isChecked()?9:-9),y,dp(10),paint);
   }
  };
  s.setContentDescription(name);s.setChecked(p.getBoolean(key,true));l.addView(s,dp(48),dp(48));
  s.setOnCheckedChangeListener((v,on)->{p.edit().putBoolean(key,on).apply();update();});
 }
 void slider(String name,String key,int min,int max,int def){
  LinearLayout l=row();l.setMinimumHeight(dp(69));label(l,name,16,500,ink,false).setWidth(dp(70));
  SeekBar bar=new Dial(this);bars.add(bar);bar.setContentDescription(name);bar.setMax(max-min);bar.setProgress(p.getInt(key,def)-min);
  l.addView(bar,new LinearLayout.LayoutParams(0,dp(48),1));
  TextView val=label(l,"",14,600,blue,false);val.setWidth(dp(57));val.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
  SeekBar.OnSeekBarChangeListener hook=new SeekBar.OnSeekBarChangeListener(){
   public void onStartTrackingTouch(SeekBar b){}
   public void onStopTrackingTouch(SeekBar b){update();}
   public void onProgressChanged(SeekBar b,int n,boolean user){
    int x=n+min;val.setText(key.equals("delay")?x+" s":(x>0?"+":"")+x+" dB");
    if(user){p.edit().putInt(key,x).apply();b.invalidate();selectPreset();}
   }
  };bar.setOnSeekBarChangeListener(hook);hook.onProgressChanged(bar,bar.getProgress(),false);
 }
 void update(){if(curve!=null)curve.invalidate();if(Monitor.running)startService(new Intent(this,Monitor.class));}
 void stopPlayer(){if(player!=null){player.release();player=null;}if(play!=null)play.setText("Escuchar saludo");}
 void enable(){
  if(checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=0){Toast.makeText(this,"Permite Dispositivos cercanos para reconocer tu Y12 Pro.",Toast.LENGTH_LONG).show();return;}
  p.edit().putBoolean("auto",true).apply();startForegroundService(new Intent(this,Monitor.class));
 }
 public void onRequestPermissionsResult(int code,String[] perms,int[] grants){super.onRequestPermissionsResult(code,perms,grants);if(code==7)enable();}
 void change(){
  if(Monitor.running){startService(new Intent(this,Monitor.class).setAction("PAUSE"));return;}
  ArrayList<String> asks=new ArrayList<>();asks.add(Manifest.permission.BLUETOOTH_CONNECT);if(Build.VERSION.SDK_INT>=33)asks.add(Manifest.permission.POST_NOTIFICATIONS);
  asks.removeIf(x->checkSelfPermission(x)==0);if(asks.isEmpty())enable();else requestPermissions(asks.toArray(new String[0]),7);
 }
 final int[][] profiles={{2,1,-2},{0,0,0},{4,0,-1},{-1,3,1}};
 void selectPreset(){
  if(curve!=null)curve.invalidate();
  if(page!=0 || presets==null)return;
  int[] values={p.getInt("bass",2),p.getInt("mid",1),p.getInt("high",-2)};
  for(int j=0;j<presets.getChildCount();j++){
   TextView v=(TextView)presets.getChildAt(j);boolean selected=Arrays.equals(values,profiles[j]);
   v.setBackground(box(selected?ink:0,24));v.setSelected(selected);v.setTextColor(selected?white:sub);
  }
 }
 void choose(int i){
  int[] values=profiles[i];
  p.edit().putInt("bass",values[0]).putInt("mid",values[1]).putInt("high",values[2]).apply();
  for(int j=0;j<bars.size();j++)bars.get(j).setProgress(values[j]+6);
  selectPreset();update();
 }
 void help(){
  new AlertDialog.Builder(this).setTitle("Uso en segundo plano").setMessage("En Xiaomi, permite el inicio automático y evita las restricciones de batería si Luna se detiene.\n\nEl ecualizador funciona con reproductores compatibles. Los ajustes se guardan en tu celular. Los avisos originales del casco seguirán sonando.").setPositiveButton("Listo",null).show();
 }
 void refresh(){
  boolean live=Monitor.running,bt=false;try{bt=getSystemService(BluetoothManager.class).getAdapter().isEnabled();}catch(Exception ignored){}
  String state=live?"Activa":"En pausa";
  if(!state.contentEquals(status.getText())){
   status.setText(state);GradientDrawable dot=box(live?0xff338265:0xff8c8c99,8);
   dot.setBounds(0,0,dp(8),dp(8));status.setCompoundDrawables(dot,null,null,null);status.setCompoundDrawablePadding(dp(7));
  }
  action.setText(live?"Pausar Luna":"Activar Luna");
  action.setVisibility(page==2||!live?View.VISIBLE:View.GONE);
  if(page==0){
   heading.setText("Y12 Pro");
   caption.setText(!live?"Intercomunicador":Monitor.linked?"Conectado":!bt?"Bluetooth apagado":"Esperando conexión");
   info.setText(Monitor.linked?Monitor.eqState:"");info.setVisibility(Monitor.linked?View.VISIBLE:View.GONE);
  }else if(page==1)caption.setText(p.getBoolean("voice",true)?"Paisa  ·  "+p.getInt("delay",4)+" s de espera":"Saludo desactivado");
  else caption.setText(live?"Detección automática activa":"Detección en pausa");
 }
 void render(int index){
  page=index;stopPlayer();curve=null;bars.clear();presets=null;content.removeAllViews();nav.removeAllViews();scroll.scrollTo(0,0);
  LinearLayout top=row();
  ImageView logo=new ImageView(this);logo.setBackground(box(0xff1b1825,10));logo.setImageResource(R.drawable.emblem);top.addView(logo,dp(34),dp(34));
  label(top,"Luna",25,620,ink,true).setPadding(dp(9),0,0,0);status=label(top,"",14,530,sub,false);
  status.setMinHeight(dp(48));status.setOnClickListener(v->render(2));gap(17);
  LinearLayout panel=stack(true);panel.setPadding(dp(20),dp(18),dp(20),dp(17));panel.setBackground(box(0xffeae6f8,24));
  content.addView(panel,-1,-2);
  LinearLayout head=stack(false);panel.addView(head,-1,-2);
  heading=label(head,new String[]{"Y12 Pro","Hola, Juan.\n¿Listo para rodar?","Ajustes"}[index],index==1?30:34,570,ink,true);
  if(index==0){
   ImageView bt=new ImageView(this);bt.setImageResource(R.drawable.bluetooth);bt.setBackground(box(0x99ffffff,24));bt.setPadding(dp(10),dp(10),dp(10),dp(10));head.addView(bt,dp(42),dp(42));
   panel.setOnClickListener(v->startActivity(new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)));
   panel.setContentDescription("Y12 Pro. Abrir ajustes de Bluetooth"); 
  }
  caption=label(panel,"",15,500,0xff504861,false);
  caption.setPadding(0,dp(2),0,dp(3));
  if(index==0){curve=new ResponseCurve(this);panel.addView(curve,-1,dp(140));}
  if(index==1){panel.addView(new VoicePrint(this),-1,dp(86));}
  action=link("",v->change());
  action.setCompoundDrawables(null,null,null,null);action.setBackground(box(ink,26));
  action.setTextColor(white);action.setGravity(Gravity.CENTER);
  LinearLayout.LayoutParams activation=new LinearLayout.LayoutParams(-1,dp(50));activation.topMargin=dp(14);activation.bottomMargin=dp(5);action.setLayoutParams(activation);
  if(page==0){
   gap(18);toggle("Ecualizador","eq");info=label(content,"",14,450,sub,false);gap(13);
   presets=row();presets.setPadding(dp(4),dp(4),dp(4),dp(4));presets.setBackground(box(0xffebebef,26));
   String[] names={"Ruta","Plano","Bajos","Voz"};
   for(int i=0;i<4;i++){
    int j=i;TextView choice=label(presets,names[i],14,600,ink,true);
    choice.setGravity(Gravity.CENTER);choice.setMinHeight(dp(42));choice.setOnClickListener(v->choose(j));
   }
   selectPreset();gap(14);
   slider("Graves","bass",-6,6,2);rule();slider("Medios","mid",-6,6,1);rule();slider("Agudos","high",-6,6,-2);
  }else if(page==1){
   gap(17);toggle("Saludo al conectar","voice");rule();slider("Espera","delay",1,15,4);rule();
   play=link("Escuchar saludo",v->{if(player!=null){stopPlayer();return;}player=MediaPlayer.create(this,R.raw.saludo);if(player!=null){play.setText("Detener saludo");player.setOnCompletionListener(m->stopPlayer());player.start();}});
   
  }else{
   rule();if(Build.VERSION.SDK_INT>=33){link("Botón de acceso rápido",v->{
    getSystemService(android.app.StatusBarManager.class).requestAddTileService(new ComponentName(this,LunaTile.class),"Luna",android.graphics.drawable.Icon.createWithResource(this,R.drawable.moon),getMainExecutor(),r->Toast.makeText(this,r==1||r==2?"Luna está en ajustes rápidos":"Puedes añadir Luna al editar tus ajustes rápidos.",Toast.LENGTH_SHORT).show());
   });rule();}link("Abrir Bluetooth",v->startActivity(new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)));rule();
   link("Permisos y batería",v->startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+getPackageName()))));gap(6);
   rule();link("Ayuda",v->help());
  }
  gap(110);
  String[] names={"Sonido","Saludo","Ajustes"};
  for(int j=0;j<3;j++){int i=j;TextView v=label(nav,names[j],16,i==page?650:500,i==page?white:0xffacacb1,true);v.setGravity(Gravity.CENTER);v.setMinHeight(dp(58));v.setSelected(i==page);v.setOnClickListener(a->render(i));}
  refresh();content.setAlpha(.4f);content.animate().alpha(1).setDuration(150).start();
 }
 Runnable tick=new Runnable(){public void run(){refresh();h.postDelayed(this,850);}};
 public void onResume(){super.onResume();tick.run();}
 public void onPause(){h.removeCallbacks(tick);stopPlayer();super.onPause();}
 public void onCreate(Bundle state){
  super.onCreate(state);p=getSharedPreferences("luna",0);body=getResources().getFont(R.font.instrumentsans);display=getResources().getFont(R.font.funneldisplay);
  FrameLayout root=new FrameLayout(this);scroll=new ScrollView(this);content=stack(true);content.setPadding(dp(20),dp(15),dp(20),0);
  scroll.addView(content);root.addView(scroll,-1,-1);nav=stack(false);nav.setBackground(box(0xff15161a,36));
  FrameLayout.LayoutParams params=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);params.setMargins(dp(23),0,dp(23),dp(11));root.addView(nav,params);
  if(Build.VERSION.SDK_INT>=35)root.setOnApplyWindowInsetsListener((v,i)->{Insets ins=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(ins.left,ins.top,ins.right,ins.bottom);return i;});
  setContentView(root);render(0);
 }
}



