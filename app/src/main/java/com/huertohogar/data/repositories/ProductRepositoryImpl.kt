package com.huertohogar.data.repositories

import com.huertohogar.core.database.dao.ProductDao
import com.huertohogar.core.database.dao.CartItemDao
import com.huertohogar.core.database.dao.OrderDao
import com.huertohogar.data.models.Product
import com.huertohogar.data.models.CartItem
import com.huertohogar.data.models.Order
import kotlinx.coroutines.flow.Flow

class ProductRepositoryImpl(
    private val productDao: ProductDao,
    private val cartItemDao: CartItemDao,
    private val orderDao: OrderDao
) : ProductRepository {
    
    override fun getAllProducts(): Flow<List<Product>> {
        return productDao.getAllProducts()
    }
    
    override suspend fun getProductById(id: Long): Product? {
        return productDao.getProductById(id)
    }
    
    override fun getProductsByCategory(category: String): Flow<List<Product>> {
        return productDao.getProductsByCategory(category)
    }
    
    override fun searchProducts(searchQuery: String): Flow<List<Product>> {
        return productDao.searchProducts(searchQuery)
    }
    
    override suspend fun insertProduct(product: Product): Long {
        return productDao.insertProduct(product)
    }
    
    override suspend fun updateProduct(product: Product) {
        productDao.updateProduct(product)
    }
    
    override fun getAllCartItems(): Flow<List<CartItem>> {
        return cartItemDao.getAllCartItems()
    }
    
    override suspend fun getCartItemByProductId(productId: Long): CartItem? {
        return cartItemDao.getCartItemByProductId(productId)
    }
    
    override suspend fun insertCartItem(cartItem: CartItem): Long {
        return cartItemDao.insertCartItem(cartItem)
    }
    
    override suspend fun updateCartItem(cartItem: CartItem) {
        cartItemDao.updateCartItem(cartItem)
    }
    
    override suspend fun deleteCartItem(cartItem: CartItem) {
        cartItemDao.deleteCartItem(cartItem)
    }
    
    override suspend fun clearCart() {
        cartItemDao.clearCart()
    }
    
    override suspend fun getTotalCartAmount(): Double {
        return cartItemDao.getTotalCartAmount()
    }
    
    override fun getOrdersForUser(userId: String): Flow<List<Order>> {
        return orderDao.getOrdersForUser(userId)
    }
    
    override suspend fun getOrderById(id: Long): Order? {
        return orderDao.getOrderById(id)
    }
    
    override suspend fun insertOrder(order: Order): Long {
        return orderDao.insertOrder(order)
    }
    
    override suspend fun updateOrder(order: Order) {
        orderDao.updateOrder(order)
    }
}