package com.huertohogar.data.repositories

import com.google.firebase.firestore.FirebaseFirestore
import com.huertohogar.data.models.FirebaseProduct
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseProductRepositoryImpl(
    private val firestore: FirebaseFirestore
) : FirebaseProductRepository {
    
    override fun observeProducts(): Flow<List<FirebaseProduct>> = callbackFlow {
        val collectionRef = firestore.collection("products")
        
        val listener = collectionRef.addSnapshotListener { snapshot, exception ->
            if (exception != null) {
                close(exception)
                return@addSnapshotListener
            }
            
            val products = snapshot?.documents?.mapNotNull { document ->
                try {
                    document.toObject(FirebaseProduct::class.java)?.copy(id = document.id)
                } catch (e: Exception) {
                    null
                }
            } ?: emptyList()
            
            trySend(products)
        }
        
        awaitClose { listener.remove() }
    }
    
    override suspend fun addProduct(product: FirebaseProduct): String {
        val collectionRef = firestore.collection("products")
        val result = collectionRef.add(product).await()
        return result.id
    }
    
    override suspend fun updateProduct(product: FirebaseProduct) {
        val documentRef = firestore.collection("products").document(product.id)
        documentRef.set(product).await()
    }

    override suspend fun updateProductStock(productId: String, newStock: Int) {
        val documentRef = firestore.collection("products").document(productId)
        documentRef.update("stock", newStock).await()
    }

    override suspend fun deleteProduct(productId: String) {
        val documentRef = firestore.collection("products").document(productId)
        documentRef.delete().await()
    }
    
    override suspend fun getProduct(productId: String): FirebaseProduct? {
        val documentRef = firestore.collection("products").document(productId)
        val document = documentRef.get().await()
        
        return if (document.exists()) {
            document.toObject(FirebaseProduct::class.java)?.copy(id = document.id)
        } else {
            null
        }
    }
}