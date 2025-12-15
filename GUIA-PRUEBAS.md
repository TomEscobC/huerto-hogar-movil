# 🧪 Guía de Pruebas - Huerto Hogar App

## ✅ Estado actual del proyecto

### Completado:
- ✅ Firebase Authentication configurado
- ✅ Firebase Firestore configurado (base de datos: "huertohogar")
- ✅ Firebase Storage configurado
- ✅ 12 imágenes de productos subidas
- ✅ 9 productos creados en Firestore
- ✅ App instalada en emulador

---

## 🎯 Plan de Pruebas

### 1. Prueba de Login y Registro

#### A. Registrar nuevo usuario

1. **Abre la app** en el emulador
2. Verás la pantalla de login
3. **Ingresa datos de prueba**:
   - Email: `test@huertohogar.com`
   - Password: `Test1234!`
4. **Click en "Register"**
5. **Resultado esperado**:
   - ✅ Se crea el usuario en Firebase Auth
   - ✅ Navegas al Dashboard (ProductListScreen)

#### B. Cerrar sesión y volver a entrar

1. Si la app tiene logout, cierra sesión
2. **Ingresa con las mismas credenciales**:
   - Email: `test@huertohogar.com`
   - Password: `Test1234!`
3. **Click en "Login"**
4. **Resultado esperado**:
   - ✅ Login exitoso
   - ✅ Navegas al Dashboard

#### C. Validación de formularios

1. **Prueba con email inválido**: `test`
   - ❌ Debería mostrar error de validación
2. **Prueba con password corto**: `123`
   - ❌ Debería mostrar error de validación
3. **Botones deshabilitados** hasta que el formulario sea válido

---

### 2. Verificación en Firebase Console

#### Verificar usuario creado:
1. Ve a: https://console.firebase.google.com/u/1/project/huerto-hogar-movil/authentication/users
2. **Deberías ver**: `test@huertohogar.com` en la lista

#### Verificar productos en Firestore:
1. Ve a: https://console.firebase.google.com/u/1/project/huerto-hogar-movil/firestore/databases/huertohogar/data/~2Fproducts
2. **Deberías ver**: 9 productos con sus imágenes

---

### 3. Productos disponibles en Firestore

Los siguientes productos fueron creados automáticamente:

| Producto | Precio | Categoría | Stock |
|----------|--------|-----------|-------|
| Espinaca Fresca Orgánica | $8.50 | Vegetables | 45 |
| Manzana Fuji Premium | $12.00 | Fruits | 100 |
| Quinoa Orgánica | $18.50 | Grains | 30 |
| Naranja Valencia | $9.00 | Fruits | 80 |
| Zanahoria Orgánica | $6.50 | Vegetables | 60 |
| Leche Entera Fresca | $15.00 | Dairy | 25 |
| Pimentón de Colores | $11.50 | Vegetables | 40 |
| Miel Orgánica Pura | $22.00 | Natural Products | 20 |
| Plátano Cavendish | $7.50 | Fruits | 90 |

---

### 4. Funcionalidades a probar (según lo implementado)

#### ✅ Implementado y funcionando:
- Login con Firebase Auth
- Registro de usuarios
- Validación de formularios
- Navegación básica

#### 🚧 Pendiente de implementar/probar:
- Mostrar lista de productos del Firestore
- Ver detalles de producto
- Agregar productos al carrito
- Ver carrito
- Crear órdenes
- Ver historial de órdenes

---

## 🐛 Problemas conocidos y soluciones

### Error: "Permission denied" al leer productos
**Solución**: Verifica que las reglas de Firestore permitan lectura autenticada
```
allow read: if isAuthenticated();
```

### Error: "Network error"
**Solución**: Verifica la conexión a internet del emulador

### Error: App se cierra al iniciar
**Solución**: Verifica los logs con:
```bash
~/Library/Android/sdk/platform-tools/adb logcat | grep "Huerto"
```

---

## 📱 Ver logs en tiempo real

Para ver los logs de la app mientras la pruebas:

```bash
~/Library/Android/sdk/platform-tools/adb logcat -s "HuertoHogar:*" Firebase:* AndroidRuntime:*
```

O para ver todos los logs:

```bash
~/Library/Android/sdk/platform-tools/adb logcat
```

---

## 🔄 Reinstalar la app después de cambios

```bash
./gradlew installDebug
```

---

## 📊 Próximas funcionalidades a implementar

1. **ProductListScreen conectado con Firestore**
   - Leer productos de Firestore
   - Mostrar en lista con imágenes de Storage
   - Búsqueda y filtros

2. **ProductDetailScreen**
   - Ver detalles completos
   - Agregar al carrito

3. **CartScreen**
   - Ver items del carrito
   - Modificar cantidades
   - Calcular total

4. **OrdersScreen**
   - Crear orden desde carrito
   - Ver historial de órdenes

5. **SettingsScreen**
   - Perfil de usuario
   - Cerrar sesión

---

## 🎉 ¡La app está lista para pruebas básicas!

Ahora puedes:
1. ✅ Registrar usuarios
2. ✅ Hacer login
3. ✅ Ver que Firebase está conectado
4. 🚧 Próximamente: Ver productos, carrito, órdenes

---

## 💡 Tips

- **Firebase Console**: Mantén abierto para ver cambios en tiempo real
- **Android Studio Logcat**: Usa para debugging
- **Reglas de Firebase**: En modo test, expiran en 30 días
- **Datos de prueba**: Ya tienes 9 productos listos para usar
