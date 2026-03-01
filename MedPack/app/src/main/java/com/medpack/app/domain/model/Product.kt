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

enum class ProductCategory(val displayName: String) {
    ANTIBIOTICS("Antibiotics"),
    DEVICES("Devices"),
    SUPPLIES("Supplies"),
    MEDICATIONS("Medications"),
    EQUIPMENT("Equipment"),
    OTHER("Other");
    
    companion object {
        fun fromString(value: String): ProductCategory {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: OTHER
        }
        
        val all: List<ProductCategory> get() = entries.toList()
    }
}
