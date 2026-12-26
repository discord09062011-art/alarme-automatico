package com.alarme.automatico;

import android.app.Activity;
import android.app.AlarmManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.Manifest;
import android.content.pm.PackageManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 60, 40, 40);

        TextView title = new TextView(this);
        title.setText("ALARME AUTOMÁTICO");
        title.setTextSize(25);

        TextView info = new TextView(this);
        info.setText("\nAlarme automático nos minutos 29 e 59 de todas as horas.");
        info.setTextSize(17);

        Button start = new Button(this);
        start.setText("ATIVAR ALARME");

        Button stop = new Button(this);
        stop.setText("DESATIVAR ALARME");

        layout.addView(title);
        layout.addView(info);
        layout.addView(start);
        layout.addView(stop);

        setContentView(layout);

        start.setOnClickListener(v -> {
            getSharedPreferences("alarme", MODE_PRIVATE)
                .edit().putBoolean("ativo", true).apply();

            if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            }

            verificarPermissao();
        });

        stop.setOnClickListener(v -> {
            getSharedPreferences("alarme", MODE_PRIVATE)
                .edit().putBoolean("ativo", false).apply();

            AlarmScheduler.cancel(this);

            Toast.makeText(this, "Alarme desativado!", Toast.LENGTH_SHORT).show();
        });
    }

    private void verificarPermissao() {
        AlarmManager manager =
            (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        if (Build.VERSION.SDK_INT >= 31 &&
            !manager.canScheduleExactAlarms()) {
            startActivity(new Intent(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM));
        } else {
            AlarmScheduler.scheduleNext(this);
            Toast.makeText(this, "Alarme ativado!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        boolean ativo = getSharedPreferences("alarme", MODE_PRIVATE)
            .getBoolean("ativo", false);

        if (ativo) {
            AlarmManager manager =
                (AlarmManager) getSystemService(Context.ALARM_SERVICE);

            if (Build.VERSION.SDK_INT < 31 ||
                manager.canScheduleExactAlarms()) {
                AlarmScheduler.scheduleNext(this);
            }
        }
    }
}
