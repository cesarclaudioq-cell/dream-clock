package com.dreamclock.app;

import android.app.AlarmManager;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/** Stops the current ringing session and schedules the same alarm ten minutes later. */
public class AlarmSnoozeReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        Context c = context.getApplicationContext();
        int id = intent == null ? -1 : intent.getIntExtra("alarmId", -1);
        if (id < 0 || AlarmStore.get(c, id) == null) return;

        c.stopService(new Intent(c, AlarmSoundService.class));
        NotificationManager nm = (NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.cancel(16000 + id);
            nm.cancel(716);
            nm.cancel(713);
        }

        Intent ring = new Intent(c, AlarmReceiver.class);
        ring.putExtra("alarmId", id);
        ring.putExtra("snooze", true);
        PendingIntent pending = PendingIntent.getBroadcast(c, 20000 + id, ring,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager manager = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        if (manager == null) return;
        long triggerAt = System.currentTimeMillis() + 10L * 60L * 1000L;
        try {
            if (Build.VERSION.SDK_INT >= 23) manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending);
            else manager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pending);
            AlarmDiagnostics.add(c, "SNOOZE_SET id=" + id + " delay=10min");
        } catch (SecurityException e) {
            AlarmDiagnostics.add(c, "SNOOZE_FAILED exact_alarm_permission id=" + id);
        }

        Intent close = new Intent(c, AlarmActivity.class);
        close.setAction("com.dreamclock.app.CLOSE_ALARM");
        close.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        c.startActivity(close);
    }
}