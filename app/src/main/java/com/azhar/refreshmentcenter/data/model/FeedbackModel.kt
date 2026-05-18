package com.azhar.refreshmentcenter.data.model

data class FeedbackModel(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val orderId: String = "",
    val rating: Int = 0,
    val comment: String = "",
    val adminResponse: String? = null,
    val respondedAt: Long = 0L,
    val createdAt: Long = 0L
)
