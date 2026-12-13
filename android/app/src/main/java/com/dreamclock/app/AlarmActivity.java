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
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import java.io.InputStream;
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

    // Appearance is read from the same alarm row that delivered this alarmId.
    // Separate preference lookup is retained only for legacy rows not yet migrated.
    private org.json.JSONObject loadAlarmAppearance() {
        int alarmId=getIntent().getIntExtra("alarmId",-1);
        if(alarmId<=0)return null;
        org.json.JSONObject alarm=AlarmStore.get(this,alarmId);
        if(alarm!=null){
            org.json.JSONObject embedded=alarm.optJSONObject("appearance");
            if(embedded!=null){
                int storedId=embedded.optInt("alarmId",alarmId);
                if(storedId!=alarmId){
                    AlarmDiagnostics.add(this,"APPEARANCE_LOAD_ID_MISMATCH screen="+alarmId+" stored="+storedId);
                    return null;
                }
                try{
                    org.json.JSONObject copy=new org.json.JSONObject(embedded.toString());
                    AlarmDiagnostics.add(this,"APPEARANCE_LOAD id="+alarmId
                        +" pet="+copy.optString("petAssetId",copy.optString("pet",""))
                        +" petPath="+copy.optString("petAssetPath","")
                        +" image="+!copy.optString("galleryImagePath","").isEmpty()
                        +" video="+!copy.optString("galleryVideoPath","").isEmpty());
                    return copy;
                }catch(Exception e){
                    android.util.Log.e("DREAMCLOCK_APPEARANCE","Apariencia integrada inválida para alarma "+alarmId,e);
                    return null;
                }
            }
        }
        String legacy=getSharedPreferences("dream_clock",MODE_PRIVATE)
            .getString("alarm_presentation_"+alarmId,null);
        if(legacy==null||legacy.trim().isEmpty()){
            AlarmDiagnostics.add(this,"APPEARANCE_MISSING id="+alarmId
                +" fallbackPet="+getIntent().getStringExtra("pet"));
            return null;
        }
        try{
            org.json.JSONObject copy=new org.json.JSONObject(legacy);
            if(copy.optInt("alarmId",alarmId)!=alarmId)return null;
            AlarmDiagnostics.add(this,"APPEARANCE_LOAD_LEGACY id="+alarmId
                +" pet="+copy.optString("petAssetId",copy.optString("pet","")));
            return copy;
        }catch(Exception e){
            android.util.Log.e("DREAMCLOCK_APPEARANCE","Presentación antigua inválida para alarma "+alarmId,e);
            AlarmDiagnostics.add(this,"APPEARANCE_LEGACY_ERROR id="+alarmId);
            return null;
        }
    }

    private Bitmap loadBundledArtwork(String assetPath) {
        if (assetPath == null || assetPath.trim().isEmpty() || assetPath.startsWith("/") || assetPath.contains("..")) return null;
        try (InputStream in = getAssets().open(assetPath)) { return BitmapFactory.decodeStream(in); }
        catch (Exception e) { android.util.Log.w("DREAMCLOCK_APPEARANCE", "No se pudo abrir el recurso visual: " + assetPath, e); return null; }
    }

    private boolean addBundledSceneBackground(FrameLayout root, String assetPath) {
        Bitmap bitmap = loadBundledArtwork(assetPath);
        if (bitmap == null) return false;
        ImageView background = new ImageView(this);
        background.setImageBitmap(bitmap);
        background.setScaleType(ImageView.ScaleType.CENTER_CROP);
        background.setContentDescription("Paisaje elegido en DREAM CLOCK");
        root.addView(background, 0, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        return true;
    }

    private boolean applySelectedSceneBackground(FrameLayout root, org.json.JSONObject appearance) {
        if (appearance == null) return false;
        String scene = appearance.optString("scene", "lake");
        String premiumScenePath = appearance.optString("sceneAssetPath", "");
        if (!premiumScenePath.isEmpty() && addBundledSceneBackground(root, premiumScenePath)) return true;
        if ("lake".equals(scene) && addBundledSceneBackground(root, "dream-clock-pescador-q32.jpg")) return true;
        int[] colors;
        switch (scene) {
            case "forest": colors = new int[]{0xff0d1930,0xff315e65,0xff123e2c}; break;
            case "beach": colors = new int[]{0xff192b50,0xffa17b91,0xffe4ad72}; break;
            case "garden": colors = new int[]{0xff263b54,0xff598b69,0xff17422d}; break;
            case "sunrise": colors = new int[]{0xff253e69,0xffe6a06e,0xff315c53}; break;
            case "mountain": colors = new int[]{0xff182b50,0xff7793b3,0xff344d6b}; break;
            case "space": colors = new int[]{0xff17102f,0xff674c9c,0xff08091d}; break;
            case "aurora": colors = new int[]{0xff071b38,0xff237b83,0xff26345d}; break;
            case "underwater": colors = new int[]{0xff061b38,0xff087f9b,0xff063f65}; break;
            default: colors = new int[]{0xff07152e,0xff183b59,0xff6d482d,0xff142d26}; break;
        }
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors));
        return true;
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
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
        org.json.JSONObject appearance = loadAlarmAppearance();

        FrameLayout root = new FrameLayout(this);
        ImageView fullArtwork = null;
        TextureView alarmVideo = null;
        // Leer solo el video guardado en ESTA alarma. El intent puede traer
        // una selección global antigua; nunca debe sustituir una selección vacía.
        int savedAlarmId = getIntent().getIntExtra("alarmId", -1);
        org.json.JSONObject savedAlarm = savedAlarmId > 0 ? AlarmStore.get(this, savedAlarmId) : null;
        String galleryVideoPath = savedAlarm == null ? "" : savedAlarm.optString("galleryVideoPath", "");
        // La selección individual es la autoridad para ESTA alarma.
        // Un campo vacío significa que se quitó el video y no debe reaparecer el video global anterior.
        if (appearance != null && appearance.has("galleryVideoPath")) {
            String selectedAppearanceVideo = appearance.optString("galleryVideoPath", "").trim();
            if (selectedAppearanceVideo.isEmpty()) {
                galleryVideoPath = "";
            } else if (selectedAppearanceVideo.startsWith("asset:")) {
                // Resolver el alias elegido explícitamente. Nunca conservar el video
                // anterior de AlarmStore cuando la selección actual es un video incluido.
                String bundledName = null;
                if ("asset:dreamclock-free-1.mp4".equals(selectedAppearanceVideo)) {
                    bundledName = "dreamclock-free-1.mp4";
                } else if ("asset:dreamclock-free-2.mp4".equals(selectedAppearanceVideo)) {
                    bundledName = "dreamclock-free-2.mp4";
                }
                if (bundledName == null) {
                    galleryVideoPath = "";
                } else {
                    try {
                        java.io.File dir = new java.io.File(getFilesDir(), "dream-gallery").getCanonicalFile();
                        java.io.File selected = new java.io.File(dir, bundledName).getCanonicalFile();
                        galleryVideoPath = selected.getParentFile().equals(dir)
                                && selected.isFile() && selected.length() > 0
                            ? selected.getAbsolutePath() : "";
                    } catch (Exception e) {
                        galleryVideoPath = "";
                        android.util.Log.e("DREAMCLOCK_VIDEO", "No se pudo resolver el video incluido elegido", e);
                    }
                }
            } else {
                // Los videos propios se guardan con su ruta privada.
                galleryVideoPath = selectedAppearanceVideo;
            }
        }
        android.util.Log.i("DREAMCLOCK_VIDEO", "Video guardado para alarma " + savedAlarmId + ": " + galleryVideoPath);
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
        // Igual que con el video, una ruta vacía guardada en la presentación significa "sin imagen".
        String galleryImagePath;
        if (appearance != null && appearance.has("galleryImagePath")) {
            galleryImagePath = appearance.optString("galleryImagePath", "");
        } else {
            galleryImagePath = getIntent().getStringExtra("galleryImagePath");
        }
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
        } else {
            if (!applySelectedSceneBackground(root, appearance)) {
                android.graphics.drawable.GradientDrawable sky =
                    new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{0xff07152e, 0xff183b59, 0xff6d482d, 0xff142d26});
                root.setBackground(sky);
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

        // Mascota elegida: ilustración grande y sin tarjeta/cuadrado en la pantalla bloqueada.
        // Si la persona eligió "Sin mascota", no se agrega ningún personaje automático.
        String petValue = appearance == null ? getIntent().getStringExtra("pet") : appearance.optString("pet", "");
        if (petValue == null) petValue = "";
        String accessory = appearance == null ? getIntent().getStringExtra("accessory") : appearance.optString("accessory", "");
        if (accessory == null) accessory = "";
        boolean showAlarmPet = appearance == null
            ? !petValue.trim().isEmpty() && !"ninguno".equalsIgnoreCase(petValue.trim())
            : appearance.optBoolean("showAlarmPet", false);
        String petAssetPath = appearance == null ? "" : appearance.optString("petAssetPath", "");
        if (showAlarmPet && !petAssetPath.isEmpty()) {
            Bitmap petBitmap = loadBundledArtwork(petAssetPath);
            if (petBitmap != null) {
                boolean isFullSceneArtwork = petAssetPath.toLowerCase(Locale.ROOT).endsWith(".webp");
                boolean galleryMediaIsActive = alarmVideo != null || fullArtwork != null;
                ImageView pet = new ImageView(this);
                pet.setImageBitmap(petBitmap);
                pet.setScaleType(isFullSceneArtwork ? ImageView.ScaleType.CENTER_CROP : ImageView.ScaleType.FIT_CENTER);
                pet.setContentDescription("Mascota Premium elegida: " + petValue);
                FrameLayout.LayoutParams petParams;
                if (!galleryMediaIsActive) {
                    petParams = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT, Gravity.CENTER);
                    if (!isFullSceneArtwork) {
                        petParams.leftMargin = dp(10);
                        petParams.rightMargin = dp(10);
                        petParams.topMargin = dp(78);
                        petParams.bottomMargin = dp(132);
                    }
                    // Put the artwork above the scene but below the dim layer, clock and controls.
                    root.addView(pet, Math.min(1, root.getChildCount()), petParams);
                } else {
                    // Keep the existing selected gallery photo/video presentation unchanged.
                    petParams = new FrameLayout.LayoutParams(
                        dp(236), dp(250), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
                    petParams.bottomMargin = dp(150);
                    root.addView(pet, petParams);
                }
                ObjectAnimator movement = ObjectAnimator.ofFloat(pet, "translationY", 0f, -dp(5), 0f);
                movement.setDuration(isFullSceneArtwork && !galleryMediaIsActive ? 9000 : 2600);
                movement.setRepeatCount(ValueAnimator.INFINITE);
                movement.setRepeatMode(ValueAnimator.RESTART);
                movement.start();
                if (!accessory.trim().isEmpty()) {
                    TextView decoration = text(accessory, 34, Color.WHITE, true);
                    FrameLayout.LayoutParams decorationParams = new FrameLayout.LayoutParams(
                        dp(54), dp(54), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
                    decorationParams.leftMargin = dp(82);
                    decorationParams.bottomMargin = dp(350);
                    root.addView(decoration, decorationParams);
                }
            } else {
                android.util.Log.w("DREAMCLOCK_APPEARANCE", "No se encontró la ilustración de la mascota " + petAssetPath);
            }
        } else if (showAlarmPet && !petValue.trim().isEmpty()
                && !"ninguno".equalsIgnoreCase(petValue.trim())) {
            TextView pet = text(petValue, 42, Color.WHITE, false);
            FrameLayout.LayoutParams petParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER);
            petParams.bottomMargin = dp(105);
            root.addView(pet, petParams);
            if (!accessory.trim().isEmpty()) {
                TextView decoration = text(accessory, 30, Color.WHITE, true);
                FrameLayout.LayoutParams decorationParams = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER);
                decorationParams.leftMargin = dp(72);
                decorationParams.bottomMargin = dp(170);
                root.addView(decoration, decorationParams);
            }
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
