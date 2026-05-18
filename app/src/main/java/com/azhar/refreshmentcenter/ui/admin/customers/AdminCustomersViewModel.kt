package com.azhar.refreshmentcenter.ui.admin.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azhar.refreshmentcenter.data.model.OrderModel
import com.azhar.refreshmentcenter.data.model.UserModel
import com.azhar.refreshmentcenter.data.repository.OrderRepository
import com.azhar.refreshmentcenter.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class CustomerWithOrders(val user: UserModel, val orders: List<OrderModel>)

@HiltViewModel
class AdminCustomersViewModel @Inject constructor(
    userRepo: UserRepository,
    orderRepo: OrderRepository
) : ViewModel() {
    val data: StateFlow<List<CustomerWithOrders>> = combine(
        userRepo.observeCustomers(),
        orderRepo.observeAllOrders()
    ) { users, orders ->
        users.map { u -> CustomerWithOrders(u, orders.filter { it.userId == u.uid }) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

