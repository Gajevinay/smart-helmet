# Why Emergency Alert Not Received - Troubleshooting Guide

If you tested a crash but didn't receive the alert on the other phone (`+918008505469`), here's how to fix it:

## ✅ What the App Does Now

The app now sends alerts via **BOTH WhatsApp and SMS**:
1. **WhatsApp** (Primary) - Opens WhatsApp with pre-filled message
2. **SMS** (Backup) - Sends SMS automatically

---

## 🔍 Common Issues & Solutions

### Issue 1: WhatsApp Not Opening

**Symptoms:**
- Alert overlay appears
- Countdown completes
- But WhatsApp doesn't open

**Solutions:**
1. **Check if WhatsApp is installed**
   - Go to Play Store
   - Search "WhatsApp"
   - Install if not installed

2. **Check phone number format**
   - Current: `+918008505469`
   - Should be: `918008505469` (without +) for WhatsApp
   - The app automatically removes the + sign

3. **Try manually:**
   - Open WhatsApp
   - Search for: `918008505469`
   - Check if contact exists

---

### Issue 2: SMS Not Sending

**Symptoms:**
- No SMS received
- App shows "Failed to send SMS"

**Solutions:**

1. **Check SMS Permission:**
   ```
   Settings → Apps → Smart Helmet → Permissions → SMS → Allow
   ```

2. **Check Phone Number Format:**
   - Must include country code: `+918008505469`
   - No spaces or dashes

3. **Check SMS Service:**
   - Make sure phone has SMS plan/credit
   - Check if SMS is working (try sending test SMS manually)

4. **Check Logcat for Errors:**
   - In Android Studio: View → Tool Windows → Logcat
   - Filter by "SmartHelmet"
   - Look for SMS-related errors

---

### Issue 3: WhatsApp Opens But Message Not Sent

**Symptoms:**
- WhatsApp opens
- Message is pre-filled
- But you need to press "Send" manually

**Note:** This is normal! WhatsApp requires manual confirmation for security.

**Solution:**
- When WhatsApp opens, **press the Send button** to complete the alert

---

### Issue 4: Location Error Preventing Alert

**Symptoms:**
- "Error: Could not get location"
- Alert might not send

**Solution:**
- The app will still send alert even without location
- Enable Location Services:
  ```
  Settings → Location → ON
  Settings → Location → Mode → High Accuracy
  ```

---

## 🧪 How to Test & Verify

### Step 1: Test WhatsApp Alert

1. Make sure WhatsApp is installed on your phone
2. Make sure `+918008505469` is saved in your contacts (optional but helpful)
3. Simulate crash (use test button)
4. Wait for countdown or press "Emergency"
5. WhatsApp should open automatically
6. **Press Send button** in WhatsApp
7. Check the other phone for message

### Step 2: Test SMS Alert

1. Grant SMS permission when app asks
2. Simulate crash
3. Check Logcat for "SMS sent successfully"
4. Check the other phone for SMS
5. If not received, check:
   - Phone number format
   - SMS service/credit
   - Network connection

### Step 3: Check Logs

**In Android Studio:**
1. Open Logcat (View → Tool Windows → Logcat)
2. Filter by: `SmartHelmet`
3. Look for:
   - "Sending alert via WhatsApp to: ..."
   - "Emergency SMS sent to ..."
   - Any error messages

---

## 🔧 Quick Fixes

### Fix 1: Reinstall App with Latest Code

The new version has WhatsApp support. Reinstall:
```bash
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

### Fix 2: Verify Phone Number

Check `MainActivity.java` line 67:
```java
private static final String EMERGENCY_CONTACT = "+918008505469";
```

Make sure:
- ✅ Includes country code (+91)
- ✅ No spaces
- ✅ Correct number

### Fix 3: Test SMS Manually First

1. Open Messages app on your phone
2. Send test SMS to `+918008505469`
3. If it works, SMS service is fine
4. If it fails, check SMS plan/network

---

## 📱 What Happens When Crash is Detected

1. ✅ **Crash Alert Overlay Appears**
   - Shows countdown: "Sending alert in 15 seconds"

2. ✅ **WhatsApp Opens** (if installed)
   - Pre-filled message ready
   - User presses "Send"

3. ✅ **SMS Sends Automatically** (in background)
   - No user action needed
   - Should arrive immediately

4. ✅ **Both Methods Work Together**
   - WhatsApp for easy sending
   - SMS as reliable backup

---

## 🚨 If Still Not Working

### Check These:

1. **Phone Number:**
   - Is `+918008505469` correct?
   - Is it a valid WhatsApp number?
   - Is it a valid SMS number?

2. **Permissions:**
   - SMS permission granted?
   - Location permission granted?

3. **Services:**
   - WhatsApp installed?
   - SMS service active?
   - Internet connection (for WhatsApp)?

4. **Logs:**
   - Check Logcat for error messages
   - Look for "Failed to send" messages

---

## 💡 Recommended Solution

Since you said "which is easy go with it", **WhatsApp is the easiest**:

1. ✅ **No SMS permission needed**
2. ✅ **Works with internet** (no SMS charges)
3. ✅ **More reliable delivery**
4. ✅ **User can see message immediately**

The app now tries WhatsApp first, then SMS as backup. This gives you the best of both worlds!

---

## Next Steps

1. **Reinstall the app** (new version has WhatsApp support)
2. **Test crash detection**
3. **Check if WhatsApp opens**
4. **Press Send in WhatsApp**
5. **Verify message received on other phone**

If WhatsApp doesn't open, SMS will still be sent automatically as backup.
