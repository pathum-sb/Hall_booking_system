package com.example.hallbookingsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hallbookingsystem.data.repository.ScheduleRepository
import com.example.hallbookingsystem.util.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ScheduleViewModel(private val scheduleRepository: ScheduleRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState = _uiState.asStateFlow()

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val courses = scheduleRepository.getCourses()
            val filter = _uiState.value.dashboardCourse
            val today = DateTimeUtils.todayIsoDate()
            val schedules = if (filter == ALL_COURSES) scheduleRepository.getSchedulesByDate(today)
            else scheduleRepository.getSchedulesByDateAndCourse(today, filter)
            _uiState.update { it.copy(courses = courses, todaySchedules = schedules, isLoading = false) }
        }
    }

    fun selectDashboardCourse(course: String) {
        _uiState.update { it.copy(dashboardCourse = course) }
        loadDashboard()
    }

    fun loadAllSchedules() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val current = _uiState.value
            val courses = if (current.courses.isEmpty()) scheduleRepository.getCourses() else current.courses
            val filter = _uiState.value.allSchedulesCourse
            val schedules = if (filter == ALL_COURSES) scheduleRepository.getAllSchedules()
            else scheduleRepository.getSchedulesByCourse(filter)
            _uiState.update { it.copy(courses = courses, allSchedules = schedules, isLoading = false) }
        }
    }

    fun selectAllSchedulesCourse(course: String) {
        _uiState.update { it.copy(allSchedulesCourse = course) }
        loadAllSchedules()
    }

    fun refreshSchedules() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val snapshot = _uiState.value
            val courses = if (snapshot.courses.isEmpty()) scheduleRepository.getCourses() else snapshot.courses
            val today = DateTimeUtils.todayIsoDate()
            val dashboardSchedules = if (snapshot.dashboardCourse == ALL_COURSES) scheduleRepository.getSchedulesByDate(today)
            else scheduleRepository.getSchedulesByDateAndCourse(today, snapshot.dashboardCourse)
            val allSchedules = if (snapshot.allSchedulesCourse == ALL_COURSES) scheduleRepository.getAllSchedules()
            else scheduleRepository.getSchedulesByCourse(snapshot.allSchedulesCourse)
            _uiState.update { it.copy(courses = courses, todaySchedules = dashboardSchedules, allSchedules = allSchedules, isLoading = false) }
        }
    }

    fun loadScheduleDetails(scheduleId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDetails = true, selectedSchedule = null, scheduleNotFound = false, errorMessage = null) }
            val schedule = if (scheduleId > 0) scheduleRepository.getScheduleById(scheduleId) else null
            _uiState.update { it.copy(selectedSchedule = schedule, scheduleNotFound = schedule == null, isLoadingDetails = false) }
        }
    }

    fun clearError() { _uiState.update { it.copy(errorMessage = null) } }

    private companion object { const val ALL_COURSES = "All Courses" }
}
