package com.smarthelmet;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.telephony.SmsManager;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class BluetoothService extends Service {
    private static final String TAG = "BluetoothService";
    private static final String CHANNEL_ID = "SmartHelmetChannel";
    private static final String DEVICE_NAME = "SMART_HELMET";
    private static final UUID MY_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    
    private static final String PREFS_NAME = "SmartHelmetPrefs";
    private static final String CONTACTS_KEY = "EmergencyContactsList";
    private static final float CRASH_G_THRESHOLD = 2.3f; 
    private static final float ALCOHOL_BUZZ_THRESHOLD = 5.0f;

    private final IBinder binder = new LocalBinder();
    private BluetoothAdapter bluetoothAdapter;
    private BluetoothSocket socket;
    private OutputStream outputStream;
    private boolean isConnected = false;
    private Thread connectThread;
    private Thread readThread;
    private final Handler handler = new Handler(Looper.getMainLooper());
    
    private FusedLocationProviderClient fusedLocationClient;
    private final List<String> emergencyContacts = new ArrayList<>();
    
    private Vibrator vibrator;
    private MediaPlayer alarmPlayer;
    private boolean isWarningActive = false;
    private boolean isCrashSmsSent = false;
    private int alcoholBaseline = -1;

    public interface BluetoothDataListener {
        void onDataReceived(String data);
        void onConnectionStateChanged(boolean connected);
    }

    private BluetoothDataListener listener;

    public class LocalBinder extends Binder {
        BluetoothService getService() {
            return BluetoothService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        loadContacts();
        createNotificationChannel();
        startForeground(1, getNotification("Helmet Monitoring Active", false));
        attemptAutoConnect();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    public void setDataListener(BluetoothDataListener listener) {
        this.listener = listener;
        if (listener != null) {
            listener.onConnectionStateChanged(isConnected);
        }
    }

    public boolean isConnected() {
        return isConnected;
    }

    private void attemptAutoConnect() {
        if (isConnected || (connectThread != null && connectThread.isAlive())) return;

        connectThread = new Thread(() -> {
            while (true) {
                if (isConnected) {
                    try { Thread.sleep(5000); } catch (InterruptedException e) { break; }
                    continue;
                }
                try {
                    BluetoothDevice targetDevice = null;
                    if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return;
                    }
                    Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
                    for (BluetoothDevice device : pairedDevices) {
                        if (DEVICE_NAME.equals(device.getName())) {
                            targetDevice = device;
                            break;
                        }
                    }

                    if (targetDevice != null) {
                        socket = targetDevice.createRfcommSocketToServiceRecord(MY_UUID);
                        socket.connect();
                        outputStream = socket.getOutputStream();
                        isConnected = true;
                        updateConnection(true);
                        startReading();
                    }
                } catch (Exception e) {
                    updateConnection(false);
                }
                try { Thread.sleep(5000); } catch (InterruptedException ex) { break; }
            }
        });
        connectThread.start();
    }

    private void startReading() {
        if (readThread != null && readThread.isAlive()) return;
        
        readThread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                String line;
                while (isConnected && (line = reader.readLine()) != null) {
                    final String data = line.trim();
                    if (!data.isEmpty()) {
                        processDataInBackground(data); 
                        if (listener != null) {
                            handler.post(() -> listener.onDataReceived(data));
                        }
                    }
                }
            } catch (IOException e) {
                handleDisconnect();
            }
        });
        readThread.start();
    }

    private void processDataInBackground(String data) {
        SensorData sensorData = SensorData.parse(data);
        if (sensorData == null) return;

        boolean shouldWarn = false;

        float resultant = (float) Math.sqrt(
            sensorData.accX * sensorData.accX + 
            sensorData.accY * sensorData.accY + 
            sensorData.accZ * sensorData.accZ
        );

        // 1. Crash Detection
        if (sensorData.isCrash || resultant > CRASH_G_THRESHOLD) {
            shouldWarn = true; 
            // Send SMS if NOT already sent for this crash
            if (!isCrashSmsSent) {
                sendLocationSms(); 
                isCrashSmsSent = true;
            }
        } else if (resultant < 1.5f) {
            isCrashSmsSent = false; // Reset when steady to allow next crash
        }

        // 2. Rash Driving Detection
        if (sensorData.isRash) {
            shouldWarn = true; 
        }

        // Sound/Vibration Warning Logic
        if (shouldWarn) {
            if (!isWarningActive) {
                startWarning();
                isWarningActive = true;
                updateNotification("🚨 ALERT: Hazard Detected!", true);
            }
        } else {
            if (isWarningActive) {
                stopWarning();
                isWarningActive = false;
                updateNotification("Helmet Monitoring Active", false);
            }
        }
    }

    private void startWarning() {
        if (vibrator != null) {
            long[] pattern = {0, 1000, 100, 1000, 100, 1000}; 
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0)); 
            } else {
                vibrator.vibrate(pattern, 0);
            }
        }

        handler.post(() -> {
            try {
                AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
                if (am != null) am.setStreamVolume(AudioManager.STREAM_ALARM, am.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0);

                if (alarmPlayer == null) {
                    Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
                    if (alarmUri == null) alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
                    alarmPlayer = new MediaPlayer();
                    alarmPlayer.setDataSource(this, alarmUri);
                    alarmPlayer.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
                    alarmPlayer.setLooping(true);
                    alarmPlayer.prepare();
                    alarmPlayer.start();
                }
            } catch (Exception e) { Log.e(TAG, "Siren fail", e); }
        });
    }

    private void stopWarning() {
        if (vibrator != null) vibrator.cancel();
        handler.post(() -> {
            if (alarmPlayer != null) {
                try { alarmPlayer.stop(); alarmPlayer.release(); } catch (Exception ignored) {}
                alarmPlayer = null;
            }
        });
    }

    private void sendLocationSms() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
             broadcastSMS("Emergency Alert! A crash was detected by Smart Helmet. (Location unavailable)");
             return;
        }
        
        Log.d(TAG, "Requesting location for SMS...");
        // Try to get last location immediately
        fusedLocationClient.getLastLocation().addOnCompleteListener(task -> {
            Location loc = task.isSuccessful() ? task.getResult() : null;
            if (loc != null && (System.currentTimeMillis() - loc.getTime() < 60000)) { // If last location is fresh (1 min)
                String msg = "Emergency SOS! Crash detected at: https://maps.google.com/?q=" + loc.getLatitude() + "," + loc.getLongitude();
                broadcastSMS(msg);
            } else {
                // Otherwise request current high accuracy location
                fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnCompleteListener(currentTask -> {
                        Location currentLoc = currentTask.isSuccessful() ? currentTask.getResult() : null;
                        if (currentLoc != null) {
                            broadcastSMS("Emergency SOS! Crash detected at: https://maps.google.com/?q=" + currentLoc.getLatitude() + "," + currentLoc.getLongitude());
                        } else if (loc != null) {
                            // Fallback to the old last location if current failed
                            broadcastSMS("Emergency SOS! Crash detected at (Last known): https://maps.google.com/?q=" + loc.getLatitude() + "," + loc.getLongitude());
                        } else {
                            broadcastSMS("Emergency SOS! Crash detected. (Location unavailable)");
                        }
                    });
            }
        });
    }

    private void broadcastSMS(String msg) {
        loadContacts();
        Log.d(TAG, "broadcastSMS: Attempting to send to " + emergencyContacts.size() + " contacts.");
        
        if (emergencyContacts.isEmpty()) {
            Log.e(TAG, "SMS not sent: Emergency contact list is EMPTY.");
            handler.post(() -> Toast.makeText(getApplicationContext(), "SOS Failed: No contacts added!", Toast.LENGTH_LONG).show());
            return;
        }
        
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "SEND_SMS permission not granted.");
            handler.post(() -> Toast.makeText(getApplicationContext(), "SOS Failed: SMS Permission denied!", Toast.LENGTH_LONG).show());
            return;
        }

        try {
            SmsManager sms;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                sms = getSystemService(SmsManager.class);
            } else {
                sms = SmsManager.getDefault();
            }

            if (sms == null) {
                Log.e(TAG, "SmsManager is null.");
                return;
            }

            for (String c : emergencyContacts) {
                String cleanNumber = c.replaceAll("[^0-9+]", "");
                if (cleanNumber.isEmpty()) continue;
                
                try { 
                    ArrayList<String> parts = sms.divideMessage(msg);
                    sms.sendMultipartTextMessage(cleanNumber, null, parts, null, null); 
                    Log.d(TAG, "SMS successfully queued for: " + cleanNumber);
                } catch (Exception e) { 
                    Log.e(TAG, "SmsManager failed to send to " + cleanNumber, e); 
                }
            }
            handler.post(() -> Toast.makeText(getApplicationContext(), "Emergency SOS sent to " + emergencyContacts.size() + " contacts!", Toast.LENGTH_SHORT).show());
        } catch (Exception e) {
            Log.e(TAG, "Fatal error in broadcastSMS", e);
        }
    }

    private void loadContacts() {
        String json = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getString(CONTACTS_KEY, null);
        if (json != null) {
            try {
                JSONArray array = new JSONArray(json);
                emergencyContacts.clear();
                for (int i = 0; i < array.length(); i++) {
                    String contact = array.getString(i).trim();
                    if (!contact.isEmpty()) {
                        emergencyContacts.add(contact);
                    }
                }
                Log.d(TAG, "Loaded " + emergencyContacts.size() + " contacts.");
            } catch (JSONException e) {
                Log.e(TAG, "Error parsing contacts JSON", e);
            }
        }
    }

    public void sendMessage(String msg) {
        if (isConnected && outputStream != null) {
            new Thread(() -> {
                try { outputStream.write(msg.getBytes()); outputStream.flush(); } catch (IOException ignored) {}
            }).start();
        }
    }

    private void handleDisconnect() {
        isConnected = false; updateConnection(false); stopWarning(); isWarningActive = false;
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
    }

    private void updateConnection(boolean connected) {
        handler.post(() -> {
            if (listener != null) listener.onConnectionStateChanged(connected);
            updateNotification(connected ? "Helmet Connected & Monitoring" : "Helmet Disconnected", false);
        });
    }

    private void updateNotification(String text, boolean isAlert) {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(1, getNotification(text, isAlert));
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Smart Helmet Safety", NotificationManager.IMPORTANCE_HIGH);
            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    private Notification getNotification(String text, boolean isAlert) {
        PendingIntent pi = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder b = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Smart Helmet Safety").setContentText(text).setSmallIcon(R.mipmap.ic_launcher).setContentIntent(pi).setOngoing(true);
        if (isAlert) b.setColor(Color.RED).setPriority(NotificationCompat.PRIORITY_HIGH);
        return b.build();
    }

    @Override
    public void onDestroy() { isConnected = false; stopWarning(); super.onDestroy(); }
}
