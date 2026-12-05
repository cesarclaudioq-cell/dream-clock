package com.dreamclock.app;

import android.app.AlarmManager;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class SnoozeReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        Context c = context.getApplicationContext();
        int id = intent == null ? -1 : intent.getIntExtra("alarmId", -1);
        int minutes = intent == null ? 10 : intent.getIntExtra("minutes", 10);
        if (id < 0 || (minutes != 5 && minutes != 10 && minutes != 15)) {
            AlarmDiagnostics.add(c, "SNOOZE_REJECTED invalid id/minutes");
            return;
        }
        if (AlarmStore.get(c, id) == null) {
            AlarmDiagnostics.add(c, "SNOOZE_REJECTED alarm_missing id=" + id);
            return;
        }

        AlarmManager manager = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        if (manager == null || (Build.VERSION.SDK_INT >= 31 && !manager.canScheduleExactAlarms())) {
            AlarmDiagnostics.add(c, "SNOOZE_FAILED exact_alarm_permission_missing id=" + id);
            return;
        }

        long triggerAt = System.currentTimeMillis() + minutes * 60L * 1000L;
        Intent alarm = new Intent(c, AlarmReceiver.class);
        alarm.putExtra("alarmId", id);
        alarm.putExtra("snooze", true);
        PendingIntent pending = PendingIntent.getBroadcast(c, 20000 + id, alarm,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        PendingIntent show = PendingIntent.getActivity(c, 12000 + id,
            new Intent(c, MainActivity.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        manager.setAlarmClock(new AlarmManager.AlarmClockInfo(triggerAt, show), pending);

        c.stopService(new Intent(c, AlarmSoundService.class));
        NotificationManager notifications =
            (NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notifications != null) {
            notifications.cancel(16000 + id);
            notifications.cancel(716);
        }
        AlarmDiagnostics.add(c, "SNOOZE_SCHEDULED id=" + id + " minutes=" + minutes
            + " original_alarm_unchanged=true");
    }
}