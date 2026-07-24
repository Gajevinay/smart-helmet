# Code Explanation: Smart Helmet Android Application

## Project Structure

```
app/
├── src/
│   └── main/
│       ├── java/com/smarthelmet/
│       │   └── MainActivity.java      # Main activity with all logic
│       ├── res/
│       │   ├── layout/
│       │   │   └── activity_main.xml  # Simple UI layout
│       │   └── values/
│       │       └── strings.xml        # String resources
│       └── AndroidManifest.xml        # App manifest with permissions
├── build.gradle                       # App dependencies
└── proguard-rules.pro                 # ProGuard rules

build.gradle                           # Project-level Gradle config
settings.gradle                        # Project settings
gradle.properties                     # Gradle properties
```

## MainActivity.java - Detailed Explanation

### Key Components

#### 1. Constants
- `ESP32_DEVICE_NAME`: Name of the Bluetooth device to connect to ("SMART_HELMET")
- `SPP_UUID`: Standard Serial Port Profile UUID for Bluetooth Classic
- `BACKEND_URL`: REST API endpoint for crash alerts
- `RIDER_ID`: Unique identifier for the rider

#### 2. Initialization (onCreate)
- Sets up UI components (TextView for status)
- Initializes FusedLocationProviderClient for GPS
- Initializes OkHttpClient for HTTP requests
- Gets BluetoothAdapter instance
- Checks and requests permissions

#### 3. Permission Handling
- **checkAndRequestPermissions()**: Checks if all required permissions are granted
  - Android 12+: Requires BLUETOOTH_CONNECT, BLUETOOTH_SCAN, ACCESS_FINE_LOCATION
  - Android 11 and below: Requires BLUETOOTH, BLUETOOTH_ADMIN, ACCESS_FINE_LOCATION
- **onRequestPermissionsResult()**: Handles permission request results
  - If granted: Proceeds with Bluetooth setup
  - If denied: Shows error message

#### 4. Bluetooth Connection Flow

**setupBluetooth()**:
- Checks if Bluetooth is enabled
- If not, requests user to enable it
- If enabled, calls `connectToESP32()`

**connectToESP32()** (runs in background thread):
1. Gets list of paired Bluetooth devices
2. Searches for device named "SMART_HELMET"
3. If found, creates RFCOMM socket with SPP UUID
4. Connects to the socket
5. Creates `ConnectedThread` to handle incoming messages
6. If connection fails, retries after 3 seconds

**onActivityResult()**:
- Handles Bluetooth enable request result
- If enabled, proceeds with connection
- If denied, shows error message

#### 5. Message Handling

**handleMessage(String message)**:
- Receives messages from ESP32 via Bluetooth
- Handles three message types:
  - **"CRASH_DETECTED"**: Triggers emergency protocol
  - **"ALCOHOL_DETECTED"**: Updates status
  - **"SAFE"**: Updates status to safe

#### 6. Crash Detection Protocol

**fetchLocationAndSendAlert()**:
1. Checks location permission
2. Creates high-accuracy LocationRequest
3. Attempts to get last known location (faster)
4. If unavailable, requests current location
5. Calls `sendCrashAlertToBackend()` with coordinates

**requestCurrentLocation()**:
- Requests current location with high accuracy priority
- Uses FusedLocationProviderClient.getCurrentLocation()
- Handles null location (GPS disabled/unavailable)

#### 7. Backend Communication

**sendCrashAlertToBackend()** (runs in background thread):
1. Creates JSON payload using `createJsonPayload()`
2. Creates HTTP POST request with OkHttp
3. Sends request asynchronously
4. Handles success/failure in callbacks
5. Updates UI with result

**createJsonPayload()**:
- Formats JSON with:
  - riderId
  - latitude (6 decimal places)
  - longitude (6 decimal places)
  - alcoholDetected (boolean)
  - timestamp (ISO-8601 format)

#### 8. ConnectedThread (Inner Class)

Background thread that:
- Reads incoming data from Bluetooth InputStream
- Uses BufferedReader to read line-by-line
- Calls `handleMessage()` for each received message
- Handles IOException (connection lost) and triggers reconnection
- Provides `write()` method for sending data (not used currently)
- Provides `cancel()` method for cleanup

### Threading Model

- **Main Thread (UI Thread)**: All UI updates via Handler
- **Background Thread**: Bluetooth connection and message reading
- **Background Thread**: HTTP requests (OkHttp handles this)
- **Background Thread**: Location fetching (Google Play Services handles this)

All background operations use separate threads to avoid blocking the UI.

## AndroidManifest.xml

### Permissions Explained

1. **INTERNET**: Required for HTTP requests to backend
2. **ACCESS_FINE_LOCATION**: Required for GPS coordinates
3. **ACCESS_COARSE_LOCATION**: Fallback for location (if fine not available)
4. **BLUETOOTH / BLUETOOTH_ADMIN**: Required for Android 11 and below
5. **BLUETOOTH_CONNECT**: Required for Android 12+ to connect to devices
6. **BLUETOOTH_SCAN**: Required for Android 12+ to scan for devices

### Features

- `android.hardware.bluetooth`: Declares Bluetooth requirement
- `android.hardware.location`: Declares location requirement
- `android.hardware.location.gps`: Declares GPS requirement

### Application Configuration

- `usesCleartextTraffic="true"`: Allows HTTP (not just HTTPS) - useful for development
- MainActivity is set as launcher activity

## activity_main.xml

Simple LinearLayout with:
- Single TextView for status display
- Centered layout with padding
- White background card with elevation

## build.gradle

### Dependencies

1. **AndroidX AppCompat**: For AppCompatActivity and Material Design
2. **OkHttp 4.12.0**: For HTTP requests (replaces HttpURLConnection)
3. **Google Play Services Location 21.0.1**: For FusedLocationProviderClient

### Build Configuration

- **minSdk**: 21 (Android 5.0)
- **targetSdk**: 34 (Android 14)
- **compileSdk**: 34

## How Messages Flow

```
ESP32 → Bluetooth → ConnectedThread → handleMessage() → 
  → fetchLocationAndSendAlert() → sendCrashAlertToBackend() → 
  → Backend Server
```

## Error Handling

1. **Bluetooth Not Supported**: Shows error and exits
2. **Permissions Denied**: Shows error message
3. **Device Not Found**: Prompts user to pair device
4. **Connection Failed**: Retries after 3 seconds
5. **Connection Lost**: Automatically reconnects
6. **Location Unavailable**: Shows error in status
7. **Network Error**: Logs error and shows failure message

## Key Design Decisions

1. **Single Activity**: Simple app, no need for multiple activities
2. **Background Threads**: All blocking operations run off main thread
3. **Automatic Reconnection**: App continuously tries to reconnect if disconnected
4. **Last Known Location First**: Faster response, falls back to current location
5. **High Accuracy Priority**: More important than speed for emergency situations
6. **OkHttp**: Modern, efficient HTTP client library
7. **FusedLocationProviderClient**: Best practice for location services

## Testing Checklist

- [ ] Pair ESP32 device before running app
- [ ] Grant all permissions when prompted
- [ ] Verify Bluetooth connection status
- [ ] Test "SAFE" message handling
- [ ] Test "ALCOHOL_DETECTED" message handling
- [ ] Test "CRASH_DETECTED" message handling
- [ ] Verify GPS location is fetched
- [ ] Verify HTTP POST request is sent
- [ ] Test reconnection after Bluetooth disconnect
- [ ] Test with GPS disabled (should handle gracefully)
- [ ] Test with no internet (should show error)

## Customization Points

1. **Backend URL**: Change `BACKEND_URL` constant
2. **Rider ID**: Change `RIDER_ID` constant
3. **Device Name**: Change `ESP32_DEVICE_NAME` constant
4. **UI**: Modify `activity_main.xml` for custom UI
5. **JSON Format**: Modify `createJsonPayload()` method

