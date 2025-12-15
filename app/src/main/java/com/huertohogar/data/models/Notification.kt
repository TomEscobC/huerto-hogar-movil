package com.huertohogar.data.models

/**
 * Modelo de notificación
 */
data class Notification(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: NotificationType = NotificationType.INFO,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val data: Map<String, String> = emptyMap() // Datos adicionales (productId, orderId, etc.)
)

enum class NotificationType {
    INFO,           // Información general
    ORDER_STATUS,   // Actualización de estado de pedido
    PROMOTION,      // Promociones y ofertas
    STOCK_ALERT,    // Alerta de stock
    REVIEW_REPLY,   // Respuesta a reseña
    SYSTEM          // Notificaciones del sistema
}

/**
 * Estado UI para notificaciones
 */
data class NotificationUiState(
    val notifications: List<Notification> = emptyList(),
    val unreadCount: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)
