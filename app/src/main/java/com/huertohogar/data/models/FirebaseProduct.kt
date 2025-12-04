package com.huertohogar.data.models

import java.util.Date

// Firebase-specific model (different from Room model to allow flexibility)
data class FirebaseProduct(
    val id: String = "",
    val userId: String = "", // In case we need user-specific products
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val category: String = "",
    val imageUrl: String? = null,
    val stock: Int = 0,
    val unit: String = "kg",
    val isOrganic: Boolean = false,
    val isAvailable: Boolean = true,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)