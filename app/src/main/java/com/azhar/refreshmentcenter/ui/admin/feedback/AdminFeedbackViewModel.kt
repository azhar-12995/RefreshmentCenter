package com.azhar.refreshmentcenter.ui.admin.feedback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azhar.refreshmentcenter.data.model.FeedbackModel
import com.azhar.refreshmentcenter.data.repository.FeedbackRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminFeedbackViewModel @Inject constructor(
    private val repo: FeedbackRepository
) : ViewModel() {
    val feedback: StateFlow<List<FeedbackModel>> = repo.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun respond(id: String, response: String) = viewModelScope.launch {
        if (response.isNotBlank()) repo.respond(id, response.trim())
    }
}
