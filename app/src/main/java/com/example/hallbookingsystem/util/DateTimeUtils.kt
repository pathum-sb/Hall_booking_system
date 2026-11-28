package com.example.hallbookingsystem.util

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.TextStyle
import java.util.Locale

object DateTimeUtils {
    val STANDARD_TIME_SLOTS: List<Pair<String, String>> = listOf(
        "08:00" to "10:00", "10:00" to "12:00", "13:00" to "15:00", "15:00" to "17:00",
    )
    private val isoDateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val databaseTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
    private val displayTimeFormatter = DateTimeFormatterBuilder()
        .parseCaseInsensitive()
        .appendPattern("h:mm a")
        .toFormatter(Locale.US)

    fun todayIsoDate(): String = LocalDate.now().format(isoDateFormatter)

    fun formatDate(date: LocalDate): String = date.format(isoDateFormatter)

    fun parseDate(date: String): LocalDate = LocalDate.parse(date, isoDateFormatter)

    fun formatTime(time: LocalTime): String = time.format(databaseTimeFormatter)

    fun parseTime(time: String): LocalTime = LocalTime.parse(time, databaseTimeFormatter)

    fun formatTimeRange(startTime: String, endTime: String): String =
        "${parseTime(startTime).format(displayTimeFormatter)} - ${parseTime(endTime).format(displayTimeFormatter)}"

    fun formatAcademicYear(year: Int): String {
        require(year in 1..4) { "Academic year must be between 1 and 4." }
        val suffix = when {
            year % 100 in 11..13 -> "th"
            year % 10 == 1 -> "st"
            year % 10 == 2 -> "nd"
            year % 10 == 3 -> "rd"
            else -> "th"
        }
        return "$year$suffix Year"
    }

    fun dashboardDateParts(date: String): DashboardDateParts {
        val localDate = parseDate(date)
        return DashboardDateParts(
            month = localDate.month.getDisplayName(TextStyle.FULL, Locale.US).uppercase(Locale.US),
            day = localDate.dayOfMonth.toString(),
            year = localDate.year.toString(),
        )
    }
}

fun doTimeRangesOverlap(startA: String, endA: String, startB: String, endB: String): Boolean =
    startA < endB && endA > startB

fun validateBookingInput(
    subject: String,
    course: String,
    date: String,
    startTime: String,
    endTime: String,
    academicYear: Int,
    todayDate: String,
): List<String> = buildList {
    if (subject.trim().isEmpty()) add("Subject is required.")
    if (course.trim().isEmpty()) add("Course is required.")
    if (academicYear !in 1..4) add("Academic year must be between 1 and 4.")
    val isoDatePattern = Regex("\\d{4}-\\d{2}-\\d{2}")
    val validDate = date.takeIf { isoDatePattern.matches(it) }?.let { runCatching { LocalDate.parse(it, DateTimeFormatter.ISO_LOCAL_DATE) }.getOrNull() }
    val today = todayDate.takeIf { isoDatePattern.matches(it) }?.let { runCatching { LocalDate.parse(it, DateTimeFormatter.ISO_LOCAL_DATE) }.getOrNull() }
    if (validDate == null || today == null) add("Enter a valid date in YYYY-MM-DD format.")
    else if (validDate < today) add("Booking date cannot be in the past.")
    val timePattern = Regex("\\d{2}:\\d{2}")
    val validStart = startTime.takeIf { timePattern.matches(it) }?.let { runCatching { LocalTime.parse(it, DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)) }.getOrNull() }
    val validEnd = endTime.takeIf { timePattern.matches(it) }?.let { runCatching { LocalTime.parse(it, DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)) }.getOrNull() }
    if (validStart == null || validEnd == null) add("Enter valid times in HH:mm format.")
    else if (validStart >= validEnd) add("Start time must be before end time.")
}

data class DashboardDateParts(
    val month: String,
    val day: String,
    val year: String,
)
