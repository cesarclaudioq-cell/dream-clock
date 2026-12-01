package com.dreamclock.app;

import android.app.*;
import android.content.*;
import android.content.res.AssetFileDescriptor;
import android.media.*;
import android.net.Uri;
import android.os.*;
import java.io.File;
import java.io.InputStream;
import java.io.FileOutputStream;

public class AlarmSoundService extends Service {
    private MediaPlayer player;
    @Override public int onStartCommand(Intent intent, int flags, int id) {
        Notification n = new Notification.Builder(this, "dream_audio")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("DREAM CLOCK").setContentText("Alarma en curso")
            .setCategory(Notification.CATEGORY_ALARM).setOngoing(true).build();
        startForeground(716, n);
        play(intent);
        return START_STICKY;
    }
    private void play(Intent i) {
        stopPlayer();
        try {
            player = new MediaPlayer();
            String uri = i.getStringExtra("audioUri");
            if (uri != null && !uri.isEmpty()) {
                player.setDataSource(this, Uri.parse(uri));
            } else {
                String tone = i.getStringExtra("tone");
                if (tone == null || tone.contains("/") || tone.contains("..")) throw new IllegalArgumentException("Invalid asset name");
                File cached = new File(getCacheDir(), "dream_alarm_" + tone.hashCode() + ".mp3");
                try (InputStream in = getAssets().open(tone); FileOutputStream out = new FileOutputStream(cached)) {
                    byte[] buffer = new byte[8192];
                    int count;
                    while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
                }
                player.setDataSource(cached.getAbsolutePath());
            }
            float volume = 0.5f;
            try { volume = Math.max(0f, Math.min(1f, Integer.parseInt(i.getStringExtra("volume")) / 100f)); } catch (Exception ignored) {}
            player.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            player.setVolume(volume, volume);
            player.setLooping(true);
            player.setWakeMode(getApplicationContext(), PowerManager.PARTIAL_WAKE_LOCK);
            player.setOnPreparedListener(MediaPlayer::start);
            player.setOnErrorListener((mp, what, extra) -> { stopSelf(); return true; });
            player.prepareAsync();
        } catch (Exception e) { stopPlayer(); stopSelf(); }
    }
    private void stopPlayer() {
        if (player != null) { try { player.stop(); } catch (Exception ignored) {} player.release(); player = null; }
    }
    @Override public void onDestroy() { stopPlayer(); stopForeground(true); super.onDestroy(); }
    @Override public IBinder onBind(Intent i) { return null; }
}
