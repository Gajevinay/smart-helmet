# Fix Gradle Lock Error

## Problem
"Cannot lock file hash cache" error occurs when OneDrive syncs files while Gradle is building.

## Quick Fix (Try This First)

### Option 1: Stop OneDrive Sync Temporarily
1. **Right-click OneDrive icon** in system tray (bottom right)
2. Click **"Pause syncing"** → **"2 hours"**
3. **In Android Studio**: File → Sync Project with Gradle Files
4. **After build succeeds**, resume OneDrive sync

### Option 2: Exclude .gradle Folder from OneDrive
1. **Right-click** the `tejas` folder in File Explorer
2. Select **"Always keep on this device"** (makes files local, not cloud-synced)
3. **Or**: OneDrive Settings → Sync and backup → Advanced settings → Exclude folders → Add `.gradle`

### Option 3: Move Project Outside OneDrive (Best Long-term Solution)
1. **Copy** `tejas` folder to: `C:\Users\karthik\Desktop\tejas` (outside OneDrive)
2. **Open** the new location in Android Studio
3. This prevents all OneDrive sync conflicts

## If Error Persists

### Kill Gradle Daemon
1. **Close Android Studio completely**
2. **Open PowerShell** and run:
   ```powershell
   cd "C:\Users\karthik\OneDrive\Desktop\tejas"
   .\gradlew --stop
   ```
3. **Delete lock files**:
   ```powershell
   Remove-Item -Path ".gradle\8.5\fileHashes" -Recurse -Force -ErrorAction SilentlyContinue
   ```
4. **Reopen Android Studio** and sync again

## Recommended: Move Project Outside OneDrive
OneDrive + Gradle builds = constant conflicts. Best solution:
- Move project to `C:\Users\karthik\Desktop\tejas` (local Desktop, not OneDrive)
- Or create `C:\Projects\tejas` folder
