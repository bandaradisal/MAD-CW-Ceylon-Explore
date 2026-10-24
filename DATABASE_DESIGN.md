# Ceylon Explorer — Database Design & Schema Specification

**NIBM Higher National Diploma in Software Engineering (HNDSE)**  
**Mobile Application Development Module**

---

## 1. Database Overview

Ceylon Explorer uses the **Android Jetpack Room Persistence Library** (`androidx.room`) to manage an offline-first SQLite database named:
```text
ceylon_explorer.db
```

### Architectural Principles
1. **Single Source of Truth (SSOT):** UI components observe reactive Kotlin `Flow` streams directly from Room DAOs. Remote data from Firestore or REST APIs is always written to Room first before presenting to the user.
2. **Offline Resilience:** All CRUD operations (destinations, favorites, trips, trip stops, and journal entries) execute locally and commit immediately.
3. **Optimistic UI Updates with Write-Ahead Sync Queue:** When a user creates, updates, or deletes records while offline, Room updates the local tables immediately and registers a corresponding record in `sync_queue`. The WorkManager `SyncWorker` processes this queue whenever network connectivity is active.

---

## 2. Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    USERS ||--o{ FAVORITES : bookmarks
    USERS ||--o{ TRIPS : plans
    USERS ||--o{ JOURNAL_ENTRIES : writes
    USERS ||--o{ SYNC_QUEUE : enqueues

    DESTINATIONS ||--o{ FAVORITES : targeted_by
    DESTINATIONS ||--o{ TRIP_STOPS : visited_at

    TRIPS ||--|{ TRIP_STOPS : contains

    DESTINATIONS {
        string id PK
        string name
        string district
        string province
        string category
        double latitude
        double longitude
        string shortDescription
        string detailedDescription
        string imageReference
        double rating
        int reviewCount
        boolean featured
        string bestTimeToVisit
        string openingHours
        string entranceFee
        long createdAt
        long updatedAt
    }

    FAVORITES {
        string id PK
        string userId FK
        string destinationId FK
        long createdAt
        string syncStatus
    }

    TRIPS {
        string id PK
        string userId FK
        string title
        string description
        long startDate
        long endDate
        long createdAt
        long updatedAt
        string syncStatus
        int deleted
    }

    TRIP_STOPS {
        string id PK
        string tripId FK
        string destinationId FK
        int visitOrder
        long visitDate
        string notes
    }

    JOURNAL_ENTRIES {
        string id PK
        string userId FK
        string destinationId
        string title
        string note
        string photoUri
        double latitude
        double longitude
        int rating
        long visitDate
        long createdAt
        long updatedAt
        string syncStatus
        int deleted
    }

    SYNC_QUEUE {
        string id PK
        string userId
        string entityType
        string entityId
        string operation
        string payloadJson
        int retryCount
        long createdAt
        long lastAttempt
        string status
        string error
    }
```

---

## 3. Detailed Table Specifications

### Table 1: `destinations`
Stores all tourism attractions, historical landmarks, beaches, mountains, waterfalls, and nature reserves in Sri Lanka.
- **Indices:** `index_destinations_category` on `category`, `index_destinations_province` on `province`, `index_destinations_featured` on `featured`.

| Column | Type | Nullable | Description |
|---|---|---|---|
| `id` | `TEXT` | `NO` | Primary key (e.g., `dest_001` for Sigiriya) |
| `name` | `TEXT` | `NO` | Destination name (e.g., "Sigiriya Rock Fortress") |
| `district` | `TEXT` | `NO` | Administrative district (e.g., "Matale") |
| `province` | `TEXT` | `NO` | Sri Lankan province (e.g., "Central Province") |
| `category` | `TEXT` | `NO` | Category: Cultural, Beaches, Wildlife, Mountains, Waterfalls, Adventure |
| `latitude` | `REAL` | `NO` | Geographic latitude in decimal degrees |
| `longitude` | `REAL` | `NO` | Geographic longitude in decimal degrees |
| `shortDescription` | `TEXT` | `NO` | One-sentence summary for card previews |
| `detailedDescription` | `TEXT` | `NO` | Comprehensive historical and logistical details |
| `imageReference` | `TEXT` | `NO` | Local asset path or remote image URL |
| `rating` | `REAL` | `NO` | Average tourist rating (1.0 to 5.0) |
| `reviewCount` | `INTEGER` | `NO` | Number of reviews |
| `featured` | `INTEGER` | `NO` | 1 if featured on home carousel, 0 otherwise |
| `bestTimeToVisit` | `TEXT` | `NO` | Recommended seasonal window (e.g., "December to April") |
| `openingHours` | `TEXT` | `NO` | Daily visiting hours (e.g., "06:30 AM – 05:30 PM") |
| `entranceFee` | `TEXT` | `NO` | Admission pricing in LKR / USD |
| `createdAt` | `INTEGER` | `NO` | Epoch millisecond timestamp |
| `updatedAt` | `INTEGER` | `NO` | Epoch millisecond timestamp |

---

### Table 2: `favorites`
Stores user bookmarked destinations.
- **Indices:** Unique composite index on `(userId, destinationId)` to prevent duplicate favorites.
- **Foreign Keys:** `destinationId -> destinations(id)` with `ON DELETE CASCADE`.

| Column | Type | Nullable | Description |
|---|---|---|---|
| `id` | `TEXT` | `NO` | Primary key UUID |
| `userId` | `TEXT` | `NO` | User identifier or "guest_user" |
| `destinationId` | `TEXT` | `NO` | Foreign key referencing `destinations(id)` |
| `createdAt` | `INTEGER` | `NO` | Bookmark creation timestamp |
| `syncStatus` | `TEXT` | `NO` | `SYNCED`, `PENDING_CREATE`, `PENDING_DELETE` |

---

### Table 3: `trips`
Stores custom itinerary headers created by tourists.
- **Indices:** Index on `(userId, deleted)`.

| Column | Type | Nullable | Description |
|---|---|---|---|
| `id` | `TEXT` | `NO` | Primary key UUID |
| `userId` | `TEXT` | `NO` | Owner user ID or guest identifier |
| `title` | `TEXT` | `NO` | Itinerary title (e.g., "7 Days Cultural Triangle Tour") |
| `description` | `TEXT` | `NO` | Tourist notes and trip overview |
| `startDate` | `INTEGER` | `NO` | Starting epoch date in milliseconds |
| `endDate` | `INTEGER` | `NO` | Ending epoch date in milliseconds |
| `createdAt` | `INTEGER` | `NO` | Creation timestamp |
| `updatedAt` | `INTEGER` | `NO` | Last modified timestamp |
| `syncStatus` | `TEXT` | `NO` | `SYNCED`, `PENDING_CREATE`, `PENDING_UPDATE`, `PENDING_DELETE` |
| `deleted` | `INTEGER` | `NO` | Soft delete flag (0 = active, 1 = deleted) |

---

### Table 4: `trip_stops`
Stores individual sequential destinations included in a trip itinerary.
- **Foreign Keys:** `tripId -> trips(id)` with `ON DELETE CASCADE`.
- **Indices:** Index on `(tripId, visitOrder)` for optimal ordered querying.

| Column | Type | Nullable | Description |
|---|---|---|---|
| `id` | `TEXT` | `NO` | Primary key UUID |
| `tripId` | `TEXT` | `NO` | Foreign key referencing parent `trips(id)` |
| `destinationId` | `TEXT` | `NO` | Foreign key referencing `destinations(id)` |
| `visitOrder` | `INTEGER` | `NO` | 1-based sequential stop order |
| `visitDate` | `INTEGER` | `NO` | Scheduled visit date in milliseconds |
| `notes` | `TEXT` | `NO` | Stop-specific notes and packing reminders |

---

### Table 5: `journal_entries`
Stores user travel journal memories, photographs, GPS tags, and personal impressions.
- **Indices:** Index on `(userId, deleted)`.

| Column | Type | Nullable | Description |
|---|---|---|---|
| `id` | `TEXT` | `NO` | Primary key UUID |
| `userId` | `TEXT` | `NO` | User owner ID |
| `destinationId` | `TEXT` | `YES` | Optional destination association ID |
| `title` | `TEXT` | `NO` | Memory title (e.g., "Sunrise atop Sigiriya Rock") |
| `note` | `TEXT` | `NO` | Narrative journal entry description |
| `photoUri` | `TEXT` | `YES` | Local FileProvider URI or remote Storage URL |
| `latitude` | `REAL` | `NO` | Captured GPS latitude at time of entry |
| `longitude` | `REAL` | `NO` | Captured GPS longitude at time of entry |
| `rating` | `INTEGER` | `NO` | Personal rating (1 to 5 stars) |
| `visitDate` | `INTEGER` | `NO` | Landmark visit date in milliseconds |
| `createdAt` | `INTEGER` | `NO` | Record creation timestamp |
| `updatedAt` | `INTEGER` | `NO` | Record last updated timestamp |
| `syncStatus` | `TEXT` | `NO` | Sync state tracking |
| `deleted` | `INTEGER` | `NO` | Soft delete flag |

---

### Table 6: `sync_queue`
Manages offline mutations waiting for cloud synchronization via WorkManager.

| Column | Type | Nullable | Description |
|---|---|---|---|
| `id` | `TEXT` | `NO` | Primary key UUID |
| `userId` | `TEXT` | `NO` | User identifier |
| `entityType` | `TEXT` | `NO` | `TRIP`, `JOURNAL`, `FAVORITE` |
| `entityId` | `TEXT` | `NO` | ID of the mutated local entity |
| `operation` | `TEXT` | `NO` | `CREATE`, `UPDATE`, `DELETE` |
| `payloadJson` | `TEXT` | `NO` | Serialized JSON representation of mutation |
| `retryCount` | `INTEGER` | `NO` | Number of failed sync attempts |
| `createdAt` | `INTEGER` | `NO` | Enqueue timestamp |
| `lastAttempt` | `INTEGER` | `NO` | Last attempted execution timestamp |
| `status` | `TEXT` | `NO` | `PENDING`, `IN_PROGRESS`, `FAILED` |
| `error` | `TEXT` | `YES` | Error description if sync failed |

---

## 4. Pre-Seeded Dataset Summary

The application includes `app/src/main/assets/seed/destinations.json`, which automatically seeds 25 authentic Sri Lankan destinations on the application's first launch:

1. **Sigiriya Rock Fortress** (Matale, Central) — Cultural & Heritage
2. **Temple of the Sacred Tooth Relic** (Kandy, Central) — Cultural & Heritage
3. **Galle Dutch Fort** (Galle, Southern) — Cultural & Heritage
4. **Mirissa Beach & Whale Watching** (Matara, Southern) — Beaches
5. **Yala National Park** (Hambantota, Southern) — Wildlife & Nature
6. **Nine Arch Bridge** (Ella, Uva) — Cultural & Heritage
7. **Little Adam's Peak** (Ella, Uva) — Mountains & Tea
8. **Dambulla Royal Cave Temple** (Matale, Central) — Cultural & Heritage
9. **Polonnaruwa Ancient City** (Polonnaruwa, North Central) — Cultural & Heritage
10. **Anuradhapura Sacred City** (Anuradhapura, North Central) — Cultural & Heritage
11. **Udawalawe National Park** (Ratnapura, Sabaragamuwa) — Wildlife & Nature
12. **Sinharaja Rain Forest Reserve** (Ratnapura, Sabaragamuwa) — Wildlife & Nature
13. **Horton Plains & World's End** (Nuwara Eliya, Central) — Mountains & Tea
14. **Arugam Bay Surf Point** (Ampara, Eastern) — Beaches
15. **Nilaveli Beach & Pigeon Island** (Trincomalee, Eastern) — Beaches
16. **Jaffna Dutch Fort & Nallur Temple** (Jaffna, Northern) — Cultural & Heritage
17. **Adams Peak / Sri Pada** (Nuwara Eliya, Central) — Mountains & Tea
18. **Unawatuna Beach & Peace Pagoda** (Galle, Southern) — Beaches
19. **Bambarakanda Falls** (Badulla, Uva) — Waterfalls
20. **Diyaluma Falls** (Badulla, Uva) — Waterfalls
21. **Ambuluwawa Biodiversity Tower** (Kandy/Gampola, Central) — Adventure
22. **Minneriya Elephant Gathering** (Polonnaruwa, North Central) — Wildlife & Nature
23. **Pinnawala Elephant Orphanage** (Kegalle, Sabaragamuwa) — Wildlife & Nature
24. **Bentota Beach & Water Sports** (Galle, Southern) — Beaches
25. **Kitulgala White Water Rafting** (Kegalle, Sabaragamuwa) — Adventure
