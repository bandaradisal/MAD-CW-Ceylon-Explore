# Ceylon Explorer — Native Android Tourism Application

**National Institute of Business Management (NIBM)**  
**Higher National Diploma in Software Engineering (HNDSE)**  
**Module:** Mobile Application Development (MAD)  
**Package Name:** `com.ceylonexplorer.tourism`  
**Target Platform:** Android 8.0 (API 26) to Android 17 (API 37)  
**Primary Test Device:** Google Pixel 7 (Android 17, API 37, 1080x2400)

---

## 1. Executive Summary

**Ceylon Explorer** is an offline-first, production-grade native Android tourism and travel planning application engineered exclusively for Sri Lanka. Built entirely in Kotlin and modern Jetpack Compose (Material 3), the application serves international and domestic tourists by providing interactive destination discovery, real-time live weather feeds, GPS proximity calculation, custom sequential trip itinerary planning, a private multimedia travel journal with CameraX, QR code landmark identification with ML Kit, and bidirectional cloud synchronization with Firebase.

The application adheres strictly to **Clean Architecture** and the **Unidirectional Data Flow (UDF)** MVVM pattern, using Android Jetpack Room as the Single Source of Truth (SSOT). Every feature is fully operational in 100% offline environments (airplane mode), seamlessly queuing mutations in a local write-ahead log and synchronizing with Google Cloud Firestore and Firebase Storage whenever network connectivity is restored.

---

## 2. Key Features

- **17 Functional Screens:** Complete user journey from Splash, Onboarding, Authentication (Login/Register/Guest), Home Discovery, Search & Multi-filter, Destination Detail, Favorites, Sequential Trip Planner, Trip Detail, Nearby GPS Radar, Map View, Travel Journal List, Add/Edit Journal Entry, CameraX Lens, ML Kit QR Code Scanner, User Profile, and App Settings.
- **Pre-Seeded Curated Database:** 25 authentic Sri Lankan destinations across all 9 provinces (Central, Western, Southern, Northern, Eastern, North Central, North Western, Uva, Sabaragamuwa) and 6 categories (Cultural & Heritage, Beaches, Wildlife & Nature, Mountains & Tea, Waterfalls, Adventure).
- **Live Meteorological Conditions:** Real-time temperature (°C), weather code descriptions (Clear, Rain, Thunderstorm, Fog, etc.), wind speeds, and day/night indicators via Open-Meteo REST API.
- **Hardware GPS & Haversine Formula:** Real-time distance calculation from user's current GPS coordinates (via FusedLocationProviderClient) using the Great-Circle Haversine distance algorithm.
- **Custom Sequential Itinerary Planner:** Plan multi-day tours, calculate durations, reorder stops with visit order indices, and track upcoming vs completed itineraries.
- **CameraX Multimedia Travel Journal:** Capture photos directly into app-private storage, record location tags, visit dates, and ratings, and view thumbnail previews with secure FileProvider URI integration.
- **ML Kit QR Landmark Scanner:** Real-time camera barcode analysis recognizing `ceylonexplorer://destination/{id}` deep links and raw destination IDs with instant navigation.
- **Robust Offline-First Synchronization:** WorkManager `SyncWorker` processing `sync_queue` entries with exponential backoff and network constraints.
- **Sri Lankan Cultural Design System:** Curated color palette featuring Sri Lankan Lion Gold (`#E9AE45`), Tropical Rainforest Green (`#087F5B`), Indian Ocean Teal (`#148A91`), and Coral Terra Cotta (`#E8590C`) with dynamic dark/light theme switching.

---

## 3. Technology Stack & Dependencies

| Category | Technology / Library | Version | Purpose |
|---|---|---|---|
| **Language** | Kotlin | 2.2.10 | Native modern Android development |
| **UI Framework** | Jetpack Compose + Material 3 | 2026.02.01 (BoM) | Declarative UI, dynamic theming, animations |
| **Architecture** | MVVM + Clean Architecture | Android Jetpack | Separation of concerns, testability, UDF |
| **Local Database** | Room Persistence Library | 2.6.1 (KSP) | SQLite abstraction (`ceylon_explorer.db`), SSOT |
| **Preferences** | Jetpack DataStore Preferences | 1.1.2 | Reactive key-value storage for theme/guest/session |
| **Networking** | Retrofit + OkHttp3 + Gson | 2.11.0 / 4.12.0 | Open-Meteo REST API weather integration |
| **Hardware - Camera** | CameraX (Core, 2, Lifecycle, View) | 1.4.1 | In-app viewfinder and photo capture |
| **Hardware - Machine Learning** | Google ML Kit Barcode Scanning | 17.3.0 | On-device QR code destination scanning |
| **Hardware - Location** | Google Play Services Location | 21.3.0 | FusedLocationProviderClient GPS tracking |
| **Image Loading** | Coil Compose | 2.7.0 | Asynchronous image loading with caching |
| **Background Work** | AndroidX WorkManager | 2.10.0 | Offline-first sync scheduler (`SyncWorker`) |
| **Cloud Backend** | Firebase (Auth, Firestore, Storage) | 33.7.0 (BoM) | User accounts, cloud persistence, photo backup |
| **Unit Testing** | JUnit 4 + Coroutines Test | 4.13.2 / 1.9.0 | Automated unit tests (27 unit tests) |

---

## 4. Project Structure

```text
CeylonExplorer/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── assets/seed/destinations.json       # 25 authentic Sri Lanka destinations
│   │   │   ├── java/com/ceylonexplorer/tourism/
│   │   │   │   ├── core/                           # Location, Camera, QR, Network monitors
│   │   │   │   ├── data/
│   │   │   │   │   ├── local/                      # Room entities, DAOs, Database, DataStore, Seeder
│   │   │   │   │   ├── remote/                     # Retrofit API, Firebase Auth/Firestore/Storage
│   │   │   │   │   ├── repository/                 # Repository implementations
│   │   │   │   │   └── sync/                       # WorkManager SyncWorker & SyncManager
│   │   │   │   ├── di/                             # AppContainer manual dependency injection
│   │   │   │   ├── domain/                         # Domain models & Repository interfaces
│   │   │   │   ├── ui/                             # 17 Compose screens, navigation, theme & components
│   │   │   │   └── viewmodel/                      # Screen ViewModels & AppViewModelFactory
│   │   │   └── res/                                # Drawables, strings, file_paths.xml, mipmap icons
│   │   └── test/java/com/ceylonexplorer/tourism/   # 27 Automated unit tests
├── database/                                       # Room DDL schema & inspection documentation
├── scripts/                                        # export_db.bat, seed_firestore.js, generate_qr.html
├── ARCHITECTURE.md                                 # Technical architecture & UDF design document
├── DATABASE_DESIGN.md                              # Entity-Relationship diagram & schema reference
├── FIREBASE_SETUP.md                               # Firebase Console configuration & rules guide
├── SETUP_GUIDE.md                                  # Developer installation & run instructions
├── TESTING.md                                      # Comprehensive test strategy & execution logs
├── COURSEWORK_REQUIREMENTS.md                      # NIBM MAD learning outcomes mapping matrix
└── VIVA_GUIDE.md                                   # Assessor questions & defense preparation guide
```

---

## 5. Quick Start Instructions

### Prerequisites
- Android Studio Ladybug (2024.2+) or Meerkat
- JDK 17, 21, or 25 (Java 24 bytecode target)
- Android SDK Platform 37 (`compileSdk = 37`, `minSdk = 26`)
- Android Emulator or physical device (Pixel 7 recommended)

### Build and Run via Terminal
```powershell
# 1. Clean and compile debug APK
.\gradlew.bat assembleDebug

# 2. Run all 27 unit tests
.\gradlew.bat testDebugUnitTest

# 3. Install onto connected emulator/device
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r app\build\outputs\apk\debug\app-debug.apk

# 4. Launch Ceylon Explorer
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am start -n com.ceylonexplorer.tourism/.MainActivity
```

---

## 6. Verification & Test Summary

- **Total Automated Tests:** 27 unit tests executed.
- **Failures:** 0.
- **Skipped:** 0.
- **Build Status:** `BUILD SUCCESSFUL` across all Gradle build and test tasks.
- **Verified on Hardware Emulator:** Pixel 7 Android 17 (API 37) running at 1080x2400 resolution.

---

## 7. Author & Coursework Details

**MOBILE APPLICATION DEVELOPMENT (MAD)**
**COURSEWORK SUBMISSION**

**Group Name:** Ceylon Explore
**Project Name:** Ceylon Explore

**GROUP MEMBERS**

1. R Krishnaram – KAHNDSE261F-013
2. R M D P Bandara – KAHNDSE261F-024
3. S M A M Abeysinghe – KAHNDSE261F-026
4. R Rohith – KAHNDSE261F-030
