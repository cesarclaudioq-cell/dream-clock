package com.dreamclock.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.WindowManager;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AlarmActivity extends Activity {
    private TextToSpeech textToSpeech;
    private String reminder = "";
    private boolean speakReminder = true;
    private float reminderVolume = 0.8f;
    private final Handler clockHandler = new Handler();
    private TextView clockView;
    private final Runnable clockUpdater = new Runnable() {
        @Override public void run() {
            if (clockView != null) {
                clockView.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()));
                clockHandler.postDelayed(this, 1000);
            }
        }
    };

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 27) { setShowWhenLocked(true); setTurnScreenOn(true); }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
            | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        if ("com.dreamclock.app.CLOSE_ALARM".equals(getIntent().getAction())) { finish(); return; }

        reminder = getIntent().getStringExtra("reminder");
        if (reminder == null) reminder = "";
        speakReminder = getIntent().getBooleanExtra("speakReminder", true);
        reminderVolume = Math.max(0, Math.min(100, getIntent().getIntExtra("reminderVolume", 80))) / 100f;

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(0xff101d35);
        String galleryImagePath = getIntent().getStringExtra("galleryImagePath");
        if (galleryImagePath != null && !galleryImagePath.isEmpty()) {
            android.graphics.Bitmap image = BitmapFactory.decodeFile(galleryImagePath);
            if (image != null) {
                BitmapDrawable background = new BitmapDrawable(getResources(), image);
                background.setGravity(android.view.Gravity.FILL);
                layout.setBackground(background);
            }
        }

        TextView title = new TextView(this);
        title.setText("DREAM CLOCK");
        title.setTextColor(0xff91e9d0);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);

        clockView = new TextView(this);
        clockView.setTextColor(0xffffffff);
        clockView.setTextSize(64);
        clockView.setGravity(Gravity.CENTER);
        clockView.setShadowLayer(12, 0, 3, 0xff000000);
        clockView.setPadding(0, 8, 0, 8);
        clockUpdater.run();

        String petValue = getIntent().getStringExtra("pet");
        String accessory = getIntent().getStringExtra("accessory");
        TextView pet = new TextView(this);
        pet.setText((petValue == null ? "🐕" : petValue) + " " + (accessory == null ? "" : accessory));
        pet.setTextSize(72);
        pet.setGravity(Gravity.CENTER);
        pet.setPadding(0, 18, 0, 18);

        TextView message = new TextView(this);
        message.setText("¡ES HORA DE DESPERTAR!");
        message.setTextColor(0xffffffff);
        message.setTextSize(24);
        message.setGravity(Gravity.CENTER);
        message.setPadding(0, 18, 0, 18);

        TextView reminderView = new TextView(this);
        reminderView.setText(reminder.isEmpty() ? "" : "📝 " + reminder);
        reminderView.setTextColor(0xffb8f5df);
        reminderView.setTextSize(22);
        reminderView.setGravity(Gravity.CENTER);
        reminderView.setPadding(8, 20, 8, 20);

        Button stop = new Button(this);
        stop.setText("APAGAR ALARMA");
        stop.setTextSize(19);
        stop.setOnClickListener(v -> {
            Intent stopIntent = new Intent(this, AlarmStopReceiver.class);
            stopIntent.putExtra("alarmId", getIntent().getIntExtra("alarmId", -1));
            sendBroadcast(stopIntent);
            finish();
        });

        layout.addView(title);
        layout.addView(clockView);
        layout.addView(pet);
        layout.addView(message);
        if (!reminder.isEmpty()) layout.addView(reminderView);
        layout.addView(stop);
        setContentView(layout);

        if (speakReminder && !reminder.trim().isEmpty()) {
            textToSpeech = new TextToSpeech(getApplicationContext(), status -> {
                if (status == TextToSpeech.SUCCESS && textToSpeech != null) {
                    int language = textToSpeech.setLanguage(new Locale("es", "AR"));
                    if (language == TextToSpeech.LANG_MISSING_DATA || language == TextToSpeech.LANG_NOT_SUPPORTED) {
                        textToSpeech.setLanguage(new Locale("es"));
                    }
                    Bundle params = new Bundle();
                    params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, reminderVolume);
                    textToSpeech.speak(reminder, TextToSpeech.QUEUE_FLUSH, params, "dream-clock-reminder");
                }
            });
        }
    }

    @Override protected void onDestroy() {
        clockHandler.removeCallbacks(clockUpdater);
        clockView = null;
        if (textToSpeech != null) {
            try { textToSpeech.stop(); textToSpeech.shutdown(); } catch (Exception ignored) {}
            textToSpeech = null;
        }
        super.onDestroy();
    }
}