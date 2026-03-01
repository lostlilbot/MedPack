package com.medpack.app.domain.model

data class User(
    val id: String = "",
    val email: String = "",
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val role: UserRole = UserRole.BUYER,
    val salespersonName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

enum class UserRole {
    ADMIN,
    BUYER,
    OFFICE
}
