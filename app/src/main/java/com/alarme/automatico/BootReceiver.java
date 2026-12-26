package com.alarme.automatico;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {

            boolean ativo = context.getSharedPreferences(
                "alarme", Context.MODE_PRIVATE
            ).getBoolean("ativo", false);

            if (ativo) {
                AlarmScheduler.scheduleNext(context);
            }
        }
    }
}
