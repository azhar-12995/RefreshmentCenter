package com.azhar.refreshmentcenter.data.model

data class UserModel(
    val uid: String = "",
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val role: String = "customer",
    val imageBase64: String? = null,
    val createdAt: Long = 0L,
    val lastOrderId: String? = null
)
