package com.azhar.refreshmentcenter.data.model

data class OrderModel(
    val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val deliveryAddress: String = "",
    val items: List<CartItemModel> = emptyList(),
    val subtotal: Double = 0.0,
    val deliveryCharges: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paymentMethod: String = "",
    val paymentStatus: String = "",
    val paymentScreenshotBase64: String? = null,
    val orderStatus: String = "",
    val adminResponse: String? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

