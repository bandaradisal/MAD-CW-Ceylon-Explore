-- ==============================================================================
-- CEYLON EXPLORER - SQLITE / ROOM DATABASE SCHEMA DEFINITION
-- Database File: ceylon_explorer.db
-- NIBM Coursework Deliverable: Relational Database Architecture
-- ==============================================================================

-- 1. Destinations Table (Master Table of Sri Lankan Tourism Locations)
CREATE TABLE IF NOT EXISTS `destinations` (
    `id` TEXT NOT NULL PRIMARY KEY,
    `name` TEXT NOT NULL,
    `district` TEXT NOT NULL,
    `province` TEXT NOT NULL,
    `category` TEXT NOT NULL,
    `description` TEXT NOT NULL,
    `highlights` TEXT NOT NULL,
    `latitude` REAL NOT NULL,
    `longitude` REAL NOT NULL,
    `imageReference` TEXT NOT NULL,
    `featured` INTEGER NOT NULL DEFAULT 0,
    `createdAt` INTEGER NOT NULL,
    `updatedAt` INTEGER NOT NULL
);

-- 2. Favorites Table (User Saved Destinations with Unique Composite Index)
CREATE TABLE IF NOT EXISTS `favorites` (
    `id` TEXT NOT NULL PRIMARY KEY,
    `userId` TEXT NOT NULL,
    `destinationId` TEXT NOT NULL,
    `createdAt` INTEGER NOT NULL,
    `updatedAt` INTEGER NOT NULL,
    `syncStatus` TEXT NOT NULL DEFAULT 'SYNCED'
);

CREATE UNIQUE INDEX IF NOT EXISTS `index_favorites_userId_destinationId` 
ON `favorites` (`userId`, `destinationId`);

CREATE INDEX IF NOT EXISTS `index_favorites_userId` 
ON `favorites` (`userId`);

CREATE INDEX IF NOT EXISTS `index_favorites_destinationId` 
ON `favorites` (`destinationId`);

-- 3. Trips Table (Personalized Travel Itineraries)
CREATE TABLE IF NOT EXISTS `trips` (
    `id` TEXT NOT NULL PRIMARY KEY,
    `userId` TEXT NOT NULL,
    `title` TEXT NOT NULL,
    `description` TEXT NOT NULL,
    `startDate` INTEGER NOT NULL,
    `endDate` INTEGER NOT NULL,
    `createdAt` INTEGER NOT NULL,
    `updatedAt` INTEGER NOT NULL,
    `syncStatus` TEXT NOT NULL DEFAULT 'SYNCED',
    `deleted` INTEGER NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS `index_trips_userId` 
ON `trips` (`userId`);

CREATE INDEX IF NOT EXISTS `index_trips_deleted` 
ON `trips` (`deleted`);

-- 4. Trip Stops Table (Child Table of Trips with Foreign Key Referential Integrity)
CREATE TABLE IF NOT EXISTS `trip_stops` (
    `id` TEXT NOT NULL PRIMARY KEY,
    `tripId` TEXT NOT NULL,
    `destinationId` TEXT NOT NULL,
    `visitOrder` INTEGER NOT NULL,
    `plannedDate` INTEGER,
    `notes` TEXT NOT NULL DEFAULT '',
    FOREIGN KEY (`tripId`) REFERENCES `trips`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
    FOREIGN KEY (`destinationId`) REFERENCES `destinations`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS `index_trip_stops_tripId` 
ON `trip_stops` (`tripId`);

CREATE INDEX IF NOT EXISTS `index_trip_stops_destinationId` 
ON `trip_stops` (`destinationId`);

-- 5. Journal Entries Table (Travel Memories, Photos, and GPS Locations)
CREATE TABLE IF NOT EXISTS `journal_entries` (
    `id` TEXT NOT NULL PRIMARY KEY,
    `userId` TEXT NOT NULL,
    `destinationId` TEXT,
    `title` TEXT NOT NULL,
    `description` TEXT NOT NULL,
    `imageUri` TEXT,
    `remoteImagePath` TEXT,
    `visitDate` INTEGER NOT NULL,
    `latitude` REAL,
    `longitude` REAL,
    `createdAt` INTEGER NOT NULL,
    `updatedAt` INTEGER NOT NULL,
    `syncStatus` TEXT NOT NULL DEFAULT 'SYNCED',
    `deleted` INTEGER NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS `index_journal_entries_userId` 
ON `journal_entries` (`userId`);

CREATE INDEX IF NOT EXISTS `index_journal_entries_destinationId` 
ON `journal_entries` (`destinationId`);

CREATE INDEX IF NOT EXISTS `index_journal_entries_deleted` 
ON `journal_entries` (`deleted`);

-- 6. Offline Sync Queue Table (Durable Queue for Offline Modifications)
CREATE TABLE IF NOT EXISTS `sync_queue` (
    `id` TEXT NOT NULL PRIMARY KEY,
    `userId` TEXT NOT NULL,
    `entityType` TEXT NOT NULL,
    `entityId` TEXT NOT NULL,
    `operation` TEXT NOT NULL,
    `createdAt` INTEGER NOT NULL,
    `attemptCount` INTEGER NOT NULL DEFAULT 0,
    `lastError` TEXT
);

CREATE INDEX IF NOT EXISTS `index_sync_queue_userId` 
ON `sync_queue` (`userId`);

CREATE INDEX IF NOT EXISTS `index_sync_queue_entityType_entityId` 
ON `sync_queue` (`entityType`, `entityId`);
