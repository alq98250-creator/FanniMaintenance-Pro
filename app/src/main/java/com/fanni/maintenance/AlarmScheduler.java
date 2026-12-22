package com.fanni.maintenance;
import android.app.*;
import android.content.*;
import android.os.Build;
public class AlarmScheduler {
    public static void schedule(Context c,long id,String title,long at) {
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        Intent in=new Intent(c,AlarmReceiver.class).putExtra("id",id).putExtra("title",title);
        PendingIntent pi=PendingIntent.getBroadcast(c,(int)id,in,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);
        else if(Build.VERSION.SDK_INT>=23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);
        else am.setExact(AlarmManager.RTC_WAKEUP,at,pi);
    }
    public static void cancel(Context c,long id) {
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        Intent in=new Intent(c,AlarmReceiver.class);
        PendingIntent pi=PendingIntent.getBroadcast(c,(int)id,in,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
    }
}
