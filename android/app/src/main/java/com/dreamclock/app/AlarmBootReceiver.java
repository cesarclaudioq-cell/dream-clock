package com.dreamclock.app;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
public class AlarmBootReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){
  if(i==null)return;String a=i.getAction();
  if(!Intent.ACTION_BOOT_COMPLETED.equals(a)&&!Intent.ACTION_MY_PACKAGE_REPLACED.equals(a)&&!Intent.ACTION_TIME_CHANGED.equals(a)&&!Intent.ACTION_TIMEZONE_CHANGED.equals(a))return;
  try{AlarmScheduler.scheduleAll(c);c.getSharedPreferences("dream_clock",Context.MODE_PRIVATE).edit().putString("alarm_debug","Alarmas restauradas después del reinicio o cambio de hora.").apply();}
  catch(Exception e){Log.e("DREAMCLOCK","Error restaurando alarmas",e);}
 }
}