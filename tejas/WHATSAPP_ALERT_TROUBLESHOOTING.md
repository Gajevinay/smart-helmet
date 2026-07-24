# WhatsApp Alert Troubleshooting Guide

## Important: WhatsApp Requires Manual Send

**CRITICAL**: When the app opens WhatsApp, you MUST manually press the **SEND** button in WhatsApp. The app cannot automatically send messages - this is a security feature of Android/WhatsApp.

## How the Alert System Works

1. **Crash Detected** → App shows countdown (15 seconds)
2. **Countdown Ends** → App fetches your GPS location
3. **Location Obtained** → App opens WhatsApp with pre-filled message
4. **YOU MUST PRESS SEND** → Tap the green send button in WhatsApp

## What the Message Contains

The emergency message includes:
- 🚨 Emergency Alert header
- Rider name
- 📍 **OpenStreetMap link** (clickable location link)
- 🕒 Timestamp
- Instructions to contact emergency services

## Testing Steps

1. **Open the app** and ensure helmet is connected
2. **Press "TEST CRASH DETECTION"** button
3. **Wait for countdown** to finish (or press "EMERGENCY" button)
4. **WhatsApp should open** with a pre-filled message
5. **VERIFY the message** contains:
   - Emergency alert text
   - OpenStreetMap link (starts with `https://www.openstreetmap.org/#map=15/`)
   - Your location coordinates
6. **PRESS THE GREEN SEND BUTTON** in WhatsApp
7. **Check the recipient phone** - message should arrive

## Common Issues & Solutions

### Issue 1: WhatsApp Doesn't Open
**Symptoms**: Toast says "WhatsApp not installed"
**Solution**: 
- Install WhatsApp from Google Play Store
- Or install WhatsApp Business

### Issue 2: WhatsApp Opens But Message is Empty
**Symptoms**: WhatsApp opens but no message appears
**Solution**:
- Check Logcat for errors (see below)
- Ensure location permission is granted
- Try again after granting all permissions

### Issue 3: Message Sent But Not Received
**Symptoms**: You pressed send, but recipient didn't get message
**Solutions**:
- Verify phone number is correct: `+918008505469` → formatted as `918008505469` for WhatsApp
- Ensure recipient has WhatsApp installed
- Check if recipient has blocked your number
- Verify internet connection on both phones

### Issue 4: OpenStreetMap Link Doesn't Work
**Symptoms**: Link in message doesn't open map
**Solution**:
- The link format is: `https://www.openstreetmap.org/#map=15/LATITUDE/LONGITUDE`
- Try opening link in a web browser
- Ensure internet connection is active

## Debugging with Logcat

To see detailed logs:

1. **Connect phone to computer via USB**
2. **Enable USB Debugging** on phone
3. **Open Android Studio** → View → Tool Windows → Logcat
4. **Filter by tag**: `SmartHelmet`
5. **Look for logs starting with**: `=== WhatsApp Alert Debug ===`

You should see:
```
=== WhatsApp Alert Debug ===
Emergency Contact: +918008505469
Formatted Phone Number: 918008505469
Location: 17.3850, 78.4867
Location Unavailable: false
Message length: XXX characters
Message preview: ...
WhatsApp URL: ...
WhatsApp found - opening with pre-filled message
```

## Phone Number Format

- **Emergency Contact Constant**: `+918008505469`
- **WhatsApp Format**: `918008505469` (removes +, spaces, dashes)
- **This is correct** for India (+91 country code)

## OpenStreetMap Link Format

The app uses this format:
```
https://www.openstreetmap.org/#map=15/LATITUDE/LONGITUDE
```

Example:
```
https://www.openstreetmap.org/#map=15/17.385044/78.486671
```

This link:
- Opens OpenStreetMap in a web browser
- Shows a map centered on the crash location
- Zoom level is 15 (good detail level)

## Quick Test Checklist

- [ ] App installed and permissions granted
- [ ] WhatsApp installed on phone
- [ ] Test crash button works
- [ ] Countdown appears and counts down
- [ ] WhatsApp opens automatically
- [ ] Message is pre-filled in WhatsApp
- [ ] OpenStreetMap link is in the message
- [ ] You pressed SEND in WhatsApp
- [ ] Recipient received the message
- [ ] OpenStreetMap link works when clicked

## Still Having Issues?

1. **Check Logcat** for error messages
2. **Verify phone number** is correct in code (line 71 of MainActivity.java)
3. **Test with a different phone number** to rule out recipient issues
4. **Ensure location services are enabled** on your phone
5. **Grant all app permissions** in Android Settings

## Code Location

- **WhatsApp sending method**: `sendEmergencyAlertViaWhatsApp()` (line ~1012)
- **Message formatting**: `formatEmergencyMessage()` (line ~1085)
- **OpenStreetMap URL**: Created in `formatEmergencyMessage()` (line ~1097)
- **Emergency contact**: `EMERGENCY_CONTACT` constant (line 71)
