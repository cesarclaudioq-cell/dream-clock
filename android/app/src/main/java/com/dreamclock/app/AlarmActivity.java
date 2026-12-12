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
import android.view.TextureView;
import android.graphics.SurfaceTexture;
import android.view.Surface;
import android.media.MediaPlayer;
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
    private MediaPlayer alarmVideoPlayer;
    private Surface alarmVideoSurface;
    private int alarmVideoWidth = 0;
    private int alarmVideoHeight = 0;

    // Ajusta el tamaño de la propia vista al formato del archivo. No transforma
    // la textura de reproducción: MediaPlayer conserva su superficie normal.
    private void fitAlarmVideo(TextureView view, FrameLayout root) {
        if (view == null || root == null || alarmVideoWidth <= 0 || alarmVideoHeight <= 0) return;
        int availableWidth = root.getWidth();
        int availableHeight = root.getHeight();
        if (availableWidth <= 0 || availableHeight <= 0) return;
        float scale = Math.min((float) availableWidth / alarmVideoWidth,
                               (float) availableHeight / alarmVideoHeight);
        int fittedWidth = Math.max(1, Math.round(alarmVideoWidth * scale));
        int fittedHeight = Math.max(1, Math.round(alarmVideoHeight * scale));
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
            fittedWidth, fittedHeight, Gravity.CENTER);
        view.setLayoutParams(params);
        android.util.Log.i("DREAMCLOCK_VIDEO", "Vista MP4 ajustada sin deformar: " +
            alarmVideoWidth + "x" + alarmVideoHeight + " -> " + fittedWidth + "x" + fittedHeight);
    }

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

        int visualAlarmId = getIntent().getIntExtra("alarmId", -1);
        org.json.JSONObject alarmVisual = null;
        if (visualAlarmId > 0) {
            String rawVisual = getSharedPreferences("dream_clock", MODE_PRIVATE)
                .getString("alarm_visual_" + visualAlarmId, null);
            if (rawVisual != null && !rawVisual.trim().isEmpty()) {
                try { alarmVisual = new org.json.JSONObject(rawVisual); }
                catch (Exception e) { android.util.Log.e("DREAMCLOCK_APPEARANCE", "Personalización de alarma inválida", e); }
            }
        }
        String petAssetPath = alarmVisual == null ? "" : alarmVisual.optString("petAssetPath", "");
        String sceneAssetPath = alarmVisual == null ? "" : alarmVisual.optString("sceneAssetPath", "");
        String accessoryAssetPath = alarmVisual == null ? "" : alarmVisual.optString("accessoryAssetPath", "");
        boolean showAlarmPet = alarmVisual != null && alarmVisual.optBoolean("showAlarmPet", false);
        String selectedPetValue = getIntent().getStringExtra("pet");
        boolean hasChosenPet = showAlarmPet && selectedPetValue != null
            && !selectedPetValue.trim().isEmpty() && !"ninguno".equalsIgnoreCase(selectedPetValue.trim());
        boolean hasSelectedPetArtwork = hasChosenPet && petAssetPath != null && !petAssetPath.trim().isEmpty();

        FrameLayout root = new FrameLayout(this);
        ImageView fullArtwork = null;
        TextureView alarmVideo = null;
        String galleryVideoPath = hasChosenPet ? "" : getIntent().getStringExtra("galleryVideoPath");
        android.util.Log.i("DREAMCLOCK_VIDEO", "AlarmActivity recibió ruta: " + galleryVideoPath
            + " (mascota seleccionada=" + hasSelectedPetArtwork + ")");
        if (galleryVideoPath != null && !galleryVideoPath.isEmpty()) {
            java.io.File videoFile = new java.io.File(galleryVideoPath);
            android.util.Log.i("DREAMCLOCK_VIDEO", "Archivo existe=" + videoFile.isFile() + " bytes=" + (videoFile.isFile() ? videoFile.length() : 0));
            if (videoFile.isFile() && videoFile.length() > 0 && videoFile.getName().toLowerCase(Locale.ROOT).endsWith(".mp4")) {
                root.setBackgroundColor(0xff07152e);
                final TextureView videoView = new TextureView(this);
                alarmVideo = videoView;
                videoView.setOpaque(true);
                videoView.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
                    @Override public void onSurfaceTextureAvailable(SurfaceTexture texture, int width, int height) {
                        try {
                            alarmVideoSurface = new Surface(texture);
                            alarmVideoPlayer = new MediaPlayer();
                            alarmVideoPlayer.setSurface(alarmVideoSurface);
                            alarmVideoPlayer.setVolume(0f, 0f);
                            alarmVideoPlayer.setOnPreparedListener(player -> {
                                player.setLooping(true);
                                alarmVideoWidth = player.getVideoWidth();
                                alarmVideoHeight = player.getVideoHeight();
                                videoView.post(() -> fitAlarmVideo(videoView, root));
                                android.util.Log.i("DREAMCLOCK_VIDEO", "MP4 preparado; proporción original " +
                                    alarmVideoWidth + "x" + alarmVideoHeight + "; inicia reproducción en bucle");
                                player.start();
                            });
                            // El video permanece reproduciéndose mientras la alarma esté visible.
                            alarmVideoPlayer.setOnErrorListener((player, what, extra) -> {
                                android.util.Log.e("DREAMCLOCK_VIDEO", "No se pudo reproducir MP4. what=" + what + " extra=" + extra);
                                showVideoDiagnostic(root, "No se pudo reproducir el video (" + what + "/" + extra + ")");
                                return true;
                            });
                            alarmVideoPlayer.setDataSource(videoFile.getAbsolutePath());
                            alarmVideoPlayer.prepareAsync();
                        } catch (Exception e) {
                            android.util.Log.e("DREAMCLOCK_VIDEO", "Error al preparar video de alarma: " + videoFile.getAbsolutePath(), e);
                            releaseAlarmVideo();
                            showVideoDiagnostic(root, "Error al abrir el archivo de video");
                        }
                    }
                    @Override public void onSurfaceTextureSizeChanged(SurfaceTexture texture, int width, int height) {
                        videoView.post(() -> fitAlarmVideo(videoView, root));
                    }
                    @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture texture) {
                        releaseAlarmVideo();
                        return true;
                    }
                    @Override public void onSurfaceTextureUpdated(SurfaceTexture texture) {}
                });
                root.addView(videoView, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));
            } else {
                showVideoDiagnostic(root, "No se encontró el archivo de video guardado");
            }
        } else {
            // Un video personalizado es opcional. Si no se eligió uno,
            // conservar el fondo normal sin mostrar un mensaje de error.
            android.util.Log.i("DREAMCLOCK_VIDEO", "Sin video personalizado; se usa el fondo normal");
        }
        String galleryImagePath = getIntent().getStringExtra("galleryImagePath");
        if (alarmVideo != null) { /* TextureView permite superponer reloj y controles sobre el video. */ }
        else if (galleryImagePath != null && !galleryImagePath.isEmpty()) {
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
        } else if (sceneAssetPath != null && !sceneAssetPath.trim().isEmpty()) {
            Bitmap sceneBitmap = loadBundledArtwork(sceneAssetPath, "premium/scenes/");
            if (sceneBitmap != null) {
                ImageView sceneArtwork = new ImageView(this);
                sceneArtwork.setImageBitmap(sceneBitmap);
                sceneArtwork.setScaleType(ImageView.ScaleType.CENTER_CROP);
                sceneArtwork.setContentDescription("Escenario Premium seleccionado");
                root.addView(sceneArtwork, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            } else {
                android.graphics.drawable.GradientDrawable sky =
                    new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{0xff07152e, 0xff183b59, 0xff6d482d, 0xff142d26});
                root.setBackground(sky);
            }
        } else {
            android.graphics.drawable.GradientDrawable sky =
                new android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0xff07152e, 0xff183b59, 0xff6d482d, 0xff142d26});
            root.setBackground(sky);
        }

        android.view.View shade = new android.view.View(this);
        shade.setBackgroundColor(0x33000000);
        root.addView(shade, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT));

        boolean premiumPetArtworkShown = false;
        if (hasSelectedPetArtwork) {
            Bitmap petBitmap = loadBundledArtwork(petAssetPath, "premium/pets/");
            if (petBitmap != null) {
                ImageView petArtwork = new ImageView(this);
                petArtwork.setImageBitmap(petBitmap);
                boolean petHasFullScene = petAssetPath.toLowerCase(Locale.ROOT).endsWith(".webp");
                petArtwork.setScaleType(petHasFullScene ? ImageView.ScaleType.CENTER_CROP : ImageView.ScaleType.FIT_CENTER);
                petArtwork.setContentDescription("Mascota Premium seleccionada");
                FrameLayout.LayoutParams petArtworkParams;
                if (petHasFullScene) {
                    petArtworkParams = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT, Gravity.CENTER);
                } else {
                    petArtworkParams = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        Math.round(getResources().getDisplayMetrics().heightPixels * 0.62f),
                        Gravity.CENTER);
                    int side = Math.round(12 * getResources().getDisplayMetrics().density);
                    petArtworkParams.leftMargin = side;
                    petArtworkParams.rightMargin = side;
                    petArtworkParams.topMargin = Math.round(66 * getResources().getDisplayMetrics().density);
                    petArtworkParams.bottomMargin = Math.round(112 * getResources().getDisplayMetrics().density);
                }
                petArtwork.setElevation(7f);
                root.addView(petArtwork, petArtworkParams);
                premiumPetArtworkShown = true;
                android.util.Log.i("DREAMCLOCK_APPEARANCE", "Mascota Premium mostrada en pantalla bloqueada: " + petAssetPath);
                if (accessoryAssetPath != null && !accessoryAssetPath.trim().isEmpty()) {
                    android.util.Log.i("DREAMCLOCK_APPEARANCE", "Accesorio Premium guardado para la alarma: " + accessoryAssetPath);
                }
            } else {
                android.util.Log.e("DREAMCLOCK_APPEARANCE", "No se pudo cargar la mascota Premium: " + petAssetPath);
            }
        }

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

        // La mascota Premium seleccionada reemplaza la miniatura/emoji anterior.
        String petValue = getIntent().getStringExtra("pet");
        String accessory = getIntent().getStringExtra("accessory");
        if (!premiumPetArtworkShown && petValue != null && !petValue.trim().isEmpty()
                && !"ninguno".equalsIgnoreCase(petValue.trim())) {
            String petText = petValue + (accessory == null || accessory.isEmpty() ? "" : "  " + accessory);
            TextView pet = text(petText, 42, Color.WHITE, false);
            FrameLayout.LayoutParams petParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER);
            petParams.bottomMargin = (int)(105 * getResources().getDisplayMetrics().density);
            root.addView(pet, petParams);
        } else if (premiumPetArtworkShown && accessory != null && !accessory.trim().isEmpty()) {
            TextView accessoryOverlay = text(accessory, 34, Color.WHITE, true);
            accessoryOverlay.setElevation(18f);
            FrameLayout.LayoutParams accessoryParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER | Gravity.RIGHT);
            accessoryParams.rightMargin = Math.round(28 * getResources().getDisplayMetrics().density);
            accessoryParams.bottomMargin = Math.round(95 * getResources().getDisplayMetrics().density);
            root.addView(accessoryOverlay, accessoryParams);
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

        LinearLayout alarmActions = new LinearLayout(this);
        alarmActions.setOrientation(LinearLayout.HORIZONTAL);
        alarmActions.setGravity(Gravity.CENTER);
        alarmActions.setWeightSum(2f);

        Button snooze = new Button(this);
        snooze.setText("⏰  APLAZAR 10 MIN");
        snooze.setTextSize(14);
        snooze.setTextColor(Color.WHITE);
        snooze.setAllCaps(false);
        snooze.setPadding(6, 8, 6, 8);
        snooze.setBackground(plaque(new int[]{0xff174c83, 0xff168bd0, 0xff174c83}));
        snooze.setOnClickListener(v -> {
            Intent snoozeIntent = new Intent(this, AlarmSnoozeReceiver.class);
            snoozeIntent.putExtra("alarmId", getIntent().getIntExtra("alarmId", -1));
            sendBroadcast(snoozeIntent);
            finish();
        });
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        actionParams.setMargins(3, 0, 3, 0);
        alarmActions.addView(snooze, actionParams);

        Button stop = new Button(this);
        stop.setText("✓  APAGAR");
        stop.setTextSize(14);
        stop.setTextColor(Color.WHITE);
        stop.setAllCaps(false);
        stop.setPadding(6, 8, 6, 8);
        stop.setBackground(plaque(new int[]{0xff176c37, 0xff24b84b, 0xff176c37}));
        stop.setOnClickListener(v -> {
            Intent stopIntent = new Intent(this, AlarmStopReceiver.class);
            stopIntent.putExtra("alarmId", getIntent().getIntExtra("alarmId", -1));
            sendBroadcast(stopIntent);
            finish();
        });
        alarmActions.addView(stop, actionParams);
        bottomPanel.addView(alarmActions, new LinearLayout.LayoutParams(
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

    private Bitmap loadBundledArtwork(String assetPath, String allowedPrefix) {
        if (assetPath == null || assetPath.trim().isEmpty()
                || !assetPath.startsWith(allowedPrefix) || assetPath.contains("..")
                || assetPath.indexOf('\\') >= 0) return null;
        try (java.io.InputStream stream = getAssets().open(assetPath)) {
            return BitmapFactory.decodeStream(stream);
        } catch (Exception e) {
            android.util.Log.e("DREAMCLOCK_APPEARANCE", "No se pudo abrir el recurso visual: " + assetPath, e);
            return null;
        }
    }

    private void showVideoDiagnostic(FrameLayout root, String message) {
        runOnUiThread(() -> {
            TextView diagnostic = text("🎬 " + message, 14, Color.WHITE, true);
            diagnostic.setBackgroundColor(0xcc7a1f1f);
            diagnostic.setPadding(16, 12, 16, 12);
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER);
            root.addView(diagnostic, params);
        });
    }

    private void releaseAlarmVideo() {
        if (alarmVideoPlayer != null) {
            try { if (alarmVideoPlayer.isPlaying()) alarmVideoPlayer.stop(); } catch (Exception ignored) {}
            try { alarmVideoPlayer.reset(); } catch (Exception ignored) {}
            try { alarmVideoPlayer.release(); } catch (Exception ignored) {}
            alarmVideoPlayer = null;
        }
        if (alarmVideoSurface != null) {
            try { alarmVideoSurface.release(); } catch (Exception ignored) {}
            alarmVideoSurface = null;
        }
    }

    @Override protected void onDestroy() {
        releaseAlarmVideo();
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
