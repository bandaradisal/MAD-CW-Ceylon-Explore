# Ceylon Explorer — Firebase Configuration & Backend Integration Guide

**NIBM Higher National Diploma in Software Engineering (HNDSE)**  
**Mobile Application Development Module**

---

## 1. Overview of Firebase Architecture

Ceylon Explorer utilizes Google Firebase as its cloud backend to provide:
1. **Firebase Authentication:** Secure user identity management supporting Email/Password sign-up and login, password reset emails, and seamless Guest Mode.
2. **Cloud Firestore:** NoSQL cloud document database for multi-device sync of user profiles, destination bookmarks, trip itineraries, and travel journal entries.
3. **Firebase Storage:** Cloud object storage bucket for backing up high-resolution travel photos taken via the CameraX travel journal.
4. **Offline Resilience:** The application operates as **Offline-First**. If Firebase is unreachable or the device is in airplane mode, all read and write operations execute without delay against the local Room database (`ceylon_explorer.db`). Changes are written to `sync_queue` and synchronized via AndroidX `WorkManager` once connectivity is re-established.

---

## 2. Setting Up a New Firebase Project

### Step 1: Create Project in Firebase Console
1. Navigate to the [Firebase Console](https://console.firebase.google.com/).
2. Click **Add Project** and name it `CeylonExplorer` (or `ceylon-explorer-tourism`).
3. (Optional) Disable Google Analytics for coursework testing simplicity.
4. Click **Create Project**.

### Step 2: Register the Android Application
1. In the Project Overview page, click the **Android** icon to add an Android app.
2. Enter the exact package name defined in the build file:
   ```text
   com.ceylonexplorer.tourism
   ```
3. Set the App nickname: `Ceylon Explorer`.
4. Generate and enter your Debug SHA-1 and SHA-256 signing certificates:
   ```powershell
   # Run keytool to obtain debug keystore SHA fingerprints:
   keytool -list -v -keystore "$env:USERPROFILE\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
   ```
5. Copy the `SHA1:` and `SHA256:` hexadecimal strings into the Firebase app registration dialog.
6. Download `google-services.json`.
7. Place `google-services.json` directly inside the `app/` directory:
   ```text
   C:\Users\User\Desktop\MAD_CW\CeylonExplorer\app\google-services.json
   ```

---

## 3. Configuring Authentication

1. In the Firebase Console left menu, navigate to **Build > Authentication**.
2. Click **Get Started**.
3. Under the **Sign-in method** tab, enable:
   - **Email/Password:** Enable the toggle. (Leave Email link/passwordless disabled).
   - **Anonymous:** (Optional, for guest migration).
4. Save the configuration.

---

## 4. Configuring Cloud Firestore

1. In the Firebase Console left menu, navigate to **Build > Firestore Database**.
2. Click **Create Database**.
3. Choose a nearby region (e.g., `asia-south1` Mumbai or `asia-southeast1` Singapore for optimal latency from Sri Lanka).
4. Start in **Production Mode** or **Test Mode** during coursework grading.
5. Apply the official Ceylon Explorer security rules:
   - Navigate to the **Rules** tab in Firestore.
   - Paste the contents of `firestore.rules` from this repository:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Helper function: Check if user is authenticated
    function isAuthenticated() {
      return request.auth != null;
    }
    
    // Helper function: Check if current user owns document
    function isOwner(userId) {
      return isAuthenticated() && request.auth.uid == userId;
    }

    // Destinations collection: Publicly readable by all users; writes restricted to admin
    match /destinations/{destinationId} {
      allow read: if true;
      allow write: if false; // Seeded via administrative scripts only
    }

    // Users collection: Each user can only read and modify their own profile
    match /users/{userId} {
      allow read, write: if isOwner(userId);
    }

    // User Favorites subcollection
    match /users/{userId}/favorites/{favoriteId} {
      allow read, write: if isOwner(userId);
    }

    // User Trips subcollection
    match /users/{userId}/trips/{tripId} {
      allow read, write: if isOwner(userId);
      
      // Nested Trip Stops subcollection
      match /stops/{stopId} {
        allow read, write: if isOwner(userId);
      }
    }

    // User Journal Entries subcollection
    match /users/{userId}/journal/{journalId} {
      allow read, write: if isOwner(userId);
    }
  }
}
```
6. Click **Publish**.

---

## 5. Configuring Firebase Storage (Photo Journal Backup)

1. In the Firebase Console left menu, navigate to **Build > Storage**.
2. Click **Get Started**, choose your preferred storage bucket location, and finish setup.
3. In the **Rules** tab, apply the rules from `storage.rules`:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    
    // Helper function: Check if user is authenticated
    function isAuthenticated() {
      return request.auth != null;
    }

    // User profile pictures: Max 5MB, image formats only
    match /users/{userId}/profile/{fileName} {
      allow read: if true;
      allow write: if isAuthenticated() && request.auth.uid == userId 
                    && request.resource.size < 5 * 1024 * 1024
                    && request.resource.contentType.matches('image/.*');
    }

    // User Travel Journal photos: Max 10MB, image formats only
    match /users/{userId}/journal/{fileName} {
      allow read: if isAuthenticated() && request.auth.uid == userId;
      allow write: if isAuthenticated() && request.auth.uid == userId
                    && request.resource.size < 10 * 1024 * 1024
                    && request.resource.contentType.matches('image/.*');
    }
  }
}
```
4. Click **Publish**.

---

## 6. Seeding Destinations to Cloud Firestore

To populate Cloud Firestore with the complete 25 Sri Lankan destinations dataset for cloud-synchronized queries:

1. Ensure [Node.js](https://nodejs.org/) (v18+) is installed.
2. In the Firebase Console, go to **Project Settings > Service Accounts**.
3. Click **Generate New Private Key**. Save the JSON file as `serviceAccountKey.json` inside the `scripts/` folder.
4. Run the seed script:
   ```bash
   cd scripts
   npm install firebase-admin
   node seed_firestore.js
   ```
5. The script will batch-upload all 25 destinations with their verified geographic coordinates, descriptions, entry fees, and opening hours directly to the `/destinations` collection.

---

## 7. Offline Resilience Verification (Coursework Demo)

To demonstrate Ceylon Explorer's offline-first architecture during viva or grading:

1. Launch Ceylon Explorer on the emulator or physical device.
2. Open the device settings and enable **Airplane Mode** (disabling all Wi-Fi and mobile data).
3. In the app:
   - Browse the 25 destinations — all load instantly with rich category details from Room.
   - Add Sigiriya Rock and Mirissa Beach to **Favorites** — favorites update instantly in Room, and entries are added to `sync_queue` with status `PENDING_CREATE`.
   - Create a new 3-day itinerary in **Trip Planner** — the trip is saved locally in `ceylon_explorer.db`.
   - Take a photo and save a note in **Travel Journal** — photo is saved to app-private storage, record is saved locally in Room.
4. Now **Disable Airplane Mode** (reconnect to Wi-Fi/Internet).
5. AndroidX `WorkManager` detects the `NetworkType.CONNECTED` constraint and executes `SyncWorker`:
   - It reads `sync_queue`, uploads the pending favorites, trips, and journals to Cloud Firestore, and marks local records as `SYNCED`.
   - Verification can be observed live in Android Studio Logcat filtered with tag `CeylonExplorer`.
