package com.dreamclock.app;

import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.content.pm.ServiceInfo;
import android.util.Log;
import java.io.*;

public class AlarmSoundService extends Service {
    private static final String TAG = "DREAMCLOCK";
    private static final String PREFS = "dream_clock";
    private MediaPlayer player;
    private Ringtone fallbackRingtone;
    private PowerManager.WakeLock audioWakeLock;
    private AudioManager audioManager;
    private AudioFocusRequest focusRequest;
    // A single foreground service owns the looping alarm audio. Repeated AlarmManager
    // deliveries must not reset the MediaPlayer that is already ringing.
    private boolean audioStartingOrActive = false;

    private void status(String value) {
        AlarmDiagnostics.add(this, value);
        Log.i(TAG, value);
    }

    @Override public void onCreate() {
        super.onCreate();
        try {
            PowerManager pm = (PowerManager)getSystemService(POWER_SERVICE);
            if (pm != null) {
                audioWakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "DREAMCLOCK:AlarmAudio");
                audioWakeLock.setReferenceCounted(false);
                audioWakeLock.acquire(4 * 60 * 60 * 1000L);
                AlarmDiagnostics.add(this, "AUDIO_WAKELOCK_ACQUIRED held=" + audioWakeLock.isHeld());
            }
            audioManager = (AudioManager)getSystemService(AUDIO_SERVICE);
        } catch (Exception e) {
            Log.e(TAG, "No se pudo preparar el bloqueo de CPU/audio", e);
        }
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            Intent stopIntent = new Intent(this, AlarmStopReceiver.class);
            stopIntent.putExtra("alarmId", intent == null ? -1 : intent.getIntExtra("alarmId", -1));
            PendingIntent stopPending = PendingIntent.getBroadcast(this, 715, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, "dream_audio")
                : new Notification.Builder(this).setPriority(Notification.PRIORITY_LOW);
            Notification notification = builder
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("DREAM CLOCK")
                .setContentText("Alarma en curso")
                .setCategory(Notification.CATEGORY_ALARM)
                .setOngoing(true)
                .addAction(android.R.drawable.ic_media_pause, "APLAZAR 10 MIN",
                    PendingIntent.getBroadcast(this, 17000 + (intent == null ? -1 : intent.getIntExtra("alarmId", -1)),
                        new Intent(this, AlarmSnoozeReceiver.class).putExtra("alarmId", intent == null ? -1 : intent.getIntExtra("alarmId", -1)),
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE))
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "APAGAR ALARMA", stopPending)
                .build();

            // Android requires the foreground notification immediately after service start.
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(716, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
            } else {
                startForeground(716, notification);
            }
            AlarmDiagnostics.add(this, "FOREGROUND_STARTED type=mediaPlayback");
            if (audioStartingOrActive || (player != null && safeIsPlaying(player)) || (fallbackRingtone != null && fallbackRingtone.isPlaying())) {
                // A later alarm delivery must not reset the player or request audio focus again.
                AlarmDiagnostics.add(this, "ALARM_DELIVERY_JOINED_EXISTING_AUDIO id=" + (intent == null ? -1 : intent.getIntExtra("alarmId", -1)) + " audio_kept=true");
            } else {
                status("SERVICIO DE AUDIO ACTIVO. Preparando reproducción...");
                requestAlarmAudioFocus();
                play(intent);
            }
        } catch (Exception e) {
            status("ERROR iniciando servicio de alarma: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            Log.e(TAG, "No se pudo iniciar el servicio de alarma", e);
            // Keep the foreground service available so a transient delivery error
            // cannot prevent a later exact alarm from starting.
            try {
                startForeground(716, new Notification.Builder(this, "dream_audio")
                    .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                    .setContentTitle("DREAM CLOCK")
                    .setContentText("Preparando alarma")
                    .setOngoing(true)
                    .build());
                requestAlarmAudioFocus();
                playSystemAlarm(0.8f);
            } catch (Exception fallbackError) {
                status("SERVICE_RECOVERY_FAILED: " + fallbackError.getClass().getSimpleName() + ": " + fallbackError.getMessage());
            }
        }
        return START_STICKY;
    }

    private void requestAlarmAudioFocus() {
        try {
            if (audioManager == null) return;
            AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build();
            if (Build.VERSION.SDK_INT >= 26) {
                focusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(attributes)
                    .setAcceptsDelayedFocusGain(false)
                    .setWillPauseWhenDucked(false)
                    .build();
                int focus = audioManager.requestAudioFocus(focusRequest);
                AlarmDiagnostics.add(this, "AUDIO_FOCUS_RESULT=" + focus);
            } else {
                int focus = audioManager.requestAudioFocus(null, AudioManager.STREAM_ALARM, AudioManager.AUDIOFOCUS_GAIN);
                AlarmDiagnostics.add(this, "AUDIO_FOCUS_RESULT=" + focus);
            }
        } catch (Exception e) {
            Log.w(TAG, "No se pudo solicitar foco de audio; se intentará reproducir igualmente", e);
        }
    }

    private boolean safeIsPlaying(MediaPlayer mp) {
        try { return mp.isPlaying(); } catch (Exception ignored) { return false; }
    }

    private void play(Intent intent) {
        stopPlayers();
        audioStartingOrActive = true;
        String sourceError = "";
        try {
            String uri = intent == null ? null : intent.getStringExtra("audioUri");
            if (uri != null && !uri.trim().isEmpty()) {
                player = new MediaPlayer();
                player.setDataSource(this, Uri.parse(uri));
            } else {
                String tone = intent == null ? null : intent.getStringExtra("tone");
                if (tone == null || tone.trim().isEmpty() || tone.contains("/") || tone.contains("..")) {
                    throw new IllegalArgumentException("No hay un archivo MP3 interno válido seleccionado");
                }
                File cached = new File(getCacheDir(), "dream_alarm_" + tone.hashCode() + ".mp3");
                try (InputStream input = getAssets().open(tone);
                     FileOutputStream output = new FileOutputStream(cached)) {
                    byte[] buffer = new byte[8192];
                    int count;
                    while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                }
                player = new MediaPlayer();
                player.setDataSource(cached.getAbsolutePath());
            }

            int percent = 70;
            try { percent = Integer.parseInt(intent.getStringExtra("volume")); } catch (Exception ignored) {}
            final float volume = Math.max(0, Math.min(100, percent)) / 100f;

            player.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build());
            player.setVolume(volume, volume);
            player.setLooping(true);
            player.setWakeMode(getApplicationContext(), PowerManager.PARTIAL_WAKE_LOCK);
            player.setOnPreparedListener(mp -> {
                try {
                    mp.start();
                    AlarmDiagnostics.add(AlarmSoundService.this, "MEDIAPLAYER_STARTED isPlaying=" + mp.isPlaying() + " wakeLock=" + (audioWakeLock != null && audioWakeLock.isHeld()));
                    status("SONIDO OK: audio DREAM CLOCK reproduciéndose en segundo plano.");
                } catch (Exception e) {
                    status("No se pudo iniciar el MP3: " + e.getMessage() + ". Usando tono del teléfono.");
                    playSystemAlarm(volume);
                }
            });
            player.setOnErrorListener((mp, what, extra) -> {
                status("Error MP3 (" + what + "/" + extra + "). Usando tono de alarma Android.");
                playSystemAlarm(volume);
                return true;
            });
            player.prepareAsync();
            return;
        } catch (Exception e) {
            sourceError = e.getClass().getSimpleName() + ": " + e.getMessage();
            Log.e(TAG, "No se pudo abrir el audio seleccionado", e);
        }
        status("Audio personalizado no disponible (" + sourceError + "). Activando tono del sistema.");
        playSystemAlarm(0.8f);
    }

    private void playSystemAlarm(float volume) {
        try {
            stopPlayers();
            Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (uri == null) uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            if (uri == null) throw new IllegalStateException("Android no tiene un tono de alarma predeterminado");
            fallbackRingtone = RingtoneManager.getRingtone(this, uri);
            if (fallbackRingtone == null) throw new IllegalStateException("No se pudo cargar el tono de alarma del sistema");
            if (Build.VERSION.SDK_INT >= 21) {
                fallbackRingtone.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build());
            }
            if (Build.VERSION.SDK_INT >= 28) fallbackRingtone.setLooping(true);
            fallbackRingtone.setVolume(Math.max(0f, Math.min(1f, volume)));
            audioStartingOrActive = true;
            fallbackRingtone.play();
            status("TONO DEL SISTEMA ACTIVO: DREAM CLOCK está sonando.");
        } catch (Exception e) {
            status("FALLO DE AUDIO: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            Log.e(TAG, "Falló también el tono del sistema", e);
            stopSelf();
        }
    }

    private void stopPlayers() {
        audioStartingOrActive = false;
        if (player != null) {
            try { if (player.isPlaying()) player.stop(); } catch (Exception ignored) {}
            try { player.reset(); } catch (Exception ignored) {}
            player.release();
            player = null;
        }
        if (fallbackRingtone != null) {
            try { fallbackRingtone.stop(); } catch (Exception ignored) {}
            fallbackRingtone = null;
        }
    }

    @Override public void onTaskRemoved(Intent rootIntent) {
        AlarmDiagnostics.add(this, "SERVICE_TASK_REMOVED: app retirada de recientes; servicio continúa");
        super.onTaskRemoved(rootIntent);
    }

    @Override public void onDestroy() {
        AlarmDiagnostics.add(this, "SERVICE_DESTROYED wakeLockHeld=" + (audioWakeLock != null && audioWakeLock.isHeld()));
        stopPlayers();
        if (audioManager != null) {
            try {
                if (Build.VERSION.SDK_INT >= 26 && focusRequest != null) audioManager.abandonAudioFocusRequest(focusRequest);
                else audioManager.abandonAudioFocus(null);
            } catch (Exception ignored) {}
        }
        if (audioWakeLock != null && audioWakeLock.isHeld()) {
            try { audioWakeLock.release(); } catch (Exception ignored) {}
        }
        stopForeground(true);
        status("Servicio de alarma detenido.");
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}