package com.huertohogar.data.repositories

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.huertohogar.data.models.Notification
import com.huertohogar.data.models.NotificationType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Repositorio para gestionar notificaciones en Firebase
 */
class NotificationRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val notificationsCollection = firestore.collection("notifications")

    /**
     * Observar notificaciones del usuario en tiempo real
     */
    fun observeUserNotifications(userId: String): Flow<List<Notification>> = callbackFlow {
        val listener = notificationsCollection
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val notifications = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        val data = doc.data ?: return@mapNotNull null
                        Notification(
                            id = doc.id,
                            userId = data["userId"] as? String ?: "",
                            title = data["title"] as? String ?: "",
                            message = data["message"] as? String ?: "",
                            type = try {
                                NotificationType.valueOf(data["type"] as? String ?: "INFO")
                            } catch (e: Exception) {
                                NotificationType.INFO
                            },
                            isRead = data["isRead"] as? Boolean ?: false,
                            createdAt = data["createdAt"] as? Long ?: System.currentTimeMillis(),
                            data = (data["data"] as? Map<String, String>) ?: emptyMap()
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()

                trySend(notifications)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Crear una nueva notificación
     */
    suspend fun createNotification(notification: Notification): Result<String> {
        return try {
            val docRef = notificationsCollection.add(notification).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Marcar notificación como leída
     */
    suspend fun markAsRead(notificationId: String): Result<Unit> {
        return try {
            notificationsCollection.document(notificationId)
                .update("isRead", true)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Marcar todas las notificaciones como leídas
     */
    suspend fun markAllAsRead(userId: String): Result<Unit> {
        return try {
            val batch = firestore.batch()
            val unreadDocs = notificationsCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("isRead", false)
                .get()
                .await()

            unreadDocs.documents.forEach { doc ->
                batch.update(doc.reference, "isRead", true)
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Eliminar una notificación
     */
    suspend fun deleteNotification(notificationId: String): Result<Unit> {
        return try {
            notificationsCollection.document(notificationId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtener cantidad de notificaciones no leídas
     */
    suspend fun getUnreadCount(userId: String): Int {
        return try {
            val snapshot = notificationsCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("isRead", false)
                .get()
                .await()
            snapshot.size()
        } catch (e: Exception) {
            0
        }
    }

    /**
     * Crear notificación de pedido
     */
    suspend fun createOrderNotification(
        userId: String,
        orderId: String,
        status: String,
        message: String
    ) {
        val notification = Notification(
            userId = userId,
            title = "Actualización de Pedido",
            message = message,
            type = NotificationType.ORDER_STATUS,
            data = mapOf("orderId" to orderId, "status" to status)
        )
        createNotification(notification)
    }
}
