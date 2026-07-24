/*
 * TEST MODE - Simulate Crash Detection
 * 
 * This is a test version of ESP32_Code.ino that simulates crash detection
 * 
 * Instructions:
 * 1. Replace the loop() function in ESP32_Code.ino with this code
 * 2. Upload to ESP32
 * 3. Connect to phone via Bluetooth
 * 4. The ESP32 will send CRASH_DETECTED message after 5 seconds
 */

void loop() {
  // Check if Bluetooth is connected
  if (SerialBT.hasClient()) {
    digitalWrite(STATUS_LED_PIN, HIGH);  // LED on when connected
    
    // Send SAFE status first
    sendMessage("SAFE");
    delay(2000);
    
    // Simulate crash detection after 5 seconds
    Serial.println("SIMULATING CRASH DETECTION...");
    sendMessage("CRASH_DETECTED");
    
    // Wait 30 seconds before next test (prevents spam)
    delay(30000);
    
  } else {
    // Not connected - blink LED slowly
    digitalWrite(STATUS_LED_PIN, LOW);
    delay(100);
    digitalWrite(STATUS_LED_PIN, HIGH);
    delay(100);
  }
  
  delay(50);
}
