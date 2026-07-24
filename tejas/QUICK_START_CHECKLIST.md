# QUICK START CHECKLIST - Smart Helmet App Installation

## ✅ PHONE SETUP (Do this first on your phone)

### 1. Enable Developer Mode
```
Settings → About Phone → Tap "Build Number" 7 times
```

### 2. Enable USB Debugging  
```
Settings → Developer Options → USB Debugging ON
```

### 3. Enable Location
```
Settings → Location → ON → Mode → High Accuracy
```

### 4. Enable Bluetooth
```
Settings → Bluetooth → ON
```

---

## ✅ COMPUTER SETUP

### 5. Install Android Studio
- Download from: https://developer.android.com/studio
- Run installer → Next → Next → Install
- Wait for first-time setup (10-20 minutes)

### 6. Open Project
```
Android Studio → File → Open → Select "tejas" folder
Wait for Gradle sync (2-5 minutes)
```

### 7. Update Backend URL
```
Open: MainActivity.java (line 30)
Change: "https://your-backend-url.com/api/crash-alert"
To: Your actual backend URL
Save: Ctrl+S
```

---

## ✅ CONNECT & INSTALL

### 8. Connect Phone
```
Plug USB cable → Phone to Computer
Allow USB debugging popup on phone
```

### 9. Verify Phone Detected
```
Android Studio → Top toolbar → Device dropdown
Should show your phone name
```

### 10. Install App
```
Click green Run button (▶) OR Press Shift+F10
Select your phone → OK
Wait for installation (1-2 minutes)
App opens automatically
```

---

## ✅ APP SETUP

### 11. Grant Permissions
```
When app opens:
→ Allow Location
→ Allow Bluetooth  
→ Allow Bluetooth Scan (Android 12+)
```

### 12. Pair ESP32 Device (CRITICAL!)
```
Settings → Bluetooth → Scan
Find "SMART_HELMET" → Tap to pair
Enter PIN if asked (usually 0000)
Wait for "Paired" status
```

### 13. Verify Connection
```
Open Smart Helmet app
Status should show: "Helmet connected"
```

---

## ✅ OPTIMIZE FOR BACKGROUND

### 14. Disable Battery Optimization
```
Settings → Apps → Smart Helmet → Battery
→ Battery Optimization → Don't Optimize
```

### 15. Lock App in Recent Apps
```
Open app → Press Recent Apps button
Lock the app (prevents accidental closing)
```

---

## 🎯 TESTING

### Test Messages from ESP32:
1. Send "SAFE" → Should show "Helmet connected - Status: SAFE"
2. Send "ALCOHOL_DETECTED" → Should show "Alcohol detected"  
3. Send "CRASH_DETECTED" → Should:
   - Show "Crash detected – sending alert"
   - Fetch GPS location
   - Send to backend
   - Show "Emergency alert sent successfully"

---

## ⚠️ TROUBLESHOOTING

### Phone Not Detected?
→ Install USB drivers for your phone brand
→ Try different USB cable/port
→ Enable "File Transfer" mode on phone

### Build Errors?
→ Check internet connection
→ File → Sync Project with Gradle Files
→ File → Invalidate Caches / Restart

### App Crashes?
→ Check Logcat in Android Studio (bottom panel)
→ Grant all permissions in Settings → Apps → Smart Helmet
→ Verify backend URL is correct

### Bluetooth Not Connecting?
→ ESP32 MUST be paired FIRST in Bluetooth settings
→ Check ESP32 device name is exactly "SMART_HELMET"
→ Restart Bluetooth on phone
→ Power cycle ESP32

### Location Not Working?
→ Enable Location Services
→ Set to High Accuracy mode
→ Go outside (GPS needs clear sky)
→ Grant "Allow all the time" permission

---

## 📱 WHAT TO EXPECT

**Normal Operation:**
- App shows "Helmet connected" when ESP32 is connected
- Status updates when messages received
- Runs silently in background
- Automatically reconnects if Bluetooth disconnects

**When Crash Detected:**
- App immediately fetches GPS location
- Sends HTTP POST to backend with location data
- Shows success/failure status
- No user interaction needed

---

## 📞 QUICK HELP

**Check Logs:**
```
Android Studio → Logcat tab → Filter: "SmartHelmet"
```

**Check Permissions:**
```
Phone Settings → Apps → Smart Helmet → Permissions
```

**Check Bluetooth:**
```
Phone Settings → Bluetooth → Should see "SMART_HELMET" paired
```

**Check Backend:**
```
Verify URL in MainActivity.java line 30
Test internet connection on phone
```

---

**Follow the detailed guide: DETAILED_INSTALLATION_GUIDE.md for complete instructions!**

