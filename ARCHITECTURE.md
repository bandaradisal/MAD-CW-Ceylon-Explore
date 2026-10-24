# Ceylon Explorer — System Architecture & Technical Specifications

**NIBM Higher National Diploma in Software Engineering (HNDSE)**  
**Mobile Application Development Module**

---

## 1. Architectural Philosophy

**Ceylon Explorer** is architected according to **Clean Architecture** principles and Google's recommended **Modern Android Architecture (MAA)** guide, using the **Model-View-ViewModel (MVVM)** presentation pattern with **Unidirectional Data Flow (UDF)**.

### Key Architectural Tenets:
1. **Separation of Concerns:** Clear boundaries between Presentation (UI/Compose), Domain (Business models & Repository contracts), and Data (Local Room, Remote Firebase, REST APIs).
2. **Offline-First Single Source of Truth (SSOT):** The Room database (`ceylon_explorer.db`) acts as the single source of truth for the presentation layer. UI components observe reactive Kotlin `Flow` streams from Room; network calls update Room, and Room updates the UI.
3. **Reactive State Management:** Screen state is modeled via immutable data classes exposed as `StateFlow` from ViewModels and collected using `collectAsStateWithLifecycle()` in Compose.
4. **Hardware Sensor Abstraction:** Hardware interfaces (CameraX, FusedLocationProviderClient, ML Kit Barcode Analyzer) are wrapped in lightweight service components within the `core/` package, decoupled from UI view logic.

---

## 2. High-Level Layered Architecture

```mermaid
graph TD
    subgraph Presentation Layer [Presentation Layer - Jetpack Compose & Material 3]
        UI[17 Compose Screens & Navigation Graph]
        VM[Screen ViewModels StateFlow]
    end

    subgraph Domain Layer [Domain Layer - Business Logic & Contracts]
        Models[Domain Models: Destination, Trip, JournalEntry, WeatherInfo]
        Repos[Repository Interfaces: DestinationRepo, TripRepo, AuthRepo, etc.]
    end

    subgraph Data Layer [Data Layer - Offline-First Persistence & Remote Sources]
        RepoImpl[Repository Implementations]
        Room[Room Database: ceylon_explorer.db]
        DataStore[DataStore Preferences]
        Retrofit[Retrofit Open-Meteo REST API]
        Firebase[Firebase Auth, Firestore, Storage]
        WorkManager[WorkManager SyncWorker]
    end

    subgraph Hardware Layer [Hardware Sensors & ML Services]
        GPS[FusedLocationProviderClient & Haversine Distance]
        Cam[CameraX Lifecycle & FileProvider]
        ML[Google ML Kit QR Barcode Analyzer]
    end

    UI -->|Events / User Actions| VM
    VM -->|Observes StateFlow| UI
    VM -->|Calls Repository Methods| Repos
    Repos -.->|Implemented by| RepoImpl
    RepoImpl -->|Reads / Writes SSOT| Room
    RepoImpl -->|Theme / Session| DataStore
    RepoImpl -->|Live Weather Data| Retrofit
    RepoImpl -->|Cloud Sync & Auth| Firebase
    WorkManager -->|Processes sync_queue| Firebase
    RepoImpl -->|Coordinates & Proximity| GPS
    UI -->|Viewfinder & Capture| Cam
    UI -->|Scan QR Code| ML
```

---

## 3. Unidirectional Data Flow (UDF)

In Ceylon Explorer, state flows down and events flow up:

```text
[ User Action / Sensor Event ]
           │
           ▼
     [ ViewModel ]
           │  (Calls repository suspend function)
           ▼
  [ Local Room Database ] (SSOT updated immediately)
           │
           ▼
[ Reactive Kotlin Flow emits new state ]
           │
           ▼
 [ ViewModel updates UI StateFlow ]
           │
           ▼
[ Jetpack Compose Screen recomposes with new State ]
```

### Example: Toggling a Destination Favorite
1. User taps heart icon on `DestinationCard`.
2. `HomeViewModel.toggleFavorite(destinationId)` is invoked.
3. `FavoriteRepositoryImpl.toggleFavorite(...)` checks Room. If present, it deletes; if absent, it inserts into `favorites`.
4. If user is online, it attempts a Firebase update. If offline or in guest mode, it logs a mutation to `sync_queue` with status `PENDING_CREATE`.
5. Room's reactive `getUserFavoriteDestinations()` emits the updated list of favorites.
6. The Compose UI updates the heart icon from outlined to filled red in under 16ms with zero UI freezing.

---

## 4. Offline-First Synchronization Engine

### The Problem:
Tourists in Sri Lanka often travel through national parks (Yala, Horton Plains), mountain ridges, or remote beaches with intermittent or nonexistent 4G/5G signals. Applications that depend on synchronous cloud requests fail or freeze.

### The Ceylon Explorer Solution:
1. **Write-Ahead Sync Queue:** All create, update, and delete actions for Trips, Trip Stops, and Journal entries write directly to the local Room database and simultaneously append a record to `sync_queue`:
   ```sql
   INSERT INTO sync_queue (id, userId, entityType, entityId, operation, payloadJson, status)
   VALUES ('uuid', 'user_123', 'TRIP', 'trip_456', 'CREATE', '{...}', 'PENDING');
   ```
2. **Constraint-Based WorkManager:** `SyncManager` registers a periodic and one-time WorkManager job (`SyncWorker`) with `NetworkType.CONNECTED` constraint.
3. **Execution & Idempotency:** When network connectivity is regained:
   - `SyncWorker` queries `syncQueueDao.getPendingSyncItems(userId)`.
   - It iterates through mutations and performs corresponding Firestore writes (`set()`, `update()`, or `delete()`).
   - For photos, `FirebaseStorageManager` uploads the JPEG file from app-private storage, obtains the download URL, and updates the Firestore journal document.
   - Upon successful cloud write, the sync queue item is deleted and the local entity's `syncStatus` is updated to `SYNCED`.

---

## 5. Hardware Sensor Implementations

### A. Location & Haversine Distance
- Located in `com.ceylonexplorer.tourism.core.location`.
- Utilizes `LocationServices.getFusedLocationProviderClient` with `PRIORITY_BALANCED_POWER_ACCURACY`.
- Computes straight-line distance in kilometers using the Great-Circle Haversine formula:
  $$d = 2r \arcsin\left(\sqrt{\sin^2\left(\frac{\Delta \phi}{2}\right) + \cos(\phi_1)\cos(\phi_2)\sin^2\left(\frac{\Delta \lambda}{2}\right)}\right)$$
  where $r = 6371\text{ km}$.
- Formats distances cleanly: meters if $< 1\text{ km}$, kilometers with one decimal place if $\ge 1\text{ km}$.

### B. CameraX & Secure File Sharing
- Located in `com.ceylonexplorer.tourism.core.camera`.
- Uses CameraX `ProcessCameraProvider` bound to the Compose `LocalLifecycleOwner`.
- Captures JPEG images into app-private cache:
  ```kotlin
  File(context.filesDir, "journal_images")
  ```
- Exposes secure content URIs using AndroidX `FileProvider` (`com.ceylonexplorer.tourism.fileprovider`) configured in `res/xml/file_paths.xml` to prevent `FileUriExposedException`.

### C. ML Kit QR Code Scanner
- Located in `com.ceylonexplorer.tourism.core.camera.QrCodeAnalyzer`.
- Binds `ImageAnalysis` use case to CameraX camera feed with `STRATEGY_KEEP_ONLY_LATEST`.
- ML Kit `BarcodeScanning.getClient()` processes frames and recognizes:
  1. Custom URIs: `ceylonexplorer://destination/{destinationId}`
  2. Raw Destination IDs: `dest_001` through `dest_025`
- Triggers instant Compose navigation to the scanned attraction.

---

## 6. Manual Dependency Injection (AppContainer)

Instead of introducing heavy annotation-processing overhead (such as Hilt/Dagger) that inflates build times and complicates KSP2 compatibility on newer Kotlin versions, Ceylon Explorer uses Android's officially documented **Manual Dependency Injection with AppContainer**:

- `CeylonExplorerApplication` instantiates a single `DefaultAppContainer`.
- `DefaultAppContainer` lazily initializes singletons:
  - `CeylonExplorerDatabase`
  - `DataStorePreferences`
  - `OpenMeteoWeatherService`
  - `FirebaseAuthManager`, `FirestoreManager`, `FirebaseStorageManager`
  - `LocationClient`, `NetworkMonitor`
  - All 6 Repositories
- ViewModels are instantiated via `AppViewModelFactory`, ensuring clean unit testability via constructor injection.
