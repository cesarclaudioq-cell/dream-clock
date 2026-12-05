package com.dreamclock.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/** Programa una repetición única sin alterar la alarma original guardada. */
public class SnoozeReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        Context c = context.getApplicationContext();
        int id = intent == null ? -1 : intent.getIntExtra("alarmId", -1);
        int minutes = intent == null ? 10 : intent.getIntExtra("minutes", 10);
        if (id < 0 || (minutes != 5 && minutes != 10 && minutes != 15)) {
            AlarmDiagnostics.add(c, "SNOOZE_REJECTED id=" + id + " minutes=" + minutes);
            return;
        }

        try {
            AlarmManager manager = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
            if (manager == null || (Build.VERSION.SDK_INT >= 31 && !manager.canScheduleExactAlarms())) {
                AlarmDiagnostics.add(c, "SNOOZE_FAILED exact_alarm_permission id=" + id);
                return;
            }

            long triggerAt = System.currentTimeMillis() + minutes * 60L * 1000L;
            Intent alarm = new Intent(c, AlarmReceiver.class);
            alarm.putExtra("alarmId", id);
            alarm.putExtra("snooze", true);
            PendingIntent fire = PendingIntent.getBroadcast(c, 20000 + id, alarm,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            PendingIntent show = PendingIntent.getActivity(c, 22000 + id,
                new Intent(c, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            manager.setAlarmClock(new AlarmManager.AlarmClockInfo(triggerAt, show), fire);

            c.stopService(new Intent(c, AlarmSoundService.class));
            android.app.NotificationManager notifications =
                (android.app.NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (notifications != null) {
                notifications.cancel(16000 + id);
                notifications.cancel(716);
            }
            AlarmDiagnostics.add(c, "SNOOZE_SCHEDULED id=" + id + " minutes=" + minutes
                + " at=" + triggerAt);
            android.content.SharedPreferences prefs = c.getSharedPreferences("dream_clock", Context.MODE_PRIVATE);
            prefs.edit().putString("alarm_debug", "Alarma pospuesta " + minutes
                + " minutos.").apply();
        } catch (Exception e) {
            AlarmDiagnostics.add(c, "SNOOZE_EXCEPTION id=" + id + " "
                + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
