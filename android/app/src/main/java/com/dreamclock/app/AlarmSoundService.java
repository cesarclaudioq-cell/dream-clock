package com.dreamclock.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

public class AlarmSoundService extends Service {
    private static final String TAG = "DreamClockAlarm";
    private static final String CHANNEL_ID = "dream_clock_sound_service_v5";
    private static final int SERVICE_NOTIFICATION_ID = 1002;
    private Ringtone ringtone;

    @Override
    public void onCreate() {
        super.onCreate();
        createServiceChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && "STOP".equals(intent.getAction())) {
            stopAlarm();
            return START_NOT_STICKY;
        }

        Intent stopIntent = new Intent(this, AlarmReceiver.class);
        stopIntent.setAction("com.dreamclock.app.ACTION_STOP_ALARM");
        android.app.PendingIntent stopPending = android.app.PendingIntent.getBroadcast(
            this, 103, stopIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification = new Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("DREAM CLOCK")
            .setContentText("Alarma en curso")
            .setCategory(Notification.CATEGORY_ALARM)
            .setOngoing(true)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "APAGAR ALARMA", stopPending)
            .build();

        try {
            startForeground(SERVICE_NOTIFICATION_ID, notification);
            startAlarm();
        } catch (Exception e) {
            Log.e(TAG, "No se pudo iniciar el servicio de sonido", e);
            stopSelf();
        }
        return START_STICKY;
    }

    private void createServiceChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "Sonido de alarma DREAM CLOCK",
                NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Mantiene activo el sonido de la alarma");
            channel.setSound(null, null);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    private void startAlarm() {
        try {
            if (ringtone != null && ringtone.isPlaying()) return;
            Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (uri == null) uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            if (uri == null) {
                Log.e(TAG, "El dispositivo no tiene tono de alarma predeterminado");
                return;
            }
            ringtone = RingtoneManager.getRingtone(getApplicationContext(), uri);
            if (ringtone != null) {
                if (Build.VERSION.SDK_INT >= 28) ringtone.setLooping(true);
                ringtone.play();
                Log.i(TAG, "Sonido nativo iniciado desde el servicio en primer plano");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al reproducir el sonido nativo", e);
        }
    }

    private void stopAlarm() {
        try {
            if (ringtone != null) {
                ringtone.stop();
                ringtone = null;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al detener el sonido", e);
        }
        stopForeground(true);
        stopSelf();
    }

    @Override
    public void onDestroy() {
        if (ringtone != null) {
            try { ringtone.stop(); } catch (Exception ignored) { }
            ringtone = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
