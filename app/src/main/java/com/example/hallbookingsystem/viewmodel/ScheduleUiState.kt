package com.example.hallbookingsystem.viewmodel

import com.example.hallbookingsystem.model.Schedule

data class ScheduleUiState(
    val todaySchedules: List<Schedule> = emptyList(),
    val dashboardCourse: String = "All Courses",
    val allSchedules: List<Schedule> = emptyList(),
    val allSchedulesCourse: String = "All Courses",
    val calendarSchedules: List<Schedule> = emptyList(),
    val selectedCalendarDate: String = "",
    val courses: List<String> = emptyList(),
    val selectedSchedule: Schedule? = null,
    val scheduleNotFound: Boolean = false,
    val isLoading: Boolean = false,
    val isLoadingDetails: Boolean = false,
    val errorMessage: String? = null,
)
