const admin = require('firebase-admin');
const path = require('path');
const fs = require('fs');

const serviceAccountPath = path.resolve(
  process.cwd(),
  process.env.FIREBASE_SERVICE_ACCOUNT_PATH || './firebase-service-account.json'
);

if (!fs.existsSync(serviceAccountPath)) {
  console.error(`❌ Fichier Firebase service account introuvable : ${serviceAccountPath}`);
  console.error('   Place le fichier firebase-service-account.json dans backend/');
  process.exit(1);
}

const serviceAccount = require(serviceAccountPath);

admin.initializeApp({
  credential: admin.credential.cert(serviceAccount),
});

console.log('✅ Firebase Admin SDK initialisé');

module.exports = admin;
