const admin = require('firebase-admin');
const serviceAccount = require('./serviceAccountKey.json');
admin.initializeApp({ credential: admin.credential.cert(serviceAccount) });
const db = admin.firestore();
db.settings({ databaseId: 'huertohogar' });

db.collection('products').get().then(snapshot => {
  console.log('\n📦 Productos en Firestore:\n');
  snapshot.forEach(doc => {
    const data = doc.data();
    console.log(`  - "${data.name}" (precio actual: $${data.price})`);
  });
  admin.app().delete();
});
