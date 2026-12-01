package com.dreamclock.app;
import android.app.*;
import android.content.*;
public class AlarmStopReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c, Intent i) {
  c.stopService(new Intent(c, AlarmSoundService.class));
  if (c.getSharedPreferences("dream_clock", Context.MODE_PRIVATE).getInt("alarm_days_mask", 0) == 0) c.getSharedPreferences("dream_clock", Context.MODE_PRIVATE).edit().putBoolean("alarm_enabled", false).remove(MainActivity.ALARM_AT).apply();
  NotificationManager nm = (NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
  if (nm != null) { nm.cancel(713); nm.cancel(716); }
 }
}
