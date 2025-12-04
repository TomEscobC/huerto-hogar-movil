package com.huertohogar.data.repositories

import android.util.Log
import com.huertohogar.data.models.Product
import com.huertohogar.data.models.CartItem
import com.huertohogar.data.models.Order
import com.huertohogar.data.models.FirebaseProduct
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime

class CombinedProductRepository(
    private val localRepository: ProductRepositoryImpl,
    private val firebaseRepository: FirebaseProductRepositoryImpl
) : ProductRepository {

    // Observar productos directamente desde Firebase
    override fun getAllProducts(): Flow<List<Product>> {
        return firebaseRepository.observeProducts().map { firebaseProducts ->
            Log.d("CombinedRepo", "Recibidos ${firebaseProducts.size} productos desde Firebase")

            firebaseProducts.map { fbProduct ->
                convertFirebaseToProduct(fbProduct)
            }
        }
    }

    override suspend fun getProductById(id: Long): Product? {
        // Como estamos usando el hashCode como ID, necesitamos obtener todos los productos
        // y filtrar por el que tenga el mismo hashCode
        return try {
            val firebaseProducts = firebaseRepository.observeProducts().first() // Obtener solo la primera emisión

            firebaseProducts
                .map { convertFirebaseToProduct(it) }
                .firstOrNull { it.id == id }
        } catch (e: Exception) {
            Log.e("CombinedRepo", "Error obteniendo producto por ID: ${e.message}", e)
            null
        }
    }

    private fun convertFirebaseToProduct(fbProduct: com.huertohogar.data.models.FirebaseProduct): Product {
        return Product(
            id = fbProduct.hashCode().toLong(), // Usar hash como ID único
            name = fbProduct.name,
            description = fbProduct.description,
            price = fbProduct.price,
            category = fbProduct.category,
            imageUrl = fbProduct.imageUrl,
            stock = fbProduct.stock,
            unit = fbProduct.unit,
            isOrganic = fbProduct.isOrganic,
            isAvailable = fbProduct.isAvailable,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
    }
    
    override fun getProductsByCategory(category: String): Flow<List<Product>> {
        return localRepository.getProductsByCategory(category)
    }
    
    override fun searchProducts(searchQuery: String): Flow<List<Product>> {
        return localRepository.searchProducts(searchQuery)
    }
    
    override suspend fun insertProduct(product: Product): Long {
        return localRepository.insertProduct(product)
    }
    
    override suspend fun updateProduct(product: Product) {
        localRepository.updateProduct(product)
    }
    
    override fun getAllCartItems(): Flow<List<CartItem>> {
        return localRepository.getAllCartItems()
    }
    
    override suspend fun getCartItemByProductId(productId: Long): CartItem? {
        return localRepository.getCartItemByProductId(productId)
    }
    
    override suspend fun insertCartItem(cartItem: CartItem): Long {
        return localRepository.insertCartItem(cartItem)
    }
    
    override suspend fun updateCartItem(cartItem: CartItem) {
        localRepository.updateCartItem(cartItem)
    }
    
    override suspend fun deleteCartItem(cartItem: CartItem) {
        localRepository.deleteCartItem(cartItem)
    }
    
    override suspend fun clearCart() {
        localRepository.clearCart()
    }
    
    override suspend fun getTotalCartAmount(): Double {
        return localRepository.getTotalCartAmount()
    }
    
    override fun getOrdersForUser(userId: String): Flow<List<Order>> {
        return localRepository.getOrdersForUser(userId)
    }
    
    override suspend fun getOrderById(id: Long): Order? {
        return localRepository.getOrderById(id)
    }
    
    override suspend fun insertOrder(order: Order): Long {
        return localRepository.insertOrder(order)
    }
    
    override suspend fun updateOrder(order: Order) {
        localRepository.updateOrder(order)
    }

    // Admin CRUD methods for products
    suspend fun addProduct(product: FirebaseProduct): String {
        return firebaseRepository.addProduct(product)
    }

    suspend fun updateProductStock(productId: String, newStock: Int) {
        firebaseRepository.updateProductStock(productId, newStock)
    }

    suspend fun deleteProduct(productId: String) {
        firebaseRepository.deleteProduct(productId)
    }

    suspend fun updateFirebaseProduct(product: FirebaseProduct) {
        firebaseRepository.updateProduct(product)
    }

    // For admin: Get products with Firebase IDs
    fun observeFirebaseProducts(): Flow<List<FirebaseProduct>> {
        return firebaseRepository.observeProducts()
    }
}