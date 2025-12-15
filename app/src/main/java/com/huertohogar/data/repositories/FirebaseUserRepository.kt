package com.huertohogar.data.repositories

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.huertohogar.data.models.User
import com.huertohogar.data.models.UserRole
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseUserRepository(
    private val firestore: FirebaseFirestore
) : UserRepository {

    companion object {
        private const val TAG = "FirebaseUserRepo"
        private const val COLLECTION_USERS = "users"
    }

    override suspend fun createUser(user: User) {
        try {
            firestore.collection(COLLECTION_USERS)
                .document(user.uid)
                .set(mapOf(
                    "uid" to user.uid,
                    "email" to user.email,
                    "name" to user.name,
                    "role" to user.role.name,
                    "createdAt" to user.createdAt
                ))
                .await()
            Log.d(TAG, "Usuario creado exitosamente: ${user.email} con rol ${user.role}")
        } catch (e: Exception) {
            Log.e(TAG, "Error al crear usuario: ${e.message}", e)
            throw e
        }
    }

    override suspend fun getUserByUid(uid: String): User? {
        return try {
            val document = firestore.collection(COLLECTION_USERS)
                .document(uid)
                .get()
                .await()

            if (document.exists()) {
                User(
                    uid = document.getString("uid") ?: "",
                    email = document.getString("email") ?: "",
                    name = document.getString("name") ?: "",
                    role = UserRole.valueOf(document.getString("role") ?: "CUSTOMER"),
                    createdAt = document.getLong("createdAt") ?: System.currentTimeMillis()
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener usuario: ${e.message}", e)
            null
        }
    }

    override fun observeUsers(): Flow<List<User>> = callbackFlow {
        val listener = firestore.collection(COLLECTION_USERS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error observando usuarios: ${error.message}", error)
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val users = snapshot.documents.mapNotNull { doc ->
                        try {
                            User(
                                uid = doc.getString("uid") ?: "",
                                email = doc.getString("email") ?: "",
                                name = doc.getString("name") ?: "",
                                role = UserRole.valueOf(doc.getString("role") ?: "CUSTOMER"),
                                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                            )
                        } catch (e: Exception) {
                            Log.e(TAG, "Error al parsear usuario: ${e.message}", e)
                            null
                        }
                    }
                    Log.d(TAG, "Usuarios observados: ${users.size}")
                    trySend(users)
                }
            }

        awaitClose { listener.remove() }
    }

    override suspend fun updateUserRole(uid: String, role: UserRole) {
        try {
            firestore.collection(COLLECTION_USERS)
                .document(uid)
                .update("role", role.name)
                .await()
            Log.d(TAG, "Rol de usuario actualizado: $uid -> $role")
        } catch (e: Exception) {
            Log.e(TAG, "Error al actualizar rol: ${e.message}", e)
            throw e
        }
    }

    override suspend fun deleteUser(uid: String) {
        try {
            firestore.collection(COLLECTION_USERS)
                .document(uid)
                .delete()
                .await()
            Log.d(TAG, "Usuario eliminado: $uid")
        } catch (e: Exception) {
            Log.e(TAG, "Error al eliminar usuario: ${e.message}", e)
            throw e
        }
    }
}
