package com.medpack.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.medpack.app.domain.model.CartItem
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private fun getCartRef(userId: String) = firestore.collection("carts").document(userId)
    
    fun getCartItems(userId: String): Flow<List<CartItem>> = callbackFlow {
        val listener = getCartRef(userId)
            .collection("items")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(CartItem::class.java)
                } ?: emptyList()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }
    
    suspend fun addToCart(userId: String, item: CartItem): Result<Unit> {
        return try {
            val cartRef = getCartRef(userId)
            val existingItems = cartRef.collection("items")
                .whereEqualTo("productId", item.productId)
                .get()
                .await()
            
            if (existingItems.isEmpty) {
                val newItem = item.copy(
                    id = if (item.id.isEmpty()) UUID.randomUUID().toString() else item.id,
                    userId = userId
                )
                cartRef.collection("items").document(newItem.id).set(newItem).await()
            } else {
                // Update quantity
                val existingItem = existingItems.documents.first()
                val currentQty = existingItem.toObject(CartItem::class.java)?.quantity ?: 0
                existingItem.reference.update("quantity", currentQty + item.quantity).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateQuantity(userId: String, itemId: String, quantity: Int): Result<Unit> {
        return try {
            getCartRef(userId).collection("items")
                .document(itemId)
                .update("quantity", quantity)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun removeFromCart(userId: String, itemId: String): Result<Unit> {
        return try {
            getCartRef(userId).collection("items")
                .document(itemId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun clearCart(userId: String): Result<Unit> {
        return try {
            val items = getCartRef(userId).collection("items").get().await()
            for (doc in items.documents) {
                doc.reference.delete().await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
