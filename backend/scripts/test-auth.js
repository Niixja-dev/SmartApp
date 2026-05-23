/**
 * Script de test bout-en-bout de l'authentification.
 *
 * Ce que fait ce script :
 * 1. Crée (ou récupère) un user Firebase de test
 * 2. Génère un custom token Firebase pour ce user
 * 3. Échange ce custom token contre un ID Token via l'API REST Firebase
 * 4. Appelle POST /api/v1/auth/sync avec l'ID Token → vérifie la création en BDD
 * 5. Appelle GET /api/v1/auth/me → vérifie qu'on retrouve le user
 *
 * Usage : node scripts/test-auth.js
 */

require('dotenv').config();
const admin = require('../src/config/firebase');

const TEST_EMAIL = 'test.user@smartapp.demo';
const TEST_UID = 'test-user-uid-' + Date.now();
const BACKEND_URL = `http://localhost:${process.env.PORT || 3000}`;

// Web API Key Firebase (publique, présente dans firebase-service-account.json
// indirectement, ou à récupérer dans Project Settings > General)
// On va la déduire en demandant à l'utilisateur de la fournir.
const FIREBASE_WEB_API_KEY = process.env.FIREBASE_WEB_API_KEY;

async function main() {
  if (!FIREBASE_WEB_API_KEY) {
    console.error('\n❌ FIREBASE_WEB_API_KEY manquant dans .env\n');
    console.error('Pour le récupérer :');
    console.error('  1. https://console.firebase.google.com');
    console.error('  2. Projet SmartApp → ⚙️ Paramètres du projet');
    console.error('  3. Onglet "Général" → section "Vos applications"');
    console.error('  4. Si tu as déjà ajouté l\'app Android, descend dans');
    console.error('     "Configuration du SDK" et copie la valeur de "apiKey"');
    console.error('     (commence par "AIzaSy...")');
    console.error('  5. Ajoute cette ligne dans backend/.env :');
    console.error('     FIREBASE_WEB_API_KEY=AIzaSy...\n');
    process.exit(1);
  }

  console.log('\n🧪 Test d\'authentification SmartApp');
  console.log('=====================================\n');

  // -----------------------------------------------------------
  // 1. Créer le user Firebase (ou nettoyer s'il existe)
  // -----------------------------------------------------------
  console.log('1️⃣  Création du user Firebase de test...');
  try {
    const existing = await admin.auth().getUserByEmail(TEST_EMAIL);
    await admin.auth().deleteUser(existing.uid);
    console.log('   (ancien user supprimé)');
  } catch (e) {
    // not found → OK
  }

  const userRecord = await admin.auth().createUser({
    uid: TEST_UID,
    email: TEST_EMAIL,
    emailVerified: true,
    displayName: 'Test User',
    password: 'TestPassword123!',
  });
  console.log(`   ✅ User Firebase créé : ${userRecord.uid}`);

  // -----------------------------------------------------------
  // 2. Générer un custom token
  // -----------------------------------------------------------
  console.log('\n2️⃣  Génération d\'un custom token...');
  const customToken = await admin.auth().createCustomToken(userRecord.uid);
  console.log('   ✅ Custom token généré');

  // -----------------------------------------------------------
  // 3. Échanger contre un ID Token via l'API REST Firebase
  // -----------------------------------------------------------
  console.log('\n3️⃣  Échange contre un ID Token...');
  const exchangeUrl = `https://identitytoolkit.googleapis.com/v1/accounts:signInWithCustomToken?key=${FIREBASE_WEB_API_KEY}`;
  const exchangeRes = await fetch(exchangeUrl, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ token: customToken, returnSecureToken: true }),
  });
  const exchangeData = await exchangeRes.json();
  if (!exchangeData.idToken) {
    console.error('   ❌ Échec :', exchangeData);
    process.exit(1);
  }
  const idToken = exchangeData.idToken;
  console.log('   ✅ ID Token récupéré (' + idToken.substring(0, 30) + '...)');

  // -----------------------------------------------------------
  // 4. Appel POST /auth/sync
  // -----------------------------------------------------------
  console.log('\n4️⃣  POST /api/v1/auth/sync...');
  const syncRes = await fetch(`${BACKEND_URL}/api/v1/auth/sync`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${idToken}`,
    },
    body: JSON.stringify({ name: 'Test User', role: 'CLIENT' }),
  });
  const syncData = await syncRes.json();
  if (!syncData.success) {
    console.error('   ❌ Échec :', syncData);
    process.exit(1);
  }
  console.log('   ✅ User synchronisé en BDD :');
  console.log('      id        =', syncData.data.user.id);
  console.log('      email     =', syncData.data.user.email);
  console.log('      name      =', syncData.data.user.name);
  console.log('      role      =', syncData.data.user.role);

  // -----------------------------------------------------------
  // 5. Appel GET /auth/me
  // -----------------------------------------------------------
  console.log('\n5️⃣  GET /api/v1/auth/me...');
  const meRes = await fetch(`${BACKEND_URL}/api/v1/auth/me`, {
    headers: { Authorization: `Bearer ${idToken}` },
  });
  const meData = await meRes.json();
  if (!meData.success) {
    console.error('   ❌ Échec :', meData);
    process.exit(1);
  }
  console.log('   ✅ Profil récupéré :', meData.data.email);

  // -----------------------------------------------------------
  // Nettoyage
  // -----------------------------------------------------------
  console.log('\n🧹 Nettoyage : suppression du user Firebase de test...');
  await admin.auth().deleteUser(userRecord.uid);
  console.log('   ✅ Fait');

  console.log('\n🎉 TOUS LES TESTS PASSENT !');
  console.log('=====================================\n');
  console.log('Tu peux vérifier dans MySQL :');
  console.log(`  SELECT * FROM users WHERE email = '${TEST_EMAIL}';`);
  console.log('(le user reste en BDD locale après le test)\n');

  process.exit(0);
}

main().catch((err) => {
  console.error('\n❌ Erreur :', err.message);
  console.error(err);
  process.exit(1);
});
