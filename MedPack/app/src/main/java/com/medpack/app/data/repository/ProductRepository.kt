package com.medpack.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.medpack.app.domain.model.Product
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    private val productsCollection = firestore.collection("products")
    
    fun getProducts(): Flow<List<Product>> = callbackFlow {
        val listener = productsCollection
            .orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Product::class.java)
                } ?: emptyList()
                trySend(products)
            }
        awaitClose { listener.remove() }
    }
    
    fun getProductsByCategory(category: String): Flow<List<Product>> = callbackFlow {
        val listener = productsCollection
            .whereEqualTo("category", category)
            .orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Product::class.java)
                } ?: emptyList()
                trySend(products)
            }
        awaitClose { listener.remove() }
    }
    
    fun searchProducts(query: String): Flow<List<Product>> = callbackFlow {
        val listener = productsCollection
            .orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Product::class.java)
                }?.filter { product ->
                    product.name.contains(query, ignoreCase = true) ||
                    product.description.contains(query, ignoreCase = true) ||
                    product.sku.contains(query, ignoreCase = true)
                } ?: emptyList()
                trySend(products)
            }
        awaitClose { listener.remove() }
    }

    fun getAllProducts(): Flow<List<Product>> = getProducts()
    
    suspend fun getProductById(productId: String): Product? {
        return try {
            val doc = productsCollection.document(productId).get().await()
            doc.toObject(Product::class.java)
        } catch (e: Exception) {
            null
        }
    }
    
    suspend fun addProduct(product: Product): Result<Product> {
        return try {
            val productId = if (product.id.isEmpty()) UUID.randomUUID().toString() else product.id
            val newProduct = product.copy(
                id = productId,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            productsCollection.document(productId).set(newProduct).await()
            Result.success(newProduct)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateProduct(product: Product): Result<Product> {
        return try {
            val updatedProduct = product.copy(updatedAt = System.currentTimeMillis())
            productsCollection.document(product.id).set(updatedProduct).await()
            Result.success(updatedProduct)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteProduct(productId: String): Result<Unit> {
        return try {
            productsCollection.document(productId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun uploadProductImage(productId: String, imageBytes: ByteArray): Result<String> {
        return try {
            val ref = storage.reference.child("products/$productId/${UUID.randomUUID()}.jpg")
            ref.putBytes(imageBytes).await()
            val downloadUrl = ref.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
