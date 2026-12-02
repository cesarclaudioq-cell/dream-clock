package com.dreamclock.app;

import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.util.Log;
import java.io.*;

public class AlarmSoundService extends Service {
    private int lastAlarmId = -1;
    private static final String TAG = "DREAMCLOCK";
    private static final String PREFS = "dream_clock";
    private MediaPlayer player;
    private Ringtone fallbackRingtone;
    private PowerManager.WakeLock audioWakeLock;
    private AudioManager audioManager;
    private AudioFocusRequest focusRequest;

    private void status(String value) {
        AlarmDiagnostics.add(this, value);
        Log.i(TAG, value);
    }

    @Override public void onCreate() {
        super.onCreate();
        AlarmDiagnostics.add(this, "SERVICE_ON_CREATE");
        try {
            PowerManager pm = (PowerManager)getSystemService(POWER_SERVICE);
            if (pm != null) {
                audioWakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "DREAMCLOCK:AlarmAudio");
                audioWakeLock.acquire(4 * 60 * 60 * 1000L);
            }
            audioManager = (AudioManager)getSystemService(AUDIO_SERVICE);
        } catch (Exception e) {
            Log.e(TAG, "No se pudo preparar el bloqueo de CPU/audio", e);
        }
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        lastAlarmId = intent == null ? -1 : intent.getIntExtra("alarmId", -1);
        AlarmDiagnostics.add(this, "SERVICE_ON_START alarmId=" + lastAlarmId + " startId=" + startId);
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
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "APAGAR ALARMA", stopPending)
                .build();

            // Android requires the foreground notification immediately after service start.
            startForeground(716, notification);
            AlarmDiagnostics.add(this, "FOREGROUND_STARTED");
            status("SERVICIO DE AUDIO ACTIVO. Preparando reproducción...");
            requestAlarmAudioFocus();
            play(intent);
        } catch (Exception e) {
            status("ERROR iniciando servicio de alarma: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            Log.e(TAG, "No se pudo iniciar el servicio de alarma", e);
            AlarmDiagnostics.add(this, "SERVICE_STOPSELF_START_EXCEPTION alarmId=" + lastAlarmId);
            stopSelf();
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
                int focusResult = audioManager.requestAudioFocus(focusRequest);
                AlarmDiagnostics.add(this, "AUDIO_FOCUS_RESULT=" + focusResult);
            } else {
                audioManager.requestAudioFocus(null, AudioManager.STREAM_ALARM, AudioManager.AUDIOFOCUS_GAIN);
            }
        } catch (Exception e) {
            Log.w(TAG, "No se pudo solicitar foco de audio; se intentará reproducir igualmente", e);
        }
    }

    private void play(Intent intent) {
        stopPlayers();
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
                    AlarmDiagnostics.add(AlarmSoundService.this, "MEDIAPLAYER_STARTED");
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
            fallbackRingtone.play();
            AlarmDiagnostics.add(this, "SYSTEM_RINGTONE_STARTED");
            status("TONO DEL SISTEMA ACTIVO: DREAM CLOCK está sonando.");
        } catch (Exception e) {
            status("FALLO DE AUDIO: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            Log.e(TAG, "Falló también el tono del sistema", e);
            AlarmDiagnostics.add(this, "SERVICE_STOPSELF_FALLBACK_FAILURE alarmId=" + lastAlarmId);
            stopSelf();
        }
    }

    private void stopPlayers() {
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
        // Swiping DREAM CLOCK out of Recents must not stop an active alarm service.
        AlarmDiagnostics.add(this, "SERVICE_ON_TASK_REMOVED alarmId=" + lastAlarmId);
        super.onTaskRemoved(rootIntent);
    }

    @Override public void onDestroy() {
        AlarmDiagnostics.add(this, "SERVICE_ON_DESTROY_BEGIN alarmId=" + lastAlarmId);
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
        status("Servicio de alarma detenido. alarmId=" + lastAlarmId);
        AlarmDiagnostics.add(this, "SERVICE_ON_DESTROY");
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}