package com.azhar.refreshmentcenter.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azhar.refreshmentcenter.data.model.UserModel
import com.azhar.refreshmentcenter.data.repository.AuthRepository
import com.azhar.refreshmentcenter.data.repository.MenuRepository
import com.azhar.refreshmentcenter.utils.Constants
import com.azhar.refreshmentcenter.utils.ResultState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepo: AuthRepository,
    private val menuRepo: MenuRepository
) : ViewModel() {

    private val _state = MutableStateFlow<ResultState<UserModel>>(ResultState.Idle)
    val state = _state.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.value = ResultState.Error("Email and password are required.")
            return
        }
        _state.value = ResultState.Loading
        viewModelScope.launch {
            try {
                val user = authRepo.signIn(email.trim(), password)
                if (user.role == Constants.ROLE_ADMIN) {
                    runCatching { menuRepo.seedSampleData() }
                }
                _state.value = ResultState.Success(user)
            } catch (e: Exception) {
                _state.value = ResultState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun signUp(name: String, email: String, password: String, phone: String, address: String) {
        if (name.isBlank() || email.isBlank() || password.length < 6 || phone.isBlank()) {
            _state.value = ResultState.Error("Please fill all fields. Password must be 6+ chars.")
            return
        }
        _state.value = ResultState.Loading
        viewModelScope.launch {
            try {
                val user = authRepo.signUp(name.trim(), email.trim(), password, phone.trim(), address.trim())
                if (user.role == Constants.ROLE_ADMIN) {
                    runCatching { menuRepo.seedSampleData() }
                }
                _state.value = ResultState.Success(user)
            } catch (e: Exception) {
                _state.value = ResultState.Error(e.message ?: "Sign-up failed")
            }
        }
    }

    fun reset() { _state.value = ResultState.Idle }
}
