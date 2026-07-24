/*
 * ESP32 Smart Helmet - Bluetooth Communication Code
 * 
 * This code sends data to the Android SmartHelmet app via Bluetooth Classic (SPP)
 * 
 * Requirements:
 * - ESP32 board
 * - Arduino IDE with ESP32 board support
 * - Install "BluetoothSerial" library (usually included with ESP32)
 * 
 * Setup:
 * 1. Upload this code to your ESP32
 * 2. Pair ESP32 with your phone (device name: "SMART_HELMET")
 * 3. Open the SmartHelmet app on your phone
 * 4. The app will automatically connect to the ESP32
 */

#include "BluetoothSerial.h"

// Check if Bluetooth is enabled
#if !defined(CONFIG_BT_ENABLED) || !defined(CONFIG_BLUEDROID_ENABLED)
#error "Bluetooth is not enabled! Please run `make menuconfig` to enable it"
#endif

// Bluetooth Serial object
BluetoothSerial SerialBT;

// Device name - MUST match the name expected by Android app
const char* DEVICE_NAME = "SMART_HELMET";

// Pin definitions (adjust based on your hardware)
const int CRASH_SENSOR_PIN = 2;      // GPIO pin for crash/impact sensor
const int ALCOHOL_SENSOR_PIN = 4;    // GPIO pin for alcohol sensor
const int STATUS_LED_PIN = 5;        // GPIO pin for status LED (optional)

// Sensor states
bool lastCrashState = false;
bool lastAlcoholState = false;

void setup() {
  // Initialize Serial Monitor for debugging
  Serial.begin(115200);
  delay(1000);
  
  // Initialize pins
  pinMode(CRASH_SENSOR_PIN, INPUT_PULLUP);  // Assuming sensor pulls LOW when triggered
  pinMode(ALCOHOL_SENSOR_PIN, INPUT_PULLUP);
  pinMode(STATUS_LED_PIN, OUTPUT);
  
  // Initialize Bluetooth Serial
  SerialBT.begin(DEVICE_NAME);  // Bluetooth device name
  Serial.println("Bluetooth Started! Ready to pair.");
  Serial.println("Device name: " + String(DEVICE_NAME));
  Serial.println("Pair this device with your phone, then open the SmartHelmet app.");
  
  // Blink LED to indicate ready
  digitalWrite(STATUS_LED_PIN, HIGH);
  delay(500);
  digitalWrite(STATUS_LED_PIN, LOW);
  
  // Send initial SAFE status
  delay(2000);  // Wait for connection
  sendMessage("SAFE");
}

void loop() {
  // Check if Bluetooth is connected
  if (SerialBT.hasClient()) {
    digitalWrite(STATUS_LED_PIN, HIGH);  // LED on when connected
    
    // Read crash sensor (example: active LOW)
    bool crashDetected = !digitalRead(CRASH_SENSOR_PIN);
    
    // Read alcohol sensor (example: active LOW)
    bool alcoholDetected = !digitalRead(ALCOHOL_SENSOR_PIN);
    
    // Handle crash detection
    if (crashDetected && !lastCrashState) {
      // Crash just detected (rising edge)
      Serial.println("CRASH DETECTED!");
      sendMessage("CRASH_DETECTED");
      lastCrashState = true;
      
      // Optional: Flash LED rapidly
      flashLED(10, 100);
    } else if (!crashDetected) {
      lastCrashState = false;
    }
    
    // Handle alcohol detection
    if (alcoholDetected && !lastAlcoholState) {
      // Alcohol just detected (rising edge)
      Serial.println("ALCOHOL DETECTED!");
      sendMessage("ALCOHOL_DETECTED");
      lastAlcoholState = true;
    } else if (!alcoholDetected) {
      lastAlcoholState = false;
    }
    
    // Send periodic SAFE status (every 5 seconds if no events)
    static unsigned long lastSafeMessage = 0;
    if (millis() - lastSafeMessage > 5000) {
      if (!crashDetected && !alcoholDetected) {
        sendMessage("SAFE");
      }
      lastSafeMessage = millis();
    }
    
  } else {
    // Not connected - blink LED slowly
    digitalWrite(STATUS_LED_PIN, LOW);
    delay(100);
    digitalWrite(STATUS_LED_PIN, HIGH);
    delay(100);
  }
  
  // Small delay to prevent overwhelming the system
  delay(50);
}

/**
 * Send a message to the Android app via Bluetooth
 * IMPORTANT: Messages must end with '\n' (newline) for the app to read them properly
 */
void sendMessage(const char* message) {
  if (SerialBT.hasClient()) {
    SerialBT.println(message);  // println automatically adds '\n'
    Serial.println("Sent: " + String(message));
  } else {
    Serial.println("Cannot send - Bluetooth not connected");
  }
}

/**
 * Flash LED multiple times (for visual feedback)
 */
void flashLED(int times, int delayMs) {
  for (int i = 0; i < times; i++) {
    digitalWrite(STATUS_LED_PIN, HIGH);
    delay(delayMs);
    digitalWrite(STATUS_LED_PIN, LOW);
    delay(delayMs);
  }
}

/*
 * ============================================================================
 * MESSAGE FORMAT GUIDE
 * ============================================================================
 * 
 * The Android app expects these exact messages (case-sensitive):
 * 
 * 1. "CRASH_DETECTED" - Triggers emergency protocol
 *    - App will fetch GPS location
 *    - App will send HTTP POST to backend server
 *    - Format: SerialBT.println("CRASH_DETECTED");
 * 
 * 2. "ALCOHOL_DETECTED" - Updates status in app
 *    - App will display "Alcohol detected" message
 *    - Format: SerialBT.println("ALCOHOL_DETECTED");
 * 
 * 3. "SAFE" - Normal operation status
 *    - App will display "Helmet connected - Status: SAFE"
 *    - Format: SerialBT.println("SAFE");
 * 
 * IMPORTANT NOTES:
 * - Always use SerialBT.println() (not SerialBT.print())
 * - Messages must end with newline character '\n'
 * - Messages are case-sensitive
 * - Send messages only when Bluetooth is connected
 * - Check SerialBT.hasClient() before sending
 * 
 * ============================================================================
 * TESTING WITHOUT SENSORS
 * ============================================================================
 * 
 * To test without actual sensors, you can manually send messages:
 * 
 * void loop() {
 *   if (SerialBT.hasClient()) {
 *     sendMessage("SAFE");
 *     delay(2000);
 *     sendMessage("CRASH_DETECTED");
 *     delay(5000);
 *     sendMessage("ALCOHOL_DETECTED");
 *     delay(5000);
 *   }
 * }
 * 
 * ============================================================================
 */
