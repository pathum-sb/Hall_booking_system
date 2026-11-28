package com.example.hallbookingsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.hallbookingsystem.AppContainer

class AppViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(container.authRepository, container.sessionManager) as T
        modelClass.isAssignableFrom(ScheduleViewModel::class.java) -> ScheduleViewModel(container.scheduleRepository) as T
        modelClass.isAssignableFrom(BookingViewModel::class.java) -> BookingViewModel(container.scheduleRepository) as T
        else -> error("Unknown ViewModel: ${modelClass.name}")
    }
}
