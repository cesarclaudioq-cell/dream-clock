package com.dreamclock.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

public final class AlarmStore {
    private static final String PREFS="dream_clock", KEY="alarms_json";
    private AlarmStore(){}
    private static SharedPreferences prefs(Context c){return c.getSharedPreferences(PREFS,Context.MODE_PRIVATE);}
    public static synchronized JSONArray all(Context c){
        try {
            SharedPreferences p=prefs(c);
            String raw=p.getString(KEY,null);
            JSONArray alarms;
            if(raw==null){
                alarms=new JSONArray();
                if(p.getBoolean("alarm_enabled",false)){
                    JSONObject old=new JSONObject();
                    old.put("id",1);old.put("time",p.getString("alarm_time","07:00"));
                    old.put("pet",p.getString(MainActivity.ALARM_PET,"🐕"));
                    old.put("accessory",p.getString(MainActivity.ALARM_ACCESSORY,""));
                    old.put("volume",p.getString(MainActivity.ALARM_VOLUME,"50"));
                    old.put("tone",p.getString(MainActivity.ALARM_TONE,""));
                    old.put("daysMask",p.getInt("alarm_days_mask",0));old.put("enabled",true);
                    String audio=p.getString("selected_audio_uri",null);if(audio!=null)old.put("audioUri",audio);
                    alarms.put(old);
                }
            } else {
                alarms=new JSONArray(raw);
            }
            int maxId=0;
            for(int i=0;i<alarms.length();i++){
                JSONObject alarm=alarms.optJSONObject(i);
                if(alarm!=null)maxId=Math.max(maxId,alarm.optInt("id",0));
            }
            int storedNext=Math.max(1,p.getInt("next_alarm_id",1));
            int safeNext=Math.max(storedNext,maxId+1);
            if(raw==null || safeNext!=storedNext){
                boolean saved=p.edit().putString(KEY,alarms.toString())
                    .putInt("next_alarm_id",safeNext).commit();
                if(!saved)android.util.Log.e("DREAMCLOCK_APPEARANCE","No se pudo reconciliar el próximo ID de alarma");
            }
            return alarms;
        } catch(Exception e){
            android.util.Log.e("DREAMCLOCK_APPEARANCE","No se pudo leer el registro de alarmas",e);
            return new JSONArray();
        }
    }
    private static String safeVideoPath(Context c,String requested){
        try{
            String candidate=requested==null||requested.trim().isEmpty()
                ? prefs(c).getString("selected_gallery_video_path","") : requested;
            if(candidate==null||candidate.trim().isEmpty())return null;
            java.io.File dir=new java.io.File(c.getFilesDir(),"dream-gallery").getCanonicalFile();
            java.io.File video=new java.io.File(candidate).getCanonicalFile();
            if(video.getParentFile().equals(dir)&&video.isFile()&&video.length()>0
                    &&video.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".mp4"))
                return video.getAbsolutePath();
        }catch(Exception e){
            android.util.Log.e("DREAMCLOCK_VIDEO","Ruta de video inválida al guardar alarma",e);
        }
        return null;
    }
    public static synchronized JSONObject get(Context c,int id){
        JSONArray a=all(c); for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&o.optInt("id")==id)return o;} return null;
    }
    public static synchronized JSONObject getAppearance(Context c,int id){
        JSONObject alarm=get(c,id);
        if(alarm==null)return null;
        JSONObject appearance=alarm.optJSONObject("appearance");
        if(appearance==null || appearance.optInt("alarmId",id)!=id)return null;
        try{return new JSONObject(appearance.toString());}catch(Exception e){return null;}
    }
    public static synchronized boolean saveAppearance(Context c,int id,JSONObject appearance){
        if(id<=0 || appearance==null)return false;
        try{
            JSONArray alarms=all(c);
            for(int i=0;i<alarms.length();i++){
                JSONObject alarm=alarms.optJSONObject(i);
                if(alarm==null || alarm.optInt("id")!=id)continue;
                JSONObject copy=new JSONObject(appearance.toString());
                if(copy.has("alarmId") && copy.optInt("alarmId",-1)!=id)return false;
                copy.put("alarmId",id);
                alarm.put("appearance",copy);
                return prefs(c).edit().putString(KEY,alarms.toString()).commit();
            }
        }catch(Exception e){
            android.util.Log.e("DREAMCLOCK_APPEARANCE","No se pudo guardar la apariencia dentro de la alarma "+id,e);
        }
        return false;
    }
    public static synchronized boolean clearAppearance(Context c,int id){
        if(id<=0)return false;
        try{
            JSONArray alarms=all(c);
            for(int i=0;i<alarms.length();i++){
                JSONObject alarm=alarms.optJSONObject(i);
                if(alarm==null || alarm.optInt("id")!=id)continue;
                alarm.remove("appearance");
                return prefs(c).edit().putString(KEY,alarms.toString()).commit();
            }
        }catch(Exception e){
            android.util.Log.e("DREAMCLOCK_APPEARANCE","No se pudo limpiar la apariencia de la alarma "+id,e);
        }
        return false;
    }
    public static synchronized int add(Context c,String time,String pet,String accessory,String volume,String tone,String days,String reminder,boolean speakReminder,String reminderVolume,String galleryImagePath,String galleryVideoPath,boolean showEffects){
        try{
            if(time==null||!time.matches("(?:[01]\\d|2[0-3]):[0-5]\\d"))return 0;
            JSONArray a=all(c);
            int id=Math.max(1,prefs(c).getInt("next_alarm_id",1));
            for(int i=0;i<a.length();i++){
                JSONObject existing=a.optJSONObject(i);
                if(existing!=null)id=Math.max(id,existing.optInt("id",0)+1);
            }
            JSONObject o=new JSONObject();o.put("id",id);o.put("time",time);o.put("pet",pet);o.put("accessory",accessory);o.put("volume",volume);o.put("tone",tone);
            int mask=0;if(days!=null&&!days.trim().isEmpty())for(String d:days.split(",")){int n=Integer.parseInt(d.trim());if(n>=1&&n<=7)mask|=1<<n;}
            o.put("daysMask",mask);o.put("enabled",true);o.put("reminder",reminder==null?"":reminder.trim());o.put("speakReminder",speakReminder);o.put("reminderVolume",reminderVolume==null?"80":reminderVolume);o.put("showEffects",showEffects);
            if(galleryImagePath!=null&&!galleryImagePath.trim().isEmpty()){
                try{
                    java.io.File dir=new java.io.File(c.getFilesDir(),"dream-gallery").getCanonicalFile();
                    java.io.File image=new java.io.File(galleryImagePath).getCanonicalFile();
                    if(image.getParentFile().equals(dir)&&image.isFile())o.put("galleryImagePath",image.getAbsolutePath());
                }catch(Exception ignored){}
            }
            String safeVideo=safeVideoPath(c,galleryVideoPath);
            if(safeVideo!=null)o.put("galleryVideoPath",safeVideo);
            android.util.Log.i("DREAMCLOCK_VIDEO","AlarmStore.add id="+id+" video="+safeVideo);
            String audio=prefs(c).getString("selected_audio_uri",null);if(audio!=null)o.put("audioUri",audio);
            a.put(o);
            boolean committed=prefs(c).edit().putString(KEY,a.toString()).putInt("next_alarm_id",id+1).commit();
            return committed?id:0;
        }catch(Exception e){return 0;}
    }
    public static synchronized boolean update(Context c,int id,String time,String pet,String accessory,String volume,String tone,String days,String reminder,boolean speakReminder,String reminderVolume,String galleryImagePath,String galleryVideoPath,boolean showEffects){
        try{
            if(time==null||!time.matches("(?:[01]\\d|2[0-3]):[0-5]\\d"))return false;
            JSONArray a=all(c); boolean found=false;
            for(int i=0;i<a.length();i++){
                JSONObject o=a.optJSONObject(i); if(o==null||o.optInt("id")!=id)continue;
                o.put("time",time);o.put("pet",pet==null?"":pet);o.put("accessory",accessory==null?"":accessory);
                o.put("volume",volume);o.put("tone",tone);
                int mask=0;if(days!=null&&!days.trim().isEmpty())for(String d:days.split(",")){int n=Integer.parseInt(d.trim());if(n>=1&&n<=7)mask|=1<<n;}
                o.put("daysMask",mask);o.put("reminder",reminder==null?"":reminder.trim());o.put("speakReminder",speakReminder);
                o.put("reminderVolume",reminderVolume==null?"80":reminderVolume);o.put("showEffects",showEffects);
                if(galleryImagePath!=null&&!galleryImagePath.trim().isEmpty()){
                    try{
                        java.io.File dir=new java.io.File(c.getFilesDir(),"dream-gallery").getCanonicalFile();
                        java.io.File image=new java.io.File(galleryImagePath).getCanonicalFile();
                        if(image.getParentFile().equals(dir)&&image.isFile())o.put("galleryImagePath",image.getAbsolutePath());
                        else o.remove("galleryImagePath");
                    }catch(Exception ignored){o.remove("galleryImagePath");}
                }else if(galleryImagePath!=null){
                    o.remove("galleryImagePath");
                }
                String safeVideo=safeVideoPath(c,galleryVideoPath);
                if(safeVideo!=null)o.put("galleryVideoPath",safeVideo);else o.remove("galleryVideoPath");
                android.util.Log.i("DREAMCLOCK_VIDEO","AlarmStore.update id="+id+" video="+safeVideo);
            String audio=prefs(c).getString("selected_audio_uri",null);if(audio!=null)o.put("audioUri",audio);
                found=true;break;
            }
            if(found)prefs(c).edit().putString(KEY,a.toString()).apply();
            return found;
        }catch(Exception e){return false;}
    }
    public static synchronized boolean setEnabled(Context c,int id,boolean enabled){
        JSONArray a=all(c);boolean found=false;
        for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&o.optInt("id")==id){o.remove("enabled");try{o.put("enabled",enabled);}catch(Exception ignored){}found=true;}}
        if(found)prefs(c).edit().putString(KEY,a.toString()).apply();return found;
    }
    public static synchronized boolean delete(Context c,int id){
        JSONArray old=all(c),next=new JSONArray();boolean found=false;
        for(int i=0;i<old.length();i++){JSONObject o=old.optJSONObject(i);if(o!=null&&o.optInt("id")==id)found=true;else if(o!=null)next.put(o);}
        if(found)prefs(c).edit().putString(KEY,next.toString()).apply();return found;
    }
    public static synchronized String json(Context c){return all(c).toString();}
}