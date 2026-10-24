# Ceylon Explorer — Developer Environment & Setup Guide

**NIBM Higher National Diploma in Software Engineering (HNDSE)**  
**Mobile Application Development Coursework**

---

## 1. System Requirements

To build, inspect, and run **Ceylon Explorer**, ensure your workstation meets the following minimum requirements:

- **Operating System:** Windows 10/11 (64-bit), macOS Monterey+, or Ubuntu Linux 22.04+
- **JDK:** OpenJDK 17, 21, or 25 (Project configured with `targetCompatibility = JavaVersion.VERSION_11` and JVM 24 fallback)
- **Android Studio:** Android Studio Ladybug (2024.2.1+) or newer
- **Android SDK Tools:**
  - Android SDK Platform 37 (`compileSdk = 37`, `targetSdk = 37`)
  - Minimum supported API: Android 8.0 Oreo (`minSdk = 26`)
  - Android SDK Build-Tools 35.0.0 or 36.0.0
  - Android Emulator (Pixel 7 with Google APIs recommended)
- **Memory:** 16 GB RAM recommended (minimum 8 GB)
- **Disk Space:** At least 10 GB free space for Android Studio, SDK platforms, and Gradle cache

---

## 2. Project Checkout & Preparation

1. Open your terminal (PowerShell, Command Prompt, or Bash) and navigate to your workspace directory:
   ```powershell
   cd C:\Users\User\Desktop\MAD_CW\CeylonExplorer
   ```
2. Verify project status with Git:
   ```powershell
   git status
   ```
3. Verify Gradle wrapper availability:
   ```powershell
   .\gradlew.bat --version
   ```
   *Expected Gradle version: 9.6.0 with Kotlin 2.2.10 and AGP 9.4.1.*

---

## 3. Building the Project

### Command-Line Compilation
Execute the following Gradle commands to assemble the project:

```powershell
# Clean build cache
.\gradlew.bat clean

# Compile Kotlin source files and verify Room KSP code generation
.\gradlew.bat compileDebugKotlin

# Assemble debug APK
.\gradlew.bat assembleDebug
```

The compiled APK will be generated at:
```text
app\build\outputs\apk\debug\app-debug.apk
```

---

## 4. Running the Automated Unit Test Suite

Execute all 27 unit tests to verify the core algorithms (Haversine formula, DateUtils validation, Weather JSON parsing, Trip date logic, and Destination multi-filtering):

```powershell
.\gradlew.bat testDebugUnitTest
```

### Viewing Test Results
After execution, Gradle produces detailed HTML and XML reports:
- **HTML Report:** `app\build\reports\tests\testDebugUnitTest\index.html`
- **XML Reports:** `app\build\test-results\testDebugUnitTest\*.xml`

Open the HTML report in your browser to inspect test results:
```powershell
Start-Process "app\build\reports\tests\testDebugUnitTest\index.html"
```

---

## 5. Deploying to Android Emulator or Physical Device

### Start Emulator
1. Open Android Studio -> **Device Manager**.
2. Start the **Pixel 7 Android 17 (API 37)** virtual device.
3. Alternatively, launch from terminal:
   ```powershell
   & "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -avd Pixel_7_API_37
   ```

### Check ADB Device Connection
Verify that ADB detects your running emulator:
```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices
```
*Expected output: `emulator-5554    device`*

### Install and Launch Ceylon Explorer
```powershell
# Install debug APK
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" -s emulator-5554 install -r app\build\outputs\apk\debug\app-debug.apk

# Launch MainActivity
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" -s emulator-5554 shell am start -n com.ceylonexplorer.tourism/.MainActivity
```

---

## 6. Inspecting the SQLite Database (`ceylon_explorer.db`)

### Method A: Android Studio App Inspection (Recommended)
1. In Android Studio, launch Ceylon Explorer on the emulator.
2. Open the **App Inspection** tab at the bottom toolbar.
3. Select **Database Inspector**.
4. Select `com.ceylonexplorer.tourism` and open `ceylon_explorer.db`.
5. You can now view and query live data across all 6 tables:
   - `destinations` (25 seeded rows)
   - `favorites`
   - `trips`
   - `trip_stops`
   - `journal_entries`
   - `sync_queue`

### Method B: Automated Database Extraction Script
Run the automated batch script located in the repository:
```powershell
.\scripts\export_db.bat
```
This script automatically pulls `ceylon_explorer.db`, `ceylon_explorer.db-wal`, and `ceylon_explorer.db-shm` from the app's internal storage (`/data/data/com.ceylonexplorer.tourism/databases/`) directly into your current directory for viewing in SQLite Studio, DB Browser for SQLite, or DBeaver.

---

## 7. Deep Link and QR Code Testing

Ceylon Explorer registers a custom deep link scheme:
```text
ceylonexplorer://destination/{destinationId}
```

### Test Deep Link via ADB
Simulate tapping a QR code or web link to open Sigiriya Rock Fortress (`dest_001`):
```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" -s emulator-5554 shell am start -a android.intent.action.VIEW -d "ceylonexplorer://destination/dest_001"
```

### Test Interactive QR Generation Suite
Open the interactive testing web page in your browser:
```powershell
Start-Process "scripts\generate_qr.html"
```
Point the in-app ML Kit QR Scanner at your screen to instantly navigate to any of the 25 Sri Lankan destinations!

---

## 8. Troubleshooting Common Issues

| Issue | Cause | Resolution |
|---|---|---|
| `Cannot query property testedVariantArtifacts` | KSP1 is incompatible with AGP 9.4 | Keep KSP2 enabled and ensure `room.generateKotlin = "true"` is set in `app/build.gradle.kts`. |
| `Duplicate resources [xml/file_paths]` | Source set conflict during incremental merge | Run `.\gradlew.bat clean` and re-run `.\gradlew.bat assembleDebug`. |
| `Offline Mode / Firebase Unreachable` | Emulator lacks active internet or Firebase not set up | Normal behavior: Ceylon Explorer is offline-first. All destinations, favorites, trips, and journals operate 100% locally from Room. |
| `Camera permission denied in Emulator` | Virtual scene not enabled | Go to Emulator Settings -> **Camera** -> set Front/Back camera to **VirtualScene** or **Webcam0**. |
| `Location coordinates return 0.0, 0.0` | Emulator GPS mock location not set | In Emulator Extended Controls -> **Location**, set latitude to `6.9271` and longitude to `79.8612` (Colombo, Sri Lanka). |
