package com.azhar.refreshmentcenter.ui.customer.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azhar.refreshmentcenter.data.model.OrderModel
import com.azhar.refreshmentcenter.data.repository.AuthRepository
import com.azhar.refreshmentcenter.data.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class MyOrdersViewModel @Inject constructor(
    orderRepo: OrderRepository,
    authRepo: AuthRepository
) : ViewModel() {
    private val _filter = MutableStateFlow("All")
    val filter = _filter.asStateFlow()

    val orders: StateFlow<List<OrderModel>> = combine(
        authRepo.currentUid?.let { orderRepo.observeOrdersForUser(it) } ?: flowOf(emptyList()),
        _filter
    ) { list, f -> if (f == "All") list else list.filter { it.orderStatus == f } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilter(f: String) { _filter.value = f }
}

