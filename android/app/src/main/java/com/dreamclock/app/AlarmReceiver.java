package com.dreamclock.app;

import android.app.*;
import android.content.*;
import android.os.Build;

public class AlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        Intent service = new Intent(context, AlarmSoundService.class);
        service.putExtras(intent);
        if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(service);
        else context.startService(service);

        Intent screen = new Intent(context, AlarmActivity.class);
        screen.putExtras(intent);
        screen.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent full = PendingIntent.getActivity(context, 714, screen,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(context, "dream_alarm")
            : new Notification.Builder(context).setPriority(Notification.PRIORITY_MAX);
        b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("DREAM CLOCK").setContentText("¡Es hora de despertar!")
            .setCategory(Notification.CATEGORY_ALARM).setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(true).setFullScreenIntent(full, true).setContentIntent(full);
        Intent stop = new Intent(context, AlarmStopReceiver.class);
        PendingIntent stopPi = PendingIntent.getBroadcast(context, 715, stop,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        b.addAction(android.R.drawable.ic_menu_close_clear_cancel, "APAGAR ALARMA", stopPi);
        ((NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE)).notify(713, b.build());
    }
}
