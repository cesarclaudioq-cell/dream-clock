package com.dreamclock.app;
import android.app.*;
import android.content.*;
public class AlarmStopReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){
  c.stopService(new Intent(c,AlarmSoundService.class));
  int id=i==null?-1:i.getIntExtra("alarmId",-1);
  NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
  if(nm!=null&&id>=0)nm.cancel(16000+id);
  if(nm!=null&&id==-2)nm.cancel(15998);
  if(nm!=null){nm.cancel(713);nm.cancel(716);}
 }
}