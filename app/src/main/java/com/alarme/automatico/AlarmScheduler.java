package com.alarme.automatico;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import java.util.Calendar;

public class AlarmScheduler {

    public static void scheduleNext(Context context) {

        Calendar now = Calendar.getInstance();
        Calendar next = (Calendar) now.clone();

        int minute = now.get(Calendar.MINUTE);

        if (minute < 29) {
            next.set(Calendar.MINUTE, 29);
        } else if (minute < 59) {
            next.set(Calendar.MINUTE, 59);
        } else {
            next.add(Calendar.HOUR_OF_DAY, 1);
            next.set(Calendar.MINUTE, 29);
        }

        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);

        Intent intent = new Intent(context, AlarmReceiver.class);

        PendingIntent pending = PendingIntent.getBroadcast(
            context, 100, intent,
            PendingIntent.FLAG_UPDATE_CURRENT |
            PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager manager =
            (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        manager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            next.getTimeInMillis(),
            pending
        );
    }

    public static void cancel(Context context) {
        Intent intent = new Intent(context, AlarmReceiver.class);

        PendingIntent pending = PendingIntent.getBroadcast(
            context, 100, intent,
            PendingIntent.FLAG_UPDATE_CURRENT |
            PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager manager =
            (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        manager.cancel(pending);
    }
}
