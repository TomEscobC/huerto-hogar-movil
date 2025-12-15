package com.huertohogar.data.models

import java.time.LocalDateTime

/**
 * Modelo de reseña de producto
 */
data class Review(
    val id: String = "",
    val productId: String = "",
    val userId: String = "",
    val userName: String = "",
    val rating: Int = 0, // 1-5 estrellas
    val comment: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isVerifiedPurchase: Boolean = false
)

/**
 * Estado UI para las reseñas
 */
data class ReviewUiState(
    val reviews: List<Review> = emptyList(),
    val averageRating: Double = 0.0,
    val totalReviews: Int = 0,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val submitSuccess: Boolean = false
)
