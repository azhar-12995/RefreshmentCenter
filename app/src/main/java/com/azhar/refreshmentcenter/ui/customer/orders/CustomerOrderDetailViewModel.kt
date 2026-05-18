package com.azhar.refreshmentcenter.ui.customer.orders

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azhar.refreshmentcenter.data.model.OrderModel
import com.azhar.refreshmentcenter.data.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class CustomerOrderDetailViewModel @Inject constructor(
    orderRepo: OrderRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val orderId: String = savedStateHandle["orderId"] ?: ""
    val order: StateFlow<OrderModel?> = orderRepo.observeOrder(orderId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}

