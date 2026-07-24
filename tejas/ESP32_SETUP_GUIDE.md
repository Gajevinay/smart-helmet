# ESP32 Setup Guide - Sending Data to Android App

This guide explains how to configure your ESP32 to send data to the SmartHelmet Android app.

## Quick Overview

The Android app expects to receive **text messages** via **Bluetooth Classic (SPP)** with these exact formats:
- `"CRASH_DETECTED"` - Triggers emergency alert
- `"ALCOHOL_DETECTED"` - Updates status
- `"SAFE"` - Normal operation status

## Step-by-Step Setup

### 1. Hardware Requirements

- ESP32 development board (ESP32-WROOM-32 or similar)
- Crash/impact sensor (accelerometer, vibration sensor, or button for testing)
- Alcohol sensor (MQ-3 or similar, or button for testing)
- Optional: LED for status indication

### 2. Software Setup

#### Install Arduino IDE
1. Download Arduino IDE from https://www.arduino.cc/en/software
2. Install ESP32 board support:
   - Go to **File → Preferences**
   - Add to **Additional Board Manager URLs**: 
     ```
     https://raw.githubusercontent.com/espressif/arduino-esp32/gh-pages/package_esp32_index.json
     ```
   - Go to **Tools → Board → Boards Manager**
   - Search for "ESP32" and install "esp32 by Espressif Systems"

#### Upload Code
1. Open `ESP32_Code.ino` in Arduino IDE
2. Select your board: **Tools → Board → ESP32 Arduino → Your ESP32 Board**
3. Select the correct port: **Tools → Port → COMx** (Windows) or **/dev/ttyUSBx** (Linux/Mac)
4. Click **Upload** button

### 3. Bluetooth Pairing

1. **On your ESP32**: After uploading, the ESP32 will start broadcasting as "SMART_HELMET"
2. **On your Android phone**:
   - Go to **Settings → Bluetooth**
   - Turn on Bluetooth
   - Look for "SMART_HELMET" in available devices
   - Tap to pair (no PIN required for most ESP32 configurations)
   - Wait for "Paired" status

### 4. Connect via App

1. Open the **SmartHelmet** app on your phone
2. Grant all requested permissions (Bluetooth, Location)
3. The app will automatically:
   - Search for paired device named "SMART_HELMET"
   - Establish Bluetooth connection
   - Start listening for messages

### 5. Testing

#### Test Without Sensors (Manual Testing)

Modify the `loop()` function in `ESP32_Code.ino`:

```cpp
void loop() {
  if (SerialBT.hasClient()) {
    // Send SAFE status
    sendMessage("SAFE");
    delay(2000);
    
    // Simulate crash detection
    sendMessage("CRASH_DETECTED");
    delay(5000);
    
    // Simulate alcohol detection
    sendMessage("ALCOHOL_DETECTED");
    delay(5000);
  }
  delay(100);
}
```

#### Test With Sensors

1. Connect your sensors to the GPIO pins defined in the code:
   - Crash sensor → GPIO 2
   - Alcohol sensor → GPIO 4
2. When sensors trigger, the ESP32 will automatically send the appropriate message
3. Check the app status to confirm messages are received

## Message Format Details

### Critical Requirements

1. **Device Name**: Must be exactly `"SMART_HELMET"` (case-sensitive)
2. **Message Format**: Must end with newline (`\n`)
3. **Use `println()`**: Always use `SerialBT.println()` not `SerialBT.print()`
4. **Exact Strings**: Messages must match exactly:
   - `"CRASH_DETECTED"` (not "crash_detected" or "Crash_Detected")
   - `"ALCOHOL_DETECTED"` (not "alcohol" or "ALCOHOL")
   - `"SAFE"` (not "safe" or "Safe")

### Example Code Snippets

```cpp
// ✅ CORRECT - Using println (adds \n automatically)
SerialBT.println("CRASH_DETECTED");

// ✅ CORRECT - Manual newline
SerialBT.print("CRASH_DETECTED\n");

// ❌ WRONG - Missing newline (app won't read it)
SerialBT.print("CRASH_DETECTED");

// ❌ WRONG - Wrong case
SerialBT.println("crash_detected");
```

## Troubleshooting

### App Shows "Helmet not found"

**Problem**: ESP32 not paired or wrong device name

**Solutions**:
1. Check ESP32 device name matches exactly: `"SMART_HELMET"`
2. Verify ESP32 is paired in phone's Bluetooth settings
3. Restart ESP32 and re-pair if needed
4. Check Serial Monitor for "Bluetooth Started!" message

### App Shows "Connection failed"

**Problem**: Bluetooth connection issue

**Solutions**:
1. Unpair and re-pair the ESP32
2. Restart the Android app
3. Check ESP32 Serial Monitor for connection status
4. Ensure ESP32 is powered on and in range

### Messages Not Received

**Problem**: Message format or timing issue

**Solutions**:
1. Verify using `SerialBT.println()` (not `print()`)
2. Check Serial Monitor output to see what's being sent
3. Add delays between messages (at least 100ms)
4. Ensure `SerialBT.hasClient()` returns true before sending
5. Check message spelling and case exactly

### Serial Monitor Shows "Bluetooth not connected"

**Problem**: Android app not connected

**Solutions**:
1. Open the SmartHelmet app on your phone
2. Grant all permissions
3. Wait for "Helmet connected" status in app
4. Check ESP32 Serial Monitor - should show client connected

## Advanced Configuration

### Change Device Name

If you need a different device name, update both:

**ESP32 Code**:
```cpp
const char* DEVICE_NAME = "YOUR_NAME_HERE";
```

**Android App** (`MainActivity.java`):
```java
private static final String ESP32_DEVICE_NAME = "YOUR_NAME_HERE";
```

### Add Custom Messages

To add new message types:

1. **ESP32**: Send your custom message:
   ```cpp
   SerialBT.println("YOUR_CUSTOM_MESSAGE");
   ```

2. **Android App**: Add handler in `handleMessage()`:
   ```java
   else if (message.equals("YOUR_CUSTOM_MESSAGE")) {
       // Handle your custom message
   }
   ```

### Sensor Pin Configuration

Update pin definitions in `ESP32_Code.ino`:

```cpp
const int CRASH_SENSOR_PIN = 2;      // Change to your GPIO pin
const int ALCOHOL_SENSOR_PIN = 4;    // Change to your GPIO pin
const int STATUS_LED_PIN = 5;         // Change to your GPIO pin
```

## Example Sensor Connections

### Crash Detection (Accelerometer)

```cpp
// Using ADXL345 accelerometer via I2C
#include <Wire.h>
#include <Adafruit_Sensor.h>
#include <Adafruit_ADXL345_U.h>

Adafruit_ADXL345_Unified accel = Adafruit_ADXL345_Unified(12345);

void checkCrash() {
  sensors_event_t event;
  accel.getEvent(&event);
  
  // Calculate acceleration magnitude
  float magnitude = sqrt(event.acceleration.x * event.acceleration.x +
                        event.acceleration.y * event.acceleration.y +
                        event.acceleration.z * event.acceleration.z);
  
  // Threshold for crash detection (adjust based on testing)
  if (magnitude > 20.0) {  // m/s²
    sendMessage("CRASH_DETECTED");
  }
}
```

### Alcohol Detection (MQ-3 Sensor)

```cpp
// Using MQ-3 alcohol sensor (analog)
const int ALCOHOL_SENSOR_PIN = 4;  // Analog pin A4

void checkAlcohol() {
  int sensorValue = analogRead(ALCOHOL_SENSOR_PIN);
  
  // Threshold for alcohol detection (adjust based on calibration)
  if (sensorValue > 500) {  // Adjust threshold as needed
    sendMessage("ALCOHOL_DETECTED");
  }
}
```

## Monitoring and Debugging

### Serial Monitor Setup

1. Open **Tools → Serial Monitor** in Arduino IDE
2. Set baud rate to **115200**
3. You'll see:
   - "Bluetooth Started! Ready to pair."
   - "Sent: CRASH_DETECTED" (when messages are sent)
   - Connection status messages

### Debug Output

The code includes Serial.println() statements for debugging:
- Connection status
- Messages being sent
- Sensor readings (if you add them)

## Next Steps

1. ✅ Upload code to ESP32
2. ✅ Pair ESP32 with phone
3. ✅ Test connection with app
4. ✅ Verify messages are received
5. ✅ Connect your sensors
6. ✅ Test crash detection
7. ✅ Test alcohol detection
8. ✅ Verify backend server receives crash alerts

## Support

If you encounter issues:
1. Check Serial Monitor output on ESP32
2. Check Logcat in Android Studio for app logs
3. Verify all connections and wiring
4. Ensure device name matches exactly
5. Test with manual message sending first
