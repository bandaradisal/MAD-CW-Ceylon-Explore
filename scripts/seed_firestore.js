/**
 * Ceylon Explorer - Firestore Destination Importer Script
 * 
 * Usage:
 * 1. Download your serviceAccountKey.json from Firebase Console:
 *    Project Settings -> Service Accounts -> Generate New Private Key
 * 2. Place it in this scripts/ folder as `serviceAccountKey.json` (do NOT commit this key).
 * 3. Run:
 *    npm install firebase-admin
 *    node scripts/seed_firestore.js
 */

const admin = require('firebase-admin');
const fs = require('fs');
const path = require('path');

const serviceAccountPath = path.join(__dirname, 'serviceAccountKey.json');
const seedFilePath = path.join(__dirname, '..', 'seed', 'destinations.json');

if (!fs.existsSync(serviceAccountPath)) {
  console.error('[ERROR] Service account file not found!');
  console.error('Please download serviceAccountKey.json from Firebase Console into scripts/ folder.');
  console.error('Command to execute once provided: node scripts/seed_firestore.js');
  process.exit(1);
}

if (!fs.existsSync(seedFilePath)) {
  console.error(`[ERROR] Seed file not found at ${seedFilePath}`);
  process.exit(1);
}

const serviceAccount = require(serviceAccountPath);

admin.initializeApp({
  credential: admin.credential.cert(serviceAccount)
});

const db = admin.firestore();

async function seedDestinations() {
  console.log('Reading seed/destinations.json...');
  const rawData = fs.readFileSync(seedFilePath, 'utf8');
  const destinations = JSON.parse(rawData);

  console.log(`Found ${destinations.length} destinations to import.`);

  let importedCount = 0;
  const batch = db.batch();

  for (const dest of destinations) {
    if (!dest.id || !dest.name || !dest.category || dest.latitude === undefined || dest.longitude === undefined) {
      console.warn(`[WARN] Skipping invalid record: ${JSON.stringify(dest)}`);
      continue;
    }

    const docRef = db.collection('destinations').doc(dest.id);
    const dataToSave = {
      ...dest,
      updatedAt: Date.now(),
      createdAt: dest.createdAt || Date.now()
    };

    batch.set(docRef, dataToSave, { merge: true });
    importedCount++;
  }

  await batch.commit();
  console.log(`[SUCCESS] Successfully imported ${importedCount} destinations to Cloud Firestore!`);
  process.exit(0);
}

seedDestinations().catch(err => {
  console.error('[ERROR] Seed import failed:', err);
  process.exit(1);
});
