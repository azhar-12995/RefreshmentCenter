package com.azhar.refreshmentcenter.ui.customer.feedback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azhar.refreshmentcenter.data.model.FeedbackModel
import com.azhar.refreshmentcenter.data.repository.AuthRepository
import com.azhar.refreshmentcenter.data.repository.FeedbackRepository
import com.azhar.refreshmentcenter.data.repository.UserRepository
import com.azhar.refreshmentcenter.utils.ResultState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedbackViewModel @Inject constructor(
    private val feedbackRepo: FeedbackRepository,
    private val userRepo: UserRepository,
    private val authRepo: AuthRepository
) : ViewModel() {
    val state = MutableStateFlow<ResultState<Unit>>(ResultState.Idle)

    fun submit(orderId: String, rating: Int, comment: String) {
        val uid = authRepo.currentUid ?: return
        state.value = ResultState.Loading
        viewModelScope.launch {
            try {
                val user = userRepo.observeUser(uid).first()
                feedbackRepo.submit(
                    FeedbackModel(
                        userId = uid,
                        userName = user?.name.orEmpty(),
                        orderId = orderId,
                        rating = rating,
                        comment = comment
                    )
                )
                state.value = ResultState.Success(Unit)
            } catch (e: Exception) {
                state.value = ResultState.Error(e.message ?: "Failed")
            }
        }
    }
}

