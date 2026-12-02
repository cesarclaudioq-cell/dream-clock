package com.dreamclock.app;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
public class AlarmBootReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){
  if(i==null)return;String a=i.getAction();
  if(!Intent.ACTION_BOOT_COMPLETED.equals(a)&&!Intent.ACTION_MY_PACKAGE_REPLACED.equals(a)&&!Intent.ACTION_TIME_CHANGED.equals(a)&&!Intent.ACTION_TIMEZONE_CHANGED.equals(a))return;
  try{
   AlarmScheduler.scheduleAll(c);
   android.content.SharedPreferences p=c.getSharedPreferences("dream_clock",Context.MODE_PRIVATE);
   long at=p.getLong("timer_alarm_at",0L);
   if(at>System.currentTimeMillis()){
    android.app.AlarmManager am=(android.app.AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
    if(am!=null&&(android.os.Build.VERSION.SDK_INT<31||am.canScheduleExactAlarms())){
     Intent timer=new Intent(c,TimerReceiver.class);timer.putExtra("alarmId",-2);
     timer.putExtra("tone",p.getString("timer_tone",""));timer.putExtra("volume",p.getString("timer_volume","70"));
     timer.putExtra("pet",p.getString("timer_pet","🐕"));timer.putExtra("accessory",p.getString("timer_accessory",""));
     android.app.PendingIntent pi=android.app.PendingIntent.getBroadcast(c,888,timer,android.app.PendingIntent.FLAG_UPDATE_CURRENT|android.app.PendingIntent.FLAG_IMMUTABLE);
     android.app.PendingIntent show=android.app.PendingIntent.getActivity(c,889,new Intent(c,MainActivity.class),android.app.PendingIntent.FLAG_UPDATE_CURRENT|android.app.PendingIntent.FLAG_IMMUTABLE);
     am.setAlarmClock(new android.app.AlarmManager.AlarmClockInfo(at,show),pi);
    }
   }
   p.edit().putString("alarm_debug","Alarmas restauradas después del reinicio o cambio de hora.").apply();
  }
  catch(Exception e){Log.e("DREAMCLOCK","Error restaurando alarmas",e);}
 }
}