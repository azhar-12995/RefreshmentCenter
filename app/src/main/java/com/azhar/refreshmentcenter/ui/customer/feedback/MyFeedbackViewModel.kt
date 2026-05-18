package com.azhar.refreshmentcenter.ui.customer.feedback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azhar.refreshmentcenter.data.model.FeedbackModel
import com.azhar.refreshmentcenter.data.repository.AuthRepository
import com.azhar.refreshmentcenter.data.repository.FeedbackRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class MyFeedbackViewModel @Inject constructor(
    feedbackRepo: FeedbackRepository,
    authRepo: AuthRepository
) : ViewModel() {
    val list: StateFlow<List<FeedbackModel>> =
        (authRepo.currentUid?.let { feedbackRepo.observeForUser(it) } ?: flowOf(emptyList()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

