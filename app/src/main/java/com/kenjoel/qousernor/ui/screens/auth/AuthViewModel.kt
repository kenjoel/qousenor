package com.kenjoel.qousernor.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kenjoel.qousernor.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false,
    // form fields
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isLoginMode: Boolean = true,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value) }
    fun toggleMode() = _uiState.update { it.copy(isLoginMode = !it.isLoginMode, error = null) }
    fun clearError() = _uiState.update { it.copy(error = null) }

    fun submit() {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(error = "Email and password are required") }
            return
        }
        if (!state.isLoginMode && state.name.isBlank()) {
            _uiState.update { it.copy(error = "Name is required") }
            return
        }
        if (state.password.length < 8) {
            _uiState.update { it.copy(error = "Password must be at least 8 characters") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = if (state.isLoginMode) {
                authRepository.login(state.email.trim(), state.password)
            } else {
                authRepository.register(state.name.trim(), state.email.trim(), state.password)
            }
            result.fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false, isAuthenticated = true) } },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.localizedMessage ?: "Something went wrong")
                    }
                },
            )
        }
    }

    fun googleSignIn(idToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            authRepository.googleSignIn(idToken).fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false, isAuthenticated = true) } },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.localizedMessage ?: "Google sign-in failed")
                    }
                },
            )
        }
    }
}

