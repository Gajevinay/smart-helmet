package com.smarthelmet;

import android.Manifest;
import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.telephony.SmsManager;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONException;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements BluetoothService.BluetoothDataListener {

    private static final String TAG = "MainActivity";
    private static final String PREFS_NAME = "SmartHelmetPrefs";
    private static final String CONTACTS_KEY = "EmergencyContactsList";
    private static final double MIN_SPEED_DISPLAY = 2.0; 
    
    private static final int LEGAL_BAC_LIMIT = 30;
    private static final float ALCOHOL_BUZZ_THRESHOLD = 5.0f;

    private static final long MPU_CALIBRATION_DURATION = 10000;
    private static final long ALC_CALIBRATION_DURATION = 10000;
    
    private static final float CRASH_G_THRESHOLD = 2.3f; // MATCHED WITH SERVICE

    private TextView modeIndicator, connectionStatus, pitchRollCombined;
    private TextView alcoholStatusText, alcoholValue, speedValue;
    private TextView accelXText, accelYText, accelZText;
    private LinearLayout statusBanner;
    private TextView statusMainText, statusSubText;
    private LineGraphView accelGraph;
    private TextView eventLogText;
    private LinearLayout demoControls;
    private MaterialButton simulateRashBtn, simulateCrashBtn;
    private TextView addContactBtn, contactsListText;

    private View crashOverlay;
    private TextView countdownText;
    private MaterialButton cancelAlertBtn;

    private List<String> emergencyContacts = new ArrayList<>();
    private BluetoothService bluetoothService;
    private boolean isServiceBound = false;
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable countdownRunnable;
    private int secondsRemaining = 20;
    private Ringtone alarmRingtone;
    private boolean isSimulationMode = false;
    
    private boolean isMpuCalibrating = true;
    private boolean isAlcCalibrating = true;
    private int alcoholBaseline = -1;
    
    private Vibrator vibrator;
    private boolean isWarningBuzzing = false;
    private List<String> logEvents = new ArrayList<>();
    private ObjectAnimator statusAnimator;

    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            BluetoothService.LocalBinder binder = (BluetoothService.LocalBinder) service;
            bluetoothService = binder.getService();
            bluetoothService.setDataListener(MainActivity.this);
            isServiceBound = true;
            onConnectionStateChanged(bluetoothService.isConnected());
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isServiceBound = false;
            onConnectionStateChanged(false);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initUI();
        setupGestureControls();
        
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        loadSavedContacts();

        Intent serviceIntent = new Intent(this, BluetoothService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }
        bindService(serviceIntent, serviceConnection, BIND_AUTO_CREATE);

        checkPermissions();
        setupAlarmSound();
        startLocationUpdates();
        startConnectionWatchdog();
        startCalibrationSequence();
        addLogEvent("System Initialized");
    }

    private void startCalibrationSequence() {
        isMpuCalibrating = true;
        isAlcCalibrating = true;
        alcoholBaseline = -1;
        updateModeUI();
        updateStatusBanner("SYSTEM CALIBRATING", "Sensors stabilizing...", Color.parseColor("#FF9800"));
        mainHandler.postDelayed(() -> {
            isMpuCalibrating = false;
            updateModeUI();
            checkCalibrationStatus();
        }, MPU_CALIBRATION_DURATION);
        mainHandler.postDelayed(() -> {
            isAlcCalibrating = false;
            updateModeUI();
            checkCalibrationStatus();
        }, ALC_CALIBRATION_DURATION);
    }

    private void checkCalibrationStatus() {
        if (!isMpuCalibrating && !isAlcCalibrating) {
            updateStatusBanner("SYSTEM SAFE", "All sensors operational", Color.parseColor("#00FF00"));
        }
    }

    private void initUI() {
        modeIndicator = findViewById(R.id.modeIndicator);
        connectionStatus = findViewById(R.id.connectionStatus);
        pitchRollCombined = findViewById(R.id.pitchRollCombined);
        alcoholStatusText = findViewById(R.id.alcoholStatusText);
        alcoholValue = findViewById(R.id.alcoholValue);
        speedValue = findViewById(R.id.speedValue);
        accelXText = findViewById(R.id.accelXText);
        accelYText = findViewById(R.id.accelYText);
        accelZText = findViewById(R.id.accelZText);
        statusBanner = findViewById(R.id.statusBanner);
        statusMainText = findViewById(R.id.statusMainText);
        statusSubText = findViewById(R.id.statusSubText);
        accelGraph = findViewById(R.id.accelGraph);
        eventLogText = findViewById(R.id.eventLogText);
        addContactBtn = findViewById(R.id.addContactBtn);
        contactsListText = findViewById(R.id.contactsListText);
        demoControls = findViewById(R.id.demoControls);
        simulateRashBtn = findViewById(R.id.simulateRashBtn);
        simulateCrashBtn = findViewById(R.id.simulateCrashBtn);
        crashOverlay = findViewById(R.id.crashOverlay);
        countdownText = findViewById(R.id.countdownText);
        cancelAlertBtn = findViewById(R.id.cancelAlertBtn);

        addContactBtn.setOnClickListener(v -> showAddContactDialog());
        contactsListText.setOnLongClickListener(v -> {
            new AlertDialog.Builder(this).setTitle("Clear Contacts").setMessage("Do you want to clear all emergency contacts?")
                .setPositiveButton("Clear All", (d, w) -> { emergencyContacts.clear(); saveContacts(); updateContactsUI(); })
                .setNegativeButton("Cancel", null).show();
            return true;
        });

        simulateRashBtn.setOnClickListener(v -> {
            if (isSimulationMode && !isMpuCalibrating) {
                if (bluetoothService != null) bluetoothService.sendMessage("RASH");
                updateStatusBanner("RASH DRIVING DETECTED", "Reduce speed immediately", Color.parseColor("#FFD600"));
                vibrate(300);
            }
        });

        simulateCrashBtn.setOnClickListener(v -> {
            if (isSimulationMode && !isMpuCalibrating) {
                if (bluetoothService != null) bluetoothService.sendMessage("CRASH");
                triggerCrashSequence();
            }
        });

        cancelAlertBtn.setOnClickListener(v -> {
            cancelCrashSequence();
            updateStatusBanner("SYSTEM SAFE", "All sensors operational", Color.parseColor("#00FF00"));
        });

        findViewById(R.id.logToggle).setOnClickListener(v -> {
            if (eventLogText.getVisibility() == View.VISIBLE) {
                eventLogText.setVisibility(View.GONE);
                ((ImageView)v).setImageResource(R.drawable.ic_expand_more);
            } else {
                eventLogText.setVisibility(View.VISIBLE);
                ((ImageView)v).setImageResource(R.drawable.ic_expand_less);
            }
        });
    }

    private void showAddContactDialog() {
        if (emergencyContacts.size() >= 5) {
            Toast.makeText(this, "Maximum 5 contacts allowed", Toast.LENGTH_SHORT).show();
            return;
        }
        EditText input = new EditText(this);
        input.setInputType(android.view.inputmethod.EditorInfo.TYPE_CLASS_PHONE);
        input.setHint("Enter Phone Number");
        FrameLayout container = new FrameLayout(this);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.leftMargin = 48; params.rightMargin = 48;
        input.setLayoutParams(params);
        container.addView(input);
        new AlertDialog.Builder(this).setTitle("Add Emergency Contact").setView(container)
                .setPositiveButton("Add", (dialog, which) -> {
                    String number = input.getText().toString().trim();
                    if (!number.isEmpty()) { emergencyContacts.add(number); saveContacts(); updateContactsUI(); }
                }).setNegativeButton("Cancel", null).show();
    }

    private void saveContacts() {
        JSONArray array = new JSONArray(emergencyContacts);
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit().putString(CONTACTS_KEY, array.toString()).apply();
    }

    private void updateContactsUI() {
        if (emergencyContacts.isEmpty()) contactsListText.setText("No contacts added");
        else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < emergencyContacts.size(); i++) sb.append(i + 1).append(". ").append(emergencyContacts.get(i)).append("\n");
            contactsListText.setText(sb.toString().trim());
        }
    }

    private void setupGestureControls() {
        final int[] tapCount = {0};
        final Runnable tapRunnable = () -> {
            if (tapCount[0] == 2) { isSimulationMode = true; updateModeUI(); Toast.makeText(this, "Demo Mode Activated", Toast.LENGTH_SHORT).show(); }
            else if (tapCount[0] >= 3) { isSimulationMode = false; updateModeUI(); Toast.makeText(this, "Live Sensor Mode Activated", Toast.LENGTH_SHORT).show(); }
            tapCount[0] = 0;
        };
        findViewById(R.id.appLogo).setOnClickListener(v -> {
            tapCount[0]++;
            mainHandler.removeCallbacks(tapRunnable);
            mainHandler.postDelayed(tapRunnable, 400);
        });
    }

    private void updateModeUI() {
        if (isMpuCalibrating || isAlcCalibrating) { modeIndicator.setText("CALIBRATING"); modeIndicator.setTextColor(Color.parseColor("#FF9800")); }
        else if (isSimulationMode) { modeIndicator.setText("DEMO MODE"); modeIndicator.setTextColor(Color.parseColor("#FFD600")); }
        else { modeIndicator.setText("LIVE SENSOR MODE"); modeIndicator.setTextColor(Color.parseColor("#00E5FF")); }
        demoControls.setVisibility(isSimulationMode ? View.VISIBLE : View.GONE);
    }

    private void updateStatusBanner(String main, String sub, int color) {
        runOnUiThread(() -> {
            statusMainText.setText(main);
            statusSubText.setText(sub);
            if (statusAnimator != null) statusAnimator.cancel();
            statusAnimator = ObjectAnimator.ofInt(statusBanner, "backgroundColor", ((android.graphics.drawable.ColorDrawable)statusBanner.getBackground()).getColor(), color);
            statusAnimator.setDuration(500); statusAnimator.setEvaluator(new ArgbEvaluator()); statusAnimator.start();
            if (color == Color.RED || color == Color.parseColor("#FFD600")) {
                Animation anim = new AlphaAnimation(0.4f, 1.0f); anim.setDuration(500); anim.setRepeatMode(Animation.REVERSE); anim.setRepeatCount(Animation.INFINITE);
                statusBanner.startAnimation(anim);
            } else statusBanner.clearAnimation();
        });
    }

    private void addLogEvent(String event) {
        String time = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        logEvents.add(0, "[" + time + "] " + event);
        if (logEvents.size() > 5) logEvents.remove(logEvents.size() - 1);
        StringBuilder sb = new StringBuilder();
        for (String e : logEvents) sb.append(e).append("\n");
        runOnUiThread(() -> eventLogText.setText(sb.toString()));
    }

    @Override
    public void onDataReceived(String data) {
        SensorData sensorData = SensorData.parse(data);
        if (sensorData == null) return;

        runOnUiThread(() -> updateDashboardUI(sensorData));

        if (!isSimulationMode) {
            float resultant = (float) Math.sqrt(sensorData.accX * sensorData.accX + sensorData.accY * sensorData.accY + sensorData.accZ * sensorData.accZ);

            // 1. CRASH PRIORITY (THRESHOLD: 2.3G)
            if (sensorData.isCrash || resultant > CRASH_G_THRESHOLD) {
                runOnUiThread(this::triggerCrashSequence);
                updateStatusBanner("CRASH DETECTED", "Emergency sequence started", Color.RED);
                return; 
            }

            // 2. ALCOHOL (SOUND ONLY - NO SMS)
            boolean alcoholActive = false;
            if (sensorData.alcohol != -1) {
                if (alcoholBaseline == -1) alcoholBaseline = sensorData.alcohol;
                float bacValue = Math.max(0, (sensorData.alcohol - alcoholBaseline) / 10.0f);
                if (bacValue > ALCOHOL_BUZZ_THRESHOLD || sensorData.alcoholStatus.equals("DRUNK")) {
                    alcoholActive = true;
                    if (!isAlcCalibrating && sensorData.alcoholStatus.equals("DRUNK")) {
                        updateStatusBanner("UNDER INFLUENCE DETECTED", "Violation: Section 185 MV Act", Color.RED);
                    }
                }
            }

            // 3. RASH DRIVING (SOUND ONLY - NO SMS)
            boolean rashActive = false;
            if (!isMpuCalibrating && sensorData.isRash) {
                rashActive = true;
                updateStatusBanner("RASH DRIVING DETECTED", "Reduce speed immediately", Color.parseColor("#FFD600"));
            }

            // WARNING FEEDBACK (Sound + Vibration)
            if (alcoholActive || rashActive) {
                if (!isWarningBuzzing) { startWarningBuzzing(); isWarningBuzzing = true; }
            } else {
                if (isWarningBuzzing) { stopWarningBuzzing(); isWarningBuzzing = false; }
                if (!isMpuCalibrating && !isAlcCalibrating && crashOverlay.getVisibility() != View.VISIBLE) {
                    updateStatusBanner("SYSTEM SAFE", "All sensors operational", Color.parseColor("#00FF00"));
                }
            }
        }
    }

    private void startWarningBuzzing() {
        if (vibrator != null) {
            long[] pattern = {0, 500, 200};
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0));
            else vibrator.vibrate(pattern, 0);
        }
    }

    private void stopWarningBuzzing() { if (vibrator != null) vibrator.cancel(); }

    private void updateDashboardUI(SensorData data) {
        updateTelemetryValue(accelXText, String.format(Locale.US, "%.2f", data.accX), data.accX);
        updateTelemetryValue(accelYText, String.format(Locale.US, "%.2f", data.accY), data.accY);
        updateTelemetryValue(accelZText, String.format(Locale.US, "%.2f", data.accZ), data.accZ);
        accelGraph.addDataPoint(data.accZ);
        pitchRollCombined.setText(String.format(Locale.US, "%.1f° / %.1f°", data.pitch, data.roll));
        if (data.alcohol == -1) { alcoholValue.setText("--"); alcoholStatusText.setText("DISCONNECTED"); alcoholStatusText.setTextColor(Color.GRAY); }
        else {
            if (alcoholBaseline == -1) alcoholBaseline = data.alcohol;
            float bacValue = Math.max(0, (data.alcohol - alcoholBaseline) / 10.0f);
            alcoholValue.setText(String.format(Locale.US, "%.1f mg/100ml", bacValue));
            if (isAlcCalibrating) { alcoholStatusText.setText("CALIBRATING..."); alcoholStatusText.setTextColor(Color.parseColor("#FF9800")); }
            else if (data.alcoholStatus.equals("DRUNK") || bacValue > LEGAL_BAC_LIMIT) { alcoholStatusText.setText("UNDER INFLUENCE"); alcoholStatusText.setTextColor(Color.RED); }
            else { alcoholStatusText.setText("SAFE"); alcoholStatusText.setTextColor(Color.parseColor("#00FF00")); }
        }
    }

    private void updateTelemetryValue(TextView view, String text, float value) {
        view.setText(text);
        float absVal = Math.abs(value);
        if (absVal > 2.3) view.setTextColor(Color.RED);
        else if (absVal > 1.2) view.setTextColor(Color.parseColor("#FFD600"));
        else view.setTextColor(Color.WHITE);
    }

    @Override
    public void onConnectionStateChanged(boolean connected) {
        runOnUiThread(() -> {
            connectionStatus.setText(connected ? "Connected" : "Disconnected");
            connectionStatus.setTextColor(connected ? Color.parseColor("#00FF00") : Color.RED);
        });
    }

    private void triggerCrashSequence() {
        if (crashOverlay.getVisibility() == View.VISIBLE) return;
        runOnUiThread(() -> {
            crashOverlay.setVisibility(View.VISIBLE);
            secondsRemaining = 20;
            countdownText.setText(String.valueOf(secondsRemaining));
            if (alarmRingtone != null) alarmRingtone.play();
            Animation pulse = new AlphaAnimation(0.6f, 1.0f); pulse.setDuration(500); pulse.setRepeatMode(Animation.REVERSE); pulse.setRepeatCount(Animation.INFINITE);
            crashOverlay.startAnimation(pulse);
            startCountdown();
        });
    }

    private void startCountdown() {
        if (countdownRunnable != null) mainHandler.removeCallbacks(countdownRunnable);
        countdownRunnable = new Runnable() {
            @Override
            public void run() {
                if (secondsRemaining > 0) { 
                    countdownText.setText(String.valueOf(secondsRemaining)); 
                    secondsRemaining--; 
                    mainHandler.postDelayed(this, 1000); 
                }
                else finalizeEmergencyAlert();
            }
        };
        mainHandler.post(countdownRunnable);
    }

    private void cancelCrashSequence() {
        runOnUiThread(() -> {
            if (countdownRunnable != null) mainHandler.removeCallbacks(countdownRunnable);
            if (alarmRingtone != null) alarmRingtone.stop();
            crashOverlay.clearAnimation(); crashOverlay.setVisibility(View.GONE);
        });
    }

    private void finalizeEmergencyAlert() { cancelCrashSequence(); fetchLocationAndSendCrashAlert(); }

    private void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return;
        LocationRequest request = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000).build();
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult result) {
                Location loc = result.getLastLocation();
                if (loc != null && !isSimulationMode) {
                    double speed = loc.hasSpeed() ? loc.getSpeed() * 3.6 : 0.0;
                    if (speed < MIN_SPEED_DISPLAY) speed = 0.0;
                    speedValue.setText(String.format(Locale.US, "%.1f", speed));
                }
            }
        };
        fusedLocationClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper());
    }

    private void fetchLocationAndSendCrashAlert() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).addOnSuccessListener(loc -> {
            if (loc != null) broadcastSMS("Emergency SOS! Crash detected at: https://maps.google.com/?q=" + loc.getLatitude() + "," + loc.getLongitude());
            else {
                fusedLocationClient.getLastLocation().addOnSuccessListener(lastLoc -> {
                    if (lastLoc != null) broadcastSMS("Emergency SOS! Crash detected at (Last Location): https://maps.google.com/?q=" + lastLoc.getLatitude() + "," + lastLoc.getLongitude());
                    else broadcastSMS("Emergency SOS! Crash detected, but location is unavailable.");
                });
            }
        });
    }

    private void broadcastSMS(String msg) {
        if (emergencyContacts.isEmpty() || msg == null || msg.isEmpty()) return;
        SmsManager sms = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) ? getSystemService(SmsManager.class) : SmsManager.getDefault();
        for (String contact : emergencyContacts) {
            try { 
                ArrayList<String> parts = sms.divideMessage(msg);
                sms.sendMultipartTextMessage(contact, null, parts, null, null); 
                addLogEvent("SOS sent"); 
            }
            catch (Exception e) { Log.e(TAG, "SMS failed: " + e.getMessage()); }
        }
    }

    private void loadSavedContacts() {
        String json = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getString(CONTACTS_KEY, null);
        if (json != null) {
            try {
                JSONArray array = new JSONArray(json);
                emergencyContacts.clear();
                for (int i = 0; i < array.length(); i++) emergencyContacts.add(array.getString(i));
                updateContactsUI();
            } catch (JSONException ignored) {}
        }
    }

    private void startConnectionWatchdog() {
        mainHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                onConnectionStateChanged(isServiceBound && bluetoothService != null && bluetoothService.isConnected());
                mainHandler.postDelayed(this, 2000);
            }
        }, 2000);
    }

    private void vibrate(int ms) {
        if (vibrator != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
            else vibrator.vibrate(ms);
        }
    }

    private void setupAlarmSound() {
        Uri n = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        alarmRingtone = RingtoneManager.getRingtone(getApplicationContext(), n);
    }

    private void checkPermissions() {
        List<String> needed = new ArrayList<>();
        needed.add(Manifest.permission.ACCESS_FINE_LOCATION);
        needed.add(Manifest.permission.SEND_SMS);
        needed.add(Manifest.permission.BLUETOOTH_CONNECT);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            needed.add(Manifest.permission.ACCESS_BACKGROUND_LOCATION);
        }
        
        List<String> toRequest = new ArrayList<>();
        for (String p : needed) {
            if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) {
                toRequest.add(p);
            }
        }
        
        if (!toRequest.isEmpty()) {
            ActivityCompat.requestPermissions(this, toRequest.toArray(new String[0]), 100);
        }
    }

    @Override
    protected void onDestroy() { if (isServiceBound) unbindService(serviceConnection); super.onDestroy(); }
}
