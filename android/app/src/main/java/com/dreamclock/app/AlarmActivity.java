package com.dreamclock.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.WindowManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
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
    private String alarmTime = "";

    private GradientDrawable plaque(int[] colors) {
        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT, colors);
        d.setCornerRadius(22f);
        d.setStroke(3, 0xffffd18a);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextColor(color);
        v.setTextSize(size);
        v.setGravity(Gravity.CENTER);
        if (bold) v.setTypeface(null, android.graphics.Typeface.BOLD);
        v.setShadowLayer(5, 0, 2, 0xff241306);
        return v;
    }

    private String reminderDecoration(String value) {
        String s = value == null ? "" : value.toLowerCase(Locale.ROOT);
        if (s.contains("pesc") || s.contains("pesca") || s.contains("pez"))
            return "🐟       🎣       🐟";
        if (s.contains("escuel") || s.contains("coleg") || s.contains("clase") || s.contains("estudi"))
            return "🎒       📚       ✏️";
        if (s.contains("trabaj") || s.contains("oficina"))
            return "💼       🧰       📋";
        if (s.contains("futbol") || s.contains("fútbol") || s.contains("entren") || s.contains("deport"))
            return "⚽       🏆       👟";
        if (s.contains("medic") || s.contains("doctor") || s.contains("turno"))
            return "🩺       📅       💊";
        if (s.contains("viaj") || s.contains("salir") || s.contains("viaje"))
            return "🧳       🚗       🗺️";
        return "⭐       🌙       ✨";
    }

    private String reminderIcon(String value) {
        String s = value == null ? "" : value.toLowerCase(Locale.ROOT);
        if (s.contains("pesc") || s.contains("pez")) return "🎣";
        if (s.contains("escuel") || s.contains("coleg") || s.contains("clase") || s.contains("estudi")) return "🎒";
        if (s.contains("trabaj") || s.contains("oficina")) return "💼";
        if (s.contains("futbol") || s.contains("fútbol") || s.contains("entren") || s.contains("deport")) return "⚽";
        if (s.contains("medic") || s.contains("doctor") || s.contains("turno")) return "🩺";
        if (s.contains("viaj") || s.contains("viaje")) return "🧳";
        return "📝";
    }

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
            | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);

        if ("com.dreamclock.app.CLOSE_ALARM".equals(getIntent().getAction())) {
            finish();
            return;
        }

        reminder = getIntent().getStringExtra("reminder");
        if (reminder == null) reminder = "";
        speakReminder = getIntent().getBooleanExtra("speakReminder", true);
        reminderVolume = Math.max(0, Math.min(100,
            getIntent().getIntExtra("reminderVolume", 80))) / 100f;
        alarmTime = getIntent().getStringExtra("alarmTime");
        if (alarmTime == null || !alarmTime.matches("(?:[01]\\d|2[0-3]):[0-5]\\d")) {
            alarmTime = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
        }

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xff101d35);

        String galleryImagePath = getIntent().getStringExtra("galleryImagePath");
        if (galleryImagePath != null && !galleryImagePath.isEmpty()) {
            Bitmap image = BitmapFactory.decodeFile(galleryImagePath);
            if (image != null) {
                ImageView background = new ImageView(this);
                background.setImageBitmap(image);
                background.setScaleType(ImageView.ScaleType.CENTER_CROP);
                root.addView(background, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));
            }
        } else {
            android.graphics.drawable.GradientDrawable sky =
                new android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0xff07152e, 0xff183b59, 0xff6d482d, 0xff142d26});
            root.setBackground(sky);
        }

        android.view.View shade = new android.view.View(this);
        shade.setBackgroundColor(0x66000000);
        root.addView(shade, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(22, 26, 22, 28);

        TextView topDecoration = text(reminderDecoration(reminder), 27,
            Color.WHITE, true);
        topDecoration.setPadding(0, 2, 0, 10);
        content.addView(topDecoration, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView title = text("⏰  DREAM CLOCK  ⏰", 25, 0xfffff0d6, true);
        title.setPadding(12, 16, 12, 16);
        title.setBackground(plaque(new int[]{0xff633719, 0xffbd7b37, 0xff74401d}));
        content.addView(title, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        clockView = text(alarmTime, 76, Color.WHITE, true);
        clockView.setPadding(0, 18, 0, 0);
        content.addView(clockView, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView wake = text("¡ES HORA DE DESPERTAR!", 23, 0xfffff4df, true);
        wake.setPadding(0, 0, 0, 12);
        content.addView(wake);

        String petValue = getIntent().getStringExtra("pet");
        String accessory = getIntent().getStringExtra("accessory");
        if (petValue == null || petValue.trim().isEmpty()) petValue = "🐕";
        TextView pet = text(petValue + (accessory == null || accessory.isEmpty() ? "" : "  " + accessory),
            62, Color.WHITE, false);
        pet.setPadding(0, 4, 0, 8);
        content.addView(pet);

        if (!reminder.trim().isEmpty()) {
            TextView reminderTitle = text("📝  RECORDATORIO", 19, 0xffffe8b8, true);
            reminderTitle.setPadding(10, 12, 10, 4);
            reminderTitle.setBackground(plaque(new int[]{0xff75401e, 0xffb87532, 0xff75401e}));
            content.addView(reminderTitle, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            TextView reminderView = text(reminderIcon(reminder) + "  " + reminder, 25,
                Color.WHITE, true);
            reminderView.setPadding(12, 12, 12, 16);
            reminderView.setBackground(plaque(new int[]{0xff633719, 0xffa9652e, 0xff633719}));
            LinearLayout.LayoutParams reminderParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            reminderParams.setMargins(0, 0, 0, 18);
            content.addView(reminderView, reminderParams);
        }

        Button stop = new Button(this);
        stop.setText("⏰  APAGAR ALARMA");
        stop.setTextSize(22);
        stop.setTextColor(Color.WHITE);
        stop.setAllCaps(false);
        stop.setPadding(18, 18, 18, 18);
        stop.setBackground(plaque(new int[]{0xff6b351b, 0xffc07a36, 0xff6b351b}));
        stop.setOnClickListener(v -> {
            Intent stopIntent = new Intent(this, AlarmStopReceiver.class);
            stopIntent.putExtra("alarmId", getIntent().getIntExtra("alarmId", -1));
            sendBroadcast(stopIntent);
            finish();
        });
        LinearLayout.LayoutParams stopParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        stopParams.setMargins(0, 12, 0, 10);
        content.addView(stop, stopParams);

        TextView footer = text("DREAM CLOCK  •  DULCES SUEÑOS", 12, 0xffffe8d0, true);
        footer.setPadding(0, 10, 0, 0);
        content.addView(footer);

        scroll.addView(content);
        root.addView(scroll, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);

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
        clockHandler.removeCallbacksAndMessages(null);
        clockView = null;
        if (textToSpeech != null) {
            try {
                textToSpeech.stop();
                textToSpeech.shutdown();
            } catch (Exception ignored) {}
            textToSpeech = null;
        }
        super.onDestroy();
    }
}