# Huerto Hogar - Aplicación Móvil (Tienda de Productos Frescos)

Esta es la aplicación móvil de Huerto Hogar, una versión móvil de la tienda web de productos frescos y orgánicos, construida con Kotlin y Jetpack Compose para cumplir con la rúbrica DSY1105.

## Propósito
Versión móvil de la tienda web de productos frescos y orgánicos, permitiendo a los usuarios navegar productos, gestionar su carrito de compras, y hacer pedidos desde sus dispositivos móviles.

## Tecnologías Utilizadas
- Kotlin
- Jetpack Compose
- ViewModel y StateFlow
- Room Database
- Navigation Component
- Firebase Authentication
- Firebase Firestore
- Camera API (para escanear códigos QR/códigos de barra)
- Location Services (para direcciones de entrega)

## Características
- Interfaz jerárquica y usable (IL2.1)
- Formularios con validación visual por campo
- Lógica de validación desacoplada
- Animaciones funcionales
- Persistencia local con Room
- Acceso a 2 recursos nativos (cámara y ubicación)
- Arquitectura MVVM con estructura modular (ui, data, domain, navigation)
- Integración con Firebase para autenticación y datos en la nube
- Sistema de carrito de compras persistente
- Historial de pedidos

## Estructura del Proyecto
```
app/src/main/java/com/huertohogar/
├── core/
│   ├── database/
│   │   ├── dao/
│   │   ├── entities/
│   │   └── AppDatabase.kt
│   ├── navigation/
│   │   └── Screen.kt
│   ├── permissions/
│   └── utils/
│       └── validators/
├── ui/
│   ├── components/
│   │   └── forms/
│   ├── theme/
│   └── screens/
│       ├── login/
│       ├── productdetail/
│       ├── cart/
│       ├── orders/
│       └── settings/
├── data/
│   ├── repositories/
│   ├── local/
│   └── models/
└── domain/
```

## Funcionalidades Principales
1. Autenticación de usuarios (login/register)
2. Navegación de productos con búsqueda y filtrado
3. Detalle de productos con posibilidad de agregar al carrito
4. Gestión de carrito de compras
5. Historial de pedidos
6. Configuración de usuario

## Configuración Requerida
1. Android SDK configurado con variable ANDROID_HOME o sdk.dir en local.properties
2. Configuración de Firebase con google-services.json
3. Dependencias de compilación actualizadas

## Notas sobre la implementación
- El proyecto está estructurado con arquitectura limpia (Clean Architecture)
- Vista como un MVP para demostración de los requisitos DSY1105
- En una implementación real, se necesitaría el archivo google-services.json
- El archivo local.properties debe contener la ruta al SDK de Android