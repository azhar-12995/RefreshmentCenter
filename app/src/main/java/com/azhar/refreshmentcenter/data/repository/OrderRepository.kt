package com.azhar.refreshmentcenter.data.repository

import com.azhar.refreshmentcenter.data.model.NotificationModel
import com.azhar.refreshmentcenter.data.model.OrderModel
import com.azhar.refreshmentcenter.data.remote.FirebaseDataSource
import com.azhar.refreshmentcenter.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val source = FirebaseDataSource(firestore)
    private val col get() = firestore.collection(Constants.ORDERS)
    private val notif get() = firestore.collection(Constants.NOTIFICATIONS)

    fun observeAllOrders(): Flow<List<OrderModel>> =
        source.observeCollection(Constants.ORDERS)
            .map { docs ->
                docs.mapNotNull { it.toObject(OrderModel::class.java) }
                    .sortedByDescending { it.createdAt }
            }

    fun observeOrdersForUser(userId: String): Flow<List<OrderModel>> =
        source.observeCollection(Constants.ORDERS) {
            // Avoid a composite-index requirement: filter only, sort client-side.
            it.whereEqualTo("userId", userId)
        }.map { docs ->
            docs.mapNotNull { it.toObject(OrderModel::class.java) }
                .sortedByDescending { it.createdAt }
        }

    fun observeOrder(id: String): Flow<OrderModel?> =
        source.observeDocument(Constants.ORDERS, id).map { it?.toObject(OrderModel::class.java) }

    suspend fun placeOrder(order: OrderModel): OrderModel {
        val id = col.document().id
        val saved = order.copy(
            id = id,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            orderStatus = Constants.STATUS_PENDING
        )
        col.document(id).set(saved).await()
        // Update user's lastOrderId
        firestore.collection(Constants.USERS).document(order.userId)
            .update("lastOrderId", id).await()
        // Notify admin
        addNotification(
            NotificationModel(
                title = "New Order",
                message = "${order.customerName} placed order Rs. ${order.totalAmount.toInt()}",
                type = "ORDER_NEW",
                orderId = id
            )
        )
        return saved
    }

    suspend fun updateStatus(orderId: String, newStatus: String, adminResponse: String?) {
        val updates = mutableMapOf<String, Any>(
            "orderStatus" to newStatus,
            "updatedAt" to System.currentTimeMillis()
        )
        adminResponse?.let { updates["adminResponse"] = it }
        col.document(orderId).update(updates).await()
        // Fetch order to notify user
        val order = col.document(orderId).get().await().toObject(OrderModel::class.java)
        if (order != null) {
            addNotification(
                NotificationModel(
                    title = "Order $newStatus",
                    message = adminResponse ?: "Your order is now $newStatus.",
                    type = "ORDER_STATUS",
                    userId = order.userId,
                    orderId = orderId
                )
            )
        }
    }

    suspend fun updatePaymentStatus(orderId: String, paymentStatus: String) {
        col.document(orderId).update(
            mapOf(
                "paymentStatus" to paymentStatus,
                "updatedAt" to System.currentTimeMillis()
            )
        ).await()
    }

    private suspend fun addNotification(n: NotificationModel) {
        val id = notif.document().id
        notif.document(id).set(
            n.copy(id = id, createdAt = System.currentTimeMillis())
        ).await()
    }
}
