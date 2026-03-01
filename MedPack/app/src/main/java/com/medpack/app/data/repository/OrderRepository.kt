package com.medpack.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.medpack.app.domain.model.Order
import com.medpack.app.domain.model.OrderItem
import com.medpack.app.domain.model.OrderStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val ordersCollection = firestore.collection("orders")
    
    fun getOrdersForBuyer(buyerId: String): Flow<List<Order>> = callbackFlow {
        val listener = ordersCollection
            .whereEqualTo("buyerId", buyerId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val orders = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Order::class.java)
                } ?: emptyList()
                trySend(orders)
            }
        awaitClose { listener.remove() }
    }
    
    fun getAllOrders(): Flow<List<Order>> = callbackFlow {
        val listener = ordersCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val orders = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Order::class.java)
                } ?: emptyList()
                trySend(orders)
            }
        awaitClose { listener.remove() }
    }
    
    fun getPendingOrders(): Flow<List<Order>> = callbackFlow {
        val listener = ordersCollection
            .whereEqualTo("status", OrderStatus.PENDING)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val orders = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Order::class.java)
                } ?: emptyList()
                trySend(orders)
            }
        awaitClose { listener.remove() }
    }
    
    suspend fun getOrderById(orderId: String): Order? {
        return try {
            val doc = ordersCollection.document(orderId).get().await()
            doc.toObject(Order::class.java)
        } catch (e: Exception) {
            null
        }
    }
    
    suspend fun createOrder(
        buyerId: String,
        items: List<OrderItem>,
        total: Double,
        buyerName: String,
        buyerAddress: String,
        buyerPhone: String,
        salespersonName: String,
        notes: String = ""
    ): Result<Order> {
        return try {
            val orderNumber = generateOrderNumber()
            val order = Order(
                id = UUID.randomUUID().toString(),
                orderNumber = orderNumber,
                buyerId = buyerId,
                items = items,
                total = total,
                status = OrderStatus.PENDING,
                buyerName = buyerName,
                buyerAddress = buyerAddress,
                buyerPhone = buyerPhone,
                salespersonName = salespersonName,
                notes = notes,
                createdAt = java.util.Date(),
                updatedAt = java.util.Date()
            )
            ordersCollection.document(order.id).set(order).await()
            Result.success(order)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateOrderStatus(orderId: String, status: String, reason: String? = null): Result<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>(
                "status" to status,
                "updatedAt" to java.util.Date()
            )
            
            when (status) {
                OrderStatus.APPROVED -> updates["approvedAt"] = System.currentTimeMillis()
                OrderStatus.SENT -> updates["sentAt"] = System.currentTimeMillis()
                OrderStatus.COMPLETED -> updates["completedAt"] = System.currentTimeMillis()
                OrderStatus.REJECTED -> if (reason != null) updates["rejectionReason"] = reason
            }
            
            ordersCollection.document(orderId).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateOrderPdfUrl(orderId: String, pdfUrl: String): Result<Unit> {
        return try {
            ordersCollection.document(orderId)
                .update("pdfUrl", pdfUrl)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private suspend fun generateOrderNumber(): String {
        // Get current counter or create new one
        val counterRef = firestore.collection("settings").document("order_counter")
        val counterDoc = counterRef.get().await()
        
        val currentCount = counterDoc.getLong("count") ?: 0
        val newCount = currentCount + 1
        
        counterRef.set(mapOf("count" to newCount)).await()
        
        val year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        return String.format("%d-%06d", year, newCount)
    }
}
