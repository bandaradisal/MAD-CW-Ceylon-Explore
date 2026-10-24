# Ceylon Explorer — Viva Voce & Presentation Defense Guide

**National Institute of Business Management (NIBM)**  
**Higher National Diploma in Software Engineering (HNDSE)**  
**Module:** Mobile Application Development (MAD)

---

## 1. 5-Minute Flawless Live Demonstration Script

When presenting to the examiners or assessors, follow this structured demonstration flow:

### Minute 1: Introduction & App Initialization
1. **Cold Launch:** Launch the app from the Pixel 7 emulator.
2. **Splash Screen:** Point out the animated national branding and explain that the `SeedDataImporter` runs asynchronously in the background on the IO dispatcher to ensure zero UI jank during first-launch database initialization.
3. **Onboarding:** Swipe through the 3 slides explaining the core capabilities (Discovery, Itinerary Planner, CameraX Photo Journal). Tap **Get Started**.
4. **Guest Mode:** On the Login Screen, highlight the Email/Password fields and input validation, then tap **Continue as Guest** to show frictionless guest exploration supported via Jetpack DataStore Preferences.

### Minute 2: Discovery, Multi-Filtering & Live Weather API
1. **Home Screen:** Highlight the curated Sri Lankan Material 3 color palette (Lion Gold `#E9AE45`, Rainforest Green `#087F5B`, Ocean Teal `#148A91`).
2. **Category Filter:** Tap **Beaches** — show the instant UI recomposition filtering to Mirissa, Arugam Bay, Nilaveli, Bentota, and Unawatuna.
3. **Search:** Tap the search bar and type `Ella` or `Galle` — show real-time query matching across both destination names and administrative districts.
4. **Destination Detail & Live Weather:** Tap **Ambuluwawa Tower** or **Sigiriya Rock**. Highlight:
   - The geographic coordinates (`Lat: 7.1819°, Lon: 80.5486°`).
   - The **Live Weather Card**: Point out that Retrofit has queried the Open-Meteo REST API, displaying the live temperature, weather condition (e.g., Drizzle/Clear), and wind speed in real time.

### Minute 3: Offline-First Architecture & Favorites
1. **Bookmark Destination:** Tap the heart icon — explain that the UI toggles optimistically in $< 16\text{ ms}$, commits to Room (`ceylon_explorer.db`), and if offline, logs an entry in `sync_queue`.
2. **Favorites Tab:** Tap **Favorites** in the bottom navigation bar to show the reactive update powered by Room's Kotlin `Flow`.
3. **Airplane Mode Test:** Pull down the emulator status shade, enable **Airplane Mode**. Show that browsing, searching, and favoriting continue to operate without error or latency because Room is the Single Source of Truth (SSOT).

### Minute 4: Hardware Sensors — GPS, CameraX & ML Kit
1. **Nearby GPS Radar:** Tap **Nearby** in the bottom nav. Explain how `FusedLocationProviderClient` retrieves device coordinates, and the **Great-Circle Haversine Formula** calculates the straight-line distance in kilometers to each of the 25 destinations.
2. **CameraX Photo Journal:** Navigate to **Photo Log** -> **Add Entry**. Tap **Take Photo**. Show the CameraX viewfinder rendering via AndroidX `PreviewView`, snap a photo, and show it saved securely to app-private cache with FileProvider URI handling.
3. **ML Kit QR Scanner:** Tap the **QR Guide** button. Point the camera at `scripts/generate_qr.html` on your computer screen (or trigger `ceylonexplorer://destination/dest_001` via ADB). Show the app instantly parsing the barcode and navigating to Sigiriya.

### Minute 5: Itinerary Planner & Summary
1. **Trip Planner:** Open the **Trips** tab. Tap **Create Trip**, name it `"7-Day Cultural Triangle Tour"`, set dates, and add stops (Sigiriya -> Dambulla -> Temple of the Tooth). Show sequential stop ordering (`visitOrder`).
2. **Settings & Theming:** Open **Profile**, toggle **Dark Mode** — show immediate system-wide theme recomposition with colors adapting to high-contrast dark tones.
3. **Conclusion:** Summarize that all 17 screens, 6 Room tables, Firebase integrations, and hardware sensors are native, robust, and supported by 27 passing automated unit tests.

---

## 2. Top 20 Examiner Questions & Model Answers

### Q1: Why did you choose Jetpack Compose over traditional XML layouts?
> **Answer:** "Jetpack Compose is Google's modern declarative UI toolkit for Android. Unlike imperative XML with `findViewById` or ViewBinding, Compose eliminates state synchronization bugs through Unidirectional Data Flow (UDF). Composable functions automatically recompose when their observed `StateFlow` changes. Furthermore, Compose significantly reduces boilerplate code, supports dynamic Material 3 theming natively, and provides better rendering performance through intelligent smart recomposition."

### Q2: What is Clean Architecture and how is it structured in your project?
> **Answer:** "Clean Architecture separates the application into concentric layers with strict dependency rules pointing inward:
> 1. **Presentation Layer:** Jetpack Compose screens and ViewModels.
> 2. **Domain Layer:** Pure Kotlin business models (`Destination`, `Trip`, `JournalEntry`) and repository interfaces. It has zero dependencies on Android framework SDKs.
> 3. **Data Layer:** Room database (`ceylon_explorer.db`), Retrofit weather API, and Firebase backend.
> This separation allows us to swap data sources or unit-test business logic without needing an Android emulator or UI harness."

### Q3: Why is Room considered the 'Single Source of Truth' (SSOT)?
> **Answer:** "In Ceylon Explorer, the UI never observes network responses directly. When remote data arrives from Retrofit or Firebase, it is saved into Room first. The UI observes Kotlin `Flow` streams emitted by Room DAOs. This guarantees that whether the user is online or offline, the UI always displays consistent, persistent data with zero flickering or race conditions."

### Q4: How does your offline-first synchronization engine work?
> **Answer:** "We use a Write-Ahead Sync Queue pattern. When an authenticated user performs a mutation while offline (such as creating a trip or favoriting an attraction), Room applies the change locally and appends a record to the `sync_queue` table with status `PENDING`. We then schedule an AndroidX `WorkManager` job (`SyncWorker`) with a `NetworkType.CONNECTED` constraint. When the device reconnects to Wi-Fi or cellular data, `SyncWorker` reads the queue, executes the corresponding Firestore writes, and marks the local entities as `SYNCED`."

### Q5: How did you implement the Haversine formula and why?
> **Answer:** "The Haversine formula calculates the great-circle distance between two points on a sphere given their longitudes and latitudes. We use it in `HaversineDistance.kt` to calculate the straight-line distance in kilometers from the user's current GPS position (from `FusedLocationProviderClient`) to each of the 25 Sri Lankan destination coordinates stored in Room. We selected this algorithm because it is mathematically exact for spherical approximations and computationally efficient on mobile CPUs."

### Q6: How does the in-app CameraX integration work?
> **Answer:** "We use the modern AndroidX CameraX library (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`). It provides a lifecycle-aware camera session bound to Compose's `LocalLifecycleOwner`. We bind two use cases: `Preview` (which renders the viewfinder onto an AndroidView) and `ImageCapture` (which writes compressed JPEG files directly into `context.filesDir/journal_images`). This guarantees proper memory management and prevents camera leaks when the user rotates the device or backgrounds the app."

### Q7: Why do you use FileProvider instead of `file://` URIs?
> **Answer:** "Since Android 7.0 (API 24), Android strictly prohibits exposing `file://` URIs across application boundaries to prevent security vulnerabilities, which would otherwise throw a `FileUriExposedException`. We configured AndroidX `FileProvider` with an XML definition in `res/xml/file_paths.xml` to generate secure `content://com.ceylonexplorer.tourism.fileprovider/...` URIs with temporary, scoped read permissions."

### Q8: How does the ML Kit QR scanner work on-device?
> **Answer:** "We integrate Google ML Kit Barcode Scanning (`com.google.mlkit:barcode-scanning`). We bind an `ImageAnalysis` use case to CameraX with `STRATEGY_KEEP_ONLY_LATEST` to process camera frames in real time without lagging the viewfinder. ML Kit runs on-device machine learning models to detect QR codes. When a valid destination URI (`ceylonexplorer://destination/{id}`) or raw destination ID is detected, it triggers a navigation event in our Compose `NavController`."

### Q9: Why did you choose DataStore Preferences over SharedPreferences?
> **Answer:** "Traditional `SharedPreferences` has known shortcomings: it performs synchronous I/O on the main thread, can cause ANRs (Application Not Responding), lacks transactional safety, and does not provide reactive observation out-of-the-box. Jetpack `DataStore Preferences` uses Kotlin Coroutines and `Flow` to provide asynchronous, non-blocking, transactional storage with safe error handling."

### Q10: How does your application seed the database with 25 destinations?
> **Answer:** "We maintain a curated JSON file at `app/src/main/assets/seed/destinations.json` containing 25 verified Sri Lankan destinations. On application start, `SeedDataImporter` checks if the database is empty (`destinationDao.countDestinations() == 0`). If empty, it parses the JSON using Gson and performs a batch insert inside a Room transaction on `Dispatchers.IO`. If the database already contains destinations, the import is skipped, ensuring zero duplicate data or startup latency."

### Q11: Why did you use Manual Dependency Injection instead of Hilt/Dagger?
> **Answer:** "For this application, we implemented the official Android Manual Dependency Injection pattern using `AppContainer` and `AppViewModelFactory`. This provides all the benefits of dependency injection—decoupling, inversion of control, and constructor testability—without the heavy annotation-processing overhead of Dagger/Hilt, which often increases compile times and causes KSP version conflicts on newer Kotlin compiler releases."

### Q12: How are database relationships modeled in Room?
> **Answer:** "We use Room's relational modeling annotations:
> - `TripEntity` represents the parent trip itinerary.
> - `TripStopEntity` has a foreign key referencing `TripEntity(id)` with `onDelete = ForeignKey.CASCADE`.
> - We define a composite POJO class `TripWithStops` annotated with `@Embedded` on the trip and `@Relation` on the stops list. This allows Room to automatically query and assemble the entire trip hierarchy in a single `@Transaction` query."

### Q13: What is the purpose of WorkManager in your architecture?
> **Answer:** "AndroidX `WorkManager` is the recommended solution for persistent, deferrable background work. Unlike standard Coroutine jobs or Services, WorkManager tasks survive application termination and device reboots. In Ceylon Explorer, `SyncWorker` guarantees that pending travel journal photos and itinerary mutations will eventually synchronize with Firebase even if the user closes the app while offline."

### Q14: How does your app support both Light and Dark modes?
> **Answer:** "We defined semantic Material 3 color schemes in `Theme.kt` with tailored contrast levels for both light and dark modes. The user's theme selection (`LIGHT`, `DARK`, or `SYSTEM`) is stored in `DataStorePreferences` and collected as a `StateFlow` in `MainActivity`. Jetpack Compose dynamically recomposes the entire hierarchy when the state changes without restarting the Activity."

### Q15: How does your app prevent SQL injection?
> **Answer:** "Room automatically uses parameterized SQLite statements (`RoomSQLiteQuery` with bound arguments like `?` or `:argument`). It never concatenates raw user strings into SQL queries. This completely prevents SQL injection attacks across all search and filtering queries."

### Q16: How did you handle Android runtime permissions for Camera and GPS?
> **Answer:** "We declare the required permissions (`CAMERA`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`) in `AndroidManifest.xml`. In Compose, we utilize `rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions())` to request permissions at runtime only when the user accesses the CameraX or Nearby GPS screens, providing explanatory rationale dialogs if permission is denied."

### Q17: What was the KSP2 signature issue during build and how was it solved?
> **Answer:** "During KSP2 compilation with Room 2.6.1 on JDK 25, the Java symbol processor encountered void return types on suspend DAO functions and threw `IllegalStateException: unexpected jvm signature V`. We resolved this cleanly in two steps:
> 1. Configured `arg("room.generateKotlin", "true")` in `app/build.gradle.kts` so Room generates idiomatic Kotlin implementation files via KotlinPoet instead of Java stubs.
> 2. Defined explicit return types (`Long`, `List<Long>`, and `Int`) on DAO insert, update, and delete methods, matching standard Room conventions and eliminating wildcard type variance clashes."

### Q18: What automated unit tests did you write?
> **Answer:** "We wrote 27 unit tests across 6 dedicated test classes:
> - `HaversineDistanceTest`: Validates distance calculations between real Sri Lankan coordinates.
> - `DateUtilsTest`: Tests date range validity, formatting, and ISO parsing.
> - `WeatherParsingTest`: Tests Open-Meteo REST API JSON deserialization and WMO meteorological code mapping.
> - `TripLogicTest`: Validates itinerary duration calculation and sequential stop reordering.
> - `DestinationFilteringTest`: Validates category filtering, featured listings, and search queries.
> - `FavoriteToggleLogicTest`: Tests optimistic offline bookmarking and sync queue generation."

### Q19: How is guest mode handled without security flaws?
> **Answer:** "In Guest Mode, user preferences and bookmarks are tagged locally with `userId = 'guest_user'`. The app saves data to Room, allowing full access to destinations, nearby GPS, weather, and itinerary planning without creating unauthenticated garbage documents in Cloud Firestore. If the user later registers or signs in, their local guest data can be migrated to their authenticated Firebase UID."

### Q20: What makes Ceylon Explorer stand out as an engineering deliverable?
> **Answer:** "Ceylon Explorer is not a prototype or mock frontend; it is a fully compiled native Android application with 17 operational screens, 27 automated unit tests, real Room SQLite database persistence, live Retrofit REST API meteorological weather, real-time Fused Location GPS with the Haversine formula, CameraX image capture with secure FileProvider URI integration, ML Kit QR code scanning, and offline-first cloud synchronization. It represents production-grade software engineering applied to Sri Lanka's tourism domain."
