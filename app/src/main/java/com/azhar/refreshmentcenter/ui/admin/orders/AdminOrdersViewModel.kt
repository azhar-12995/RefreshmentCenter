package com.azhar.refreshmentcenter.ui.admin.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azhar.refreshmentcenter.data.model.OrderModel
import com.azhar.refreshmentcenter.data.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class AdminOrdersViewModel @Inject constructor(
    orderRepo: OrderRepository
) : ViewModel() {
    private val _filter = MutableStateFlow("All")
    val filter = _filter.asStateFlow()
    private val _search = MutableStateFlow("")
    val search = _search.asStateFlow()

    val orders: StateFlow<List<OrderModel>> = combine(
        orderRepo.observeAllOrders(), _filter, _search
    ) { list, f, q ->
        list.filter { f == "All" || it.orderStatus == f }
            .filter {
                q.isBlank() ||
                it.id.contains(q, true) ||
                it.customerName.contains(q, true) ||
                it.customerPhone.contains(q, true)
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilter(f: String) { _filter.value = f }
    fun setSearch(s: String) { _search.value = s }
}

