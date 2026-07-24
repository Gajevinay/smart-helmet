# COMPLETE STEP-BY-STEP GUIDE: Installing Smart Helmet App on Your Phone

## PART 1: PREPARING YOUR ANDROID PHONE

### Step 1.1: Enable Developer Options
1. **Unlock your phone** and go to the home screen
2. **Tap the Settings icon** (gear icon) on your phone
3. **Scroll down** to find "About Phone" or "About Device"
   - On Samsung: Settings → About Phone
   - On Xiaomi: Settings → About Phone
   - On OnePlus: Settings → About Phone
   - On other phones: Settings → System → About Phone
4. **Tap "About Phone"** to open it
5. **Look for "Build Number"** in the list
   - It might be near the bottom
   - It will show something like "Build Number: MQ1A.190105.004"
6. **Tap "Build Number" exactly 7 times** rapidly
   - After 3 taps, you might see: "You are 4 steps away from being a developer"
   - After 7 taps, you'll see: "You are now a developer!" or "Developer mode has been turned on"
7. **Go back** to the main Settings screen (press back button)

### Step 1.2: Enable USB Debugging
1. **In Settings**, scroll down and find **"Developer Options"**
   - It's usually under "System" section
   - Or it might be at the bottom of Settings
2. **Tap "Developer Options"**
3. **Toggle the switch** at the top to **ON** (if it's off)
   - You might see a warning - tap **OK**
4. **Scroll down** to find **"USB Debugging"**
5. **Toggle "USB Debugging" to ON**
   - You'll see a warning popup
   - Check the box "Always allow from this computer" (if shown)
   - Tap **OK** or **Allow**
6. **Optional but recommended**: Enable **"Stay Awake"**
   - This keeps your screen on while charging
   - Helps during installation

### Step 1.3: Enable Location Services
1. **Go back to Settings** main screen
2. **Tap "Location"** or "Location Services"
3. **Toggle Location to ON** (if it's off)
4. **Tap "Mode"** or "Location Mode"
5. **Select "High Accuracy"** or "Use GPS, Wi-Fi, and mobile networks"
6. **Go back** to Settings

### Step 1.4: Enable Bluetooth
1. **In Settings**, tap **"Bluetooth"**
2. **Toggle Bluetooth to ON** (if it's off)
3. **Keep Bluetooth ON** - you'll need it later

---

## PART 2: INSTALLING ANDROID STUDIO ON YOUR COMPUTER

### Step 2.1: Download Android Studio
1. **Open your web browser** (Chrome, Edge, etc.)
2. **Go to**: https://developer.android.com/studio
3. **Click the big green button** "Download Android Studio"
4. **Accept the terms** and click "Download Android Studio for Windows"
5. **Wait for download** to complete (file is about 1 GB)
6. **Note where it downloaded** (usually Downloads folder)

### Step 2.2: Install Android Studio
1. **Go to your Downloads folder**
2. **Double-click** the downloaded file: `android-studio-xxxxx.exe`
3. **If Windows asks**: Click "Yes" to allow the app to make changes
4. **Installation Wizard opens**:
   - Click **"Next"**
   - Click **"Next"** again (accept default location)
   - Click **"Install"**
   - Wait for installation (5-10 minutes)
5. **When done**, click **"Next"**
6. **Check "Start Android Studio"** and click **"Finish"**

### Step 2.3: First Time Setup of Android Studio
1. **Android Studio opens** - you'll see "Welcome to Android Studio"
2. **Click "Next"**
3. **Select "Standard"** installation type
4. **Click "Next"**
5. **Accept the license** - check the box and click "Next"
6. **Click "Finish"**
7. **Wait for setup** - it will download SDK components (10-20 minutes)
   - Don't close Android Studio
   - Keep internet connected
8. **When done**, click **"Finish"**
9. **Android Studio is ready!**

---

## PART 3: OPENING THE PROJECT IN ANDROID STUDIO

### Step 3.1: Open the Project
1. **In Android Studio**, you'll see "Welcome to Android Studio" screen
2. **Click "Open"** (or "Open an Existing Project")
3. **File Explorer opens**
4. **Navigate to**: `C:\Users\karthik\OneDrive\Desktop\tejas`
   - Click "Desktop" in left sidebar
   - Click "tejas" folder
5. **Click "OK"** or "Select Folder"
6. **Android Studio opens the project**

### Step 3.2: Wait for Gradle Sync
1. **Bottom right corner** shows "Gradle Sync" progress
2. **Wait for it to complete** (2-5 minutes first time)
   - You'll see: "Gradle sync in progress..."
   - Then: "Gradle sync finished"
3. **If you see errors**:
   - Click "Sync Now" if prompted
   - Or: File → Sync Project with Gradle Files
   - Wait again

### Step 3.3: Check Project Structure
1. **Look at the left side** - you should see "Project" panel
2. **Expand**: `app` → `src` → `main` → `java` → `com` → `smarthelmet`
3. **You should see**: `MainActivity.java`
4. **If you see it**, project is loaded correctly!

---

## PART 4: CONFIGURING THE APP

### Step 4.1: Update Backend URL
1. **In the Project panel** (left side), navigate to:
   - `app` → `src` → `main` → `java` → `com` → `smarthelmet`
2. **Double-click** `MainActivity.java` to open it
3. **Press Ctrl+F** to open Find dialog
4. **Type**: `BACKEND_URL`
5. **Press Enter** - it will highlight the line
6. **Find line 30** (or around line 30):
   ```java
   private static final String BACKEND_URL = "https://your-backend-url.com/api/crash-alert";
   ```
7. **Replace** `"https://your-backend-url.com/api/crash-alert"` with your actual backend URL
   - Example: `"https://mybackend.com/api/crash-alert"`
   - Keep the quotes!
8. **Press Ctrl+S** to save the file

### Step 4.2: Update Rider ID (Optional)
1. **In the same file** (`MainActivity.java`)
2. **Press Ctrl+F** and type: `RIDER_ID`
3. **Find the line** (around line 31):
   ```java
   private static final String RIDER_ID = "RIDER_001";
   ```
4. **Change** `"RIDER_001"` to your desired rider ID if needed
5. **Press Ctrl+S** to save

---

## PART 5: CONNECTING YOUR PHONE TO COMPUTER

### Step 5.1: Connect USB Cable
1. **Take your USB cable** (the one that came with your phone)
2. **Plug one end** into your phone
3. **Plug other end** into your computer's USB port
4. **On your phone**, you might see: "Charging this device via USB"
5. **Tap the notification** on your phone
6. **Select "File Transfer"** or "MTP" mode (not "Charging only")

### Step 5.2: Allow USB Debugging
1. **On your phone**, a popup appears: **"Allow USB debugging?"**
2. **Check the box**: "Always allow from this computer"
3. **Tap "OK"** or "Allow"
4. **If popup doesn't appear**:
   - Unplug and replug USB cable
   - Or go to Settings → Developer Options → Revoke USB debugging authorizations
   - Then reconnect

### Step 5.3: Verify Phone is Detected in Android Studio
1. **Look at the top toolbar** in Android Studio
2. **Find the device dropdown** (next to the green Run button)
   - It might say "No devices" or show your phone name
3. **Click the dropdown** to see available devices
4. **Your phone should appear** in the list
   - Example: "Samsung SM-G950F" or "Xiaomi Mi 9"
5. **If phone is NOT visible**:
   - See Troubleshooting section below
   - Or continue to next step - Android Studio will show options

---

## PART 6: BUILDING AND INSTALLING THE APP

### Step 6.1: Build the App
1. **In Android Studio**, look at the top menu bar
2. **Click "Build"** menu
3. **Click "Make Project"** (or press Ctrl+F9)
4. **Bottom panel shows** "Build" tab
5. **Wait for build to complete** (1-3 minutes first time)
   - You'll see: "Executing tasks: [:app:assembleDebug]"
   - Then: "BUILD SUCCESSFUL"
6. **If build fails**:
   - Check error messages in Build tab
   - Make sure internet is connected (Gradle downloads dependencies)
   - See Troubleshooting section

### Step 6.2: Install on Phone (Method 1 - Recommended)
1. **Make sure your phone is selected** in the device dropdown (top toolbar)
2. **Click the green Run button** (▶) in the toolbar
   - Or press **Shift + F10**
   - Or: Run → Run 'app'
3. **A dialog appears**: "Select Deployment Target"
4. **Your phone should be listed** - click on it
5. **Click "OK"**
6. **Android Studio will**:
   - Build the app (if not already built)
   - Install APK on your phone
   - Launch the app automatically
7. **On your phone**, you'll see the app installing
8. **App opens automatically** when installation completes

### Step 6.3: Install on Phone (Method 2 - Manual APK)
**If Method 1 doesn't work, use this:**

1. **In Android Studio**, click: **Build** → **Build Bundle(s) / APK(s)** → **Build APK(s)**
2. **Wait for build** (1-2 minutes)
3. **When done**, a notification appears: "APK(s) generated successfully"
4. **Click "locate"** in the notification
5. **File Explorer opens** showing: `app\build\outputs\apk\debug\app-debug.apk`
6. **Copy this APK file** to your phone:
   - Drag and drop to phone's storage
   - Or use USB file transfer
7. **On your phone**:
   - Open **Files** app or **File Manager**
   - Navigate to where you copied the APK
   - **Tap the APK file**: `app-debug.apk`
8. **If you see**: "Install blocked"
   - Go to Settings → Security → Enable "Install from Unknown Sources"
   - Or Settings → Apps → Special Access → Install Unknown Apps → Select your file manager → Allow
9. **Tap "Install"**
10. **Wait for installation**
11. **Tap "Open"** when done

---

## PART 7: FIRST TIME APP SETUP

### Step 7.1: Grant Permissions
**When the app opens for the first time:**

1. **Permission Popup 1**: "Allow Smart Helmet to access this device's location?"
   - Tap **"Allow"** or **"Allow all the time"** (recommended)
   
2. **Permission Popup 2**: "Allow Smart Helmet to access nearby devices?" (Bluetooth)
   - Tap **"Allow"**
   
3. **Permission Popup 3**: "Allow Smart Helmet to scan for nearby devices?" (Android 12+)
   - Tap **"Allow"**

4. **If you accidentally denied**:
   - Go to: Settings → Apps → Smart Helmet → Permissions
   - Enable all permissions manually

### Step 7.2: Check App Status
1. **Look at the app screen**
2. **You should see a TextView** showing status
3. **Status messages you might see**:
   - "Initializing..."
   - "Scanning for helmet..."
   - "Helmet not found. Please pair the device first."
   - "Connecting to helmet..."
   - "Helmet connected"

### Step 7.3: Pair ESP32 Device (CRITICAL STEP)
**Before the app can connect, you MUST pair the ESP32:**

1. **On your phone**, go to **Settings** → **Bluetooth**
2. **Make sure Bluetooth is ON**
3. **Power on your ESP32 device**
4. **Put ESP32 in pairing mode** (if needed - check ESP32 documentation)
5. **In Bluetooth settings**, tap **"Scan"** or wait for devices to appear
6. **Look for device named**: **"SMART_HELMET"**
7. **Tap "SMART_HELMET"** to pair
8. **If asked for PIN**, enter: `0000` or `1234` (check ESP32 docs)
9. **Wait for "Paired"** status
10. **Go back to the Smart Helmet app**
11. **The app should now connect automatically**
12. **Status should change to**: "Helmet connected"

---

## PART 8: TESTING THE APP

### Step 8.1: Verify Connection
1. **Open the Smart Helmet app**
2. **Check the status text**
3. **Should show**: "Helmet connected" or "Helmet connected - Status: SAFE"
4. **If not connected**:
   - Check ESP32 is powered on
   - Check ESP32 is paired in Bluetooth settings
   - Restart the app
   - Check ESP32 device name matches "SMART_HELMET"

### Step 8.2: Test Message Reception
1. **Keep the app open** (or running in background)
2. **Send test message from ESP32**: "SAFE"
3. **App status should update** to show "Helmet connected - Status: SAFE"
4. **Send**: "ALCOHOL_DETECTED"
5. **App status should update** to show "Alcohol detected"
6. **Send**: "CRASH_DETECTED"
7. **App should**:
   - Show "Crash detected – sending alert"
   - Fetch GPS location
   - Send HTTP POST to backend
   - Show "Emergency alert sent successfully"

### Step 8.3: Check Logs (For Debugging)
1. **In Android Studio**, look at the bottom panel
2. **Click "Logcat" tab**
3. **In the filter box**, type: `SmartHelmet`
4. **You'll see all log messages** from the app
5. **Look for**:
   - "Received message: ..."
   - "Crash detected from helmet"
   - "Location obtained: ..."
   - "Crash alert sent successfully"

---

## PART 9: TROUBLESHOOTING COMMON ISSUES

### Issue 1: Phone Not Detected in Android Studio

**Solution A: Install USB Drivers**
1. **Identify your phone brand** (Samsung, Xiaomi, OnePlus, etc.)
2. **Download USB drivers**:
   - Samsung: https://developer.samsung.com/mobile/android-usb-driver.html
   - Xiaomi: Install Mi PC Suite (includes drivers)
   - OnePlus: Install OnePlus USB Drivers
   - Generic: Install Universal ADB Drivers
3. **Install the drivers** on your computer
4. **Restart Android Studio**
5. **Reconnect phone**

**Solution B: Check USB Connection Mode**
1. **On your phone**, when connected via USB
2. **Pull down notification panel**
3. **Tap USB notification**
4. **Select "File Transfer"** or "MTP" (not "Charging only")

**Solution C: Use Wireless Debugging (Android 11+)**
1. **Connect phone via USB first** (one time setup)
2. **On phone**: Settings → Developer Options → Wireless Debugging
3. **Enable Wireless Debugging**
4. **Tap "Pair device with pairing code"**
5. **Note the IP address and port** shown
6. **In Android Studio**: Run → Select Device → Pair Device Using Wi-Fi
7. **Enter IP and port**, then pair
8. **Now you can disconnect USB** and use Wi-Fi

### Issue 2: Build Errors

**Error: "SDK not found"**
1. **In Android Studio**: File → Project Structure
2. **Click "SDK Location"** tab
3. **Set Android SDK location**:
   - Usually: `C:\Users\karthik\AppData\Local\Android\Sdk`
   - Or click "..." to browse
4. **Click "OK"**
5. **Sync project**: File → Sync Project with Gradle Files

**Error: "Gradle sync failed"**
1. **Check internet connection** (Gradle downloads dependencies)
2. **In Android Studio**: File → Invalidate Caches / Restart
3. **Select**: "Invalidate and Restart"
4. **Wait for restart** and sync again

**Error: "Failed to resolve: okhttp3"**
1. **Check internet connection**
2. **File → Sync Project with Gradle Files**
3. **Wait for dependencies to download**

### Issue 3: App Crashes on Launch

**Check Logcat for errors:**
1. **In Android Studio**, open **Logcat** tab (bottom)
2. **Filter by**: `FATAL` or `AndroidRuntime`
3. **Look for red error messages**
4. **Common fixes**:
   - Missing permissions → Grant in Settings → Apps → Smart Helmet → Permissions
   - Backend URL not set → Update MainActivity.java line 30
   - Bluetooth not enabled → Enable in phone settings

### Issue 4: Bluetooth Connection Issues

**"Helmet not found"**
1. **Make sure ESP32 is paired FIRST**:
   - Settings → Bluetooth → Pair "SMART_HELMET"
2. **Check ESP32 device name** matches exactly "SMART_HELMET"
3. **Power cycle ESP32** (turn off and on)
4. **Restart Bluetooth** on phone
5. **Unpair and re-pair** ESP32

**"Connection failed"**
1. **Check ESP32 is using Bluetooth Classic** (not BLE)
2. **Check ESP32 is powered on** and in range
3. **Restart the app**
4. **Check ESP32 documentation** for correct UUID

### Issue 5: Location Not Working

**"Could not get location"**
1. **Enable Location Services**:
   - Settings → Location → ON
2. **Set to High Accuracy**:
   - Settings → Location → Mode → High Accuracy
3. **Grant location permission**:
   - Settings → Apps → Smart Helmet → Permissions → Location → Allow all the time
4. **Go outside** (GPS needs clear sky view)
5. **Wait 30 seconds** for GPS to lock

### Issue 6: Backend Not Receiving Alerts

**Check backend URL:**
1. **Open MainActivity.java**
2. **Verify BACKEND_URL** is correct (line 30)
3. **Test URL in browser** (if it's a GET endpoint for testing)
4. **Check internet connection** on phone
5. **Check Logcat** for HTTP errors:
   - Filter by: `SmartHelmet`
   - Look for: "Failed to send crash alert" or HTTP error codes

---

## PART 10: KEEPING THE APP RUNNING

### Step 10.1: Disable Battery Optimization
**Important: So the app keeps running in background**

1. **On your phone**: Settings → Apps → Smart Helmet
2. **Tap "Battery"** or "Battery Usage"
3. **Tap "Battery Optimization"**
4. **Find "Smart Helmet"** in the list
5. **Tap it** → Select **"Don't Optimize"** or **"Unrestricted"**
6. **Tap "Done"**

### Step 10.2: Keep App in Recent Apps
1. **Open Smart Helmet app**
2. **Press Recent Apps button** (square button)
3. **Lock the app** (varies by phone):
   - Samsung: Tap app icon → Lock this app
   - Xiaomi: Swipe down on app → Lock icon
   - OnePlus: Long press app → Lock
4. **This prevents** the app from being closed accidentally

### Step 10.3: Auto-Start (Some Phones)
**For Xiaomi, Huawei, Oppo phones:**
1. **Settings → Apps → Smart Helmet**
2. **Enable "Auto-start"** or "Allow auto-start"
3. **This allows** app to start automatically after phone restart

---

## QUICK REFERENCE CHECKLIST

Before running the app, make sure:

- [ ] Developer Options enabled on phone
- [ ] USB Debugging enabled
- [ ] Phone connected via USB
- [ ] Phone detected in Android Studio
- [ ] Backend URL updated in MainActivity.java
- [ ] Project built successfully
- [ ] App installed on phone
- [ ] All permissions granted
- [ ] ESP32 device paired in Bluetooth settings
- [ ] Location Services enabled
- [ ] Bluetooth enabled
- [ ] Battery optimization disabled for the app

---

## NEED MORE HELP?

**Check these resources:**
1. **Android Studio Logcat** - Shows all app logs and errors
2. **Android Studio Build Output** - Shows build errors
3. **Phone Settings** - Check permissions and Bluetooth
4. **ESP32 Documentation** - Verify Bluetooth Classic setup

**Common Questions:**

**Q: Can I install without Android Studio?**
A: Yes, but you need to build APK first, then transfer to phone. Android Studio is easiest.

**Q: Do I need internet during installation?**
A: Yes, for first-time Gradle sync. After that, only needed for backend communication.

**Q: Can I use an emulator?**
A: No, you need a real device because:
   - Real Bluetooth hardware required
   - Real GPS required
   - Emulators don't have these

**Q: App keeps disconnecting?**
A: Check battery optimization is disabled, and ESP32 stays powered on.

---

**You're all set! The app should now be running on your phone and ready to detect crashes from your Smart Helmet!**

