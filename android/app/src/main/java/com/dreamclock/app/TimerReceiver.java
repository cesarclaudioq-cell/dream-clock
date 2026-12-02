package com.dreamclock.app;

import android.app.*;
import android.content.*;
import android.os.Build;

public class TimerReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        Intent service = new Intent(context, AlarmSoundService.class);
        if (intent != null) service.putExtras(intent);
        if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(service);
        else context.startService(service);

        Intent screen = new Intent(context, AlarmActivity.class);
        if (intent != null) screen.putExtras(intent);
        screen.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent full = PendingIntent.getActivity(context, 890, screen,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent stop = new Intent(context, AlarmStopReceiver.class);
        stop.putExtra("alarmId", -2);
        PendingIntent stopPi = PendingIntent.getBroadcast(context, 891, stop,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder b = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(context, "dream_alarm")
            : new Notification.Builder(context).setPriority(Notification.PRIORITY_MAX);
        b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("DREAM CLOCK · Temporizador")
            .setContentText("¡El tiempo terminó!")
            .setCategory(Notification.CATEGORY_ALARM)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(true).setFullScreenIntent(full, true).setContentIntent(full)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "APAGAR", stopPi);
        NotificationManager nm = (NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(15998, b.build());
        context.getSharedPreferences("dream_clock", Context.MODE_PRIVATE).edit().remove("timer_alarm_at").remove("timer_tone").remove("timer_volume").remove("timer_pet").remove("timer_accessory").apply();
    }
}
