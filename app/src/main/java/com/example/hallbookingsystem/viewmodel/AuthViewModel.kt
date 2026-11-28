package com.example.hallbookingsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hallbookingsystem.data.repository.AuthRepository
import com.example.hallbookingsystem.data.session.SessionManager
import com.example.hallbookingsystem.model.UserRole
import com.example.hallbookingsystem.util.ValidationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(private val authRepository: AuthRepository, private val sessionManager: SessionManager) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    init { viewModelScope.launch {
        val savedId = sessionManager.getUserId()
        val user = savedId?.let { authRepository.getUserById(it) }
        if (savedId != null && user == null) sessionManager.clear()
        _uiState.update { it.copy(currentUser = user, isInitializing = false) }
    } }

    fun login(userId: String, password: String, rememberMe: Boolean) {
        if (_uiState.value.isLoading) return
        val validation = ValidationUtils.validateLogin(userId, password)
        if (!validation.isValid) { _uiState.update { it.copy(errorMessage = validation.errors.first()) }; return }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.login(userId.trim(), password)
            result.onSuccess { user ->
                if (rememberMe) sessionManager.saveUserId(user.id) else sessionManager.clear()
                _uiState.update { it.copy(currentUser = user, isLoading = false) }
            }.onFailure { error -> _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Invalid user ID or password.") } }
        }
    }

    fun register(name: String, userId: String, password: String, confirmPassword: String, role: UserRole?) {
        if (_uiState.value.isLoading) return
        val validation = ValidationUtils.validateRegistration(name, userId, password, confirmPassword, role)
        if (!validation.isValid) { _uiState.update { it.copy(errorMessage = validation.errors.first()) }; return }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.register(name.trim(), userId.trim(), password, role!!)
            result.onSuccess { _uiState.update { it.copy(isLoading = false, registrationSuccess = true) } }
                .onFailure { error -> _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Unable to register.") } }
        }
    }

    fun logout() { sessionManager.clear(); _uiState.update { AuthUiState(isInitializing = false) } }
    fun clearError() { _uiState.update { it.copy(errorMessage = null) } }
    fun consumeRegistrationSuccess() { _uiState.update { it.copy(registrationSuccess = false, errorMessage = null) } }
}
