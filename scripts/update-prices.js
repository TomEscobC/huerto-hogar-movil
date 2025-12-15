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
 * Actualiza los precios de los productos
 */
async function updatePrices() {
  try {
    console.log('\n💰 Actualizando precios de productos...\n');

    // Mapeo de productos y sus nuevos precios
    const priceUpdates = {
      'Leche Entera Fresca': 1500.00,
      'Manzana Fuji Premium': 1200.00,
      'Plátano Cavendish': 750.00,
      'Zanahoria Orgánica': 650.00,
      'Naranja Valencia': 900.00,
      'Espinaca Fresca Orgánica': 850.00,
      'Miel Orgánica Pura': 2200.00,
      'Quinoa Orgánica': 1850.00,
      'Pimentón de Colores': 1150.00
    };

    // Obtener todos los productos
    const productsSnapshot = await db.collection('products').get();

    if (productsSnapshot.empty) {
      console.log('❌ No se encontraron productos');
      process.exit(1);
    }

    let updated = 0;
    let notFound = [];

    // Actualizar cada producto
    for (const [productName, newPrice] of Object.entries(priceUpdates)) {
      // Buscar el producto por nombre
      const productDoc = productsSnapshot.docs.find(doc =>
        doc.data().name === productName
      );

      if (productDoc) {
        const oldPrice = productDoc.data().price;
        await db.collection('products').doc(productDoc.id).update({
          price: newPrice
        });
        console.log(`✅ ${productName}: $${oldPrice} → $${newPrice}`);
        updated++;
      } else {
        console.log(`⚠️  No encontrado: ${productName}`);
        notFound.push(productName);
      }
    }

    console.log('\n📊 Resumen:');
    console.log(`   ✅ Actualizados: ${updated}`);
    console.log(`   ⚠️  No encontrados: ${notFound.length}`);

    if (notFound.length > 0) {
      console.log('\n   Productos no encontrados:');
      notFound.forEach(name => console.log(`   - ${name}`));
    }

    console.log('\n✨ Actualización completada!\n');

  } catch (error) {
    console.error('❌ Error al actualizar precios:', error.message);
    process.exit(1);
  } finally {
    // Clean up
    await admin.app().delete();
  }
}

// Run the script
updatePrices();
