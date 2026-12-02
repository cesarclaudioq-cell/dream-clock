package com.dreamclock.app;

import android.app.Activity;
import android.app.AlarmManager;
import java.util.Calendar;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.ValueCallback;

public class MainActivity extends Activity {

    private static MainActivity currentActivity;
    private WebView webView;
    private boolean activityVisible = false;
    private boolean permissionPromptShown = false;
    private ValueCallback<Uri[]> filePathCallback;
    private volatile Uri selectedAudioUri;
    private static Context appContext;
    private static final int FILE_CHOOSER_REQUEST = 4001;

    private static final String CHANNEL_ID = "dream_clock_alarm_v5";
    private static final int NOTIFICATION_ID = 1001;
    private static final int ALARM_REQUEST_CODE = 501;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        currentActivity = this;
        appContext = getApplicationContext();
        String savedAudio = getSharedPreferences("dream_clock_audio", MODE_PRIVATE).getString("audioUri", null);
        if (savedAudio != null) selectedAudioUri = Uri.parse(savedAudio);

        createAlarmChannel();

        webView = new WebView(this);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);

        webView.addJavascriptInterface(
            new AlarmBridge(),
            "DreamClockAndroid"
        );

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                // Esperar a que la pantalla esté cargada y visible antes de
                // iniciar el flujo de permisos de Android.
                view.postDelayed(() -> showNotificationPermissionPrompt(), 600);
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, WebChromeClient.FileChooserParams params) {
                if (filePathCallback != null) filePathCallback.onReceiveValue(null);
                filePathCallback = callback;
                Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                picker.addCategory(Intent.CATEGORY_OPENABLE);
                picker.setType("audio/*");
                picker.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                try {
                    startActivityForResult(picker, FILE_CHOOSER_REQUEST);
                    return true;
                } catch (Exception error) {
                    filePathCallback = null;
                    callback.onReceiveValue(null);
                    return false;
                }
            }
        });

        setContentView(webView);

        // Cargar la versión incluida dentro de la APK para que funcione
        // sin Internet y use el puente nativo de esta misma compilación.
        webView.loadUrl("file:///android_asset/index.html");

        // Los permisos se solicitan después de cargar la pantalla y mediante
        // una acción explícita del usuario para evitar que Android descarte el diálogo.
    }

    @Override
    protected void onResume() {
        super.onResume();
        activityVisible = true;
    }

    @Override
    protected void onPause() {
        activityVisible = false;
        super.onPause();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != FILE_CHOOSER_REQUEST || filePathCallback == null) return;
        Uri chosen = (resultCode == RESULT_OK && data != null) ? data.getData() : null;
        if (chosen != null) {
            try {
                getContentResolver().takePersistableUriPermission(chosen, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                selectedAudioUri = chosen;
                getSharedPreferences("dream_clock_audio", MODE_PRIVATE).edit().putString("audioUri", chosen.toString()).apply();
            } catch (Exception ignored) { selectedAudioUri = chosen; }
        }
        filePathCallback.onReceiveValue(chosen == null ? null : new Uri[]{chosen});
        filePathCallback = null;
    }

    private void showNotificationPermissionPrompt() {
        if (permissionPromptShown || isFinishing()) return;
        permissionPromptShown = true;

        if (Build.VERSION.SDK_INT < 33 ||
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            checkFullScreenPermission();
            return;
        }

        new AlertDialog.Builder(this)
            .setTitle("Activar alarmas de DREAM CLOCK")
            .setMessage("Para mostrar el botón APAGAR ALARMA cuando el teléfono esté bloqueado, Android necesita que autorices las notificaciones. Tocá CONTINUAR y después PERMITIR en la ventana del sistema.")
            .setCancelable(false)
            .setPositiveButton("CONTINUAR", (dialog, which) -> {
                requestPermissions(
                    new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                    200
                );
            })
            .setNegativeButton("Ahora no", (dialog, which) -> {
                permissionPromptShown = false;
            })
            .show();
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode,
        String[] permissions,
        int[] grantResults
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        );

        if (requestCode == 200) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                checkFullScreenPermission();
            } else {
                new AlertDialog.Builder(this)
                    .setTitle("Falta habilitar notificaciones")
                    .setMessage("Sin este permiso, Android puede ocultar la notificación y el control APAGAR ALARMA cuando el teléfono está bloqueado.")
                    .setPositiveButton("Abrir ajustes", (dialog, which) -> {
                        Intent settings = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                        settings.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
                        startActivity(settings);
                    })
                    .setNegativeButton("Ahora no", null)
                    .show();
            }
        }
    }

    private void checkFullScreenPermission() {

        if (Build.VERSION.SDK_INT >= 34) {

            NotificationManager manager =
                getSystemService(NotificationManager.class);

            if (manager != null &&
                !manager.canUseFullScreenIntent()) {

                new AlertDialog.Builder(this)
                    .setTitle("DREAM CLOCK")
                    .setMessage(
                        "Android está bloqueando la pantalla completa de DREAM CLOCK. " +
                        "Activá el permiso \"Permitir pantalla completa\" para que aparezcan la mascota y el botón APAGAR ALARMA cuando el teléfono esté bloqueado."
                    )
                    .setPositiveButton(
                        "Configurar",
                        (dialog, which) -> {

                            Intent intent = new Intent(
                                Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                                Uri.parse("package:" + getPackageName())
                            );

                            startActivity(intent);
                        }
                    )
                    .setNegativeButton("Después", null)
                    .show();
            }
        }
    }

    private void createAlarmChannel() {

        if (Build.VERSION.SDK_INT >= 26) {

            NotificationChannel channel =
                new NotificationChannel(
                    CHANNEL_ID,
                    "Alarmas DREAM CLOCK",
                    NotificationManager.IMPORTANCE_HIGH
                );

            channel.setDescription(
                "Pantalla completa y controles de las alarmas DREAM CLOCK"
            );

            channel.setLockscreenVisibility(
                Notification.VISIBILITY_PUBLIC
            );

            channel.enableVibration(true);
            channel.setSound(null, null);

            NotificationManager manager =
                getSystemService(NotificationManager.class);

            manager.createNotificationChannel(channel);
        }
    }

    private boolean scheduleNativeAlarm(String time, String pet, String accessory, int volume) {
        try {
            // La falta de permiso de notificaciones NO debe impedir programar
            // ni reproducir el sonido de la alarma. Android controla por separado
            // si puede mostrar la notificación o la pantalla completa.
            String[] parts = time.split(":");
            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);
            Calendar when = Calendar.getInstance();
            when.set(Calendar.HOUR_OF_DAY, hour);
            when.set(Calendar.MINUTE, minute);
            when.set(Calendar.SECOND, 0);
            when.set(Calendar.MILLISECOND, 0);
            if (when.getTimeInMillis() <= System.currentTimeMillis()) {
                when.add(Calendar.DAY_OF_YEAR, 1);
            }

            Intent intent = new Intent(this, AlarmReceiver.class);
            intent.putExtra("pet", pet);
            intent.putExtra("accessory", accessory);
            String audioUri = selectedAudioUri == null ? "" : selectedAudioUri.toString();
            intent.putExtra("audioUri", audioUri);
            intent.putExtra("volume", Math.max(0, Math.min(100, volume)));
            getSharedPreferences("dream_clock_audio", MODE_PRIVATE).edit().putString("audioUri", audioUri).apply();
            PendingIntent alarmPendingIntent = PendingIntent.getBroadcast(
                this, ALARM_REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (alarmManager == null) return false;
            if (Build.VERSION.SDK_INT >= 31 && !alarmManager.canScheduleExactAlarms()) {
                runOnUiThread(() -> new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Permitir alarmas exactas")
                    .setMessage("Android necesita este permiso para que DREAM CLOCK active la alarma a la hora elegida, incluso con la pantalla bloqueada.")
                    .setPositiveButton("CONFIGURAR", (dialog, which) -> {
                        Intent settingsIntent = new Intent(
                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            Uri.parse("package:" + getPackageName())
                        );
                        startActivity(settingsIntent);
                    })
                    .setNegativeButton("Cancelar", null)
                    .show());
                return false;
            }
            Intent showIntent = new Intent(this, MainActivity.class);
            PendingIntent showPendingIntent = PendingIntent.getActivity(
                this, 502, showIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            AlarmManager.AlarmClockInfo info = new AlarmManager.AlarmClockInfo(
                when.getTimeInMillis(), showPendingIntent
            );
            alarmManager.setAlarmClock(info, alarmPendingIntent);
            android.util.Log.i("DreamClockAlarm", "Alarma nativa programada para " + when.getTime());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void cancelNativeAlarm() {
        stopNativeAlarm(getApplicationContext());
    }

    private static void stopNativeAlarm(Context context) {
        if (context == null) return;
        context.stopService(new Intent(context, AlarmSoundService.class));
        Intent intent = new Intent(context, AlarmReceiver.class);
        PendingIntent pending = PendingIntent.getBroadcast(
            context, ALARM_REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        AlarmManager manager = (AlarmManager) context.getSystemService(ALARM_SERVICE);
        if (manager != null) manager.cancel(pending);
        pending.cancel();
        NotificationManager notifications = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notifications != null) notifications.cancel(NOTIFICATION_ID);
    }

    private void showAlarmNotification(String pet, String accessory) {

        NotificationManager manager =
            getSystemService(NotificationManager.class);

        Intent alarmIntent =
            new Intent(this, AlarmActivity.class);

        alarmIntent.setFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK |
            Intent.FLAG_ACTIVITY_CLEAR_TOP |
            Intent.FLAG_ACTIVITY_SINGLE_TOP
        );
        alarmIntent.putExtra("pet", pet);
        alarmIntent.putExtra("accessory", accessory);

        PendingIntent pendingIntent =
            PendingIntent.getActivity(
                this,
                101,
                alarmIntent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                PendingIntent.FLAG_IMMUTABLE
            );

        Notification.Builder builder;

        if (Build.VERSION.SDK_INT >= 26) {
            builder = new Notification.Builder(this, CHANNEL_ID);
        } else {
            builder = new Notification.Builder(this);
            builder.setPriority(Notification.PRIORITY_MAX);
        }

        Intent stopIntent = new Intent(this, AlarmReceiver.class);
        stopIntent.setAction("com.dreamclock.app.ACTION_STOP_ALARM");
        PendingIntent stopPendingIntent = PendingIntent.getBroadcast(
            this, 102, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        builder
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("DREAM CLOCK")
            .setContentText("¡Es hora de despertar!")
            .setCategory(Notification.CATEGORY_ALARM)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(pendingIntent)
            .setFullScreenIntent(pendingIntent, true)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel,
                "APAGAR ALARMA", stopPendingIntent);

        manager.notify(NOTIFICATION_ID, builder.build());

        // La notificación de pantalla completa abre AlarmActivity cuando
        // el teléfono está bloqueado. Si la app está visible, la abrimos también.
        if (activityVisible) {
            startActivity(alarmIntent);
        }
    }

    private void cancelAlarmNotification() {

        NotificationManager manager =
            getSystemService(NotificationManager.class);

        manager.cancel(NOTIFICATION_ID);
    }

    public static void stopAlarmFromNative() {
        stopNativeAlarm(appContext);
        AlarmActivity.stopAlarmSound();
        MainActivity activity = currentActivity;
        if (activity == null) return;
        activity.runOnUiThread(() -> {

            if (activity.webView != null) {

                activity.webView.evaluateJavascript(
                    "if(typeof stopDreamAlarm === 'function'){" +
                    "stopDreamAlarm();" +
                    "}",
                    null
                );
            }

            activity.cancelAlarmNotification();
        });
    }

    private class AlarmBridge {

        @JavascriptInterface
        public boolean scheduleAlarm(String time, String pet, String accessory, int volume) {
            return scheduleNativeAlarm(time, pet, accessory, volume);
        }

        @JavascriptInterface
        public void clearSelectedAudio() {
            runOnUiThread(() -> {
                selectedAudioUri = null;
                getSharedPreferences("dream_clock_audio", MODE_PRIVATE).edit().remove("audioUri").apply();
            });
        }

        @JavascriptInterface
        public void cancelScheduledAlarm() {
            runOnUiThread(() -> cancelNativeAlarm());
        }

        @JavascriptInterface
        public void alarmStarted(String pet, String accessory) {

            final String selectedPet = (pet == null || pet.isEmpty()) ? "🐕" : pet;
            final String selectedAccessory = (accessory == null) ? "" : accessory;
            runOnUiThread(() -> showAlarmNotification(selectedPet, selectedAccessory));
        }

        @JavascriptInterface
        public void alarmStopped() {
            runOnUiThread(() -> cancelNativeAlarm());
        }
    }

    @Override
    protected void onDestroy() {

        if (filePathCallback != null) {
            filePathCallback.onReceiveValue(null);
            filePathCallback = null;
        }
        if (currentActivity == this) currentActivity = null;
        super.onDestroy();
    }
}
