const admin = require('firebase-admin');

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
 * Sincroniza usuarios de Authentication con Firestore
 */
async function syncUsers() {
  try {
    console.log('\n🔄 Sincronizando usuarios de Authentication con Firestore...\n');

    // Obtener todos los usuarios de Authentication
    const listUsersResult = await admin.auth().listUsers();
    const authUsers = listUsersResult.users;

    console.log(`📊 Usuarios en Authentication: ${authUsers.length}`);

    let created = 0;
    let existing = 0;
    let errors = 0;

    // Verificar cada usuario
    for (const authUser of authUsers) {
      try {
        // Verificar si el usuario ya existe en Firestore
        const userDoc = await db.collection('users').doc(authUser.uid).get();

        if (!userDoc.exists) {
          // Crear documento en Firestore
          await db.collection('users').doc(authUser.uid).set({
            uid: authUser.uid,
            email: authUser.email || '',
            name: authUser.displayName || '',
            role: 'CUSTOMER', // Rol por defecto
            createdAt: authUser.metadata.creationTime ? new Date(authUser.metadata.creationTime).getTime() : Date.now()
          });

          console.log(`✅ Creado: ${authUser.email} (${authUser.uid})`);
          created++;
        } else {
          console.log(`ℹ️  Ya existe: ${authUser.email} (${authUser.uid})`);
          existing++;
        }
      } catch (error) {
        console.error(`❌ Error con ${authUser.email}: ${error.message}`);
        errors++;
      }
    }

    console.log('\n📈 Resumen:');
    console.log(`   ✅ Creados: ${created}`);
    console.log(`   ℹ️  Ya existían: ${existing}`);
    console.log(`   ❌ Errores: ${errors}`);
    console.log(`   📊 Total: ${authUsers.length}\n`);

  } catch (error) {
    console.error('❌ Error al sincronizar usuarios:', error.message);
    process.exit(1);
  } finally {
    // Clean up
    await admin.app().delete();
  }
}

// Run the script
syncUsers();
