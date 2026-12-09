package com.example.ucp2pam_0132.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0132.data.remote.dto.RegisterRequest
import com.example.ucp2pam_0132.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val isRegistered: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.value = _uiState.value.copy(
            username = value,
            errorMessage = null
        )
    }

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(
            email = value,
            errorMessage = null
        )
    }

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(
            password = value,
            errorMessage = null
        )
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(
            confirmPassword = value,
            errorMessage = null
        )
    }

    fun register() {
        val currentState = _uiState.value

        when {
            currentState.username.isBlank() ||
                    currentState.email.isBlank() ||
                    currentState.password.isBlank() ||
                    currentState.confirmPassword.isBlank() -> {
                _uiState.value = currentState.copy(
                    errorMessage = "Semua kolom wajib diisi."
                )
                return
            }

            currentState.password != currentState.confirmPassword -> {
                _uiState.value = currentState.copy(
                    errorMessage = "Konfirmasi password tidak cocok."
                )
                return
            }

            currentState.password.length < 6 -> {
                _uiState.value = currentState.copy(
                    errorMessage = "Password minimal 6 karakter."
                )
                return
            }
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            val result = authRepository.register(
                RegisterRequest(
                    username = currentState.username.trim(),
                    email = currentState.email.trim(),
                    password = currentState.password
                )
            )

            result
                .onSuccess { response ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isRegistered = true,
                        successMessage = response.message
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )
                }
        }
    }

    fun resetRegisterState() {
        _uiState.value = RegisterUiState()
    }
}
