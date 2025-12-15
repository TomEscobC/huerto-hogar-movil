package com.huertohogar.data.repositories

import com.huertohogar.data.models.User
import com.huertohogar.data.models.UserRole
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun createUser(user: User)
    suspend fun getUserByUid(uid: String): User?
    fun observeUsers(): Flow<List<User>>
    suspend fun updateUserRole(uid: String, role: UserRole)
    suspend fun deleteUser(uid: String)
}
