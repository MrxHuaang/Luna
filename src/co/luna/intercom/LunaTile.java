package co.luna.intercom;
import android.service.quicksettings.*;
import android.content.*;
import android.app.*;
import android.Manifest;
public class LunaTile extends TileService {
 public void onStartListening(){show(Monitor.running);}
 void show(boolean on){
  Tile t=getQsTile();if(t==null)return;
  t.setLabel("Luna");t.setSubtitle(on?"Activa":"En pausa");
  t.setState(on?Tile.STATE_ACTIVE:Tile.STATE_INACTIVE);t.updateTile();
 }
 public void onClick(){
  if(checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=0){
   Intent open=new Intent(this,Main.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
   if(android.os.Build.VERSION.SDK_INT>=34)startActivityAndCollapse(PendingIntent.getActivity(this,5,open,PendingIntent.FLAG_IMMUTABLE));else startActivityAndCollapse(open);
   return;
  }
  boolean on=!Monitor.running;
  try{startForegroundService(new Intent(this,Monitor.class).setAction(on?"START":"PAUSE"));show(on);}catch(RuntimeException e){show(Monitor.running);}
 }
}
