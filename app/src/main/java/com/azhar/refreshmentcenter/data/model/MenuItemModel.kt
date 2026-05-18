package com.azhar.refreshmentcenter.data.model

data class MenuItemModel(
    val id: String = "",
    val name: String = "",
    val category: String = "",
    val price: Double = 0.0,
    val description: String = "",
    val imageBase64: String? = null,
    val isAvailable: Boolean = true,
    val isWinterSpecial: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

