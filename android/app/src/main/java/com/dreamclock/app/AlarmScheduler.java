package com.dreamclock.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Calendar;

public final class AlarmScheduler {
    private AlarmScheduler(){}
    private static int request(int id){return 1000+id;}
    public static void cancel(Context c,int id){
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        Intent i=new Intent(c,AlarmReceiver.class);
        PendingIntent pi=PendingIntent.getBroadcast(c,request(id),i,PendingIntent.FLAG_NO_CREATE|PendingIntent.FLAG_IMMUTABLE);
        if(pi!=null){if(am!=null)am.cancel(pi);pi.cancel();}
    }
    public static boolean scheduleNext(Context c,int id,long after){
        JSONObject o=AlarmStore.get(c,id);if(o==null||!o.optBoolean("enabled",false))return false;
        String time=o.optString("time","");if(!time.matches("(?:[01]\\d|2[0-3]):[0-5]\\d"))return false;
        String[] p=time.split(":");int mask=o.optInt("daysMask",0);
        Calendar base=Calendar.getInstance();base.set(Calendar.HOUR_OF_DAY,Integer.parseInt(p[0]));base.set(Calendar.MINUTE,Integer.parseInt(p[1]));base.set(Calendar.SECOND,0);base.set(Calendar.MILLISECOND,0);
        Calendar chosen=null;
        for(int d=0;d<=7;d++){Calendar x=(Calendar)base.clone();x.add(Calendar.DAY_OF_YEAR,d);
            boolean match=mask==0 ? (d==0&&x.getTimeInMillis()>after)||(d==1) : ((mask&(1<<x.get(Calendar.DAY_OF_WEEK)))!=0&&x.getTimeInMillis()>after);
            if(match){chosen=x;break;}
        }
        if(chosen==null)return false;
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        if(am==null){AlarmDiagnostics.add(c,"SCHEDULE_FAILED: AlarmManager nulo id="+id);return false;}
        if(Build.VERSION.SDK_INT>=31&&!am.canScheduleExactAlarms()){AlarmDiagnostics.add(c,"SCHEDULE_FAILED: falta permiso exact alarms id="+id);return false;}
        Intent alarm=new Intent(c,AlarmReceiver.class);alarm.putExtra("alarmId",id);
        alarm.putExtra("pet",o.optString("pet","🐕"));alarm.putExtra("accessory",o.optString("accessory",""));
        alarm.putExtra("volume",o.optString("volume","50"));alarm.putExtra("tone",o.optString("tone",""));
        if(o.has("audioUri"))alarm.putExtra("audioUri",o.optString("audioUri"));
        if(o.has("galleryImagePath"))alarm.putExtra("galleryImagePath",o.optString("galleryImagePath"));
        if(o.has("galleryVideoPath"))alarm.putExtra("galleryVideoPath",o.optString("galleryVideoPath"));
        PendingIntent pi=PendingIntent.getBroadcast(c,request(id),alarm,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        PendingIntent show=PendingIntent.getActivity(c,12000+id,new Intent(c,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        am.setAlarmClock(new AlarmManager.AlarmClockInfo(chosen.getTimeInMillis(),show),pi);
        AlarmDiagnostics.add(c,"ALARM_SCHEDULED id="+id+" at="+chosen.getTime()+" exact=true");
        return true;
    }
    public static void scheduleAll(Context c){
        JSONArray a=AlarmStore.all(c);
        for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&o.optBoolean("enabled",false))scheduleNext(c,o.optInt("id"),System.currentTimeMillis());}
    }
}