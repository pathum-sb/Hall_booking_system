package com.example.hallbookingsystem.navigation

object Screen {
    const val WELCOME = "welcome"; const val LOGIN = "login"; const val REGISTER = "register"
    const val DASHBOARD = "dashboard"; const val RESERVATION = "reservation/{scheduleId}"; const val SCHEDULES = "schedules"
    const val CALENDAR = "calendar"; const val SETTINGS = "settings"
    const val BOOK_HALL = "book_hall"
    const val HALL_CALENDAR = "hall_calendar/{hallId}"
    const val BOOKING_FORM = "booking_form/{hallId}/{date}/{startTime}/{endTime}"
}
