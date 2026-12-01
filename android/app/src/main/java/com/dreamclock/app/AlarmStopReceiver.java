package com.dreamclock.app;
import android.app.*;
import android.content.*;
public class AlarmStopReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c, Intent i) {
  c.stopService(new Intent(c, AlarmSoundService.class));
  ((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(713);
  Intent close = new Intent(c, AlarmActivity.class);
  close.setAction("com.dreamclock.app.CLOSE_ALARM");
  close.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
  c.startActivity(close);
 }
}
