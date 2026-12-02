package com.dreamclock.app;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Persistent, bounded diagnostic trail for alarm delivery and playback. */
public final class AlarmDiagnostics {
    private static final String PREFS = "dream_clock";
    private static final String KEY = "alarm_debug_log";
    private static final int MAX_CHARS = 7000;
    private AlarmDiagnostics() {}

    public static synchronized void add(Context context, String message) {
        try {
            SharedPreferences p = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String stamp = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
            String old = p.getString(KEY, "");
            String next = old + (old.isEmpty() ? "" : "\\n") + stamp + "  " + message;
            if (next.length() > MAX_CHARS) next = next.substring(next.length() - MAX_CHARS);
            p.edit().putString(KEY, next).putString("alarm_debug", message).commit();
        } catch (Exception ignored) {}
    }

    public static String get(Context context) {
        SharedPreferences p = context.getApplicationContext()
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String log = p.getString(KEY, "");
        if (log == null || log.trim().isEmpty())
            return p.getString("alarm_debug", "Todavía no hay eventos registrados.");
        return log;
    }
}