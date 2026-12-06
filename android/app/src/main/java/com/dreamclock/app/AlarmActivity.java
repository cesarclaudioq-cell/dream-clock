package com.dreamclock.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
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
import android.widget.Space;
import android.widget.TextView;
import android.widget.VideoView;
import android.media.MediaMetadataRetriever;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AlarmActivity extends Activity {
    private TextToSpeech textToSpeech;
    private String reminder = "";
    private boolean speakReminder = true;
    private float reminderVolume = 0.8f;
    private String alarmTime = "";
    private VideoView alarmVideo;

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
        boolean showEffects = getIntent().getBooleanExtra("showEffects", false);

        FrameLayout root = new FrameLayout(this);
        ImageView fullArtwork = null;
        String galleryImagePath = getIntent().getStringExtra("galleryImagePath");
        if (galleryImagePath != null && !galleryImagePath.isEmpty()) {
            Bitmap image = BitmapFactory.decodeFile(galleryImagePath);
            if (image != null) {
                // Mostrar una sola ilustración completa, sin duplicado ampliado
                // ni franjas desenfocadas que alteren la composición.
                root.setBackgroundColor(0xff07152e);
                fullArtwork = new ImageView(this);
                fullArtwork.setImageBitmap(image);
                fullArtwork.setScaleType(ImageView.ScaleType.FIT_CENTER);
                fullArtwork.setAdjustViewBounds(false);
                fullArtwork.setContentDescription("Ilustración completa de DREAM CLOCK");
                root.addView(fullArtwork, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));
            } else {
                root.setBackgroundColor(0xff101d35);
            }
        } else {
            android.graphics.drawable.GradientDrawable sky =
                new android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0xff07152e, 0xff183b59, 0xff6d482d, 0xff142d26});
            root.setBackground(sky);
        }

        VideoView fullVideo = null;
        String galleryVideoPath = getIntent().getStringExtra("galleryVideoPath");
        if (galleryVideoPath != null && !galleryVideoPath.isEmpty()) {
            try {
                MediaMetadataRetriever retriever = new MediaMetadataRetriever();
                retriever.setDataSource(galleryVideoPath);
                Bitmap frame = retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                retriever.release();
                if (frame != null) {
                    ImageView backdrop = new ImageView(this);
                    backdrop.setImageBitmap(frame);
                    backdrop.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    if (Build.VERSION.SDK_INT >= 31) {
                        backdrop.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(
                            26f, 26f, android.graphics.Shader.TileMode.CLAMP));
                    }
                    root.addView(backdrop, new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT));
                }
                root.setBackgroundColor(0xff07152e);
                fullVideo = new VideoView(this);
                alarmVideo = fullVideo;
                fullVideo.setVideoPath(galleryVideoPath);
                fullVideo.setOnPreparedListener(player -> {
                    player.setLooping(true);
                    player.setVolume(0f, 0f);
                    player.start();
                });
                fullVideo.setOnErrorListener((player, what, extra) -> {
                    android.util.Log.e("DREAMCLOCK", "No se pudo reproducir el video elegido: " + what + "/" + extra);
                    return true;
                });
                FrameLayout.LayoutParams videoParams = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT, Gravity.CENTER);
                root.addView(fullVideo, videoParams);
            } catch (Exception videoError) {
                android.util.Log.e("DREAMCLOCK", "No se pudo preparar el video de alarma", videoError);
                fullVideo = null;
            }
        }

        android.view.View shade = new android.view.View(this);
        shade.setBackgroundColor(0x33000000);
        root.addView(shade, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT));

        if (showEffects) {
            TextView shootingStar = text("🌠", 30, Color.WHITE, true);
            FrameLayout.LayoutParams starParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.START);
            root.addView(shootingStar, starParams);
            TranslateAnimation flight = new TranslateAnimation(
                -180, getResources().getDisplayMetrics().widthPixels + 180,
                30, getResources().getDisplayMetrics().heightPixels * 0.30f);
            flight.setDuration(4200);
            flight.setRepeatCount(Animation.INFINITE);
            flight.setRepeatMode(Animation.RESTART);
            shootingStar.startAnimation(flight);
        }

        // Encabezado arriba: no invade la ilustración ni el panel inferior.
        LinearLayout topPanel = new LinearLayout(this);
        topPanel.setOrientation(LinearLayout.VERTICAL);
        topPanel.setPadding(16, 8, 16, 0);

        TextView title = text("DREAM CLOCK", 17, 0xfffff0d6, true);
        title.setPadding(10, 3, 10, 3);
        title.setBackground(plaque(new int[]{0xaa633719, 0xaabd7b37, 0xaa74401d}));
        topPanel.addView(title, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView clock = text(alarmTime, 42, Color.WHITE, true);
        clock.setPadding(0, 0, 0, 0);
        topPanel.addView(clock, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        root.addView(topPanel, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP));

        // La mascota es opcional. Si se eligió "Ninguna", la ilustración queda limpia.
        String petValue = getIntent().getStringExtra("pet");
        String accessory = getIntent().getStringExtra("accessory");
        if (petValue != null && !petValue.trim().isEmpty()
                && !"ninguno".equalsIgnoreCase(petValue.trim())) {
            String petText = petValue + (accessory == null || accessory.isEmpty() ? "" : "  " + accessory);
            TextView pet = text(petText, 42, Color.WHITE, false);
            FrameLayout.LayoutParams petParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER);
            petParams.bottomMargin = (int)(105 * getResources().getDisplayMetrics().density);
            root.addView(pet, petParams);
        }

        // Panel inferior fijo: mensaje, recordatorio y botón siempre quedan abajo.
        LinearLayout bottomPanel = new LinearLayout(this);
        bottomPanel.setOrientation(LinearLayout.VERTICAL);
        bottomPanel.setGravity(Gravity.CENTER_HORIZONTAL);
        bottomPanel.setPadding(12, 7, 12, 7);
        GradientDrawable panelBg = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0xd910243a, 0xf2071421});
        panelBg.setCornerRadius(24f);
        panelBg.setStroke(2, 0x99ffe0a5);
        bottomPanel.setBackground(panelBg);
        bottomPanel.setElevation(12f);

        if (showEffects) {
            TextView effects = text("✨  ⭐  ✦  🌙  ✦  ⭐  ✨", 20, Color.WHITE, true);
            effects.setPadding(0, 0, 0, 2);
            bottomPanel.addView(effects);
        }

        TextView wake = text("¡ES HORA DE DESPERTAR!", 18, 0xfffff4df, true);
        wake.setPadding(0, 1, 0, 4);
        bottomPanel.addView(wake, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        if (!reminder.trim().isEmpty()) {
            TextView reminderView = text("📝  " + reminderIcon(reminder) + "  " + reminder,
                16, Color.WHITE, true);
            reminderView.setPadding(8, 5, 8, 5);
            reminderView.setBackground(plaque(new int[]{0xaa633719, 0xaab87532, 0xaa633719}));
            LinearLayout.LayoutParams reminderParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            reminderParams.setMargins(0, 0, 0, 4);
            bottomPanel.addView(reminderView, reminderParams);
        }

        Button stop = new Button(this);
        stop.setText("⏰  APAGAR ALARMA");
        stop.setTextSize(18);
        stop.setTextColor(Color.WHITE);
        stop.setAllCaps(false);
        stop.setPadding(14, 7, 14, 7);
        stop.setBackground(plaque(new int[]{0xff176c37, 0xff24b84b, 0xff176c37}));
        stop.setOnClickListener(v -> {
            Intent stopIntent = new Intent(this, AlarmStopReceiver.class);
            stopIntent.putExtra("alarmId", getIntent().getIntExtra("alarmId", -1));
            sendBroadcast(stopIntent);
            finish();
        });
        bottomPanel.addView(stop, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        FrameLayout.LayoutParams bottomParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM);
        int navBarHeight = 0;
        int navBarId = getResources().getIdentifier("navigation_bar_height", "dimen", "android");
        if (navBarId > 0) navBarHeight = getResources().getDimensionPixelSize(navBarId);
        final int navBarHeightPx = navBarHeight;
        final int bottomSafeGapPx = (int) (12 * getResources().getDisplayMetrics().density);
        bottomParams.setMargins(14, 0, 14, navBarHeightPx + bottomSafeGapPx);
        root.addView(bottomPanel, bottomParams);

        setContentView(root);

        // Ajusta la ilustración al espacio REAL entre el reloj superior y los
        // controles inferiores. FIT_CENTER conserva toda la composición:
        // personaje, mascota y elementos del paisaje nunca quedan debajo de los paneles.
        final ImageView artworkToFit = fullArtwork;
        final VideoView videoToFit = fullVideo;
        if (videoToFit != null) root.post(() -> {
            FrameLayout.LayoutParams videoParams = (FrameLayout.LayoutParams) videoToFit.getLayoutParams();
            int gap = (int) (5 * getResources().getDisplayMetrics().density);
            videoParams.topMargin = topPanel.getHeight() + gap;
            videoParams.bottomMargin = bottomPanel.getHeight() + navBarHeightPx + bottomSafeGapPx + gap;
            videoToFit.setLayoutParams(videoParams);
        });
        if (artworkToFit != null) root.post(() -> {
            FrameLayout.LayoutParams artworkParams =
                (FrameLayout.LayoutParams) artworkToFit.getLayoutParams();
            int gap = (int) (5 * getResources().getDisplayMetrics().density);
            artworkParams.topMargin = topPanel.getHeight() + gap;
            artworkParams.bottomMargin = bottomPanel.getHeight() + navBarHeightPx + bottomSafeGapPx + gap;
            artworkToFit.setLayoutParams(artworkParams);
        });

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
        if (alarmVideo != null) {
            try { alarmVideo.stopPlayback(); } catch (Exception ignored) {}
            alarmVideo = null;
        }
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
