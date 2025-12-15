# 📤 Script de Subida de Imágenes a Firebase Storage

## 🚀 Inicio Rápido

### Paso 1: Obtener Service Account Key

1. Ve a [Firebase Console](https://console.firebase.google.com/project/huerto-hogar-movil/settings/serviceaccounts/adminsdk)
2. Click en **"Generate new private key"**
3. Guarda el archivo como `serviceAccountKey.json` en esta carpeta

### Paso 2: Instalar dependencias

```bash
cd scripts
npm install
```

### Paso 3: Ejecutar el script

```bash
npm run upload
```

El script subirá automáticamente todas las imágenes encontradas en:
```
/Users/mimacbook/Documents/HuertoHogar/frontend/public/assets/image/
```

### Paso 4: Ver resultados

Después de ejecutar el script, revisa el archivo `upload-results.json` que contiene todas las URLs de las imágenes subidas.

---

## 📋 Imágenes encontradas

- ✅ espinaca-fresca.webp
- ✅ manzana-fuji.jpg
- ✅ quinoa-organica.jpeg
- ✅ naranja-valencia.jpg
- ✅ zanahoria-organica.jpg
- ✅ leche-entera.jpeg
- ✅ pimenton-colores.jpg
- ✅ miel-organica.jpeg
- ✅ platano-cavendish.jpg
- ✅ logo.png
- ✅ logo.jpeg

---

## ⚠️ IMPORTANTE

**NUNCA subas `serviceAccountKey.json` a Git**

Este archivo ya está en `.gitignore` pero verifica siempre antes de hacer commit.

---

## 🆘 Solución de Problemas

### Error: Cannot find module 'firebase-admin'
```bash
npm install
```

### Error: Service account key not found
Verifica que `serviceAccountKey.json` esté en esta carpeta (`scripts/`)

### Error: ENOENT: no such file or directory
Verifica que las imágenes estén en:
```
/Users/mimacbook/Documents/HuertoHogar/frontend/public/assets/image/
```

---

## 📖 Documentación completa

Lee `GUIA-FIREBASE-STORAGE.md` en la raíz del proyecto para información detallada.
