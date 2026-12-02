package com.dreamclock.app;
import android.app.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.content.*;
public class AlarmActivity extends Activity {
 @Override protected void onCreate(Bundle b) {
  super.onCreate(b);
  if (Build.VERSION.SDK_INT >= 27) { setShowWhenLocked(true); setTurnScreenOn(true); }
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
  if ("com.dreamclock.app.CLOSE_ALARM".equals(getIntent().getAction())) { AlarmDiagnostics.add(this,"ALARM_ACTIVITY_CLOSE_ACTION"); finish(); return; }
  LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setGravity(Gravity.CENTER); l.setPadding(32,32,32,32); l.setBackgroundColor(0xff101d35);
  TextView title=new TextView(this); title.setText("DREAM CLOCK"); title.setTextColor(0xff91e9d0); title.setTextSize(30); title.setGravity(Gravity.CENTER);
  TextView pet=new TextView(this); String p=getIntent().getStringExtra("pet"), a=getIntent().getStringExtra("accessory"); pet.setText((p==null?"🐕":p)+" "+(a==null?"":a)); pet.setTextSize(72); pet.setGravity(Gravity.CENTER);
  TextView msg=new TextView(this); msg.setText("¡ES HORA DE DESPERTAR!"); msg.setTextColor(-1); msg.setTextSize(24); msg.setGravity(Gravity.CENTER);
  Button stop=new Button(this); stop.setText("APAGAR ALARMA"); stop.setOnClickListener(v -> { AlarmDiagnostics.add(this,"ALARM_ACTIVITY_STOP_BUTTON_CLICKED alarmId="+getIntent().getIntExtra("alarmId",-1)); stopService(new Intent(this,AlarmSoundService.class)); if (getSharedPreferences("dream_clock", MODE_PRIVATE).getInt("alarm_days_mask", 0) == 0) getSharedPreferences("dream_clock", MODE_PRIVATE).edit().putBoolean("alarm_enabled", false).remove(MainActivity.ALARM_AT).apply(); NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE); int alarmId=getIntent().getIntExtra("alarmId",-1); if(nm!=null&&alarmId>=0)nm.cancel(16000+alarmId); if(nm!=null){nm.cancel(15998);nm.cancel(713);nm.cancel(716);} finish(); });
  l.addView(title); l.addView(pet); l.addView(msg); l.addView(stop); setContentView(l);
 }
}
