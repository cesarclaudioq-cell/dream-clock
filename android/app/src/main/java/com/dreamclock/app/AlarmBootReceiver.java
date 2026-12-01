package com.dreamclock.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

public class AlarmBootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        if (!Intent.ACTION_BOOT_COMPLETED.equals(action)
            && !Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)
            && !Intent.ACTION_TIME_CHANGED.equals(action)
            && !Intent.ACTION_TIMEZONE_CHANGED.equals(action)) return;

        android.content.SharedPreferences prefs = context.getSharedPreferences("dream_clock", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("alarm_enabled", false)) return;

        long at = prefs.getLong(MainActivity.ALARM_AT, 0L);
        if (at <= 0L) return;
        if (at <= System.currentTimeMillis()) {
            java.util.Calendar c = java.util.Calendar.getInstance();
            c.setTimeInMillis(at);
            c.add(java.util.Calendar.DAY_OF_YEAR, 1);
            at = c.getTimeInMillis();
            prefs.edit().putLong(MainActivity.ALARM_AT, at).apply();
        }

        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am == null || (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms())) {
                prefs.edit().putString("alarm_debug", "No se pudo restaurar la alarma: falta permiso de alarmas exactas.").apply();
                return;
            }
            Intent alarm = new Intent(context, AlarmReceiver.class);
            alarm.putExtra("pet", prefs.getString(MainActivity.ALARM_PET, "🐕"));
            alarm.putExtra("accessory", prefs.getString(MainActivity.ALARM_ACCESSORY, ""));
            alarm.putExtra("volume", prefs.getString(MainActivity.ALARM_VOLUME, "80"));
            alarm.putExtra("tone", prefs.getString(MainActivity.ALARM_TONE, ""));
            String audio = prefs.getString("selected_audio_uri", null);
            if (audio != null) alarm.putExtra("audioUri", audio);
            PendingIntent pi = PendingIntent.getBroadcast(context, 711, alarm,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            PendingIntent show = PendingIntent.getActivity(context, 712,
                new Intent(context, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(at, show), pi);
            prefs.edit().putString("alarm_debug", "Alarma restaurada después de reiniciar el teléfono.").apply();
            Log.i("DREAMCLOCK", "Restored alarm for " + at);
        } catch (Exception e) {
            String msg = "Error restaurando alarma: " + e.getClass().getSimpleName() + ": " + e.getMessage();
            prefs.edit().putString("alarm_debug", msg).apply();
            Log.e("DREAMCLOCK", msg, e);
        }
    }
}
