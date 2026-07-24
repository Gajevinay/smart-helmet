# How to Simulate a Crash - Quick Guide

There are **3 easy ways** to simulate a crash for testing:

## Method 1: Use the Test Button in the App (EASIEST) ⭐

**Steps:**
1. Open the SmartHelmet app on your phone
2. Make sure the helmet is connected (shows "🟢 Connected")
3. Scroll down on the dashboard
4. You'll see a red button: **"🧪 TEST CRASH DETECTION"**
5. **Tap the button**
6. The crash alert overlay will appear with 15-second countdown
7. SMS will be sent automatically after countdown (or press "Emergency" to send immediately)

**This is the fastest way to test!**

---

## Method 2: Modify ESP32 Code (For Realistic Testing)

**Steps:**
1. Open `ESP32_Code.ino` in Arduino IDE
2. Find the `loop()` function (around line 66)
3. Replace the entire `loop()` function with this test code:

```cpp
void loop() {
  // Check if Bluetooth is connected
  if (SerialBT.hasClient()) {
    digitalWrite(STATUS_LED_PIN, HIGH);  // LED on when connected
    
    // Send SAFE status first
    sendMessage("SAFE");
    delay(3000);  // Wait 3 seconds
    
    // Simulate crash detection
    Serial.println("SIMULATING CRASH DETECTION...");
    sendMessage("CRASH_DETECTED");
    
    // Wait 60 seconds before next test (prevents spam)
    delay(60000);
    
  } else {
    // Not connected - blink LED slowly
    digitalWrite(STATUS_LED_PIN, LOW);
    delay(100);
    digitalWrite(STATUS_LED_PIN, HIGH);
    delay(100);
  }
  
  delay(50);
}
```

4. **Upload** the modified code to ESP32
5. **Pair** ESP32 with your phone (if not already paired)
6. **Open** the SmartHelmet app
7. Wait 3 seconds - crash will be detected automatically
8. SMS will be sent to `+918008505469`

---

## Method 3: Use Emergency Button in Crash Overlay

**Steps:**
1. Trigger a crash using Method 1 or Method 2
2. When the crash alert overlay appears
3. **Press the red "❌ Emergency" button**
4. SMS is sent **immediately** (no countdown wait)

---

## What Happens When You Simulate a Crash?

1. ✅ **Crash Alert Overlay Appears**
   - Big red "CRASH DETECTED" warning
   - 15-second countdown timer
   - Two buttons: "I am Safe" and "Emergency"

2. ✅ **Location is Fetched**
   - App tries to get GPS location
   - If location unavailable, SMS still sends (with note)

3. ✅ **SMS is Sent Automatically**
   - After 15 seconds (or immediately if you press "Emergency")
   - Sent to: `+918008505469`
   - Message includes:
     - Emergency alert text
     - Rider name
     - Google Maps location link
     - Current time

4. ✅ **Dashboard Updates**
   - Crash Status shows "🔴 Crash Detected"
   - Motion shows "Sudden impact"

---

## Quick Test Checklist

- [ ] App is installed and running
- [ ] SMS permission granted
- [ ] Location permission granted (for accurate location)
- [ ] Emergency contact number is correct: `+918008505469`
- [ ] Phone has SMS credit/plan
- [ ] Test button is visible in app (scroll down)

---

## Troubleshooting

### Test Button Not Visible
- **Solution**: Scroll down on the dashboard - it's below the "Live Helmet Data" section

### SMS Not Sending
- Check SMS permission is granted
- Verify phone number format: `+918008505469` (with country code)
- Check phone has SMS service/credit
- Check Logcat for error messages

### Location Error
- Enable Location Services: Settings → Location → ON
- Set to High Accuracy mode
- Go outside for better GPS signal
- SMS will still send even without location (with note)

### ESP32 Not Connecting
- Make sure ESP32 is paired in phone's Bluetooth settings
- Check device name is exactly "SMART_HELMET"
- Restart ESP32 and re-pair if needed

---

## Recommended Testing Flow

1. **First Test**: Use Method 1 (Test Button) - fastest and easiest
2. **Second Test**: Use Method 2 (ESP32) - tests full Bluetooth flow
3. **Verify**: Check the phone number `+918008505469` receives the SMS
4. **Check**: Open the Google Maps link in the SMS to verify location

---

## Change Emergency Contact Number

To change the emergency contact number, edit `MainActivity.java` line 67:

```java
private static final String EMERGENCY_CONTACT = "+91XXXXXXXXXX"; // Your number here
```

Then rebuild and reinstall the app.
