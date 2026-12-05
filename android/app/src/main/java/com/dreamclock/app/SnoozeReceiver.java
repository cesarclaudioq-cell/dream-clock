package com.dreamclock.app;

import android.app.AlarmManager;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/** Native one-time snooze; it does not alter the saved alarm schedule. */
public class SnoozeReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        Context c = context.getApplicationContext();
        int id = intent == null ? -1 : intent.getIntExtra("alarmId", -1);
        int minutes = intent == null ? 5 : intent.getIntExtra("minutes", 5);
        if (id < 0) return;
        if (minutes != 5 && minutes != 10 && minutes != 15) minutes = 5;

        AlarmManager manager = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        if (manager == null) return;
        if (Build.VERSION.SDK_INT >= 31 && !manager.canScheduleExactAlarms()) {
            AlarmDiagnostics.add(c, "SNOOZE_FAILED: falta permiso de alarmas exactas id=" + id);
            return;
        }

        Intent alarm = new Intent(c, AlarmReceiver.class);
        alarm.putExtra("alarmId", id);
        alarm.putExtra("isSnooze", true);
        PendingIntent pending = PendingIntent.getBroadcast(c, 30000 + id, alarm,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        long triggerAt = System.currentTimeMillis() + minutes * 60L * 1000L;
        manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending);
        AlarmDiagnostics.add(c, "SNOOZE_SCHEDULED id=" + id + " minutes=" + minutes);

        c.stopService(new Intent(c, AlarmSoundService.class));
        NotificationManager nm = (NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.cancel(16000 + id);
        Intent close = new Intent(c, AlarmActivity.class);
        close.setAction("com.dreamclock.app.CLOSE_ALARM");
        close.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        c.startActivity(close);
    }
}
