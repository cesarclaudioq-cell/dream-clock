package com.dreamclock.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;

public class AlarmSoundService extends Service {
    private static final String TAG = "DreamClockAlarm";
    private static final String CHANNEL_ID = "dream_clock_sound_service_v5";
    private static final int SERVICE_NOTIFICATION_ID = 1002;

    private MediaPlayer player;
    private int volume = 50;
    private boolean defaultToneAttempted = false;

    @Override
    public void onCreate() {
        super.onCreate();
        createServiceChannel();
        Log.i(TAG, "ALARM_SOUND_SERVICE_CREATED");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String audioUri = intent == null ? null : intent.getStringExtra("audioUri");
        if (intent != null) volume = intent.getIntExtra("volume", 50);
        if (audioUri == null || audioUri.trim().isEmpty()) {
            audioUri = getSharedPreferences("dream_clock_audio", MODE_PRIVATE)
                .getString("audioUri", "");
        }
        volume = Math.max(0, Math.min(100, volume));
        defaultToneAttempted = false;

        Intent stopIntent = new Intent(this, AlarmReceiver.class);
        stopIntent.setAction("com.dreamclock.app.ACTION_STOP_ALARM");
        PendingIntent stopPending = PendingIntent.getBroadcast(
            this, 103, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, CHANNEL_ID)
            : new Notification.Builder(this).setPriority(Notification.PRIORITY_LOW);

        Notification notification = builder
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("DREAM CLOCK")
            .setContentText("Alarma en curso")
            .setCategory(Notification.CATEGORY_ALARM)
            .setOngoing(true)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "APAGAR ALARMA", stopPending)
            .build();

        try {
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(SERVICE_NOTIFICATION_ID, notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
            } else {
                startForeground(SERVICE_NOTIFICATION_ID, notification);
            }
            Log.i(TAG, "ALARM_FOREGROUND_ACTIVE startId=" + startId);
            startPlayback(audioUri);
        } catch (Exception e) {
            Log.e(TAG, "No se pudo iniciar el servicio de sonido", e);
            // No detener silenciosamente el servicio: conservar la notificación
            // de primer plano permite que el usuario vea el estado y pueda apagarlo.
        }
        return START_STICKY;
    }

    private void createServiceChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "Sonido de alarma DREAM CLOCK",
                NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Mantiene activo el sonido de la alarma");
            channel.setSound(null, null);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    private AudioAttributes alarmAttributes() {
        return new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build();
    }

    private void startPlayback(String selectedUri) {
        releasePlayer();

        if (selectedUri != null && !selectedUri.trim().isEmpty()) {
            try {
                Uri uri = Uri.parse(selectedUri);
                player = new MediaPlayer();
                player.setAudioAttributes(alarmAttributes());
                player.setWakeMode(getApplicationContext(), PowerManager.PARTIAL_WAKE_LOCK);
                player.setDataSource(getApplicationContext(), uri);
                configureAndPrepare(player, true);
                Log.i(TAG, "ALARM_SELECTED_AUDIO_PREPARING " + uri);
                return;
            } catch (Exception e) {
                Log.e(TAG, "No se pudo abrir el audio elegido; se probará el tono del teléfono", e);
                releasePlayer();
            }
        }
        startDefaultTone();
    }

    private void startDefaultTone() {
        if (defaultToneAttempted) {
            Log.e(TAG, "DEFAULT_ALARM_TONE_ALREADY_ATTEMPTED");
            return;
        }
        defaultToneAttempted = true;
        releasePlayer();
        try {
            Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (uri == null) uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            if (uri == null) throw new IllegalStateException("No hay tono de alarma predeterminado");

            player = new MediaPlayer();
            player.setAudioAttributes(alarmAttributes());
            player.setWakeMode(getApplicationContext(), PowerManager.PARTIAL_WAKE_LOCK);
            player.setDataSource(getApplicationContext(), uri);
            configureAndPrepare(player, false);
            Log.i(TAG, "ALARM_DEFAULT_TONE_PREPARING " + uri);
        } catch (Exception e) {
            Log.e(TAG, "No se pudo iniciar el tono predeterminado", e);
            releasePlayer();
            // El servicio permanece en primer plano; no se destruye por un fallo
            // de audio, y el usuario conserva el control APAGAR ALARMA.
        }
    }

    private void configureAndPrepare(MediaPlayer target, boolean fallbackOnError) {
        target.setLooping(true);
        float level = volume / 100f;
        target.setVolume(level, level);
        target.setOnPreparedListener(mp -> {
            try {
                mp.start();
                Log.i(TAG, "ALARM_AUDIO_PLAYING looping=true volume=" + volume);
            } catch (Exception e) {
                Log.e(TAG, "No se pudo comenzar la reproducción", e);
                if (fallbackOnError) startDefaultTone();
            }
        });
        target.setOnErrorListener((mp, what, extra) -> {
            Log.e(TAG, "ALARM_MEDIAPLAYER_ERROR what=" + what + " extra=" + extra);
            if (fallbackOnError) {
                startDefaultTone();
            } else {
                Log.e(TAG, "Falló también el tono predeterminado; servicio queda activo para permitir apagar");
            }
            return true;
        });
        target.prepareAsync();
    }

    private void releasePlayer() {
        MediaPlayer old = player;
        player = null;
        if (old != null) {
            try { old.setOnPreparedListener(null); } catch (Exception ignored) { }
            try { old.setOnErrorListener(null); } catch (Exception ignored) { }
            try { old.stop(); } catch (Exception ignored) { }
            try { old.reset(); } catch (Exception ignored) { }
            try { old.release(); } catch (Exception ignored) { }
        }
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        Log.i(TAG, "ALARM_SERVICE_TASK_REMOVED_KEEP_RUNNING");
        super.onTaskRemoved(rootIntent);
    }

    @Override
    public void onDestroy() {
        Log.i(TAG, "ALARM_SOUND_SERVICE_DESTROYING");
        releasePlayer();
        stopForeground(true);
        super.onDestroy();
        Log.i(TAG, "ALARM_SOUND_SERVICE_DESTROYED");
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
