package com.medpack.app.domain.model

data class CartItem(
    val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val productImageUrl: String = "",
    val price: Double = 0.0,
    val quantity: Int = 1,
    val userId: String = ""
) {
    val total: Double get() = price * quantity
}
