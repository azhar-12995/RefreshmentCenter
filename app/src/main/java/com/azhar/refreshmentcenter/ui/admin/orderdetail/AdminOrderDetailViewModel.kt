package com.azhar.refreshmentcenter.ui.admin.orderdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azhar.refreshmentcenter.data.model.OrderModel
import com.azhar.refreshmentcenter.data.repository.OrderRepository
import com.azhar.refreshmentcenter.utils.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminOrderDetailViewModel @Inject constructor(
    private val orderRepo: OrderRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val orderId: String = savedStateHandle["orderId"] ?: ""
    val order: StateFlow<OrderModel?> = orderRepo.observeOrder(orderId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun approve() = viewModelScope.launch {
        orderRepo.updateStatus(orderId, Constants.STATUS_APPROVED, "Your order has been approved.")
    }
    fun cancel(reason: String) = viewModelScope.launch {
        orderRepo.updateStatus(orderId, Constants.STATUS_CANCELLED, reason.ifBlank { "Order cancelled." })
    }
    fun markPaid() = viewModelScope.launch { orderRepo.updatePaymentStatus(orderId, Constants.PAY_STATUS_PAID) }
}
