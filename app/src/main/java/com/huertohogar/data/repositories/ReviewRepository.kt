package com.huertohogar.data.repositories

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.huertohogar.data.models.Review
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Repositorio para gestionar reseñas de productos en Firebase
 */
class ReviewRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val reviewsCollection = firestore.collection("reviews")

    /**
     * Observar reseñas de un producto en tiempo real
     */
    fun observeProductReviews(productId: String): Flow<List<Review>> = callbackFlow {
        val listener = reviewsCollection
            .whereEqualTo("productId", productId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val reviews = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Review::class.java)?.copy(id = doc.id)
                } ?: emptyList()

                trySend(reviews)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Agregar una nueva reseña
     */
    suspend fun addReview(review: Review): Result<String> {
        return try {
            val docRef = reviewsCollection.add(review).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtener promedio de calificación de un producto
     */
    suspend fun getAverageRating(productId: String): Double {
        return try {
            val snapshot = reviewsCollection
                .whereEqualTo("productId", productId)
                .get()
                .await()

            val reviews = snapshot.documents.mapNotNull { it.toObject(Review::class.java) }
            if (reviews.isEmpty()) 0.0 else reviews.map { it.rating }.average()
        } catch (e: Exception) {
            0.0
        }
    }

    /**
     * Verificar si el usuario ya dejó una reseña para este producto
     */
    suspend fun hasUserReviewed(productId: String, userId: String): Boolean {
        return try {
            val snapshot = reviewsCollection
                .whereEqualTo("productId", productId)
                .whereEqualTo("userId", userId)
                .get()
                .await()

            !snapshot.isEmpty
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Eliminar una reseña
     */
    suspend fun deleteReview(reviewId: String): Result<Unit> {
        return try {
            reviewsCollection.document(reviewId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
