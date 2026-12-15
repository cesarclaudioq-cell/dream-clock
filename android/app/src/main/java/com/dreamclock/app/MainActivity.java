package com.dreamclock.app;

import android.app.*;
import android.content.pm.PackageManager;
import android.content.*;
import android.net.Uri;
import android.media.MediaPlayer;
import android.os.*;
import android.provider.Settings;
import android.webkit.*;
import java.util.Calendar;

public class MainActivity extends Activity {
    private static final int PICK_AUDIO = 710;
    private static final int PICK_GALLERY_IMAGE = 712;
    private static final int PICK_GALLERY_VIDEO = 713;
    private static final int ALARM_CODE = 711;
    private static final String PREFS = "dream_clock";
    private static final String AUDIO_URI = "selected_audio_uri";
    private static final String DEBUG_KEY = "alarm_debug";
    public static final String ALARM_AT = "alarm_at_millis";
    public static final String ALARM_PET = "alarm_pet";
    public static final String ALARM_ACCESSORY = "alarm_accessory";
    public static final String ALARM_VOLUME = "alarm_volume";
    public static final String ALARM_TONE = "alarm_tone";
    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private MediaPlayer previewPlayer;
    private DreamClockBilling billing;
    private DreamClockAds dreamAds;

    /**
     * One-time migration from the old split storage:
     * - alarm rows live in "alarms_json";
     * - appearance used to live in a separate alarm_presentation_<id> preference.
     *
     * The appearance is now embedded in the exact alarm row. This also repairs duplicate
     * historical IDs, which otherwise make two alarms share the same PendingIntent and artwork.
     */
    private void migrateAlarmAppearanceStorage() {
        android.content.SharedPreferences prefs=getSharedPreferences(PREFS,MODE_PRIVATE);
        org.json.JSONArray alarms=AlarmStore.all(this);
        java.util.LinkedHashMap<Integer,java.util.ArrayList<org.json.JSONObject>> groups =
            new java.util.LinkedHashMap<>();
        int maxOldId=0;
        for(int i=0;i<alarms.length();i++){
            org.json.JSONObject alarm=alarms.optJSONObject(i);
            if(alarm==null)continue;
            int id=alarm.optInt("id",0);
            maxOldId=Math.max(maxOldId,id);
            groups.computeIfAbsent(id,k->new java.util.ArrayList<>()).add(alarm);
        }

        int nextId=Math.max(1,prefs.getInt("next_alarm_id",1));
        nextId=Math.max(nextId,maxOldId+1);
        boolean changed=false;
        boolean idsChanged=false;
        java.util.ArrayList<Integer> legacyKeysToRemove=new java.util.ArrayList<>();

        for(java.util.Map.Entry<Integer,java.util.ArrayList<org.json.JSONObject>> entry:groups.entrySet()){
            int oldId=entry.getKey();
            java.util.ArrayList<org.json.JSONObject> rows=entry.getValue();
            org.json.JSONObject legacyAppearance=null;
            if(oldId>0){
                String legacyRaw=prefs.getString("alarm_presentation_"+oldId,null);
                if(legacyRaw!=null&&!legacyRaw.trim().isEmpty()){
                    try{
                        legacyAppearance=new org.json.JSONObject(legacyRaw);
                        int snapshotId=legacyAppearance.optInt("alarmId",oldId);
                        if(snapshotId!=oldId)legacyAppearance=null;
                    }catch(Exception e){
                        android.util.Log.e("DREAMCLOCK_APPEARANCE","Snapshot anterior inválido para ID "+oldId,e);
                        legacyAppearance=null;
                    }
                    legacyKeysToRemove.add(oldId);
                }
            }

            // If two old rows shared an ID, the single legacy snapshot can belong to only one.
            // Pick the row whose stored pet matches that snapshot (normally the most recently saved).
            int ownerIndex=rows.size()-1;
            if(legacyAppearance!=null){
                String legacyPet=legacyAppearance.optString("pet","");
                for(int i=0;i<rows.size();i++){
                    if(rows.get(i).optString("pet","").equals(legacyPet))ownerIndex=i;
                }
            }

            if(rows.size()>1&&oldId>0){
                AlarmScheduler.cancel(this,oldId);
                idsChanged=true;
                AlarmDiagnostics.add(this,"DUPLICATE_ALARM_ID_REPAIRED oldId="+oldId+" rows="+rows.size());
            }

            for(int i=0;i<rows.size();i++){
                org.json.JSONObject alarm=rows.get(i);
                int assignedId=oldId;
                if(oldId<=0 || (rows.size()>1&&i!=ownerIndex)){
                    assignedId=nextId++;
                    try{alarm.put("id",assignedId);}catch(Exception e){continue;}
                    changed=true;
                    idsChanged=true;
                    AlarmDiagnostics.add(this,"ALARM_ID_REASSIGNED oldId="+oldId+" newId="+assignedId);
                }

                org.json.JSONObject embedded=alarm.optJSONObject("appearance");
                if(embedded!=null){
                    try{
                        org.json.JSONObject copy=new org.json.JSONObject(embedded.toString());
                        copy.put("alarmId",assignedId);
                        copy.put("schemaVersion",3);
                        alarm.put("appearance",copy);
                        changed=true;
                    }catch(Exception e){
                        android.util.Log.e("DREAMCLOCK_APPEARANCE","No se pudo normalizar la apariencia ID "+assignedId,e);
                    }
                }else if(i==ownerIndex&&legacyAppearance!=null){
                    try{
                        org.json.JSONObject copy=new org.json.JSONObject(legacyAppearance.toString());
                        copy.put("alarmId",assignedId);
                        copy.put("schemaVersion",3);
                        copy.put("migratedAt",System.currentTimeMillis());
                        alarm.put("appearance",copy);
                        changed=true;
                        AlarmDiagnostics.add(this,"LEGACY_APPEARANCE_MIGRATED id="+assignedId
                            +" pet="+copy.optString("petAssetId",copy.optString("pet","")));
                    }catch(Exception e){
                        android.util.Log.e("DREAMCLOCK_APPEARANCE","No se pudo migrar la apariencia ID "+assignedId,e);
                    }
                }
            }
        }

        int maxFinalId=0;
        for(int i=0;i<alarms.length();i++){
            org.json.JSONObject alarm=alarms.optJSONObject(i);
            if(alarm!=null)maxFinalId=Math.max(maxFinalId,alarm.optInt("id",0));
        }
        int safeNextId=Math.max(nextId,maxFinalId+1);
        int storedNext=prefs.getInt("next_alarm_id",1);
        boolean needsWrite=changed||!legacyKeysToRemove.isEmpty()||safeNextId!=storedNext;
        if(!needsWrite)return;

        android.content.SharedPreferences.Editor editor=prefs.edit()
            .putString("alarms_json",alarms.toString())
            .putInt("next_alarm_id",safeNextId);
        for(Integer oldId:legacyKeysToRemove)editor.remove("alarm_presentation_"+oldId);
        boolean committed=editor.commit();
        AlarmDiagnostics.add(this,"APPEARANCE_MIGRATION committed="+committed
            +" idsChanged="+idsChanged+" nextId="+safeNextId+" alarms="+alarms.length());
        if(committed&&idsChanged)AlarmScheduler.scheduleAll(this);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        migrateAlarmAppearanceStorage();
        copyBundledGalleryImages();
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        s.setAllowFileAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.addJavascriptInterface(new Bridge(), "DreamClockAndroid");
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleWebNavigation(request.getUrl());
            }

            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleWebNavigation(Uri.parse(url));
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                pick.addCategory(Intent.CATEGORY_OPENABLE);
                pick.setType("audio/*");
                pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                try {
                    startActivityForResult(Intent.createChooser(pick, "Elegí una canción o sonido"), PICK_AUDIO);
                    return true;
                } catch (ActivityNotFoundException firstError) {
                    try {
                        Intent fallback = new Intent(Intent.ACTION_GET_CONTENT);
                        fallback.addCategory(Intent.CATEGORY_OPENABLE);
                        fallback.setType("audio/*");
                        fallback.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivityForResult(Intent.createChooser(fallback, "Elegí una canción o sonido"), PICK_AUDIO);
                        return true;
                    } catch (ActivityNotFoundException secondError) {
                        fileCallback = null;
                        android.widget.Toast.makeText(MainActivity.this,
                            "Android no encontró una aplicación para elegir archivos de audio.",
                            android.widget.Toast.LENGTH_LONG).show();
                        return false;
                    }
                }
            }
        });
        android.widget.LinearLayout appRoot = new android.widget.LinearLayout(this);
        appRoot.setOrientation(android.widget.LinearLayout.VERTICAL);
        appRoot.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT));
        // Keep the anchored AdMob banner above Android's navigation bar.
        // Target SDK 36 enforces edge-to-edge, so apply the bottom system-bar inset
        // to the app root instead of allowing the banner to sit behind navigation.
        final int rootLeft = appRoot.getPaddingLeft();
        final int rootTop = appRoot.getPaddingTop();
        final int rootRight = appRoot.getPaddingRight();
        final int rootBottom = appRoot.getPaddingBottom();
        appRoot.setOnApplyWindowInsetsListener((view, insets) -> {
            int navigationBottom = insets.getSystemWindowInsetBottom();
            view.setPadding(rootLeft, rootTop, rootRight, rootBottom + navigationBottom);
            return insets;
        });
        appRoot.requestApplyInsets();
        appRoot.addView(web, new android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        android.widget.FrameLayout adHost = new android.widget.FrameLayout(this);
        adHost.setVisibility(android.view.View.GONE);
        appRoot.addView(adHost, new android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT));
        setContentView(appRoot);
        dreamAds = new DreamClockAds(this, adHost, this::refreshAdPrivacyOptionsButton);
        web.loadUrl("file:///android_asset/index.html?build=picker-native-3");
        billing = new DreamClockBilling(this, () -> runOnUiThread(() -> {
            if (web != null) web.evaluateJavascript("if(window.applyPremiumLocks){applyPremiumLocks();}if(window.refreshDreamStore){refreshDreamStore();}", null);
        }));
        createChannels();
        requestAlarmPermissions();
    }

    private void refreshAdPrivacyOptionsButton() {
        if (web == null) return;
        web.post(() -> web.evaluateJavascript(
            "if(window.refreshDreamPrivacyOptionsButton){window.refreshDreamPrivacyOptionsButton();}",
            null
        ));
    }

    /**
     * The JavaScript bridge is intended only for DREAM CLOCK's bundled local UI.
     * Never let a remote page load inside this WebView, where it could access
     * the exposed Android bridge. Open ordinary web links in the external browser.
     */
    private boolean handleWebNavigation(Uri uri) {
        if (uri == null) return true;
        String scheme = uri.getScheme();
        if ("file".equalsIgnoreCase(scheme)) {
            String path = uri.getPath();
            return path == null || !path.startsWith("/android_asset/");
        }
        if ("about".equalsIgnoreCase(scheme) && "blank".equalsIgnoreCase(uri.getSchemeSpecificPart())) {
            return false;
        }
        if ("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme)) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            } catch (ActivityNotFoundException ignored) {
                android.widget.Toast.makeText(this, "No se encontró un navegador para abrir el enlace.", android.widget.Toast.LENGTH_LONG).show();
            }
            return true;
        }
        // Block intent:, content:, javascript:, and other unneeded navigation schemes.
        return true;
    }

    private void copyBundledGalleryImages() {
        java.io.File dir = new java.io.File(getFilesDir(), "dream-gallery");
        if (!dir.exists() && !dir.mkdirs()) {
            android.util.Log.e("DREAMCLOCK", "No se pudo crear la galería incluida");
            return;
        }
        String[] bundled = {
            "dream-clock-pescador-q32.jpg", "dream-clock-perrito-q32(1).jpg",
            "dreamclock-free-1.mp4", "dreamclock-free-2.mp4"
        };
        for (String name : bundled) {
            java.io.File target = new java.io.File(dir, name);
            if (target.exists() && target.length() > 0) continue;
            try (java.io.InputStream in = getAssets().open("dream-gallery/" + name);
                 java.io.FileOutputStream out = new java.io.FileOutputStream(target)) {
                byte[] buffer = new byte[16384];
                int count;
                while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            } catch (Exception e) {
                android.util.Log.w("DREAMCLOCK", "Imagen incluida pendiente de agregar: " + name, e);
            }
        }
    }

    private void requestAlarmPermissions() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 801);
        }
        if (Build.VERSION.SDK_INT >= 34) {
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null && !nm.canUseFullScreenIntent()) {
                new AlertDialog.Builder(this).setTitle("Pantalla de alarma")
                    .setMessage("Permití pantalla completa para que DREAM CLOCK muestre la alarma sobre la pantalla bloqueada.")
                    .setPositiveButton("CONFIGURAR", (d,w) -> startActivity(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:" + getPackageName()))))
                    .setNegativeButton("Después", null).show();
            }
        }
    }



    private void createChannels() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = getSystemService(NotificationManager.class);
            NotificationChannel alarm = new NotificationChannel("dream_alarm", "Alarmas DREAM CLOCK", NotificationManager.IMPORTANCE_HIGH);
            alarm.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            nm.createNotificationChannel(alarm);
            NotificationChannel service = new NotificationChannel("dream_audio", "Audio de alarma", NotificationManager.IMPORTANCE_LOW);
            service.setSound(null, null);
            nm.createNotificationChannel(service);
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == PICK_GALLERY_IMAGE) {
            if (result == RESULT_OK && data != null && data.getData() != null) {
                try {
                    Uri source = data.getData();
                    java.io.File dir = new java.io.File(getFilesDir(), "dream-gallery");
                    if (!dir.exists() && !dir.mkdirs()) throw new java.io.IOException("No se pudo crear la galería");
                    String mime = getContentResolver().getType(source);
                    String ext = "jpg";
                    if (mime != null && mime.contains("png")) ext = "png";
                    else if (mime != null && mime.contains("webp")) ext = "webp";
                    else if (mime != null && mime.contains("gif")) ext = "gif";
                    java.io.File target = new java.io.File(dir, "dream_" + System.currentTimeMillis() + "." + ext);
                    try (java.io.InputStream in = getContentResolver().openInputStream(source);
                         java.io.FileOutputStream out = new java.io.FileOutputStream(target)) {
                        if (in == null) throw new java.io.IOException("No se pudo leer la imagen");
                        byte[] buffer = new byte[16384]; int count;
                        while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
                    }
                    String name = target.getName();
                    if (web != null) web.evaluateJavascript("onNativeGalleryImageAdded(" +
                        org.json.JSONObject.quote(name) + "," +
                        org.json.JSONObject.quote(target.getAbsolutePath()) + "," +
                        org.json.JSONObject.quote(Uri.fromFile(target).toString()) + ")", null);
                } catch (Exception e) {
                    android.util.Log.e("DREAMCLOCK", "No se pudo guardar imagen", e);
                    android.widget.Toast.makeText(this, "No se pudo guardar la imagen: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                }
            }
            return;
        }
        if (request == PICK_GALLERY_VIDEO) {
            if (result == RESULT_OK && data != null && data.getData() != null) {
                try {
                    Uri source = data.getData();
                    String mime = getContentResolver().getType(source);
                    if (mime == null || !mime.startsWith("video/")) throw new java.io.IOException("Elegí un archivo de video.");
                    java.io.File dir = new java.io.File(getFilesDir(), "dream-gallery");
                    if (!dir.exists() && !dir.mkdirs()) throw new java.io.IOException("No se pudo crear la galería");
                    java.io.File target = new java.io.File(dir, "dream_video_" + System.currentTimeMillis() + ".mp4");
                    try (java.io.InputStream in = getContentResolver().openInputStream(source);
                         java.io.FileOutputStream out = new java.io.FileOutputStream(target)) {
                        if (in == null) throw new java.io.IOException("No se pudo leer el video");
                        byte[] buffer = new byte[32768]; int count; long total = 0;
                        while ((count = in.read(buffer)) != -1) {
                            total += count;
                            if (total > 30L * 1024L * 1024L) throw new java.io.IOException("El video supera el límite de 30 MB.");
                            out.write(buffer, 0, count);
                        }
                    }
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString("selected_gallery_video_path", target.getAbsolutePath()).apply();
                    if (web != null) web.evaluateJavascript("onNativeGalleryVideoAdded(" +
                        org.json.JSONObject.quote(target.getName()) + "," +
                        org.json.JSONObject.quote(target.getAbsolutePath()) + ")", null);
                } catch (Exception e) {
                    android.util.Log.e("DREAMCLOCK", "No se pudo guardar video", e);
                    android.widget.Toast.makeText(this, "No se pudo guardar el video: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                }
            }
            return;
        }
        if (request == PICK_AUDIO) {
            Uri[] selected = null;
            if (result == RESULT_OK && data != null && data.getData() != null) {
                Uri uri = data.getData();
                try {
                    java.io.File audioDir = new java.io.File(getFilesDir(), "alarm-audio");
                    if (!audioDir.exists() && !audioDir.mkdirs()) throw new java.io.IOException("No se pudo crear carpeta de audio");
                    java.io.File saved = new java.io.File(audioDir, "selected-alarm-audio");
                    try (java.io.InputStream in = getContentResolver().openInputStream(uri);
                         java.io.FileOutputStream out = new java.io.FileOutputStream(saved)) {
                        if (in == null) throw new java.io.IOException("Android no entregó el archivo seleccionado");
                        byte[] buffer = new byte[16384]; int count;
                        while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
                    }
                    Uri persistentAppUri = Uri.fromFile(saved);
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(AUDIO_URI, persistentAppUri.toString()).apply();
                    selected = new Uri[]{uri};
                } catch (Exception copyError) {
                    android.util.Log.e("DREAMCLOCK", "No se pudo guardar audio seleccionado", copyError);
                    android.widget.Toast.makeText(this, "No se pudo guardar ese audio: " + copyError.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                    selected = null;
                }
            }
            if (fileCallback != null) {
                fileCallback.onReceiveValue(selected);
                fileCallback = null;
            } else if (selected != null && web != null) {
                String name = data.getData().getLastPathSegment();
                web.evaluateJavascript("onNativeAudioSelected(" + org.json.JSONObject.quote(name == null ? "Audio seleccionado" : name) + ")", null);
            }
        }
    }

    private boolean scheduleTimer(long delayMs, String tone, String volume, String pet, String accessory) {
        try {
            if (delayMs <= 0) return false;
            AlarmManager am = (AlarmManager)getSystemService(ALARM_SERVICE);
            if (am == null) return false;
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                runOnUiThread(() -> new AlertDialog.Builder(this).setTitle("Permiso de temporizador")
                    .setMessage("Permití las alarmas exactas para que el temporizador funcione aunque cierres DREAM CLOCK.")
                    .setPositiveButton("CONFIGURAR", (d,w) -> startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + getPackageName()))))
                    .setNegativeButton("Después", null).show());
                return false;
            }
            long at = System.currentTimeMillis() + delayMs;
            Intent fire = new Intent(this, TimerReceiver.class);
            fire.putExtra("alarmId", -2);
            fire.putExtra("tone", tone == null ? "" : tone);
            fire.putExtra("volume", volume == null ? "70" : volume);
            fire.putExtra("pet", pet == null ? "🐕" : pet);
            fire.putExtra("accessory", accessory == null ? "" : accessory);
            PendingIntent pi = PendingIntent.getBroadcast(this, 888, fire, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            PendingIntent show = PendingIntent.getActivity(this, 889, new Intent(this, MainActivity.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(at, show), pi);
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putLong("timer_alarm_at", at).putString("timer_tone", tone == null ? "" : tone).putString("timer_volume", volume == null ? "70" : volume).putString("timer_pet", pet == null ? "🐕" : pet).putString("timer_accessory", accessory == null ? "" : accessory).apply();
            return true;
        } catch (Exception e) {
            android.util.Log.e("DREAMCLOCK", "No se pudo programar temporizador nativo", e);
            return false;
        }
    }

    private void cancelTimerNative() {
        AlarmManager am = (AlarmManager)getSystemService(ALARM_SERVICE);
        Intent fire = new Intent(this, TimerReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(this, 888, fire, PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
        if (pi != null) { if (am != null) am.cancel(pi); pi.cancel(); }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().remove("timer_alarm_at").remove("timer_tone").remove("timer_volume").remove("timer_pet").remove("timer_accessory").apply();
    }

    private boolean schedule(String time, String pet, String accessory, String volume, String tone, String days) {
        try {
            String[] p = time.split(":");
            int dayMask = 0;
            if (days != null && !days.trim().isEmpty()) {
                for (String day : days.split(",")) {
                    int value = Integer.parseInt(day.trim());
                    if (value >= 1 && value <= 7) dayMask |= (1 << value);
                }
            }
            Calendar c = Calendar.getInstance();
            c.set(Calendar.HOUR_OF_DAY, Integer.parseInt(p[0]));
            c.set(Calendar.MINUTE, Integer.parseInt(p[1]));
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);
            if (dayMask == 0) {
                if (c.getTimeInMillis() <= System.currentTimeMillis()) c.add(Calendar.DAY_OF_YEAR, 1);
            } else {
                boolean found = false;
                for (int offset = 0; offset <= 7; offset++) {
                    Calendar candidate = (Calendar)c.clone();
                    candidate.add(Calendar.DAY_OF_YEAR, offset);
                    int bit = 1 << candidate.get(Calendar.DAY_OF_WEEK);
                    if ((dayMask & bit) != 0 && candidate.getTimeInMillis() > System.currentTimeMillis()) {
                        c = candidate; found = true; break;
                    }
                }
                if (!found) throw new IllegalStateException("No se pudo calcular el próximo día de alarma");
            }

            AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (am == null) throw new IllegalStateException("Android no entregó AlarmManager");
            if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                runOnUiThread(() -> new AlertDialog.Builder(this)
                    .setTitle("Permiso de notificaciones")
                    .setMessage("Activá las notificaciones para que la alarma pueda mostrar la pantalla y el botón para apagarla.")
                    .setPositiveButton("CONFIGURAR", (d, w) -> {
                        Intent i = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                        i.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
                        startActivity(i);
                    }).setNegativeButton("Cancelar", null).show());
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(DEBUG_KEY, "Falta autorizar las notificaciones de DREAM CLOCK en Android.").apply();
                return false;
            }
            if (Build.VERSION.SDK_INT >= 34) {
                NotificationManager nm = getSystemService(NotificationManager.class);
                if (nm != null && !nm.canUseFullScreenIntent()) {
                    runOnUiThread(() -> new AlertDialog.Builder(this)
                        .setTitle("Permiso de pantalla completa")
                        .setMessage("Activá pantalla completa para que DREAM CLOCK pueda abrir la alarma sobre el teléfono bloqueado.")
                        .setPositiveButton("CONFIGURAR", (d, w) -> startActivity(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:" + getPackageName()))))
                        .setNegativeButton("Cancelar", null).show());
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(DEBUG_KEY, "Falta autorizar pantalla completa para DREAM CLOCK.").apply();
                    return false;
                }
            }
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                runOnUiThread(() -> new AlertDialog.Builder(this)
                    .setTitle("Permiso de alarmas exactas")
                    .setMessage("Android necesita autorización para activar DREAM CLOCK a la hora elegida.")
                    .setPositiveButton("CONFIGURAR", (d, w) -> {
                        Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + getPackageName()));
                        startActivity(i);
                    }).setNegativeButton("Cancelar", null).show());
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(DEBUG_KEY, "Falta autorizar alarmas exactas en Android.").apply();
                return false;
            }
            Intent alarm = new Intent(this, AlarmReceiver.class);
            alarm.putExtra("pet", pet);
            alarm.putExtra("accessory", accessory);
            alarm.putExtra("volume", volume);
            alarm.putExtra("tone", tone);
            String audio = getSharedPreferences(PREFS, MODE_PRIVATE).getString(AUDIO_URI, null);
            if (audio != null) alarm.putExtra("audioUri", audio);
            PendingIntent pi = PendingIntent.getBroadcast(this, ALARM_CODE, alarm,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            PendingIntent show = PendingIntent.getActivity(this, 712, new Intent(this, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(c.getTimeInMillis(), show), pi);
            getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putLong(ALARM_AT, c.getTimeInMillis())
                .putString(ALARM_PET, pet)
                .putString(ALARM_ACCESSORY, accessory)
                .putString(ALARM_VOLUME, volume)
                .putString(ALARM_TONE, tone)
                .putString("alarm_time", time)
                .putInt("alarm_days_mask", dayMask)
                .putBoolean("alarm_enabled", true)
                .apply();
            String msg = "Alarma programada para " + time + " (" + c.getTime().toString() + ")";
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(DEBUG_KEY, msg).apply();
            return true;
        } catch (Exception e) {
            String msg = "Error programando alarma: " + e.getClass().getSimpleName() + ": " + e.getMessage();
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(DEBUG_KEY, msg).apply();
            android.util.Log.e("DREAMCLOCK", msg, e);
            return false;
        }
    }

    private void cancel() {
        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
        Intent i = new Intent(this, AlarmReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(this, ALARM_CODE, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
        pi.cancel();
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean("alarm_enabled", false).remove(ALARM_AT).apply();
        stopService(new Intent(this, AlarmSoundService.class));
        ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).cancel(713);
    }

    @Override public void onBackPressed() {
        if (web != null) {
            web.evaluateJavascript("(function(){return window.handleDreamClockBack ? window.handleDreamClockBack() : false;})()", value -> {
                if (!"true".equals(value)) MainActivity.super.onBackPressed();
            });
        } else {
            super.onBackPressed();
        }
    }

    @Override protected void onResume() {
        super.onResume();
        if (dreamAds != null) dreamAds.onResume();
        if (billing != null) {
            billing.restore();
            if (web != null) web.postDelayed(() ->
                web.evaluateJavascript("if(window.applyPremiumLocks){applyPremiumLocks();}if(window.refreshDreamStore){refreshDreamStore();}", null), 350);
        }
    }

    @Override protected void onPause() {
        if (dreamAds != null) dreamAds.onPause();
        super.onPause();
    }

    @Override protected void onDestroy() {
        if (dreamAds != null) { dreamAds.destroy(); dreamAds = null; }
        if (billing != null) { billing.close(); billing = null; }
        stopNativePreview();
        super.onDestroy();
    }

    private void stopNativePreview() {
        if (previewPlayer != null) {
            try { if (previewPlayer.isPlaying()) previewPlayer.stop(); } catch (Exception ignored) {}
            previewPlayer.release();
            previewPlayer = null;
        }
    }

    
    /**
     * Los videos gratuitos se muestran en WebView con una ruta asset:...,
     * pero AlarmActivity reproduce archivos del almacenamiento privado.
     * Resolver únicamente los dos alias empaquetados en la carpeta ya instalada.
     */
    private String resolveGalleryVideoPathForAlarm(String selectedPath) {
        if (selectedPath == null || selectedPath.trim().isEmpty()) return "";
        String fileName = null;
        if ("asset:dreamclock-free-1.mp4".equals(selectedPath)) {
            fileName = "dreamclock-free-1.mp4";
        } else if ("asset:dreamclock-free-2.mp4".equals(selectedPath)) {
            fileName = "dreamclock-free-2.mp4";
        }
        if (fileName == null) return selectedPath;
        try {
            java.io.File dir = new java.io.File(getFilesDir(), "dream-gallery").getCanonicalFile();
            java.io.File file = new java.io.File(dir, fileName).getCanonicalFile();
            if (!file.getParentFile().equals(dir) || !file.isFile() || file.length() <= 0) {
                android.util.Log.e("DREAMCLOCK_VIDEO", "No se encontró el video gratuito: " + fileName);
                return "";
            }
            return file.getAbsolutePath();
        } catch (Exception e) {
            android.util.Log.e("DREAMCLOCK_VIDEO", "No se pudo resolver el video gratuito", e);
            return "";
        }
    }

    /**
     * AlarmStore's legacy empty-path behavior falls back to the globally selected video.
     * Pass a deliberately invalid, non-empty sentinel when this particular alarm has no video,
     * so an unrelated gallery choice cannot leak into this alarm.
     */
    private String resolveVideoPathForSpecificAlarm(String selectedPath) {
        String resolved=resolveGalleryVideoPathForAlarm(selectedPath);
        return resolved==null||resolved.trim().isEmpty()
            ? "__DREAM_CLOCK_NO_VIDEO_FOR_THIS_ALARM__" : resolved;
    }

    private class Bridge {
        @JavascriptInterface public boolean scheduleAlarm(String t, String p, String a, String v, String tone, String days) { return schedule(t,p,a,v,tone,days); }
        @JavascriptInterface public boolean scheduleTimer(long delayMs, String tone, String volume, String pet, String accessory) { return scheduleTimer(delayMs,tone,volume,pet,accessory); }
        @JavascriptInterface public void cancelTimer() { runOnUiThread(() -> cancelTimerNative()); }
        @JavascriptInterface public void cancelAlarm() { runOnUiThread(() -> cancel()); }
        @JavascriptInterface public void stopCurrentAlarm() { runOnUiThread(() -> { stopService(new Intent(MainActivity.this, AlarmSoundService.class)); NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE); if(nm!=null){nm.cancel(716);nm.cancel(713);} }); }
        @JavascriptInterface public String getAgeGroup() {
            return DreamClockAds.getAgeGroup(MainActivity.this);
        }
        @JavascriptInterface public boolean setAgeGroup(String ageGroup) {
            boolean saved = DreamClockAds.setAgeGroup(MainActivity.this, ageGroup);
            if (saved) runOnUiThread(() -> {
                if (dreamAds != null) dreamAds.refresh();
            });
            return saved;
        }
        @JavascriptInterface public boolean isAdPrivacyOptionsRequired() {
            return dreamAds != null && dreamAds.isPrivacyOptionsRequired();
        }
        @JavascriptInterface public void showAdPrivacyOptions() {
            runOnUiThread(() -> {
                if (dreamAds != null) dreamAds.showPrivacyOptions();
            });
        }
        @JavascriptInterface public void openPrivacyPolicy() {
            runOnUiThread(() -> {
                try {
                    Intent view = new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://cesarclaudioq-cell.github.io/dream-clock/privacy.html"));
                    startActivity(view);
                } catch (Exception e) {
                    android.widget.Toast.makeText(MainActivity.this,
                        "No se pudo abrir la política de privacidad.", android.widget.Toast.LENGTH_LONG).show();
                }
            });
        }
        @JavascriptInterface public String getAlarmsJson() { return AlarmStore.json(MainActivity.this); }
        @JavascriptInterface public int addAlarm(String t,String p,String a,String v,String tone,String days,String reminder,boolean speakReminder,String reminderVolume,String galleryImagePath,String galleryVideoPath,boolean showEffects) {
            AlarmManager manager=(AlarmManager)getSystemService(ALARM_SERVICE);
            if(Build.VERSION.SDK_INT>=31&&manager!=null&&!manager.canScheduleExactAlarms()){
                runOnUiThread(() -> new AlertDialog.Builder(MainActivity.this).setTitle("Permiso de alarmas exactas")
                    .setMessage("Android necesita autorización para activar cada alarma a la hora elegida.")
                    .setPositiveButton("CONFIGURAR",(d,w)->startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+getPackageName()))))
                    .setNegativeButton("Después",null).show());
                getSharedPreferences(PREFS,MODE_PRIVATE).edit().putString(DEBUG_KEY,"Falta autorizar alarmas exactas en Android.").apply();return 0;
            }
            // Reconcile the persisted counter against every existing alarm before allocating a new ID.
            // This prevents a stale/missing next_alarm_id from reusing the visual snapshot of an older alarm.
            android.content.SharedPreferences alarmPrefs=getSharedPreferences(PREFS,MODE_PRIVATE);
            org.json.JSONArray existingAlarms=AlarmStore.all(MainActivity.this);
            int maxExistingId=0;
            for(int i=0;i<existingAlarms.length();i++){
                org.json.JSONObject existing=existingAlarms.optJSONObject(i);
                if(existing!=null)maxExistingId=Math.max(maxExistingId,existing.optInt("id",0));
            }
            int previousCounter=Math.max(1,alarmPrefs.getInt("next_alarm_id",1));
            int safeNextId=Math.max(previousCounter,maxExistingId+1);
            if(safeNextId!=previousCounter && !alarmPrefs.edit().putInt("next_alarm_id",safeNextId).commit()){
                AlarmDiagnostics.add(MainActivity.this,"ADD_ALARM_ABORT: no se pudo reparar next_alarm_id");
                return 0;
            }
            int id=AlarmStore.add(MainActivity.this,t,p,a,v,tone,days,reminder,speakReminder,reminderVolume,galleryImagePath,resolveVideoPathForSpecificAlarm(galleryVideoPath),showEffects);
            if(id==0)return 0;
            AlarmDiagnostics.add(MainActivity.this,"ADD_ALARM_ID id="+id+" pet="+(p==null?"":p)+" previousMax="+maxExistingId+" previousCounter="+previousCounter);
            // A newly created alarm must never inherit visual data left under a reused ID.
            getSharedPreferences(PREFS,MODE_PRIVATE).edit().remove("alarm_presentation_"+id).commit();
            if(!AlarmScheduler.scheduleNext(MainActivity.this,id,System.currentTimeMillis())) {
                AlarmStore.delete(MainActivity.this,id);
                getSharedPreferences(PREFS,MODE_PRIVATE).edit().putString(DEBUG_KEY,"No se pudo programar. Revisá los permisos de alarmas exactas y notificaciones.").apply();
                return 0;
            }
            getSharedPreferences(PREFS,MODE_PRIVATE).edit().putString(DEBUG_KEY,"Alarma "+t+" programada correctamente.").apply();
            return id;
        }
        @JavascriptInterface public boolean updateAlarm(int id,String t,String p,String a,String v,String tone,String days,String reminder,boolean speakReminder,String reminderVolume,String galleryImagePath,String galleryVideoPath,boolean showEffects) {
            AlarmManager manager=(AlarmManager)getSystemService(ALARM_SERVICE);
            if(Build.VERSION.SDK_INT>=31&&manager!=null&&!manager.canScheduleExactAlarms())return false;
            AlarmScheduler.cancel(MainActivity.this,id);
            if(!AlarmStore.update(MainActivity.this,id,t,p,a,v,tone,days,reminder,speakReminder,reminderVolume,galleryImagePath,resolveVideoPathForSpecificAlarm(galleryVideoPath),showEffects))return false;
            // A one-shot alarm is disabled by AlarmReceiver immediately after it rings.
            // Editing it means the user is explicitly scheduling it again, so reactivate it
            // before AlarmScheduler.scheduleNext checks the enabled flag.
            if(!AlarmStore.setEnabled(MainActivity.this,id,true)){
                AlarmDiagnostics.add(MainActivity.this,"ALARM_EDIT_REACTIVATE_FAILED id="+id);
                getSharedPreferences(PREFS,MODE_PRIVATE).edit().putString(DEBUG_KEY,"No se pudo volver a activar la alarma modificada.").apply();
                return false;
            }
            AlarmDiagnostics.add(MainActivity.this,"ALARM_EDIT_REACTIVATED id="+id+" pet="+(p==null?"":p));
            boolean ok=AlarmScheduler.scheduleNext(MainActivity.this,id,System.currentTimeMillis());
            if(!ok){
                AlarmStore.setEnabled(MainActivity.this,id,false);
                AlarmDiagnostics.add(MainActivity.this,"ALARM_EDIT_RESCHEDULE_FAILED id="+id);
                getSharedPreferences(PREFS,MODE_PRIVATE).edit().putString(DEBUG_KEY,"No se pudo reprogramar la alarma modificada.").apply();
                return false;
            }
            getSharedPreferences(PREFS,MODE_PRIVATE).edit().putString(DEBUG_KEY,"Alarma "+id+" modificada, reactivada y reprogramada para "+t+".").apply();
            return true;
        }
        @JavascriptInterface public boolean setAlarmEnabled(int id,boolean enabled) {
            if(!AlarmStore.setEnabled(MainActivity.this,id,enabled))return false;
            if(enabled){ boolean ok=AlarmScheduler.scheduleNext(MainActivity.this,id,System.currentTimeMillis()); if(!ok)AlarmStore.setEnabled(MainActivity.this,id,false); return ok; }
            AlarmScheduler.cancel(MainActivity.this,id);return true;
        }
        @JavascriptInterface public boolean deleteAlarm(int id) {
            AlarmScheduler.cancel(MainActivity.this,id);
            boolean deleted=AlarmStore.delete(MainActivity.this,id);
            if(deleted){
                // Delete the visual payload at the same time as the alarm itself.
                getSharedPreferences(PREFS,MODE_PRIVATE).edit().remove("alarm_presentation_"+id).commit();
            }
            return deleted;
        }
        @JavascriptInterface public void openGalleryVideoPicker() {
            runOnUiThread(() -> {
                try {
                    Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    pick.addCategory(Intent.CATEGORY_OPENABLE);
                    pick.setType("video/mp4");
                    pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivityForResult(Intent.createChooser(pick, "Elegí un video MP4 para DREAM CLOCK"), PICK_GALLERY_VIDEO);
                } catch (ActivityNotFoundException e) {
                    android.widget.Toast.makeText(MainActivity.this, "No se encontró un selector de videos.", android.widget.Toast.LENGTH_LONG).show();
                }
            });
        }
        @JavascriptInterface public boolean setSelectedGalleryVideo(String path) {
            try {
                if (path == null || path.trim().isEmpty()) {
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit().remove("selected_gallery_video_path").apply();
                    return true;
                }
                if ("asset:dreamclock-free-1.mp4".equals(path) || "asset:dreamclock-free-2.mp4".equals(path)) {
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString("selected_gallery_video_path", path).apply();
                    return true;
                }
                java.io.File dir = new java.io.File(getFilesDir(), "dream-gallery").getCanonicalFile();
                java.io.File video = new java.io.File(path).getCanonicalFile();
                if (!video.getParentFile().equals(dir) || !video.isFile()
                        || !video.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".mp4")) return false;
                getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                    .putString("selected_gallery_video_path", video.getAbsolutePath()).apply();
                return true;
            } catch (Exception e) {
                android.util.Log.e("DREAMCLOCK_VIDEO", "No se pudo guardar selección nativa", e);
                return false;
            }
        }
        @JavascriptInterface public String getSelectedGalleryVideoPath() {
            return getSharedPreferences(PREFS, MODE_PRIVATE).getString("selected_gallery_video_path", "");
        }
        @JavascriptInterface public String getGalleryVideosJson() {
            org.json.JSONArray result = new org.json.JSONArray();
            java.io.File dir = new java.io.File(getFilesDir(), "dream-gallery");
            java.io.File[] files = dir.listFiles();
            if (files != null) for (java.io.File file : files) {
                String lower = file.getName().toLowerCase(java.util.Locale.ROOT);
                if (!file.isFile() || !lower.endsWith(".mp4")) continue;
                // Los videos incluidos ya aparecen una vez en la sección gratuita.
                // Ocultar sus copias privadas (y sus nombres históricos duplicados)
                // de la lista de archivos personales, sin borrarlas: la alarma las usa.
                if ("dreamclock-free-1.mp4".equals(lower)
                        || "dreamclock-free-2.mp4".equals(lower)
                        || "dream_clock_video_vertical_ajustado.mp4".equals(lower)
                        || "images.mp4".equals(lower)) continue;
                try {
                    org.json.JSONObject item = new org.json.JSONObject();
                    item.put("name", file.getName());
                    item.put("path", file.getAbsolutePath());
                    result.put(item);
                } catch (Exception ignored) {}
            }
            return result.toString();
        }
        @JavascriptInterface public void openGalleryImagePicker() {
            runOnUiThread(() -> {
                try {
                    Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    pick.addCategory(Intent.CATEGORY_OPENABLE);
                    pick.setType("image/*");
                    pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivityForResult(Intent.createChooser(pick, "Elegí una imagen para DREAM CLOCK"), PICK_GALLERY_IMAGE);
                } catch (ActivityNotFoundException e) {
                    android.widget.Toast.makeText(MainActivity.this, "No se encontró un selector de imágenes.", android.widget.Toast.LENGTH_LONG).show();
                }
            });
        }
        @JavascriptInterface public String getGalleryImagesJson() {
            org.json.JSONArray result = new org.json.JSONArray();
            java.io.File dir = new java.io.File(getFilesDir(), "dream-gallery");
            java.io.File[] files = dir.listFiles();
            if (files != null) {
                java.util.Arrays.sort(files, (a,b) -> Long.compare(b.lastModified(), a.lastModified()));
                for (java.io.File file : files) {
                    String lower = file.getName().toLowerCase(java.util.Locale.ROOT);
                    if (!file.isFile() || lower.endsWith(".mp4") || lower.endsWith(".mov") || lower.endsWith(".m4v")) continue;
                    try {
                        org.json.JSONObject item = new org.json.JSONObject();
                        item.put("name", file.getName());
                        item.put("path", file.getAbsolutePath());
                        item.put("uri", Uri.fromFile(file).toString());
                        result.put(item);
                    } catch (Exception ignored) {}
                }
            }
            return result.toString();
        }
        @JavascriptInterface public boolean deleteGalleryImage(String path) {
            try {
                java.io.File dir = new java.io.File(getFilesDir(), "dream-gallery").getCanonicalFile();
                java.io.File target = new java.io.File(path).getCanonicalFile();
                if (!target.getParentFile().equals(dir)) return false;
                return !target.exists() || target.delete();
            } catch (Exception e) { return false; }
        }
        @JavascriptInterface public void clearSelectedAudio() { getSharedPreferences(PREFS, MODE_PRIVATE).edit().remove(AUDIO_URI).apply(); }
        @JavascriptInterface public void openAudioPicker() {
            runOnUiThread(() -> {
                try {
                    Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    pick.addCategory(Intent.CATEGORY_OPENABLE);
                    pick.setType("audio/*");
                    pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivityForResult(Intent.createChooser(pick, "Elegí una canción o sonido"), PICK_AUDIO);
                } catch (ActivityNotFoundException e) {
                    android.widget.Toast.makeText(MainActivity.this, "No se encontró un selector de archivos en el teléfono.", android.widget.Toast.LENGTH_LONG).show();
                }
            });
        }
        @JavascriptInterface public String getAlarmDiagnostic() { return AlarmDiagnostics.get(MainActivity.this); }
        @JavascriptInterface public String getStoreProductsJson() { return billing == null ? "[]" : billing.productsJson(); }
        @JavascriptInterface public void refreshStoreProducts() { if (billing != null) billing.refreshProducts(); }
        @JavascriptInterface public String getStoreEntitlementsJson() { return billing == null ? "{}" : billing.entitlementsJson(); }
        @JavascriptInterface public boolean buyStoreProduct(String productId) { return billing != null && billing.buy(productId); }
        @JavascriptInterface public void restoreStorePurchases() { if (billing != null) billing.restore(); }
        @JavascriptInterface public void logAlarmPetSelection(int alarmId,String requestedPet,String dropdownPet,String optionLabel,String optionAssetId,String storedAssetId,String resolvedAssetId) {
            String details="PET_SELECTION_CAPTURE id="+alarmId
                +" requested="+(requestedPet==null?"":requestedPet)
                +" dropdown="+(dropdownPet==null?"":dropdownPet)
                +" option="+(optionLabel==null?"":optionLabel.replace("\\n"," "))
                +" optionAssetId="+(optionAssetId==null?"":optionAssetId)
                +" storedAssetId="+(storedAssetId==null?"":storedAssetId)
                +" resolvedAssetId="+(resolvedAssetId==null?"":resolvedAssetId);
            AlarmDiagnostics.add(MainActivity.this,details);
        }
        // The visual snapshot is stored inside the same alarms_json row as the alarm ID/time.
        // This removes the second lookup key that could be shared by two historical duplicate IDs.
        @JavascriptInterface public String getAlarmAppearance(int alarmId) {
            if(alarmId<=0)return "";
            org.json.JSONObject alarm=AlarmStore.get(MainActivity.this,alarmId);
            if(alarm!=null){
                org.json.JSONObject embedded=alarm.optJSONObject("appearance");
                if(embedded!=null){
                    int storedId=embedded.optInt("alarmId",alarmId);
                    if(storedId!=alarmId){
                        AlarmDiagnostics.add(MainActivity.this,"APPEARANCE_READ_ID_MISMATCH expected="+alarmId+" stored="+storedId);
                        return "";
                    }
                    return embedded.toString();
                }
            }
            // Compatibility fallback for alarms not yet migrated.
            String legacy=getSharedPreferences(PREFS,MODE_PRIVATE)
                .getString("alarm_presentation_"+alarmId,"");
            if(legacy==null||legacy.trim().isEmpty())return "";
            try{
                org.json.JSONObject appearance=new org.json.JSONObject(legacy);
                return appearance.optInt("alarmId",alarmId)==alarmId?appearance.toString():"";
            }catch(Exception e){
                android.util.Log.e("DREAMCLOCK_APPEARANCE","Snapshot visual antiguo inválido para alarma "+alarmId,e);
                return "";
            }
        }
        @JavascriptInterface public boolean saveAlarmAppearance(int alarmId,String json) {
            if(alarmId<=0||json==null||json.length()>12000)return false;
            try{
                org.json.JSONObject appearance=new org.json.JSONObject(json);
                if(appearance.has("alarmId")&&appearance.optInt("alarmId",-1)!=alarmId)return false;
                appearance.put("alarmId",alarmId);
                appearance.put("schemaVersion",3);
                appearance.put("savedAt",System.currentTimeMillis());

                org.json.JSONArray alarms=AlarmStore.all(MainActivity.this);
                boolean found=false;
                for(int i=0;i<alarms.length();i++){
                    org.json.JSONObject alarm=alarms.optJSONObject(i);
                    if(alarm==null||alarm.optInt("id")!=alarmId)continue;
                    alarm.put("appearance",appearance);
                    found=true;
                    break;
                }
                if(!found){
                    AlarmDiagnostics.add(MainActivity.this,"APPEARANCE_SAVE_ABORT alarm_not_found id="+alarmId);
                    return false;
                }

                android.content.SharedPreferences prefs=getSharedPreferences(PREFS,MODE_PRIVATE);
                boolean committed=prefs.edit().putString("alarms_json",alarms.toString()).commit();
                org.json.JSONObject verifyAlarm=AlarmStore.get(MainActivity.this,alarmId);
                org.json.JSONObject verify=verifyAlarm==null?null:verifyAlarm.optJSONObject("appearance");
                boolean verified=committed&&verify!=null&&appearance.toString().equals(verify.toString());
                if(verified)prefs.edit().remove("alarm_presentation_"+alarmId).commit();

                String pet=appearance.optString("petAssetId",appearance.optString("pet",""));
                String summary="APPEARANCE_SAVE id="+alarmId+" verified="+verified+" pet="+pet
                    +" petPath="+appearance.optString("petAssetPath","")
                    +" image="+!appearance.optString("galleryImagePath","").isEmpty()
                    +" video="+!appearance.optString("galleryVideoPath","").isEmpty();
                AlarmDiagnostics.add(MainActivity.this,summary);
                android.util.Log.i("DREAMCLOCK_APPEARANCE",summary);
                return verified;
            }catch(Exception e){
                android.util.Log.e("DREAMCLOCK_APPEARANCE","No se pudo guardar la presentación visual de la alarma "+alarmId,e);
                AlarmDiagnostics.add(MainActivity.this,"APPEARANCE_SAVE_ERROR id="+alarmId+" "+e.getClass().getSimpleName());
                return false;
            }
        }
        @JavascriptInterface public boolean clearAlarmAppearance(int alarmId) {
            if(alarmId<=0)return false;
            boolean embedded=false;
            try{
                org.json.JSONArray alarms=AlarmStore.all(MainActivity.this);
                for(int i=0;i<alarms.length();i++){
                    org.json.JSONObject alarm=alarms.optJSONObject(i);
                    if(alarm==null||alarm.optInt("id")!=alarmId)continue;
                    alarm.remove("appearance");
                    embedded=getSharedPreferences(PREFS,MODE_PRIVATE)
                        .edit().putString("alarms_json",alarms.toString()).commit();
                    break;
                }
            }catch(Exception e){
                android.util.Log.e("DREAMCLOCK_APPEARANCE","No se pudo borrar apariencia de alarma "+alarmId,e);
            }
            boolean legacy=getSharedPreferences(PREFS,MODE_PRIVATE)
                .edit().remove("alarm_presentation_"+alarmId).commit();
            return embedded||legacy;
        }
        @JavascriptInterface public String getAlarmDays() {
            int mask = getSharedPreferences(PREFS, MODE_PRIVATE).getInt("alarm_days_mask", 0);
            StringBuilder days = new StringBuilder();
            for (int day = 1; day <= 7; day++) {
                if ((mask & (1 << day)) != 0) {
                    if (days.length() > 0) days.append(",");
                    days.append(day);
                }
            }
            return days.toString();
        }
        @JavascriptInterface public void previewSelectedAudio(int volumePercent, String fallbackTone) {
            runOnUiThread(() -> {
                stopNativePreview();
                java.io.File saved = new java.io.File(new java.io.File(getFilesDir(), "alarm-audio"), "selected-alarm-audio");
                try {
                    previewPlayer = new MediaPlayer();
                    String selectedUri = getSharedPreferences(PREFS, MODE_PRIVATE).getString(AUDIO_URI, null);
                    if (selectedUri != null && !selectedUri.trim().isEmpty()) {
                        // Usar exactamente la misma URI persistida que usa AlarmSoundService.
                        previewPlayer.setDataSource(MainActivity.this, Uri.parse(selectedUri));
                    } else if (saved.isFile() && saved.length() > 0) {
                        previewPlayer.setDataSource(saved.getAbsolutePath());
                    } else {
                        if (fallbackTone == null || fallbackTone.contains("/") || fallbackTone.contains("..")) {
                            throw new IllegalArgumentException("Nombre de sonido inválido");
                        }
                        java.io.File cached = new java.io.File(getCacheDir(), "dream_preview_" + fallbackTone.hashCode() + ".mp3");
                        try (java.io.InputStream in = getAssets().open(fallbackTone);
                             java.io.FileOutputStream out = new java.io.FileOutputStream(cached)) {
                            byte[] buffer = new byte[8192]; int count;
                            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
                        }
                        previewPlayer.setDataSource(cached.getAbsolutePath());
                    }
                    float volume = Math.max(0, Math.min(100, volumePercent)) / 100f;
                    previewPlayer.setAudioAttributes(new android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC).build());
                    previewPlayer.setVolume(volume, volume);
                    previewPlayer.setOnCompletionListener(mp -> stopNativePreview());
                    previewPlayer.setOnErrorListener((mp, what, extra) -> { stopNativePreview(); android.widget.Toast.makeText(MainActivity.this, "No se pudo reproducir la vista previa del audio.", android.widget.Toast.LENGTH_LONG).show(); return true; });
                    previewPlayer.setOnPreparedListener(mp -> mp.start());
                    previewPlayer.prepareAsync();
                } catch (Exception e) {
                    stopNativePreview();
                    android.widget.Toast.makeText(MainActivity.this, "Error al probar el audio: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                }
            });
        }
        @JavascriptInterface public void stopSelectedAudioPreview() {
            runOnUiThread(() -> stopNativePreview());
        }
        @JavascriptInterface public boolean hasSelectedAudio() {
            String uri = getSharedPreferences(PREFS, MODE_PRIVATE).getString(AUDIO_URI, null);
            java.io.File saved = new java.io.File(new java.io.File(getFilesDir(), "alarm-audio"), "selected-alarm-audio");
            return uri != null && saved.isFile() && saved.length() > 0;
        }
    }
}
