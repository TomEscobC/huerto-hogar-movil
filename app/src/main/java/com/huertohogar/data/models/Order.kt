package com.huertohogar.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String, // Firebase user ID
    val orderDate: LocalDateTime = LocalDateTime.now(),
    val totalAmount: Double,
    val status: String = "pending", // pending, confirmed, shipped, delivered, cancelled
    val deliveryAddress: String,
    val orderNumber: String = "ORD-${System.currentTimeMillis()}",
    val createdAt: LocalDateTime = LocalDateTime.now()
)

@Entity(
    tableName = "order_items",
    foreignKeys = [androidx.room.ForeignKey(
        entity = Order::class,
        parentColumns = ["id"],
        childColumns = ["orderId"],
        onDelete = androidx.room.ForeignKey.CASCADE
    )]
)
data class OrderItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val orderId: Long,
    val productId: Long,
    val productName: String,
    val productPrice: Double,
    val quantity: Int,
    val imageUrl: String? = null
)