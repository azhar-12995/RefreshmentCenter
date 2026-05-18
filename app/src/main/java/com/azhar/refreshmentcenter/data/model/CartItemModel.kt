package com.azhar.refreshmentcenter.data.model

data class CartItemModel(
    val menuItemId: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val quantity: Int = 1,
    val imageBase64: String? = null
) {
    val total: Double get() = price * quantity
}

