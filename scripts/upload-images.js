#!/usr/bin/env node

/**
 * Script para subir imágenes a Firebase Storage
 *
 * Uso:
 * 1. Instala dependencias: npm install firebase-admin
 * 2. Descarga el Service Account Key de Firebase Console
 * 3. Ejecuta: node upload-images.js
 */

const admin = require('firebase-admin');
const fs = require('fs');
const path = require('path');

// ============================================
// CONFIGURACIÓN - MODIFICA ESTAS RUTAS
// ============================================

// Ruta al archivo de credenciales de Firebase (Service Account Key)
const SERVICE_ACCOUNT_PATH = './serviceAccountKey.json';

// Ruta a la carpeta donde están tus imágenes del proyecto React
const IMAGES_FOLDER = '/Users/mimacbook/Documents/HuertoHogar/frontend/public/assets/image';

// Nombre del bucket de Storage (lo encuentras en Firebase Console)
const STORAGE_BUCKET = 'huerto-hogar-movil.firebasestorage.app';

// ============================================

// Inicializar Firebase Admin
try {
  const serviceAccount = require(SERVICE_ACCOUNT_PATH);

  admin.initializeApp({
    credential: admin.credential.cert(serviceAccount),
    storageBucket: STORAGE_BUCKET
  });

  console.log('✅ Firebase Admin inicializado correctamente');
} catch (error) {
  console.error('❌ Error al inicializar Firebase Admin:');
  console.error('   Asegúrate de:');
  console.error('   1. Descargar el Service Account Key desde Firebase Console');
  console.error('   2. Guardarlo como serviceAccountKey.json en la carpeta scripts/');
  console.error('   3. Actualizar SERVICE_ACCOUNT_PATH si está en otra ubicación\n');
  console.error('Error:', error.message);
  process.exit(1);
}

const bucket = admin.storage().bucket();

/**
 * Sube una imagen a Firebase Storage
 */
async function uploadImage(localPath, remotePath) {
  try {
    await bucket.upload(localPath, {
      destination: remotePath,
      metadata: {
        contentType: 'image/jpeg',
        metadata: {
          uploadedBy: 'migration-script',
          uploadedAt: new Date().toISOString()
        }
      }
    });

    // Hacer el archivo público
    const file = bucket.file(remotePath);
    await file.makePublic();

    // Obtener la URL pública
    const publicUrl = `https://storage.googleapis.com/${STORAGE_BUCKET}/${remotePath}`;

    return publicUrl;
  } catch (error) {
    throw new Error(`Error subiendo ${localPath}: ${error.message}`);
  }
}

/**
 * Procesa todas las imágenes en una carpeta
 */
async function uploadAllImages() {
  try {
    // Verificar que existe la carpeta de imágenes
    if (!fs.existsSync(IMAGES_FOLDER)) {
      console.error(`❌ No se encontró la carpeta: ${IMAGES_FOLDER}`);
      console.error('   Actualiza IMAGES_FOLDER en el script con la ruta correcta');
      process.exit(1);
    }

    const files = fs.readdirSync(IMAGES_FOLDER);
    const imageFiles = files.filter(file => {
      const ext = path.extname(file).toLowerCase();
      return ['.jpg', '.jpeg', '.png', '.gif', '.webp'].includes(ext);
    });

    if (imageFiles.length === 0) {
      console.log('⚠️  No se encontraron imágenes en la carpeta especificada');
      return;
    }

    console.log(`\n📤 Subiendo ${imageFiles.length} imágenes...\n`);

    const results = [];

    for (const file of imageFiles) {
      const localPath = path.join(IMAGES_FOLDER, file);
      const remotePath = `products/${file}`;

      try {
        const url = await uploadImage(localPath, remotePath);
        console.log(`✅ ${file} → ${url}`);

        results.push({
          fileName: file,
          url: url,
          success: true
        });
      } catch (error) {
        console.error(`❌ ${file} → Error: ${error.message}`);

        results.push({
          fileName: file,
          error: error.message,
          success: false
        });
      }
    }

    // Guardar resultados en un archivo JSON
    const outputPath = path.join(__dirname, 'upload-results.json');
    fs.writeFileSync(outputPath, JSON.stringify(results, null, 2));

    console.log(`\n✅ Proceso completado`);
    console.log(`📄 Resultados guardados en: ${outputPath}`);

    const successCount = results.filter(r => r.success).length;
    const failCount = results.filter(r => !r.success).length;

    console.log(`\n📊 Resumen:`);
    console.log(`   ✅ Exitosas: ${successCount}`);
    console.log(`   ❌ Fallidas: ${failCount}`);

    if (successCount > 0) {
      console.log(`\n💡 Próximos pasos:`);
      console.log(`   1. Usa las URLs de upload-results.json para actualizar Firestore`);
      console.log(`   2. O copia las URLs directamente cuando crees productos en Firebase Console`);
    }

  } catch (error) {
    console.error('❌ Error:', error);
    process.exit(1);
  }
}

// Ejecutar el script
uploadAllImages()
  .then(() => {
    console.log('\n✨ Script finalizado\n');
    process.exit(0);
  })
  .catch(error => {
    console.error('\n❌ Error fatal:', error);
    process.exit(1);
  });
