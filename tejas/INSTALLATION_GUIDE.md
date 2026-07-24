# How to Install Smart Helmet App on Your Android Phone

## Prerequisites

1. **Android Studio** installed on your computer
2. **Android Phone** with:
   - Android 5.0 (Lollipop) or higher
   - Bluetooth enabled
   - GPS/Location services enabled
   - USB cable to connect to computer
   - USB Debugging enabled

## Step-by-Step Installation Guide

### Step 1: Enable Developer Options on Your Phone

1. Open **Settings** on your Android phone
2. Scroll down and tap **About Phone** (or **About Device**)
3. Find **Build Number** and tap it **7 times** rapidly
4. You'll see a message: "You are now a developer!"
5. Go back to Settings
6. You should now see **Developer Options** (usually under System)

### Step 2: Enable USB Debugging

1. Open **Settings** → **Developer Options**
2. Toggle **Developer Options** ON (if not already)
3. Find **USB Debugging** and toggle it ON
4. (Optional) Enable **Stay Awake** (keeps screen on while charging)

### Step 3: Connect Phone to Computer

1. Connect your phone to computer using USB cable
2. On your phone, you'll see a popup: **"Allow USB debugging?"**
3. Check **"Always allow from this computer"**
4. Tap **OK** or **Allow**

### Step 4: Open Project in Android Studio

1. Open **Android Studio**
2. Click **File** → **Open** (or **Open an Existing Project**)
3. Navigate to: `C:\Users\karthik\OneDrive\Desktop\tejas`
4. Click **OK** to open the project
5. Wait for Gradle sync to complete (may take a few minutes first time)

### Step 5: Configure Backend URL (IMPORTANT)

Before building, update the backend URL:

1. Open `app/src/main/java/com/smarthelmet/MainActivity.java`
2. Find line 30: `private static final String BACKEND_URL = "https://your-backend-url.com/api/crash-alert";`
3. Replace `"https://your-backend-url.com/api/crash-alert"` with your actual backend URL
4. Save the file (Ctrl+S)

### Step 6: Verify Phone is Detected

1. In Android Studio, look at the top toolbar
2. You should see your phone's name/model in the device dropdown
3. If not visible:
   - Click the dropdown and select **"USB Device"**
   - Or go to **Run** → **Select Device**
   - Your phone should appear in the list

### Step 7: Build and Install

**Option A: Using Run Button (Recommended)**
1. Click the green **Run** button (▶) in the toolbar
2. Or press **Shift + F10**
3. Select your phone from the device list
4. Click **OK**
5. Android Studio will:
   - Build the app (APK)
   - Install it on your phone
   - Launch it automatically

**Option B: Build APK First, Then Install**
1. Click **Build** → **Build Bundle(s) / APK(s)** → **Build APK(s)**
2. Wait for build to complete
3. When done, click **locate** in the notification
4. Copy the APK file to your phone
5. On phone, open the APK file and install

### Step 8: Grant Permissions

When the app launches for the first time:

1. **Location Permission**: Tap **Allow** or **Allow all the time**
2. **Bluetooth Permission**: Tap **Allow**
3. **Bluetooth Scan Permission** (Android 12+): Tap **Allow**

### Step 9: Pair ESP32 Device

**Before using the app:**

1. Open **Settings** → **Bluetooth** on your phone
2. Make sure Bluetooth is **ON**
3. Put your ESP32 device in pairing mode
4. Look for **"SMART_HELMET"** in available devices
5. Tap it to pair
6. Enter PIN if prompted (usually 0000 or 1234)
7. Wait for "Paired" status

### Step 10: Test the App

1. Open the **Smart Helmet** app on your phone
2. The status should show: **"Scanning for helmet..."**
3. After a few seconds, it should show: **"Helmet connected"**
4. If connected, you're ready!

## Troubleshooting

### Phone Not Detected

**Solution 1: Install USB Drivers**
- For Samsung: Install Samsung USB Drivers
- For Xiaomi: Install Mi USB Drivers
- For other brands: Install Universal ADB Drivers

**Solution 2: Check USB Connection**
- Try a different USB cable
- Try a different USB port
- Make sure USB Debugging is enabled

**Solution 3: Use Wireless Debugging (Android 11+)**
1. Connect phone via USB first time
2. Go to **Developer Options** → **Wireless Debugging**
3. Enable it and note the IP address
4. In Android Studio, use **Wireless Debugging** option

### Build Errors

**"SDK not found"**
- Go to **File** → **Project Structure** → **SDK Location**
- Set Android SDK path (usually `C:\Users\YourName\AppData\Local\Android\Sdk`)

**"Gradle sync failed"**
- Click **File** → **Invalidate Caches / Restart**
- Or check internet connection (Gradle downloads dependencies)

### App Crashes on Launch

**Check Logcat:**
1. In Android Studio, open **Logcat** tab (bottom)
2. Filter by **"SmartHelmet"** or **"Error"**
3. Look for red error messages
4. Common issues:
   - Missing permissions (check AndroidManifest.xml)
   - Backend URL not set
   - Bluetooth not enabled

### Bluetooth Connection Issues

**"Helmet not found"**
- Make sure ESP32 is paired first (Settings → Bluetooth)
- Check ESP32 device name matches "SMART_HELMET"
- Make sure ESP32 is powered on and in range

**"Connection failed"**
- Restart Bluetooth on phone
- Unpair and re-pair ESP32 device
- Check ESP32 is using Bluetooth Classic (not BLE)

### Location Not Working

**"Could not get location"**
- Enable Location Services: **Settings** → **Location** → **ON**
- Set location mode to **High Accuracy**
- Grant location permission to the app
- Go outside (GPS needs clear sky view)

## Quick Reference Commands

### Using ADB (Alternative Method)

If Android Studio doesn't work, you can use ADB directly:

1. Open **Command Prompt** or **PowerShell**
2. Navigate to Android SDK platform-tools folder:
   ```
   cd C:\Users\karthik\AppData\Local\Android\Sdk\platform-tools
   ```
3. Check if phone is connected:
   ```
   adb devices
   ```
4. Install APK (if you built it):
   ```
   adb install path\to\app-debug.apk
   ```

## After Installation

1. **Keep the app running** - It needs to stay active to listen for Bluetooth messages
2. **Don't force close** - Let it run in background
3. **Check battery optimization** - Disable battery optimization for this app:
   - Settings → Apps → Smart Helmet → Battery → Unrestricted

## Testing Checklist

- [ ] App installs successfully
- [ ] All permissions granted
- [ ] ESP32 device paired
- [ ] App shows "Helmet connected"
- [ ] Test "SAFE" message (status updates)
- [ ] Test "CRASH_DETECTED" (location fetched, alert sent)
- [ ] Check backend receives the alert

## Need Help?

If you encounter issues:
1. Check **Logcat** in Android Studio for error messages
2. Verify all permissions are granted
3. Make sure ESP32 is properly paired
4. Check backend URL is correct and accessible
5. Verify internet connection is working

---

**Note**: The app must be installed via Android Studio or ADB. You cannot install it directly from a file manager unless you enable "Install from Unknown Sources" in Settings.

