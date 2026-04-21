package com.fooddash.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fooddash.common.UiState
import com.fooddash.domain.model.User
import com.fooddash.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for Auth flow (Login/Register).
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<UiState<User>?>(null)
    val authState: StateFlow<UiState<User>?> = _authState.asStateFlow()

    private val _navigateToHome = MutableSharedFlow<Unit>()
    val navigateToHome: SharedFlow<Unit> = _navigateToHome.asSharedFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = UiState.Error("Email and password cannot be empty")
            return
        }

        _authState.value = UiState.Loading
        viewModelScope.launch {
            val result = authRepository.login(email, password)
            _authState.value = result
            if (result is UiState.Success) {
                _navigateToHome.emit(Unit)
            }
        }
    }

    fun signup(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _authState.value = UiState.Error("All fields are required")
            return
        }

        _authState.value = UiState.Loading
        viewModelScope.launch {
            val result = authRepository.signup(name, email, password)
            _authState.value = result
            if (result is UiState.Success) {
                _navigateToHome.emit(Unit)
            }
        }
    }
}
