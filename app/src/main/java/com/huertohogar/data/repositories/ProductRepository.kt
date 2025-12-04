package com.huertohogar.data.repositories

import com.huertohogar.data.models.Product
import com.huertohogar.data.models.CartItem
import com.huertohogar.data.models.Order
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun getAllProducts(): Flow<List<Product>>
    suspend fun getProductById(id: Long): Product?
    fun getProductsByCategory(category: String): Flow<List<Product>>
    fun searchProducts(searchQuery: String): Flow<List<Product>>
    suspend fun insertProduct(product: Product): Long
    suspend fun updateProduct(product: Product)
    
    // Cart operations
    fun getAllCartItems(): Flow<List<CartItem>>
    suspend fun getCartItemByProductId(productId: Long): CartItem?
    suspend fun insertCartItem(cartItem: CartItem): Long
    suspend fun updateCartItem(cartItem: CartItem)
    suspend fun deleteCartItem(cartItem: CartItem)
    suspend fun clearCart()
    suspend fun getTotalCartAmount(): Double
    
    // Order operations
    fun getOrdersForUser(userId: String): Flow<List<Order>>
    suspend fun getOrderById(id: Long): Order?
    suspend fun insertOrder(order: Order): Long
    suspend fun updateOrder(order: Order)
}