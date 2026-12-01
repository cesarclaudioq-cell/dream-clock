package com.dreamclock.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.util.Calendar;

public final class AlarmScheduler {
    private AlarmScheduler() {}
    public static boolean scheduleNext(Context context, long afterMillis) {
        android.content.SharedPreferences prefs = context.getSharedPreferences("dream_clock", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("alarm_enabled", false)) return false;
        String time = prefs.getString("alarm_time", "");
        if (time == null || !time.matches("\\d{2}:\\d{2}")) return false;
        String[] parts = time.split(":");
        int mask = prefs.getInt("alarm_days_mask", 0);
        Calendar candidate = Calendar.getInstance();
        candidate.set(Calendar.HOUR_OF_DAY, Integer.parseInt(parts[0]));
        candidate.set(Calendar.MINUTE, Integer.parseInt(parts[1]));
        candidate.set(Calendar.SECOND, 0);
        candidate.set(Calendar.MILLISECOND, 0);
        boolean found = false;
        for (int offset = 0; offset <= 7; offset++) {
            Calendar c = (Calendar) candidate.clone();
            c.add(Calendar.DAY_OF_YEAR, offset);
            if ((mask == 0 && offset == 0 && c.getTimeInMillis() > afterMillis)
                || (mask == 0 && offset == 1)
                || (mask != 0 && (mask & (1 << c.get(Calendar.DAY_OF_WEEK))) != 0 && c.getTimeInMillis() > afterMillis)) {
                candidate = c; found = true; break;
            }
        }
        if (!found) return false;
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null || (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms())) return false;
        Intent alarm = new Intent(context, AlarmReceiver.class);
        alarm.putExtra("pet", prefs.getString(MainActivity.ALARM_PET, "🐕"));
        alarm.putExtra("accessory", prefs.getString(MainActivity.ALARM_ACCESSORY, ""));
        alarm.putExtra("volume", prefs.getString(MainActivity.ALARM_VOLUME, "50"));
        alarm.putExtra("tone", prefs.getString(MainActivity.ALARM_TONE, ""));
        String audio = prefs.getString("selected_audio_uri", null);
        if (audio != null) alarm.putExtra("audioUri", audio);
        PendingIntent pi = PendingIntent.getBroadcast(context, 711, alarm,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        PendingIntent show = PendingIntent.getActivity(context, 712,
            new Intent(context, MainActivity.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.setAlarmClock(new AlarmManager.AlarmClockInfo(candidate.getTimeInMillis(), show), pi);
        prefs.edit().putLong(MainActivity.ALARM_AT, candidate.getTimeInMillis()).apply();
        return true;
    }
}
