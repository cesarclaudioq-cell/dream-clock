package com.dreamclock.app;

import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.util.Log;
import java.io.*;

public class AlarmSoundService extends Service {
    private MediaPlayer player;
    private Ringtone fallbackRingtone;
    private static final String PREFS = "dream_clock";
    private void status(String value) {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString("alarm_debug", value).apply();
        Log.i("DREAMCLOCK", value);
    }
    @Override public int onStartCommand(Intent intent, int flags, int id) {
        try {
            Notification.Builder notificationBuilder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, "dream_audio")
                : new Notification.Builder(this);
            Intent stopIntent = new Intent(this, AlarmStopReceiver.class);
            stopIntent.putExtra("alarmId", intent == null ? -1 : intent.getIntExtra("alarmId", -1));
            PendingIntent stopPending = PendingIntent.getBroadcast(this, 715, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Notification n = notificationBuilder
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("DREAM CLOCK").setContentText("Alarma en curso")
                .setCategory(Notification.CATEGORY_ALARM).setOngoing(true)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "APAGAR ALARMA", stopPending)
                .build();
            startForeground(716, n);
            status("Servicio de alarma iniciado; preparando audio...");
            play(intent);
        } catch (Exception e) {
            status("No se pudo iniciar servicio: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            stopSelf();
        }
        return START_NOT_STICKY;
    }
    private void play(Intent i) {
        stopPlayers();
        String sourceError = "";
        try {
            String uri = i == null ? null : i.getStringExtra("audioUri");
            if (uri != null && !uri.isEmpty()) {
                player = new MediaPlayer();
                player.setDataSource(this, Uri.parse(uri));
            } else {
                String tone = i == null ? null : i.getStringExtra("tone");
                if (tone == null || tone.contains("/") || tone.contains("..")) throw new IllegalArgumentException("Nombre de sonido inválido");
                File cached = new File(getCacheDir(), "dream_alarm_" + tone.hashCode() + ".mp3");
                try (InputStream in = getAssets().open(tone); FileOutputStream out = new FileOutputStream(cached)) {
                    byte[] buffer = new byte[8192]; int count;
                    while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
                }
                player = new MediaPlayer();
                player.setDataSource(cached.getAbsolutePath());
            }
            float volume = 0.5f;
            try { volume = Math.max(0f, Math.min(1f, Integer.parseInt(i.getStringExtra("volume")) / 100f)); } catch (Exception ignored) {}
            final float playbackVolume = volume;
            player.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            player.setVolume(volume, volume);
            player.setLooping(true);
            player.setWakeMode(getApplicationContext(), PowerManager.PARTIAL_WAKE_LOCK);
            player.setOnPreparedListener(mp -> { mp.start(); status("SONIDO OK: reproducción iniciada."); });
            player.setOnErrorListener((mp, what, extra) -> { status("MediaPlayer falló (what=" + what + ", extra=" + extra + "); probando tono Android."); playSystemAlarm(playbackVolume); return true; });
            player.prepareAsync();
            return;
        } catch (Exception e) {
            sourceError = e.getClass().getSimpleName() + ": " + e.getMessage();
            Log.e("DREAMCLOCK", "Fallo de archivo de audio", e);
        }
        status("No se pudo abrir el audio elegido (" + sourceError + "); probando tono Android.");
        playSystemAlarm(0.8f);
    }
    private void playSystemAlarm(float volume) {
        try {
            stopPlayers();
            Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (uri == null) uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            fallbackRingtone = RingtoneManager.getRingtone(this, uri);
            if (fallbackRingtone == null) throw new IllegalStateException("No hay tono de alarma configurado en Android");
            if (Build.VERSION.SDK_INT >= 28) fallbackRingtone.setLooping(true);
            fallbackRingtone.setVolume(volume);
            fallbackRingtone.play();
            status("TONO ANDROID OK: alarma sonando con tono del sistema.");
        } catch (Exception e) {
            status("FALLO DE AUDIO: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            stopSelf();
        }
    }
    private void stopPlayers() {
        if (player != null) { try { player.stop(); } catch (Exception ignored) {} player.release(); player = null; }
        if (fallbackRingtone != null) { try { fallbackRingtone.stop(); } catch (Exception ignored) {} fallbackRingtone = null; }
    }
    @Override public void onDestroy() { stopPlayers(); stopForeground(true); status("Servicio de alarma detenido."); super.onDestroy(); }
    @Override public IBinder onBind(Intent i) { return null; }
}