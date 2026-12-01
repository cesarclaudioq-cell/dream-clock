package com.dreamclock.app;
import android.app.*;
import android.content.*;
public class AlarmStopReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c, Intent i) {
  c.stopService(new Intent(c, AlarmSoundService.class));
  ((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(713);
 }
}
