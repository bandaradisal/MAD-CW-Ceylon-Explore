package com.ceylonexplorer.tourism.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.model.UserProfile
import com.ceylonexplorer.tourism.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val successUser: UserProfile? = null,
    val errorMessage: String? = null,
    val resetEmailSent: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, pass: String) {
        if (!validateEmail(email)) {
            _uiState.value = AuthUiState(errorMessage = "Please enter a valid email address.")
            return
        }
        if (pass.length < 6) {
            _uiState.value = AuthUiState(errorMessage = "Password must be at least 6 characters.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            when (val result = authRepository.login(email.trim(), pass)) {
                is Resource.Success -> {
                    _uiState.value = AuthUiState(successUser = result.data)
                }
                is Resource.Error -> {
                    _uiState.value = AuthUiState(errorMessage = result.message)
                }
                Resource.Loading -> {}
            }
        }
    }

    fun register(name: String, email: String, pass: String, confirmPass: String) {
        if (name.trim().isEmpty()) {
            _uiState.value = AuthUiState(errorMessage = "Please enter your full name.")
            return
        }
        if (!validateEmail(email)) {
            _uiState.value = AuthUiState(errorMessage = "Please enter a valid email address.")
            return
        }
        if (pass.length < 6) {
            _uiState.value = AuthUiState(errorMessage = "Password must be at least 6 characters.")
            return
        }
        if (pass != confirmPass) {
            _uiState.value = AuthUiState(errorMessage = "Passwords do not match.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            when (val result = authRepository.register(name.trim(), email.trim(), pass)) {
                is Resource.Success -> {
                    _uiState.value = AuthUiState(successUser = result.data)
                }
                is Resource.Error -> {
                    _uiState.value = AuthUiState(errorMessage = result.message)
                }
                Resource.Loading -> {}
            }
        }
    }

    fun continueAsGuest() {
        viewModelScope.launch {
            val guest = authRepository.continueAsGuest()
            _uiState.value = AuthUiState(successUser = guest)
        }
    }

    fun sendPasswordReset(email: String) {
        if (!validateEmail(email)) {
            _uiState.value = AuthUiState(errorMessage = "Please enter a valid email address.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            when (val result = authRepository.sendPasswordReset(email.trim())) {
                is Resource.Success -> {
                    _uiState.value = AuthUiState(resetEmailSent = true)
                }
                is Resource.Error -> {
                    _uiState.value = AuthUiState(errorMessage = result.message)
                }
                Resource.Loading -> {}
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    private fun validateEmail(email: String): Boolean {
        return email.isNotBlank() && android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    }
}
