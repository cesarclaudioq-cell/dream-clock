package com.dreamclock.app;

import android.app.*;
import android.content.*;
import android.os.Build;
import android.os.PowerManager;
import android.util.Log;
import org.json.JSONObject;

/**
 * Receives exact AlarmManager alarms. Keep this receiver small and start the
 * foreground audio service before doing any optional notification/UI work.
 */
public class AlarmReceiver extends BroadcastReceiver {
    private static final String TAG = "DREAMCLOCK";
    private static final String PREFS = "dream_clock";

    @Override public void onReceive(Context context, Intent intent) {
        Context c = context.getApplicationContext();
        android.content.SharedPreferences prefs = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int id = intent == null ? -1 : intent.getIntExtra("alarmId", -1);
        AlarmDiagnostics.add(c, "RECEIVER_ENTERED id=" + id);
        PowerManager.WakeLock wakeLock = null;

        try {
            prefs.edit().putString("alarm_debug",
                "ANDROID RECIBIÓ la alarma. ID=" + id + ". Iniciando sonido...").commit();

            JSONObject alarm = AlarmStore.get(c, id);
            boolean snoozeDelivery = intent != null && intent.getBooleanExtra("snooze", false);
            if (alarm == null || (!snoozeDelivery && !alarm.optBoolean("enabled", false))) {
                AlarmDiagnostics.add(c, "RECEIVER_STOP: alarma inexistente o desactivada. id=" + id);
                prefs.edit().putString("alarm_debug",
                    "La alarma llegó a Android, pero no se encontró activa en DREAM CLOCK. ID=" + id).commit();
                return;
            }

            // Keep the CPU awake while Android starts the foreground audio service.
            PowerManager pm = (PowerManager)c.getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "DREAMCLOCK:AlarmStart");
                wakeLock.acquire(15000L);
            }

            // Reconstruct service extras from persistent storage so the alarm does
            // not depend on transient WebView state or the Activity still existing.
            Intent service = new Intent(c, AlarmSoundService.class);
            service.putExtra("alarmId", id);
            service.putExtra("pet", alarm.optString("pet", "🐕"));
            service.putExtra("accessory", alarm.optString("accessory", ""));
            service.putExtra("volume", alarm.optString("volume", "70"));
            service.putExtra("tone", alarm.optString("tone", ""));
            if (alarm.has("audioUri")) service.putExtra("audioUri", alarm.optString("audioUri"));

            if (Build.VERSION.SDK_INT >= 26) {
                c.startForegroundService(service);
                AlarmDiagnostics.add(c, "FOREGROUND_SERVICE_START_REQUESTED id=" + id);
            } else {
                c.startService(service);
                AlarmDiagnostics.add(c, "SERVICE_START_REQUESTED_LEGACY id=" + id);
            }
            prefs.edit().putString("alarm_debug",
                "Android recibió la alarma " + alarm.optString("time") +
                " e inició el servicio de sonido.").commit();
            AlarmDiagnostics.add(c, "RECEIVER_STARTED_SERVICE id=" + id + " hora=" + alarm.optString("time"));

            // Schedule the next occurrence only after the current alarm has been
            // handed to the audio service. One-shot alarms are disabled here.
            int mask = alarm.optInt("daysMask", 0);
            if (mask == 0) {
                AlarmStore.setEnabled(c, id, false);
            } else if (!AlarmScheduler.scheduleNext(c, id, System.currentTimeMillis() + 1000L)) {
                prefs.edit().putString("alarm_debug",
                    "La alarma sonó; no se pudo calcular la próxima repetición.").apply();
            }

            try {
                Intent screen = new Intent(c, AlarmActivity.class);
                screen.putExtra("alarmId", id);
                screen.putExtra("pet", alarm.optString("pet", "🐕"));
                screen.putExtra("accessory", alarm.optString("accessory", ""));
                screen.putExtra("reminder", alarm.optString("reminder", ""));
                screen.putExtra("alarmTime", alarm.optString("time", ""));
                screen.putExtra("speakReminder", alarm.optBoolean("speakReminder", true));
                screen.putExtra("reminderVolume", alarm.optInt("reminderVolume", 80));
                String videoPath = alarm.optString("galleryVideoPath",
                    intent == null ? "" : intent.getStringExtra("galleryVideoPath"));
                if (videoPath == null || videoPath.isEmpty()) {
                    videoPath = prefs.getString("selected_gallery_video_path", "");
                }
                if (videoPath != null && videoPath.startsWith("asset:")) {
                    String assetName = videoPath.substring("asset:".length());
                    if ("dreamclock-free-1.mp4".equals(assetName) || "dreamclock-free-2.mp4".equals(assetName)) {
                        java.io.File bundledDir = new java.io.File(c.getFilesDir(), "dream-gallery");
                        videoPath = new java.io.File(bundledDir, assetName).getAbsolutePath();
                    } else {
                        videoPath = "";
                    }
                }
                java.io.File selectedVideo = videoPath == null ? null : new java.io.File(videoPath);
                if (selectedVideo == null || !selectedVideo.isFile() || selectedVideo.length() <= 0) videoPath = "";
                AlarmDiagnostics.add(c, "ALARM_SCREEN_VIDEO id=" + id + " path=" + videoPath);
                Log.i("DREAMCLOCK_VIDEO", "Pantalla alarma id=" + id + " video=" + videoPath);
                screen.putExtra("galleryImagePath", alarm.optString("galleryImagePath", ""));
                screen.putExtra("galleryVideoPath", videoPath);
                screen.putExtra("showEffects", alarm.optBoolean("showEffects", false));
                screen.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

                PendingIntent fullScreen = PendingIntent.getActivity(
                    c, 14000 + id, screen,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

                Intent stop = new Intent(c, AlarmStopReceiver.class);
                stop.putExtra("alarmId", id);
                PendingIntent stopPi = PendingIntent.getBroadcast(
                    c, 15000 + id, stop,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

                Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(c, "dream_alarm")
                    : new Notification.Builder(c).setPriority(Notification.PRIORITY_MAX);

                Notification notification = builder
                    .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                    .setContentTitle("DREAM CLOCK")
                    .setContentText("¡Es hora de despertar! " + alarm.optString("time"))
                    .setCategory(Notification.CATEGORY_ALARM)
                    .setVisibility(Notification.VISIBILITY_PUBLIC)
                    .setOngoing(true)
                    .setAutoCancel(false)
                    .setFullScreenIntent(fullScreen, true)
                    .setContentIntent(fullScreen)
                    .addAction(android.R.drawable.ic_media_pause,
                        "APLAZAR 10 MIN", PendingIntent.getBroadcast(c, 17000 + id,
                            new Intent(c, AlarmSnoozeReceiver.class).putExtra("alarmId", id),
                            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE))
                    .addAction(android.R.drawable.ic_menu_close_clear_cancel,
                        "APAGAR ALARMA", stopPi)
                    .build();

                NotificationManager nm =
                    (NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm != null) nm.notify(16000 + id, notification);
            } catch (Exception notificationError) {
                Log.e(TAG, "No se pudo mostrar la pantalla/notificación de alarma", notificationError);
                prefs.edit().putString("alarm_debug",
                    "El sonido fue iniciado, pero falló la notificación: " +
                    notificationError.getClass().getSimpleName()).apply();
            }
        } catch (Exception e) {
            AlarmDiagnostics.add(c, "RECEIVER_EXCEPTION id=" + id + " " + e.getClass().getSimpleName() + ": " + e.getMessage());
            String message = "ERROR al ejecutar alarma ID=" + id + ": " +
                e.getClass().getSimpleName() + ": " + e.getMessage();
            prefs.edit().putString("alarm_debug", message).commit();
            Log.e(TAG, message, e);
        } finally {
            if (wakeLock != null && wakeLock.isHeld()) {
                try { wakeLock.release(); } catch (Exception ignored) {}
            }
        }
    }
}