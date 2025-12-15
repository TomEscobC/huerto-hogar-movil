package com.huertohogar.data.models

data class User(
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val role: UserRole = UserRole.CUSTOMER,
    val createdAt: Long = System.currentTimeMillis()
)

enum class UserRole {
    ADMIN,
    CUSTOMER
}
