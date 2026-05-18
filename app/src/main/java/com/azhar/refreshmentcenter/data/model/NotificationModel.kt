package com.azhar.refreshmentcenter.data.model

data class NotificationModel(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "",
    val userId: String? = null,
    val orderId: String? = null,
    val isRead: Boolean = false,
    val createdAt: Long = 0L
)

