package com.fanni.maintenance;
import android.content.*;
import android.app.*;
public class ConfirmAlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c,Intent i) {
        long id=i.getLongExtra("id",0);
        AlarmScheduler.cancel(c,id);
        NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.cancel((int)id);
    }
}
