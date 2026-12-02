package com.dreamclock.app;

import android.app.Activity;
import android.content.Intent;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.app.NotificationManager;
import android.os.Build;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class AlarmActivity extends Activity {

    private static Ringtone alarmRingtone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        }

        getWindow().addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        );
        getWindow().setStatusBarColor(Color.rgb(16, 29, 53));
        getWindow().setNavigationBarColor(Color.rgb(16, 29, 53));

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(30, 40, 30, 40);
        layout.setBackgroundColor(Color.rgb(16, 29, 53));

        TextView title = new TextView(this);
        title.setText("DREAM CLOCK");
        title.setTextSize(32);
        title.setTextColor(Color.rgb(145, 233, 208));
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        String selectedPet = getIntent().getStringExtra("pet");
        String selectedAccessory = getIntent().getStringExtra("accessory");
        if (selectedPet == null || selectedPet.isEmpty()) selectedPet = "🐕";
        if (selectedAccessory == null) selectedAccessory = "";

        TextView pet = new TextView(this);
        pet.setText(selectedPet + (selectedAccessory.isEmpty() ? "" : " " + selectedAccessory));
        pet.setTextSize(76);
        pet.setGravity(Gravity.CENTER);
        pet.setPadding(0, 20, 0, 20);

        TextView message = new TextView(this);
        message.setText("¡ES HORA DE DESPERTAR!");
        message.setTextSize(27);
        message.setTextColor(Color.WHITE);
        message.setTypeface(null, Typeface.BOLD);
        message.setGravity(Gravity.CENTER);
        message.setPadding(0, 50, 0, 50);

        Button stopButton = new Button(this);
        stopButton.setText("APAGAR ALARMA");
        stopButton.setTextSize(20);
        stopButton.setTextColor(Color.rgb(16, 43, 56));
        stopButton.setTypeface(null, Typeface.BOLD);
        stopButton.setAllCaps(false);

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.rgb(113, 217, 184));
        background.setCornerRadius(50);
        stopButton.setBackground(background);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );

        params.setMargins(0, 50, 0, 0);
        stopButton.setPadding(20, 25, 20, 25);

        stopButton.setOnClickListener(view -> {
            // MainActivity envía una única orden al AlarmReceiver; no detener
            // el servicio directamente desde la Activity para evitar dobles paradas.
            MainActivity.stopAlarmFromNative();
            finish();
        });

        layout.addView(title);
        layout.addView(pet);
        layout.addView(message);
        layout.addView(stopButton, params);

        setContentView(layout);
        // El sonido lo mantiene AlarmSoundService, iniciado directamente por AlarmReceiver.
    }

    private void startAlarmSound() {
        try {
            if (alarmRingtone != null && alarmRingtone.isPlaying()) return;
            Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (uri == null) uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            alarmRingtone = RingtoneManager.getRingtone(this, uri);
            if (Build.VERSION.SDK_INT >= 28) alarmRingtone.setLooping(true);
            if (alarmRingtone != null) alarmRingtone.play();
        } catch (Exception ignored) { }
    }

    public static void stopAlarmSound() {
        try {
            if (alarmRingtone != null) {
                alarmRingtone.stop();
                alarmRingtone = null;
            }
        } catch (Exception ignored) { }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
