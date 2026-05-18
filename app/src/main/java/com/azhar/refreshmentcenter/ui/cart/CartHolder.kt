package com.azhar.refreshmentcenter.ui.cart

import com.azhar.refreshmentcenter.data.model.CartItemModel
import com.azhar.refreshmentcenter.data.model.MenuItemModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-memory cart holder shared across screens via Hilt singleton.
 */
@Singleton
class CartHolder @Inject constructor() {
    private val _items = MutableStateFlow<List<CartItemModel>>(emptyList())
    val items: StateFlow<List<CartItemModel>> = _items

    fun add(menuItem: MenuItemModel, qty: Int = 1) {
        _items.update { current ->
            val existing = current.find { it.menuItemId == menuItem.id }
            if (existing != null) {
                current.map {
                    if (it.menuItemId == menuItem.id) it.copy(quantity = it.quantity + qty) else it
                }
            } else {
                current + CartItemModel(
                    menuItemId = menuItem.id,
                    name = menuItem.name,
                    price = menuItem.price,
                    quantity = qty,
                    imageBase64 = menuItem.imageBase64
                )
            }
        }
    }

    fun increase(id: String) = _items.update { list ->
        list.map { if (it.menuItemId == id) it.copy(quantity = it.quantity + 1) else it }
    }

    fun decrease(id: String) = _items.update { list ->
        list.mapNotNull {
            if (it.menuItemId == id) {
                if (it.quantity <= 1) null else it.copy(quantity = it.quantity - 1)
            } else it
        }
    }

    fun remove(id: String) = _items.update { list -> list.filterNot { it.menuItemId == id } }
    fun clear() = _items.update { emptyList() }

    fun subtotal(): Double = _items.value.sumOf { it.total }
}

