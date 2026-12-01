package com.dreamclock.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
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
        try {
            if (AlarmScheduler.scheduleNext(context, System.currentTimeMillis())) {
                prefs.edit().putString("alarm_debug", "Alarma restaurada después del reinicio o cambio de hora.").apply();
            } else {
                prefs.edit().putString("alarm_debug", "No se pudo restaurar la alarma: revisá el permiso de alarmas exactas.").apply();
            }
        } catch (Exception e) {
            String msg = "Error restaurando alarma: " + e.getClass().getSimpleName() + ": " + e.getMessage();
            prefs.edit().putString("alarm_debug", msg).apply();
            Log.e("DREAMCLOCK", msg, e);
        }
    }
}
