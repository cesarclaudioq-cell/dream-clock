package com.dreamclock.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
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

    @Override
    public void onCreate() {
        super.onCreate();
        createServiceChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String audioUri = intent == null ? null : intent.getStringExtra("audioUri");
        if (intent != null) volume = intent.getIntExtra("volume", 50);
        if (audioUri == null) {
            audioUri = getSharedPreferences("dream_clock_audio", MODE_PRIVATE)
                .getString("audioUri", "");
        }
        volume = Math.max(0, Math.min(100, volume));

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
            startForeground(SERVICE_NOTIFICATION_ID, notification);
            startPlayback(audioUri);
        } catch (Exception e) {
            Log.e(TAG, "No se pudo iniciar el servicio de sonido", e);
            stopSelf(startId);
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

    private void startPlayback(String selectedUri) {
        releasePlayer();
        Uri soundUri = null;
        if (selectedUri != null && !selectedUri.trim().isEmpty()) {
            try {
                soundUri = Uri.parse(selectedUri);
                player = new MediaPlayer();
                player.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build());
                player.setWakeMode(getApplicationContext(), PowerManager.PARTIAL_WAKE_LOCK);
                player.setDataSource(getApplicationContext(), soundUri);
                preparePlayer();
                Log.i(TAG, "Reproduciendo audio seleccionado por el usuario");
                return;
            } catch (Exception e) {
                Log.e(TAG, "No se pudo abrir el audio elegido; se usará el tono de alarma del teléfono", e);
                releasePlayer();
            }
        }

        try {
            soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (soundUri == null) soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            if (soundUri == null) throw new IllegalStateException("No hay tono de alarma predeterminado");
            player = new MediaPlayer();
            player.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build());
            player.setWakeMode(getApplicationContext(), PowerManager.PARTIAL_WAKE_LOCK);
            player.setDataSource(getApplicationContext(), soundUri);
            preparePlayer();
            Log.i(TAG, "Reproduciendo tono de alarma predeterminado de Android");
        } catch (Exception e) {
            Log.e(TAG, "No se pudo iniciar la reproducción de audio", e);
            releasePlayer();
            stopSelf();
        }
    }

    private void preparePlayer() {
        player.setLooping(true);
        float level = volume / 100f;
        player.setVolume(level, level);
        player.setOnPreparedListener(MediaPlayer::start);
        player.setOnErrorListener((mp, what, extra) -> {
            Log.e(TAG, "MediaPlayer error what=" + what + " extra=" + extra);
            stopSelf();
            return true;
        });
        player.prepareAsync();
    }

    private void releasePlayer() {
        if (player != null) {
            try {
                if (player.isPlaying()) player.stop();
            } catch (Exception ignored) { }
            try { player.reset(); } catch (Exception ignored) { }
            try { player.release(); } catch (Exception ignored) { }
            player = null;
        }
    }

    @Override
    public void onDestroy() {
        releasePlayer();
        stopForeground(true);
        super.onDestroy();
        Log.i(TAG, "Servicio de audio de alarma destruido");
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
