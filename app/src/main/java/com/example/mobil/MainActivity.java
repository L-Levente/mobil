package com.example.mobil;
import android.app.TimePickerDialog;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Vibrator;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import java.util.Locale;
public class MainActivity extends AppCompatActivity implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor accmeter;
    private boolean isRunning = false;
    private TextView clockTextView;
    private TextView statusTextView;
    private Button setAlarmButton;
    private Vibrator vibrator;
    private Handler timeHandler = new Handler();
    private boolean isAlarmSounding = false;
    private int alarmHour, alarmMinute;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        clockTextView = findViewById(R.id.clockTextView);
        statusTextView = findViewById(R.id.statusTextView);
        setAlarmButton = findViewById(R.id.setAlarmButton);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        startTimeCheck();

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accmeter = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
        // 3. Időbeállító gomb eseménykezelője
        if (setAlarmButton != null) {
            setAlarmButton.setOnClickListener(v -> {
                Calendar c = Calendar.getInstance();
                int hour = c.get(Calendar.HOUR_OF_DAY);
                int minute = c.get(Calendar.MINUTE);

                TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                        (view, hourOfDay, minuteOfHour) -> {
                            alarmHour = hourOfDay;
                            alarmMinute = minuteOfHour;
                            if (clockTextView != null) {
                                clockTextView.setText(String.format(Locale.getDefault(), "%02d:%02d", alarmHour, alarmMinute));
                            }
                            isRunning = true;
                            if (statusTextView != null) {
                                statusTextView.setText("Ébresztő aktív!");
                            }
                        }, hour, minute, true);
                timePickerDialog.show();
            });

    }}
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float z_axis = event.values[2];
            // Ha lefordítjuk a telefont és fut az ébresztő
            if (z_axis < -8 && isRunning) {
                stopAlarm();
            }
        }
    }
    private void startTimeCheck() {
        timeHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                checkTime();
                // 1 másodperc (1000 ms) múlva újra futtatjuk
                timeHandler.postDelayed(this, 1000);
            }
        }, 1000);
    }
    private void checkTime() {
        Calendar now = Calendar.getInstance();
        int currentHour = now.get(Calendar.HOUR_OF_DAY);
        int currentMinute = now.get(Calendar.MINUTE);
        // Ha egyezik az idő, fut az app, és még nem "szól" az ébresztő
        if (isRunning && currentHour == alarmHour && currentMinute == alarmMinute && !isAlarmSounding) {
            startAlarm();
        }
    }
    private void startAlarm() {
        isAlarmSounding = true;
        if (statusTextView != null) {
            statusTextView.setText("ÉBRESZTÉS! Fordítsd le!");
        }

        if (vibrator != null && vibrator.hasVibrator()) {
            long[] pattern = {0, 100, 100};
                        android.media.AudioAttributes audioAttributes = new android.media.AudioAttributes.Builder()
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                        .build();
                        vibrator.vibrate(android.os.VibrationEffect.createWaveform(pattern, 0), audioAttributes);
        }
    }
    private void stopAlarm() {
        if (isAlarmSounding || isRunning) {
            isRunning = false;
            isAlarmSounding = false;
            vibrator.cancel(); // Rezgés leállítása

            runOnUiThread(() -> {
                statusTextView.setText("Ébresztő leállítva.");
                Toast.makeText(this, "Jó reggelt!", Toast.LENGTH_SHORT).show();
            });
        }
    }
    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void onResume() {
        super.onResume();
        if (accmeter != null) {
            sensorManager.registerListener(this, accmeter, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }
}