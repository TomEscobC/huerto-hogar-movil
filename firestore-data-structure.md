# Estructura de Datos en Firestore

Este documento describe la estructura de las colecciones en Firestore para Huerto Hogar.

## Colección: `products`

Almacena información de los productos disponibles en la tienda.

```json
{
  "id": "auto-generated-id",
  "name": "Tomate Cherry",
  "description": "Tomates cherry orgánicos frescos",
  "price": 15.50,
  "category": "Vegetables",
  "imageUrl": "https://example.com/tomato.jpg",
  "stock": 100,
  "unit": "kg",
  "isActive": true,
  "createdAt": "timestamp",
  "updatedAt": "timestamp"
}
```

## Colección: `orders`

Almacena las órdenes de los usuarios.

```json
{
  "id": "auto-generated-id",
  "userId": "firebase-user-id",
  "userEmail": "user@example.com",
  "items": [
    {
      "productId": "product-id",
      "productName": "Tomate Cherry",
      "quantity": 2,
      "price": 15.50,
      "subtotal": 31.00
    }
  ],
  "totalAmount": 31.00,
  "status": "pending", // pending, processing, completed, cancelled
  "deliveryAddress": "Calle 123, Ciudad",
  "createdAt": "timestamp",
  "updatedAt": "timestamp"
}
```

## Colección: `users`

Almacena información adicional de los usuarios (complementa Firebase Auth).

```json
{
  "id": "firebase-user-id",
  "email": "user@example.com",
  "displayName": "Juan Pérez",
  "phoneNumber": "+56912345678",
  "addresses": [
    {
      "street": "Calle 123",
      "city": "Santiago",
      "postalCode": "12345"
    }
  ],
  "isAdmin": false,
  "createdAt": "timestamp",
  "updatedAt": "timestamp"
}
```

## Colección: `carts/{userId}/items`

Subcollection para items del carrito (opcional, si quieres sincronizar el carrito en la nube).

```json
{
  "productId": "product-id",
  "productName": "Tomate Cherry",
  "productPrice": 15.50,
  "quantity": 2,
  "imageUrl": "https://example.com/tomato.jpg",
  "addedAt": "timestamp"
}
```

## Ejemplos de productos para testing

Usa estos datos para poblar tu colección `products`:

1. **Tomate Cherry**
   - name: "Tomate Cherry Orgánico"
   - price: 15.50
   - category: "Vegetables"
   - description: "Tomates cherry orgánicos frescos del huerto"
   - stock: 50
   - unit: "kg"
   - isActive: true

2. **Lechuga Romana**
   - name: "Lechuga Romana Fresca"
   - price: 8.00
   - category: "Vegetables"
   - description: "Lechuga romana hidropónica"
   - stock: 30
   - unit: "unidad"
   - isActive: true

3. **Albahaca**
   - name: "Albahaca Fresca"
   - price: 5.00
   - category: "Herbs"
   - description: "Albahaca fresca aromática"
   - stock: 100
   - unit: "manojo"
   - isActive: true
