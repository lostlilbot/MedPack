package com.medpack.app.domain.model

import java.util.Date

data class Order(
    val id: String = "",
    val orderNumber: String = "",
    val buyerId: String = "",
    val items: List<OrderItem> = emptyList(),
    val total: Double = 0.0,
    val status: String = "pending",
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val buyerName: String = "",
    val buyerAddress: String = "",
    val buyerPhone: String = "",
    val salespersonName: String = "",
    val notes: String = "",
    val pdfUrl: String = "",
    val approvedAt: Long? = null,
    val sentAt: Long? = null,
    val completedAt: Long? = null,
    val rejectionReason: String? = null
)

data class OrderItem(
    val productId: String = "",
    val productName: String = "",
    val quantity: Int = 1,
    val price: Double = 0.0
) {
    val total: Double get() = price * quantity
}

object OrderStatus {
    const val PENDING = "pending"
    const val APPROVED = "approved"
    const val SENT = "sent"
    const val COMPLETED = "completed"
    const val REJECTED = "rejected"
    
    val all = listOf(PENDING, APPROVED, SENT, COMPLETED, REJECTED)
}
