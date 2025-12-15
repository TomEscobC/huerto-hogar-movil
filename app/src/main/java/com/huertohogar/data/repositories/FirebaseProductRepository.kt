package com.huertohogar.data.repositories

import com.huertohogar.data.models.FirebaseProduct
import kotlinx.coroutines.flow.Flow

interface FirebaseProductRepository {
    fun observeProducts(): Flow<List<FirebaseProduct>>
    suspend fun addProduct(product: FirebaseProduct): String // returns document ID
    suspend fun updateProduct(product: FirebaseProduct)
    suspend fun updateProductStock(productId: String, newStock: Int)
    suspend fun deleteProduct(productId: String)
    suspend fun getProduct(productId: String): FirebaseProduct?
}