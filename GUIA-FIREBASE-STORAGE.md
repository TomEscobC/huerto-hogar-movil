# 📸 Guía Completa: Firebase Storage para Imágenes

Esta guía te ayudará a configurar Firebase Storage y subir tus imágenes del proyecto React.

---

## 🎯 Opciones disponibles

Tienes **3 opciones** para manejar las imágenes:

### Opción 1: Firebase Storage (Recomendado) ☁️
- **Ventaja**: Escalable, CDN global, integración perfecta con Firebase
- **Costo**: Gratis hasta 5GB de almacenamiento y 1GB/día de transferencia
- **Uso**: Producción profesional

### Opción 2: URLs públicas temporales 🌐
- **Ventaja**: Rápido para testing
- **Desventaja**: No es profesional, las URLs pueden morir
- **Uso**: Solo para desarrollo/testing

### Opción 3: Recursos de la app 📱
- **Ventaja**: Sin necesidad de conexión a internet
- **Desventaja**: Aumenta el tamaño de la app
- **Uso**: Iconos y assets fijos

---

## 📋 Paso 1: Configurar Firebase Storage

### A. Habilitar Storage en Firebase Console

1. Ve a https://console.firebase.google.com/project/huerto-hogar-movil
2. Click en **"Storage"** en el menú lateral
3. Click en **"Get started"**
4. En el diálogo de reglas:
   - Selecciona **"Start in test mode"** (por ahora)
   - Click "Next"
5. Selecciona la ubicación (debe ser la misma que Firestore)
6. Click "Done"

### B. Configurar Reglas de Seguridad

1. En Storage, ve a la pestaña **"Rules"**
2. Copia el contenido del archivo `storage.rules` que creé
3. Click "Publish"

---

## 📤 Paso 2: Subir tus imágenes

Tienes **2 métodos** para subir imágenes:

---

### Método 1: Subida Manual (Rápido para pocas imágenes)

1. En Firebase Console → Storage
2. Click en "Upload file" o arrastra las imágenes
3. Crea una carpeta llamada `products`
4. Sube tus imágenes ahí
5. Click en cada imagen → "Get download URL"
6. Copia esa URL para usarla en Firestore

**Pros**: Simple, no requiere código
**Contras**: Tedioso si tienes muchas imágenes

---

### Método 2: Script Automático (Recomendado para muchas imágenes)

#### 2.1 Descargar Service Account Key

1. Ve a Firebase Console → ⚙️ Settings → **"Project settings"**
2. Ve a la pestaña **"Service accounts"**
3. Click en **"Generate new private key"**
4. Se descargará un archivo JSON (algo como `huerto-hogar-movil-firebase-adminsdk-xxxxx.json`)
5. **¡IMPORTANTE!** Renómbralo a `serviceAccountKey.json`
6. Muévelo a la carpeta `scripts/` del proyecto

#### 2.2 Configurar el script

Abre el archivo `scripts/upload-images.js` y modifica:

\`\`\`javascript
// Ruta a la carpeta donde están tus imágenes del proyecto React
const IMAGES_FOLDER = '../path/to/your/react/project/public/images/products';
\`\`\`

Ejemplo:
\`\`\`javascript
const IMAGES_FOLDER = '/Users/tuUsuario/MiProyectoReact/public/images/products';
\`\`\`

#### 2.3 Ejecutar el script

\`\`\`bash
cd scripts
npm install
npm run upload
\`\`\`

El script:
- ✅ Subirá todas las imágenes a Firebase Storage
- ✅ Las hará públicas automáticamente
- ✅ Generará un archivo `upload-results.json` con todas las URLs

#### 2.4 Usar las URLs generadas

Abre `scripts/upload-results.json`:

\`\`\`json
[
  {
    "fileName": "tomate.jpg",
    "url": "https://storage.googleapis.com/huerto-hogar-movil.../products/tomate.jpg",
    "success": true
  },
  ...
]
\`\`\`

Usa esas URLs cuando crees los productos en Firestore.

---

## 🔗 Paso 3: Usar las URLs en Firestore

Cuando crees productos en Firestore, usa las URLs de Storage:

\`\`\`json
{
  "name": "Tomate Cherry Orgánico",
  "imageUrl": "https://storage.googleapis.com/huerto-hogar-movil.../products/tomate.jpg",
  ...
}
\`\`\`

---

## 🚀 Alternativa Rápida para Testing

Si solo quieres probar rápido sin configurar Storage todavía, usa URLs de placeholder:

\`\`\`json
{
  "imageUrl": "https://via.placeholder.com/300x200?text=Tomate+Cherry"
}
\`\`\`

O usa servicios gratuitos de imágenes:
- https://picsum.photos/300/200 (imágenes aleatorias)
- https://placehold.co/300x200/png?text=Producto (placeholders personalizados)

---

## 📊 Estructura de carpetas en Storage

Recomendación:

\`\`\`
storage/
├── products/
│   ├── tomate-cherry.jpg
│   ├── lechuga-romana.jpg
│   └── albahaca.jpg
├── users/
│   └── {userId}/
│       └── profile.jpg
└── temp/
    └── (archivos temporales)
\`\`\`

---

## 🔐 Seguridad

### ⚠️ IMPORTANTE

**NUNCA subas `serviceAccountKey.json` a Git**

El archivo `.gitignore` ya está configurado para ignorarlo, pero verifica:

\`\`\`bash
git status
\`\`\`

Si ves `serviceAccountKey.json` en la lista, significa que NO está ignorado. Detenlo inmediatamente.

---

## 🆘 Solución de Problemas

### Error: "Service account key not found"
- Verifica que `serviceAccountKey.json` esté en la carpeta `scripts/`
- Verifica que el nombre sea exacto (respeta mayúsculas/minúsculas)

### Error: "Storage bucket not found"
- Verifica que Storage esté habilitado en Firebase Console
- Verifica que el bucket name sea correcto

### Error: "Permission denied"
- Verifica las reglas de Storage
- Verifica que las reglas permitan lectura pública para productos

### Las URLs no funcionan en la app
- Verifica que las imágenes sean públicas en Storage
- Verifica que la URL comience con `https://storage.googleapis.com/`

---

## 💡 Tips

1. **Optimiza las imágenes** antes de subirlas:
   - Tamaño recomendado: 800x600 píxeles
   - Formato: JPEG (mejor compresión) o WebP (mejor calidad/tamaño)
   - Usa herramientas como TinyPNG o ImageOptim

2. **Nombres de archivos**:
   - Usa nombres descriptivos: `tomate-cherry-organico.jpg`
   - Evita espacios y caracteres especiales
   - Usa minúsculas

3. **Caché**:
   - Las imágenes en Storage tienen caché automático
   - Cambiar el nombre del archivo invalida el caché

---

## 📞 ¿Necesitas ayuda?

Si tienes problemas:
1. Verifica los logs de error en la consola
2. Revisa la configuración de Firebase Console
3. Asegúrate de tener las dependencias instaladas
4. Verifica las rutas de archivos

¡Listo! Ahora tienes Firebase Storage configurado correctamente 🎉
