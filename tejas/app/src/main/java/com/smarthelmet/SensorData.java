package com.smarthelmet;

import android.util.Log;

public class SensorData {
    private static final String TAG = "SensorData";
    
    public float accX;
    public float accY;
    public float accZ;
    public float roll;
    public float pitch;
    public int alcohol = -1; // Default -1 to indicate no data
    public String alcoholStatus = "NORMAL";
    public boolean isRash;
    public boolean isCrash;
    public long timestamp;

    public SensorData() {
        this.timestamp = System.currentTimeMillis();
    }

    public static SensorData parse(String data) {
        try {
            SensorData sensorData = new SensorData();
            String[] parts = data.split(",");
            boolean hasAlcohol = false;
            for (String part : parts) {
                String[] kv = part.split(":");
                if (kv.length != 2) continue;
                String key = kv[0].trim();
                String value = kv[1].trim();

                switch (key) {
                    case "AX": sensorData.accX = Float.parseFloat(value); break;
                    case "AY": sensorData.accY = Float.parseFloat(value); break;
                    case "AZ": sensorData.accZ = Float.parseFloat(value); break;
                    case "ROLL": sensorData.roll = Float.parseFloat(value); break;
                    case "PITCH": sensorData.pitch = Float.parseFloat(value); break;
                    case "ALC": 
                        sensorData.alcohol = Integer.parseInt(value);
                        hasAlcohol = true;
                        break;
                    case "ALC_STATUS":
                        sensorData.alcoholStatus = value;
                        break;
                    case "BEH": 
                        sensorData.isRash = value.equals("RASH");
                        sensorData.isCrash = value.equals("CRASH");
                        break;
                }
            }
            if (!hasAlcohol) {
                sensorData.alcohol = -1;
            }
            return sensorData;
        } catch (Exception e) {
            Log.e(TAG, "Parsing error: " + e.getMessage() + " for data: " + data);
            return null;
        }
    }
}
