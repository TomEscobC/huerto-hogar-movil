#!/usr/bin/env node

/**
 * Script para poblar Firestore con productos de prueba
 * Usa las URLs generadas por upload-images.js
 */

const admin = require('firebase-admin');
const fs = require('fs');
const path = require('path');

// Configuración
const SERVICE_ACCOUNT_PATH = './serviceAccountKey.json';

// Cargar resultados de las imágenes
const uploadResults = require('./upload-results.json');

// Crear mapa de URLs por nombre de archivo
const imageUrls = {};
uploadResults.forEach(result => {
  if (result.success) {
    // Extraer nombre sin extensión
    const nameWithoutExt = result.fileName.replace(/\.[^/.]+$/, '');
    imageUrls[nameWithoutExt] = result.url;
  }
});

// Inicializar Firebase Admin
try {
  const serviceAccount = require(SERVICE_ACCOUNT_PATH);

  admin.initializeApp({
    credential: admin.credential.cert(serviceAccount)
  });

  console.log('✅ Firebase Admin inicializado');
} catch (error) {
  console.error('❌ Error al inicializar Firebase Admin:', error.message);
  process.exit(1);
}

// Conectar a la base de datos "huertohogar"
const db = admin.firestore();
db.settings({
  databaseId: 'huertohogar'
});

// Productos de ejemplo
const products = [
  {
    name: "Espinaca Fresca Orgánica",
    description: "Espinaca fresca cultivada orgánicamente, rica en hierro y nutrientes",
    price: 8.50,
    category: "Vegetables",
    imageUrl: imageUrls['espinaca-fresca'],
    stock: 45,
    unit: "manojo",
    isActive: true
  },
  {
    name: "Manzana Fuji Premium",
    description: "Manzanas Fuji dulces y crujientes, perfectas para snacks",
    price: 12.00,
    category: "Fruits",
    imageUrl: imageUrls['manzana-fuji'],
    stock: 100,
    unit: "kg",
    isActive: true
  },
  {
    name: "Quinoa Orgánica",
    description: "Quinoa orgánica de alta calidad, rica en proteínas",
    price: 18.50,
    category: "Grains",
    imageUrl: imageUrls['quinoa-organica'],
    stock: 30,
    unit: "kg",
    isActive: true
  },
  {
    name: "Naranja Valencia",
    description: "Naranjas Valencia jugosas, ideales para zumo natural",
    price: 9.00,
    category: "Fruits",
    imageUrl: imageUrls['naranja-valencia'],
    stock: 80,
    unit: "kg",
    isActive: true
  },
  {
    name: "Zanahoria Orgánica",
    description: "Zanahorias orgánicas frescas, cultivadas sin pesticidas",
    price: 6.50,
    category: "Vegetables",
    imageUrl: imageUrls['zanahoria-organica'],
    stock: 60,
    unit: "kg",
    isActive: true
  },
  {
    name: "Leche Entera Fresca",
    description: "Leche entera fresca de granja local",
    price: 15.00,
    category: "Dairy",
    imageUrl: imageUrls['leche-entera'],
    stock: 25,
    unit: "litro",
    isActive: true
  },
  {
    name: "Pimentón de Colores",
    description: "Mix de pimentones rojos, amarillos y verdes",
    price: 11.50,
    category: "Vegetables",
    imageUrl: imageUrls['pimenton-colores'],
    stock: 40,
    unit: "kg",
    isActive: true
  },
  {
    name: "Miel Orgánica Pura",
    description: "Miel 100% pura de flores silvestres",
    price: 22.00,
    category: "Natural Products",
    imageUrl: imageUrls['miel-organica'],
    stock: 20,
    unit: "500g",
    isActive: true
  },
  {
    name: "Plátano Cavendish",
    description: "Plátanos maduros perfectos para consumo directo",
    price: 7.50,
    category: "Fruits",
    imageUrl: imageUrls['platano-cavendish'],
    stock: 90,
    unit: "kg",
    isActive: true
  }
];

/**
 * Poblar Firestore con productos
 */
async function populateFirestore() {
  try {
    console.log(`\n📦 Creando ${products.length} productos en Firestore...\n`);

    const batch = db.batch();
    const productsRef = db.collection('products');

    products.forEach(product => {
      const docRef = productsRef.doc(); // Auto-generate ID
      batch.set(docRef, {
        ...product,
        createdAt: admin.firestore.FieldValue.serverTimestamp(),
        updatedAt: admin.firestore.FieldValue.serverTimestamp()
      });

      console.log(`✅ ${product.name} - $${product.price}`);
    });

    await batch.commit();

    console.log(`\n✨ ${products.length} productos creados exitosamente en Firestore!`);
    console.log(`\n🔗 Ver en Firebase Console:`);
    console.log(`   https://console.firebase.google.com/u/1/project/huerto-hogar-movil/firestore/data/~2Fproducts`);

  } catch (error) {
    console.error('❌ Error al poblar Firestore:', error);
    throw error;
  }
}

// Ejecutar
populateFirestore()
  .then(() => {
    console.log('\n✅ Script finalizado\n');
    process.exit(0);
  })
  .catch(error => {
    console.error('\n❌ Error fatal:', error);
    process.exit(1);
  });
