package com.example.hallbookingsystem.util

import com.example.hallbookingsystem.model.UserRole

data class ValidationResult(val errors: List<String>) {
    val isValid: Boolean get() = errors.isEmpty()
}

object ValidationUtils {
    fun validateLogin(userId: String, password: String): ValidationResult = ValidationResult(buildList {
        if (userId.trim().isEmpty()) add("User ID is required.")
        if (password.isEmpty()) add("Password is required.")
    })

    fun validateRegistration(name: String, userId: String, password: String, confirmPassword: String, role: UserRole?): ValidationResult = ValidationResult(buildList {
        if (name.trim().isEmpty()) add("Full Name is required.")
        if (userId.trim().isEmpty()) add("User ID is required.")
        if (password.length < 8) add("Password must be at least 8 characters.")
        if (confirmPassword != password) add("Passwords do not match.")
        if (role == null || !UserRole.entries.contains(role)) add("Select a valid role.")
    })
}
