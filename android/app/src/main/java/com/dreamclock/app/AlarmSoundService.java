package com.dreamclock.app;
import android.app.*; import android.content.*; import android.media.*; import android.net.Uri; import android.os.*; import android.util.Log;
public class AlarmSoundService extends Service {
 private static final String CHANNEL="dream_clock_sound_service"; private MediaPlayer player; private Ringtone ringtone;
 public void onCreate(){super.onCreate();if(Build.VERSION.SDK_INT>=26){NotificationChannel c=new NotificationChannel(CHANNEL,"Sonido de alarma DREAM CLOCK",NotificationManager.IMPORTANCE_LOW);c.setSound(null,null);getSystemService(NotificationManager.class).createNotificationChannel(c);}}
 public int onStartCommand(Intent i,int f,int id){if(i!=null&&"STOP".equals(i.getAction())){stopAlarm();return START_NOT_STICKY;}
 Intent st=new Intent(this,AlarmReceiver.class);st.setAction("com.dreamclock.app.ACTION_STOP_ALARM");PendingIntent pi=PendingIntent.getBroadcast(this,103,st,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 Notification n=new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("DREAM CLOCK").setContentText("Alarma en curso").setOngoing(true).setCategory(Notification.CATEGORY_ALARM).setVisibility(Notification.VISIBILITY_PUBLIC).addAction(android.R.drawable.ic_menu_close_clear_cancel,"APAGAR ALARMA",pi).build();
 try{startForeground(1002,n);play(i);}catch(Exception e){Log.e("DreamClockAlarm","Error audio",e);stopSelf();}return START_STICKY;}
 private void play(Intent i)throws Exception{String u=i==null?null:i.getStringExtra("audioUri");float v=.7f;try{v=Math.max(0,Math.min(1,Integer.parseInt(i.getStringExtra("volume"))/100f));}catch(Exception ignored){}
 if(u!=null&&!u.isEmpty()){player=new MediaPlayer();player.setDataSource(this,Uri.parse(u));player.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());player.setVolume(v,v);player.setLooping(true);player.prepare();player.start();return;}
 Uri uri=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);if(uri==null)uri=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);ringtone=RingtoneManager.getRingtone(this,uri);if(ringtone!=null){if(Build.VERSION.SDK_INT>=28)ringtone.setLooping(true);ringtone.play();}}
 private void stopPlayers(){if(player!=null){try{player.stop();}catch(Exception ignored){}player.release();player=null;}if(ringtone!=null){try{ringtone.stop();}catch(Exception ignored){}ringtone=null;}}
 private void stopAlarm(){stopPlayers();stopForeground(true);stopSelf();}public void onDestroy(){stopPlayers();super.onDestroy();}public IBinder onBind(Intent i){return null;}
}