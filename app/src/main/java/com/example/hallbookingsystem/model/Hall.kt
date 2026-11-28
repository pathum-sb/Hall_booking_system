package com.example.hallbookingsystem.model

data class Hall(
    val id: Long = 0,
    val name: String,
    val building: String,
    val type: SessionType,
    val capacity: Int,
    val hasAc: Boolean,
)

enum class DateAvailability {
    AVAILABLE,
    PARTIALLY_BOOKED,
    FULLY_BOOKED,
}

data class TimeSlot(
    val startTime: String,
    val endTime: String,
    val isAvailable: Boolean,
    val bookedSubject: String? = null,
)
