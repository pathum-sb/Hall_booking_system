package com.example.hallbookingsystem.viewmodel

import com.example.hallbookingsystem.model.User

data class AuthUiState(
    val currentUser: User? = null,
    val isLoading: Boolean = false,
    val isInitializing: Boolean = true,
    val errorMessage: String? = null,
    val registrationSuccess: Boolean = false,
)
