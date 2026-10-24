# Ceylon Explorer — Database Design & Inspection Guide

## Overview
Ceylon Explorer uses an **offline-first relational database architecture** implemented via **Room Persistence Library** atop SQLite. The local database serves as the single source of truth for the user interface, populated via pre-seeded Sri Lankan tourism assets and synchronized with Google Cloud Firestore.

- **Database Name**: `ceylon_explorer.db`
- **Location on Device**: `/data/data/com.ceylonexplorer.tourism/databases/ceylon_explorer.db`
- **Room Version**: 1 (Schema exported to `schemas/com.ceylonexplorer.tourism.data.local.CeylonExplorerDatabase/1.json`)

---

## Relational Architecture

```
+--------------------+        +--------------------+
|    destinations    |        |     favorites      |
+--------------------+        +--------------------+
| id (PK)            |<-------| id (PK)            |
| name               |        | userId             |
| district           |        | destinationId (FK) |
| province           |        | syncStatus         |
| category           |        +--------------------+
| description        |
| highlights         |        +--------------------+
| latitude           |        |       trips        |
| longitude          |        +--------------------+
| imageReference     |        | id (PK)            |
| featured           |        | userId             |
+---------^----------+        | title, dates       |
          |                   | syncStatus, deleted|
          |                   +---------^----------+
+---------+----------+                  |
|     trip_stops     |                  | (CASCADE)
+--------------------+                  |
| id (PK)            |                  |
| tripId (FK)        +------------------+
| destinationId (FK) |
| visitOrder         |
| plannedDate, notes |
+--------------------+

+--------------------+        +--------------------+
|  journal_entries   |        |     sync_queue     |
+--------------------+        +--------------------+
| id (PK)            |        | id (PK)            |
| userId             |        | userId             |
| destinationId (FK) |        | entityType         |
| title, description |        | entityId           |
| imageUri, visitDate|        | operation          |
| latitude, longitude|        | createdAt, attempts|
+--------------------+        +--------------------+
```

---

## Table Specifications

### 1. `destinations`
Stores official Sri Lankan tourist attractions with validated GPS coordinates, categorized by natural or cultural type.

### 2. `favorites`
Stores destinations bookmarked by the user. Contains a composite unique constraint on `(userId, destinationId)` ensuring idempotent bookmark toggles.

### 3. `trips`
Stores itineraries planned by the user, with start and end timestamps. Supports soft deletion (`deleted = 1`) to preserve offline-first tombstone semantics during cloud synchronization.

### 4. `trip_stops`
Child entity of `trips`. Features foreign key referential integrity with `ON DELETE CASCADE`: deleting a trip automatically removes all its child stops.

### 5. `journal_entries`
Records user travel logs with timestamps, notes, local image URIs, and optional captured GPS coordinates.

### 6. `sync_queue`
Durable queue for persisting create/update/delete operations executed while offline, guaranteeing zero data loss upon internet restoration.

---

## How to Inspect and Export the Database

### Method A: Using the Automated Export Script
Run the provided batch script from the project root:
```cmd
.\scripts\export_db.bat
```
This pulls `ceylon_explorer.db` directly from the Pixel 7 emulator and saves it to `database/ceylon_explorer_extracted.db`.

### Method B: Manual ADB Pull
```cmd
adb exec-out run-as com.ceylonexplorer.tourism cat databases/ceylon_explorer.db > database/ceylon_explorer.db
```

### Method C: Android Studio App Inspection
1. Open Android Studio.
2. Navigate to **View > Tool Windows > App Inspection**.
3. Select the **Database Inspector** tab.
4. Select `com.ceylonexplorer.tourism` and inspect `ceylon_explorer.db` live with real-time query support.
