package com.dreamclock.app;

import android.app.*;
import android.content.*;
import android.os.Build;
import android.util.Log;

public class AlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        android.content.SharedPreferences prefs = context.getSharedPreferences("dream_clock", Context.MODE_PRIVATE);
        try {
            int daysMask = prefs.getInt("alarm_days_mask", 0);
            boolean nextRepeatScheduled = false;
            String repeatScheduleError = null;
            if (daysMask != 0) {
                // Un fallo al preparar la próxima repetición nunca debe impedir que suene la alarma actual.
                try {
                    nextRepeatScheduled = AlarmScheduler.scheduleNext(context, System.currentTimeMillis() + 1000);
                } catch (Exception scheduleError) {
                    repeatScheduleError = scheduleError.getClass().getSimpleName() + ": " + scheduleError.getMessage();
                    prefs.edit().putString("alarm_debug",
                        "La alarma sonó, pero falló la programación de la próxima repetición: " + repeatScheduleError)
                        .apply();
                    Log.e("DREAMCLOCK", "No se pudo programar la próxima repetición", scheduleError);
                }
                if (!nextRepeatScheduled && repeatScheduleError == null) {
                    prefs.edit().putString("alarm_debug",
                        "La alarma sonó, pero no se pudo programar la próxima repetición. Revisá el permiso de alarmas exactas.")
                        .apply();
                }
            } else {
                // Una alarma sin días seleccionados es de una sola vez.
                // Desactivarla evita que vuelva a programarse tras reiniciar el teléfono.
                prefs.edit().putBoolean("alarm_enabled", false)
                    .remove(MainActivity.ALARM_AT)
                    .putString("alarm_debug", "Alarma única recibida; iniciando servicio de sonido...")
                    .apply();
            }

            if (daysMask != 0 && nextRepeatScheduled) {
                prefs.edit().putString("alarm_debug", "Alarma repetitiva recibida; próxima fecha programada. Iniciando sonido...")
                    .apply();
            }

            Intent service = new Intent(context, AlarmSoundService.class);
            if (intent != null) service.putExtras(intent);
            if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(service);
            else context.startService(service);

            Intent screen = new Intent(context, AlarmActivity.class);
            if (intent != null) screen.putExtras(intent);
            screen.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent full = PendingIntent.getActivity(context, 714, screen,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, "dream_alarm")
                : new Notification.Builder(context).setPriority(Notification.PRIORITY_MAX);
            b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("DREAM CLOCK").setContentText("¡Es hora de despertar!")
                .setCategory(Notification.CATEGORY_ALARM).setVisibility(Notification.VISIBILITY_PUBLIC)
                .setOngoing(true).setFullScreenIntent(full, true).setContentIntent(full);
            Intent stop = new Intent(context, AlarmStopReceiver.class);
            PendingIntent stopPi = PendingIntent.getBroadcast(context, 715, stop,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            b.addAction(android.R.drawable.ic_menu_close_clear_cancel, "APAGAR ALARMA", stopPi);
            ((NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE)).notify(713, b.build());
        } catch (Exception e) {
            String msg = "Error al recibir alarma: " + e.getClass().getSimpleName() + ": " + e.getMessage();
            prefs.edit().putString("alarm_debug", msg).apply();
            Log.e("DREAMCLOCK", msg, e);
        }
    }
}