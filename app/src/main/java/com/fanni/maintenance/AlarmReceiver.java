package com.fanni.maintenance;

import android.app.*;
import android.content.*;
import android.os.Build;

public class AlarmReceiver extends BroadcastReceiver {
    public static final String CHANNEL="fanni_appointments";
    @Override public void onReceive(Context c, Intent i) {
        NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        if(Build.VERSION.SDK_INT>=26) {
            NotificationChannel ch=new NotificationChannel(CHANNEL,"مواعيد الصيانة",NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("تنبيهات مواعيد استلام وتسليم الأجهزة");
            ch.enableVibration(true);
            nm.createNotificationChannel(ch);
        }
        long id=i.getLongExtra("id",0);
        Intent confirm=new Intent(c,ConfirmAlarmReceiver.class).putExtra("id",id);
        PendingIntent action=PendingIntent.getBroadcast(c,(int)id,confirm,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,CHANNEL):new Notification.Builder(c);
        Notification n=b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
          .setContentTitle("موعد صيانة")
          .setContentText(i.getStringExtra("title"))
          .setPriority(Notification.PRIORITY_MAX).setOngoing(true)
          .addAction(android.R.drawable.ic_menu_save,"تأكيد الموعد",action).build();
        nm.notify((int)id,n);
        AlarmScheduler.schedule(c,id,i.getStringExtra("title"),System.currentTimeMillis()+60000);
    }
}
