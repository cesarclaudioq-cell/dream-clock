package com.dreamclock.app;

import android.app.*;
import android.content.*;

public class AlarmStopReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        int id = i == null ? -1 : i.getIntExtra("alarmId", -1);
        String action = i == null ? "null" : String.valueOf(i.getAction());

        // Registrar el origen de cada apagado: esta es la ruta que puede detener
        // el servicio unos segundos después de haber empezado a sonar.
        AlarmDiagnostics.add(c, "STOP_RECEIVER_ENTERED id=" + id
            + " action=" + action
            + " component=" + (i == null || i.getComponent() == null
                ? "unknown" : i.getComponent().flattenToShortString()));

        c.stopService(new Intent(c, AlarmSoundService.class));

        NotificationManager nm = (NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null && id >= 0) nm.cancel(16000 + id);
        if (nm != null && id == -2) nm.cancel(15998);
        if (nm != null) {
            nm.cancel(713);
            nm.cancel(716);
        }

        Intent close = new Intent(c, AlarmActivity.class);
        close.setAction("com.dreamclock.app.CLOSE_ALARM");
        close.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        c.startActivity(close);
    }
}
