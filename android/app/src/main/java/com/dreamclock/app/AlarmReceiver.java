package com.dreamclock.app;

import android.app.Notification;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

public class AlarmReceiver extends BroadcastReceiver {
    private static final String TAG = "DreamClockAlarm";
    private static final String CHANNEL_ID = "dream_clock_alarm_v5";
    private static final int NOTIFICATION_ID = 1001;
    private static final String ACTION_STOP = "com.dreamclock.app.ACTION_STOP_ALARM";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            Log.i(TAG, "ALARM_STOP_REQUEST_RECEIVED");
            // Detener el reproductor una sola vez desde este receptor central.
            context.stopService(new Intent(context, AlarmSoundService.class));
            AlarmActivity.stopAlarmSound();

            // Cancelar la programación nativa vigente (esta versión aún maneja
            // una alarma activa; la gestión multi-alarma requiere IDs por alarma).
            Intent scheduledIntent = new Intent(context, AlarmReceiver.class);
            PendingIntent scheduled = PendingIntent.getBroadcast(context, 501, scheduledIntent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
            AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (alarms != null && scheduled != null) alarms.cancel(scheduled);
            if (scheduled != null) scheduled.cancel();

            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.cancel(NOTIFICATION_ID);
                nm.cancel(1002);
            }
            Log.i(TAG, "ALARM_STOP_COMPLETED");
            return;
        }

        // Iniciar el sonido nativo inmediatamente; no depender de que Android abra la pantalla.
        Intent soundService = new Intent(context, AlarmSoundService.class);
        String audioUri = intent.getStringExtra("audioUri");
        soundService.putExtra("audioUri", audioUri == null ? "" : audioUri);
        soundService.putExtra("volume", intent.getIntExtra("volume", 50));
        if (Build.VERSION.SDK_INT >= 26) {
            context.startForegroundService(soundService);
        } else {
            context.startService(soundService);
        }

        String pet = intent.getStringExtra("pet");
        String accessory = intent.getStringExtra("accessory");

        Intent screen = new Intent(context, AlarmActivity.class);
        screen.putExtra("pet", pet == null || pet.isEmpty() ? "🐕" : pet);
        screen.putExtra("accessory", accessory == null ? "" : accessory);
        screen.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        PendingIntent fullScreen = PendingIntent.getActivity(context, 101, screen,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent stopIntent = new Intent(context, AlarmReceiver.class);
        stopIntent.setAction(ACTION_STOP);
        PendingIntent stopPending = PendingIntent.getBroadcast(context, 102, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "Alarmas DREAM CLOCK", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Pantalla y controles de las alarmas DREAM CLOCK");
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            channel.enableVibration(true);
            // El sonido lo reproduce AlarmActivity; la notificación no debe duplicarlo.
            channel.setSound(null, null);
            manager.createNotificationChannel(channel);
        }

        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(context, CHANNEL_ID)
            : new Notification.Builder(context).setPriority(Notification.PRIORITY_MAX);

        builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("DREAM CLOCK")
            .setContentText("¡Es hora de despertar!")
            .setTicker("¡Es hora de despertar!")
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setCategory(Notification.CATEGORY_ALARM)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(fullScreen)
            .setFullScreenIntent(fullScreen, true)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "APAGAR ALARMA", stopPending);

        try {
            manager.notify(NOTIFICATION_ID, builder.build());
            Log.i(TAG, "Alarm notification posted; notificationsEnabled=" + manager.areNotificationsEnabled() +
                ", channelImportance=" + (Build.VERSION.SDK_INT >= 26 ? manager.getNotificationChannel(CHANNEL_ID).getImportance() : -1) +
                ", fullScreenAllowed=" + (Build.VERSION.SDK_INT >= 34 ? manager.canUseFullScreenIntent() : true));
        } catch (SecurityException e) {
            Log.e(TAG, "Notification permission denied; attempting direct alarm screen", e);
            // Fallback para dispositivos que bloquean la notificación de pantalla completa.
            try {
                context.startActivity(screen);
            } catch (Exception launchError) {
                Log.e(TAG, "Android blocked direct alarm screen launch", launchError);
            }
        }

        // Si Android tiene las notificaciones deshabilitadas, intentar abrir la Activity
        // de alarma directamente. En versiones recientes puede estar bloqueado por el SO.
        if (!manager.areNotificationsEnabled()) {
            try {
                context.startActivity(screen);
            } catch (Exception e) {
                Log.e(TAG, "Direct alarm screen fallback was blocked", e);
            }
        }
    }
}
