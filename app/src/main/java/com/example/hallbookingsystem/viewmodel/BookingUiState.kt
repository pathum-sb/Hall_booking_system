package com.example.hallbookingsystem.viewmodel

import com.example.hallbookingsystem.model.DateAvailability
import com.example.hallbookingsystem.model.Hall
import com.example.hallbookingsystem.model.TimeSlot

data class BookingUiState(
    val halls: List<Hall> = emptyList(),
    val selectedHall: Hall? = null,
    val displayedYearMonth: String = com.example.hallbookingsystem.util.DateTimeUtils.todayIsoDate().take(7),
    val monthAvailability: Map<String, DateAvailability> = emptyMap(),
    val selectedDate: String = com.example.hallbookingsystem.util.DateTimeUtils.todayIsoDate(),
    val hallTimeSlots: List<TimeSlot> = emptyList(),
    val searchDate: String = com.example.hallbookingsystem.util.DateTimeUtils.todayIsoDate(),
    val searchStartTime: String = "08:00",
    val searchEndTime: String = "10:00",
    val availableHalls: List<Hall> = emptyList(),
    val hasSearched: Boolean = false,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isCancelling: Boolean = false,
    val errorMessage: String? = null,
    val bookingSuccessScheduleId: Long? = null,
    val cancelSuccess: Boolean = false,
)
