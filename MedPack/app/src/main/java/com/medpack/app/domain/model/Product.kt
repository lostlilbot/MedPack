package com.medpack.app.domain.model

data class Product(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val imageUrls: List<String> = emptyList(),
    val price: Double = 0.0,
    val stockQuantity: Int = 0,
    val sku: String = "",
    val expirationDate: Long? = null,
    val barcode: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isInStock: Boolean get() = stockQuantity > 0
}

object ProductCategory {
    const val ANTIBIOTICS = "Antibiotics"
    const val DEVICES = "Devices"
    const val SUPPLIES = "Supplies"
    const val MEDICATIONS = "Medications"
    const val EQUIPMENT = "Equipment"
    const val OTHER = "Other"
    
    val all = listOf(ANTIBIOTICS, DEVICES, SUPPLIES, MEDICATIONS, EQUIPMENT, OTHER)
}
