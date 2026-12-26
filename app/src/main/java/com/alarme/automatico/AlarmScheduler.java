package com.alarme.automatico;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        boolean ativo = context.getSharedPreferences(
            "alarme", Context.MODE_PRIVATE
        ).getBoolean("ativo", false);

        if (!ativo) return;

        String channelId = "alarme_canal";

        NotificationManager manager =
            (NotificationManager) context.getSystemService(
                Context.NOTIFICATION_SERVICE
            );

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                channelId,
                "Alarme automático",
                NotificationManager.IMPORTANCE_HIGH
            );

            channel.enableVibration(true);
            manager.createNotificationChannel(channel);
        }

        Notification.Builder builder;

        if (Build.VERSION.SDK_INT >= 26) {
            builder = new Notification.Builder(context, channelId);
        } else {
            builder = new Notification.Builder(context);
            builder.setPriority(Notification.PRIORITY_HIGH);
        }

        Notification notification = builder
            .setContentTitle("ALARME AUTOMÁTICO")
            .setContentText("Chegou a hora!")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setAutoCancel(true)
            .setDefaults(Notification.DEFAULT_ALL)
            .build();

        manager.notify(1, notification);

        AlarmScheduler.scheduleNext(context);
    }
}
