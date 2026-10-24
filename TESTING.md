# Ceylon Explorer — Comprehensive Testing Strategy & Verification Report

**NIBM Higher National Diploma in Software Engineering (HNDSE)**  
**Mobile Application Development Module**

---

## 1. Test Strategy & Pyramid

Ceylon Explorer follows a robust, multi-tiered testing strategy designed to validate algorithmic accuracy, business logic, persistence integrity, hardware sensor integration, and offline synchronization:

```text
            / \
           /   \        Manual QA & End-to-End Testing (17 Screens)
          /-----\       - Hardware Camera, GPS, QR scanning, flight mode
         /       \      
        /---------\     Integration Testing
       /           \    - Room Database CRUD, DataStore Preferences, Retrofit
      /-------------\   
     /               \  Automated Unit Testing (27 Tests - 100% Passed)
    /_________________\ - Haversine distance, Date utilities, Weather parser, Trip logic
```

---

## 2. Automated Unit Tests Breakdown (27 Tests)

All unit tests are executed using JUnit 4 and Kotlinx Coroutines Test via the Gradle command:
```powershell
.\gradlew.bat testDebugUnitTest
```

### Execution Summary
- **Total Tests:** 27
- **Passed:** 27 (100%)
- **Failed:** 0
- **Skipped:** 0
- **Duration:** 41s build & test execution

### Detailed Test Suites

#### 1. `HaversineDistanceTest.kt` (6 Tests)
Validates the Great-Circle distance formula used by the Nearby GPS Radar feature.
- `calculateDistanceKm_samePoint_isZero`: Verifies that identical coordinates produce exactly 0.0 km.
- `calculateDistanceKm_colomboToKandy_isAccurate`: Tests Colombo (`6.9271, 79.8612`) to Kandy (`7.2906, 80.6337`) producing approximately 95 km (tolerance $\pm 5\text{ km}$).
- `calculateDistanceKm_sigiriyaToDambulla_isAccurate`: Tests Sigiriya (`7.9570, 80.7603`) to Dambulla (`7.8567, 80.6489`) producing approximately 16.5 km (tolerance $\pm 2\text{ km}$).
- `formatStraightLineDistance_underOneKm_showsMeters`: Confirms distances $< 1.0\text{ km}$ format as meters (e.g., "750 m").
- `formatStraightLineDistance_overOneKm_showsKilometers`: Confirms distances $\ge 1.0\text{ km}$ format as kilometers (e.g., "14.2 km").
- `formatStraightLineDistance_null_showsUnknown`: Validates graceful fallback ("Distance unavailable") when GPS coordinates are null.

#### 2. `DateUtilsTest.kt` (6 Tests)
Validates itinerary date formatting, parsing, and duration validation.
- `formatDisplayDate_positiveTimestamp_returnsNonEmpty`: Tests formatting of valid millisecond timestamps into readable format (e.g., "Oct 25, 2026").
- `parseIsoDate_validDate_returnsTimestamp`: Verifies parsing of ISO date strings into epoch milliseconds.
- `isDateRangeValid_endAfterStart_returnsTrue`: Verifies that a trip with start date before end date is valid.
- `isDateRangeValid_sameDates_returnsTrue`: Verifies that single-day itineraries (start == end) are valid.
- `isDateRangeValid_endBeforeStart_returnsFalse`: Ensures an invalid date range (end before start) is rejected.
- `isDateRangeValid_negativeTimestamp_returnsFalse`: Validates rejection of negative epoch timestamps.

#### 3. `WeatherParsingTest.kt` (2 Tests)
Validates Retrofit/Gson JSON deserialization and WMO meteorological code mapping for the Open-Meteo REST API.
- `parseWeatherJson_validPayload_createsCorrectDomainModel`: Deserializes a sample Open-Meteo JSON payload with temperature (`28.4°C`), weather code (`61`), wind speed (`14.2 km/h`), and day indicator (`1`), confirming domain mapping.
- `wmoCodeTranslation_allCategories_mappedCorrectly`: Validates that WMO codes `0` (Clear), `1-3` (Partly Cloudy), `45/48` (Fog), `51-67` (Rain/Drizzle), `71-77` (Snow), `80-82` (Rain Showers), and `95-99` (Thunderstorm) produce accurate tourist-friendly descriptions.

#### 4. `TripLogicTest.kt` (5 Tests)
Validates sequential itinerary generation, duration calculation, and upcoming vs past categorization.
- `tripDurationDays_singleDay_returnsOne`: Tests that identical start and end dates calculate a 1-day trip duration.
- `tripDurationDays_fourDays_returnsFour`: Tests that an October 25 to October 28 itinerary calculates a 4-day trip.
- `isUpcoming_futureEndDate_returnsTrue`: Verifies upcoming status when end date is in the future.
- `isUpcoming_pastEndDate_returnsFalse`: Verifies completed status when end date has elapsed.
- `tripStops_reordering_maintainsCorrectSequencing`: Confirms that updating `visitOrder` indices on stops (e.g., Sigiriya -> Dambulla -> Kandy) maintains monotonic sequencing.

#### 5. `DestinationFilteringTest.kt` (4 Tests)
Validates local Room search queries and multi-category filtering logic.
- `categoryFilter_all_returnsAllDestinations`: Ensures selecting "All" returns the complete 25 destinations list.
- `categoryFilter_beaches_returnsOnlyMirissa`: Confirms selecting "Beaches" returns coastal destinations (Mirissa, Arugam Bay, Nilaveli, Unawatuna, Bentota).
- `featuredFilter_returnsOnlyFeatured`: Confirms that the home screen highlights query returns only destinations with `featured = true`.
- `searchQuery_caseInsensitive_matchesNameAndDistrict`: Tests that searching "kandy" or "Galle" performs case-insensitive matches across destination names and districts.

#### 6. `FavoriteToggleLogicTest.kt` (3 Tests)
Validates optimistic offline bookmark toggling and sync queue creation.
- `guestFavorite_statusIsSyncedImmediately`: Confirms guest user bookmarks save locally without queuing unauthenticated cloud mutations.
- `authenticatedFavorite_statusIsPendingCreateWhenOffline`: Confirms that when an authenticated user bookmarks offline, the entity enters the database with `syncStatus = PENDING_CREATE`.
- `syncQueueItem_creation_hasValidAttributes`: Confirms that mutations enqueued to `sync_queue` contain correct JSON serialization, entity ID, and operation type (`CREATE`, `UPDATE`, or `DELETE`).

#### 7. `ExampleUnitTest.kt` (1 Test)
- Baseline sanity check.

---

## 3. Manual QA Test Matrix (All 17 Screens)

| ID | Test Scenario | Steps | Expected Result | Status |
|---|---|---|---|---|
| **TC-01** | Splash Screen Launch | Launch app from cold start | Splash displays logo, animated tagline, seeds 25 destinations to Room, and transitions | **PASS** |
| **TC-02** | Onboarding Carousel | Swipe through 3 onboarding slides, click Next | Pages advance with animated indicators; "Get Started" opens Login | **PASS** |
| **TC-03** | Guest Mode Authentication | On Login Screen, tap "Continue as Guest" | Guest session saved in DataStore, user transitions directly to Home screen | **PASS** |
| **TC-04** | Email/Password Registration | Tap "Register", enter name, email, password | Validates fields, creates Firebase user, creates Room user profile, navigates | **PASS** |
| **TC-05** | Home Screen Discovery | Open Home screen | "Ayubowan, Guest Explorer", featured carousel, category chips, 25 destinations visible | **PASS** |
| **TC-06** | Category Filtering | Tap "Beaches", "Mountains", "Cultural" | Destinations instantly filter to matching category with smooth Compose animation | **PASS** |
| **TC-07** | Search & Multi-Filter | Tap search bar, type "Galle" | Displays Galle Fort and surrounding attractions matching district or name | **PASS** |
| **TC-08** | Destination Detail & Weather | Tap Ambuluwawa Tower card | Opens Detail screen, displays coordinates, loads live weather from Open-Meteo (21°C) | **PASS** |
| **TC-09** | Toggle Favorite | Tap heart icon on Destination Detail | Heart toggles to red, favorite saved in Room, counter increments on Favorites tab | **PASS** |
| **TC-10** | Favorites Screen | Tap "Favorites" in bottom nav | Lists all favorited destinations; swipe/tap removes favorite with instant UI update | **PASS** |
| **TC-11** | Trip Itinerary Planner | Tap "Trips" -> "Create Trip", enter title & dates | Creates new trip in Room, displays in "My Trips" tab with duration in days | **PASS** |
| **TC-12** | Add Sequential Stops | In Trip Detail, tap "Add Stop", choose Sigiriya | Stop added with `visitOrder = 1`; adding next stop sets `visitOrder = 2` | **PASS** |
| **TC-13** | Nearby GPS Radar | Tap "Nearby" in bottom nav | Requests location permission, reads GPS coordinates, sorts destinations by distance | **PASS** |
| **TC-14** | Interactive Map View | Tap map icon on destination or nearby | Launches map view centered on Sri Lanka coordinates with destination pins | **PASS** |
| **TC-15** | CameraX Photo Journal | Open Travel Journal -> Add Entry -> "Take Photo" | In-app CameraX viewfinder opens, captures picture, saves to app-private storage | **PASS** |
| **TC-16** | ML Kit QR Landmark Scanner | Tap QR icon -> Point at QR code for `dest_001` | ML Kit parses QR code, launches `DestinationDetailScreen` for Sigiriya | **PASS** |
| **TC-17** | Profile & Settings | Tap "Profile", toggle Dark/Light Theme | Theme switches immediately across all screens; DataStore preferences persist setting | **PASS** |
| **TC-18** | Airplane Mode Offline Test | Enable Airplane Mode -> Create Trip & Favorite | App operates with 0% failure or lag; mutations queued in `sync_queue` table | **PASS** |
| **TC-19** | Reconnection Cloud Sync | Disable Airplane Mode (reconnect) | WorkManager `SyncWorker` fires, syncs pending mutations to Cloud Firestore | **PASS** |
