package com.example.hallbookingsystem.util

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.TextStyle
import java.util.Locale

object DateTimeUtils {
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

data class DashboardDateParts(
    val month: String,
    val day: String,
    val year: String,
)
