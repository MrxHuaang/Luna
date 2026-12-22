package co.luna.intercom;
import android.content.*;
import android.Manifest;
public class Boot extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){
  if((Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())||Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction())) && c.getSharedPreferences("luna",0).getBoolean("auto",false) && c.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)==0)
    try{ c.startForegroundService(new Intent(c,Monitor.class)); }catch(RuntimeException ignored){}
 }
}

