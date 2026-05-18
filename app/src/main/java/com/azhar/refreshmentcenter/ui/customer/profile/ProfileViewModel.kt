package com.azhar.refreshmentcenter.ui.customer.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azhar.refreshmentcenter.data.model.UserModel
import com.azhar.refreshmentcenter.data.repository.AuthRepository
import com.azhar.refreshmentcenter.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepo: AuthRepository,
    private val userRepo: UserRepository
) : ViewModel() {

    val user: StateFlow<UserModel?> =
        (authRepo.currentUid?.let { userRepo.observeUser(it) } ?: flowOf(null))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun save(updated: UserModel) = viewModelScope.launch { userRepo.update(updated) }
    fun signOut() = authRepo.signOut()
}

