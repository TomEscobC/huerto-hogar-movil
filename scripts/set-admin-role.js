const admin = require('firebase-admin');
const path = require('path');

// Initialize Firebase Admin SDK
const serviceAccount = require('./serviceAccountKey.json');

admin.initializeApp({
  credential: admin.credential.cert(serviceAccount)
});

const db = admin.firestore();
db.settings({
  databaseId: 'huertohogar'
});

/**
 * Sets a user's role to ADMIN by email
 * Usage: node scripts/set-admin-role.js <email>
 */
async function setAdminRole(email) {
  try {
    console.log(`\n🔍 Buscando usuario con email: ${email}...`);

    // Query users collection for the user with the given email
    const usersSnapshot = await db.collection('users').where('email', '==', email).get();

    if (usersSnapshot.empty) {
      console.error(`❌ No se encontró ningún usuario con el email: ${email}`);
      console.log('\n💡 Usuarios disponibles:');
      const allUsers = await db.collection('users').get();
      allUsers.forEach(doc => {
        const user = doc.data();
        console.log(`   - ${user.email} (${user.name}) - Rol actual: ${user.role}`);
      });
      process.exit(1);
    }

    // Update the user's role to ADMIN
    const userDoc = usersSnapshot.docs[0];
    const userData = userDoc.data();

    console.log(`✓ Usuario encontrado: ${userData.name} (${userData.email})`);
    console.log(`  Rol actual: ${userData.role}`);

    await db.collection('users').doc(userDoc.id).update({
      role: 'ADMIN'
    });

    console.log(`✅ Rol actualizado a ADMIN exitosamente!\n`);

  } catch (error) {
    console.error('❌ Error al asignar rol de admin:', error.message);
    process.exit(1);
  } finally {
    // Clean up
    await admin.app().delete();
  }
}

// Get email from command line arguments
const email = process.argv[2];

if (!email) {
  console.error('\n❌ Error: Debes proporcionar un email');
  console.log('📖 Uso: node scripts/set-admin-role.js <email>\n');
  console.log('Ejemplo:');
  console.log('  node scripts/set-admin-role.js admin@example.com\n');
  process.exit(1);
}

// Run the script
setAdminRole(email);
