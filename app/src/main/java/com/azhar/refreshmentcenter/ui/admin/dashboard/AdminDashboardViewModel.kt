package com.azhar.refreshmentcenter.ui.admin.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azhar.refreshmentcenter.data.model.OrderModel
import com.azhar.refreshmentcenter.data.repository.OrderRepository
import com.azhar.refreshmentcenter.utils.Constants
import com.azhar.refreshmentcenter.utils.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class AdminKpi(
    val totalOrders: Int = 0,
    val pendingOrders: Int = 0,
    val approvedOrders: Int = 0,
    val cancelledOrders: Int = 0,
    val todaySales: Double = 0.0,
    val latest: List<OrderModel> = emptyList()
)

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    orderRepo: OrderRepository
) : ViewModel() {
    val kpi: StateFlow<AdminKpi> = orderRepo.observeAllOrders()
        .map { orders ->
            AdminKpi(
                totalOrders = orders.size,
                pendingOrders = orders.count { it.orderStatus == Constants.STATUS_PENDING },
                approvedOrders = orders.count { it.orderStatus == Constants.STATUS_APPROVED },
                cancelledOrders = orders.count { it.orderStatus == Constants.STATUS_CANCELLED },
                todaySales = orders.filter { DateUtils.isToday(it.createdAt) && it.orderStatus != Constants.STATUS_CANCELLED }
                    .sumOf { it.totalAmount },
                latest = orders.take(5)
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminKpi())
}

