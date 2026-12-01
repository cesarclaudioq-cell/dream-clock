package com.dreamclock.app;

import android.app.*;
import android.content.*;
import android.os.Build;
import android.util.Log;
import org.json.JSONObject;

public class AlarmReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent in){
  android.content.SharedPreferences prefs=c.getSharedPreferences("dream_clock",Context.MODE_PRIVATE);
  try{
   int id=in==null?-1:in.getIntExtra("alarmId",-1);JSONObject alarm=AlarmStore.get(c,id);
   if(alarm==null||!alarm.optBoolean("enabled",false))return;
   int mask=alarm.optInt("daysMask",0);
   if(mask==0){AlarmStore.setEnabled(c,id,false);}
   else if(!AlarmScheduler.scheduleNext(c,id,System.currentTimeMillis()+1000))
    prefs.edit().putString("alarm_debug","La alarma "+alarm.optString("time")+" sonó, pero no se pudo programar la próxima repetición.").apply();
   Intent service=new Intent(c,AlarmSoundService.class);if(in!=null)service.putExtras(in);
   if(Build.VERSION.SDK_INT>=26)c.startForegroundService(service);else c.startService(service);
   Intent screen=new Intent(c,AlarmActivity.class);if(in!=null)screen.putExtras(in);
   screen.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
   PendingIntent full=PendingIntent.getActivity(c,14000+id,screen,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"dream_alarm"):new Notification.Builder(c).setPriority(Notification.PRIORITY_MAX);
   Intent stop=new Intent(c,AlarmStopReceiver.class);stop.putExtra("alarmId",id);
   PendingIntent stopPi=PendingIntent.getBroadcast(c,15000+id,stop,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("DREAM CLOCK")
    .setContentText("¡Es hora de despertar! "+alarm.optString("time")).setCategory(Notification.CATEGORY_ALARM)
    .setVisibility(Notification.VISIBILITY_PUBLIC).setOngoing(true).setFullScreenIntent(full,true).setContentIntent(full)
    .addAction(android.R.drawable.ic_menu_close_clear_cancel,"APAGAR ALARMA",stopPi);
   ((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).notify(16000+id,b.build());
   prefs.edit().putString("alarm_debug","Alarma "+alarm.optString("time")+" activada.").apply();
  }catch(Exception e){String msg="Error al recibir alarma: "+e.getClass().getSimpleName()+": "+e.getMessage();prefs.edit().putString("alarm_debug",msg).apply();Log.e("DREAMCLOCK",msg,e);}
 }
}