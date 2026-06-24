package com.facilcomanda.mobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.facilcomanda.mobile.data.repository.AppResult
import com.facilcomanda.mobile.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState(loggedIn = authRepository.hasValidMeseroSession()))
    val state: StateFlow<LoginUiState> = _state

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.value = _state.value.copy(error = "Por favor ingrese su email y contraseña")
            return
        }
        viewModelScope.launch {
            _state.value = LoginUiState(loading = true)
            when (val result = authRepository.login(email.trim(), password)) {
                is AppResult.Success -> _state.value = LoginUiState(loggedIn = true)
                is AppResult.Error -> _state.value = LoginUiState(error = result.message)
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
