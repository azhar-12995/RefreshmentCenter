package com.azhar.refreshmentcenter.ui.customer.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azhar.refreshmentcenter.data.model.CartItemModel
import com.azhar.refreshmentcenter.data.model.OrderModel
import com.azhar.refreshmentcenter.data.model.UserModel
import com.azhar.refreshmentcenter.data.repository.AuthRepository
import com.azhar.refreshmentcenter.data.repository.OrderRepository
import com.azhar.refreshmentcenter.data.repository.UserRepository
import com.azhar.refreshmentcenter.utils.Constants
import com.azhar.refreshmentcenter.utils.ResultState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val orderRepo: OrderRepository,
    userRepo: UserRepository,
    private val authRepo: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow<ResultState<OrderModel>>(ResultState.Idle)
    val state = _state.asStateFlow()

    val user: StateFlow<UserModel?> =
        (authRepo.currentUid?.let { userRepo.observeUser(it) } ?: flowOf(null))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun placeOrder(
        items: List<CartItemModel>,
        customerName: String,
        customerPhone: String,
        address: String,
        paymentMethod: String,
        paymentScreenshotBase64: String?
    ) {
        val uid = authRepo.currentUid ?: run {
            _state.value = ResultState.Error("Not signed in"); return
        }
        if (items.isEmpty()) { _state.value = ResultState.Error("Cart is empty"); return }
        if (customerName.isBlank() || customerPhone.isBlank() || address.isBlank()) {
            _state.value = ResultState.Error("Please update your profile (name, phone, address).")
            return
        }
        if (paymentMethod != Constants.PAY_COD && paymentScreenshotBase64.isNullOrBlank()) {
            _state.value = ResultState.Error("Please upload payment screenshot")
            return
        }
        val subtotal = items.sumOf { it.total }
        val total = subtotal + Constants.DELIVERY_CHARGES
        val payStatus = if (paymentMethod == Constants.PAY_COD) Constants.PAY_STATUS_PENDING
        else Constants.PAY_STATUS_VERIFICATION
        _state.value = ResultState.Loading
        viewModelScope.launch {
            try {
                val order = OrderModel(
                    userId = uid,
                    customerName = customerName,
                    customerPhone = customerPhone,
                    deliveryAddress = address,
                    items = items,
                    subtotal = subtotal,
                    deliveryCharges = Constants.DELIVERY_CHARGES,
                    totalAmount = total,
                    paymentMethod = paymentMethod,
                    paymentStatus = payStatus,
                    paymentScreenshotBase64 = paymentScreenshotBase64
                )
                val placed = orderRepo.placeOrder(order)
                _state.value = ResultState.Success(placed)
            } catch (e: Exception) {
                _state.value = ResultState.Error(e.message ?: "Order failed")
            }
        }
    }

    fun reset() { _state.value = ResultState.Idle }
}
