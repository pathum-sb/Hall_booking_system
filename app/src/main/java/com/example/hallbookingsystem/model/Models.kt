package com.example.hallbookingsystem.model

enum class UserRole {
    STUDENT,
    LECTURER,
}

enum class SessionType {
    LECTURE,
    LAB,
}

enum class ReservationStatus {
    CONFIRMED,
    PENDING,
    CANCELLED,
}

data class User(
    val id: Long = 0,
    val userId: String,
    val name: String,
    val role: UserRole,
    val createdAt: String,
)

data class Schedule(
    val id: Long = 0,
    val subject: String,
    val course: String,
    val lecturer: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val hall: String,
    val academicYear: Int,
    val type: SessionType,
    val status: ReservationStatus,
    val description: String? = null,
    val bookedByUserId: Long? = null,
)
