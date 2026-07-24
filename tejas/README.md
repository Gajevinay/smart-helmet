# Smart Helmet Android Application

## Overview
This Android application connects to an ESP32-based Smart Helmet via Bluetooth Classic (SPP) and monitors for crash detection. When a crash is detected, it automatically fetches GPS location and sends an emergency alert to a backend server.

## Features
- **Bluetooth Classic Connection**: Connects to ESP32 device named "SMART_HELMET" using Serial Port Profile (SPP)
- **Crash Detection**: Listens for "CRASH_DETECTED" messages from the helmet
- **GPS Location**: Automatically fetches current GPS coordinates when crash is detected
- **Backend Integration**: Sends HTTP POST request with crash data to backend server
- **Automatic Reconnection**: Handles Bluetooth disconnections and reconnects automatically

## Requirements
- Android Studio
- Minimum SDK: 21 (Android 5.0)
- Target SDK: 34 (Android 14)
- Java 8+
- Real Android device with Bluetooth and GPS capabilities

## Setup Instructions

### 1. Open Project in Android Studio
- Open Android Studio
- Select "Open an Existing Project"
- Navigate to this project folder

### 2. Configure Backend URL
Edit `MainActivity.java` and update the `BACKEND_URL` constant:
```java
private static final String BACKEND_URL = "https://your-backend-url.com/api/crash-alert";
```

### 3. Configure Rider ID
Edit `MainActivity.java` and update the `RIDER_ID` constant:
```java
private static final String RIDER_ID = "RIDER_001";
```

### 4. Pair ESP32 Device
Before running the app:
- Go to Android Settings > Bluetooth
- Pair the ESP32 device named "SMART_HELMET"
- The app will automatically connect to it

### 5. Build and Run
- Connect your Android device via USB
- Enable USB Debugging on your device
- Click "Run" in Android Studio
- Grant all required permissions when prompted

## Permissions
The app requires the following permissions:
- `INTERNET` - For HTTP requests
- `ACCESS_FINE_LOCATION` - For GPS location
- `BLUETOOTH` / `BLUETOOTH_ADMIN` - For Android 11 and below
- `BLUETOOTH_CONNECT` / `BLUETOOTH_SCAN` - For Android 12+

All permissions are requested at runtime.

## How It Works

### 1. Bluetooth Connection
- On app start, it checks for Bluetooth permissions
- Scans through paired devices to find "SMART_HELMET"
- Establishes Bluetooth Classic SPP connection using UUID `00001101-0000-1000-8000-00805F9B34FB`
- Starts a background thread to continuously listen for incoming messages

### 2. Message Handling
The app listens for three types of messages:
- **"SAFE"** - Normal operation, updates status
- **"ALCOHOL_DETECTED"** - Alcohol detected, updates status
- **"CRASH_DETECTED"** - Triggers emergency protocol

### 3. Crash Detection Protocol
When "CRASH_DETECTED" is received:
1. Logs the crash event
2. Updates UI status
3. Fetches GPS location using FusedLocationProviderClient
4. Creates JSON payload with:
   - Rider ID
   - Latitude and Longitude
   - Alcohol detection status
   - ISO-8601 timestamp
5. Sends HTTP POST request to backend server
6. Updates UI with success/failure status

### 4. Location Fetching
- Uses Google Play Services FusedLocationProviderClient
- First attempts to get last known location (faster)
- If unavailable, requests current location with high accuracy
- Prioritizes accuracy over speed

### 5. Network Communication
- Uses OkHttp library for HTTP requests
- Sends JSON payload to backend REST API
- Handles network errors gracefully
- All network operations run on background threads

## Code Structure

### MainActivity.java
Main activity containing:
- Bluetooth connection logic
- Message handling
- Location fetching
- HTTP POST request handling
- UI updates

### ConnectedThread (Inner Class)
Background thread that:
- Reads incoming messages from Bluetooth socket
- Parses messages and triggers appropriate handlers
- Handles connection errors and triggers reconnection

## Backend API Format

The app sends POST requests to the backend with this JSON format:
```json
{
  "riderId": "RIDER_001",
  "latitude": 12.345678,
  "longitude": 98.765432,
  "alcoholDetected": true,
  "timestamp": "2024-01-15T10:30:45.123Z"
}
```

## Troubleshooting

### Bluetooth Connection Issues
- Ensure ESP32 device is paired before running the app
- Check that ESP32 is powered on and in range
- Verify Bluetooth is enabled on Android device

### Location Issues
- Ensure Location Services are enabled
- Grant location permission when prompted
- Check GPS signal strength

### Network Issues
- Verify internet connection
- Check backend URL is correct and accessible
- Review logs for HTTP error codes

## Testing
1. Pair ESP32 device with Android phone
2. Run the app
3. Verify connection status shows "Helmet connected"
4. Send test message from ESP32: "CRASH_DETECTED"
5. Check logs for location fetch and HTTP request
6. Verify backend receives the alert

## Notes
- The app runs silently in the background
- No user interaction required after initial setup
- Automatic reconnection on Bluetooth disconnection
- All operations use background threads to avoid blocking UI

