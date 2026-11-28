package com.example.hallbookingsystem.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.hallbookingsystem.util.DateTimeUtils
import com.example.hallbookingsystem.util.PasswordUtils
import java.time.LocalDate

object SeedData {
    fun seed(db: SQLiteDatabase) {
        seedUsers(db)
        seedSchedules(db)
    }

    private fun seedUsers(db: SQLiteDatabase) {
        val users = DatabaseContract.Users
        val accounts = listOf(
            Triple("ICT23001", "Student@123", "Ayesha Perera" to "STUDENT"),
            Triple("LEC001", "Lecturer@123", "Dr. Nimal Fernando" to "LECTURER"),
        )
        accounts.forEach { (userId, password, identity) ->
            val (name, role) = identity
            if (!userExists(db, userId)) {
                val credentials = PasswordUtils.createHash(password)
                val values = ContentValues().apply {
                    put(users.USER_ID, userId)
                    put(users.NAME, name)
                    put(users.PASSWORD_HASH, credentials.hash)
                    put(users.PASSWORD_SALT, credentials.salt)
                    put(users.ROLE, role)
                    put(users.CREATED_AT, DateTimeUtils.todayIsoDate())
                }
                db.insertWithOnConflict(users.TABLE, null, values, SQLiteDatabase.CONFLICT_IGNORE)
            }
        }
    }

    private fun userExists(db: SQLiteDatabase, userId: String): Boolean {
        val users = DatabaseContract.Users
        return db.query(
            users.TABLE,
            arrayOf(users.ID),
            "${users.USER_ID} = ?",
            arrayOf(userId),
            null,
            null,
            null,
            "1",
        ).use { it.moveToFirst() }
    }

    private fun seedSchedules(db: SQLiteDatabase) {
        val schedules = DatabaseContract.Schedules
        val templates = listOf(
            ScheduleSeed("Operating Systems", "ICT", "Dr. Kavindi Silva", "08:00", "10:00", "SF 01", 1, "LECTURE", "CONFIRMED", "Processes, scheduling, and memory management."),
            ScheduleSeed("Database Systems", "ICT", "Mr. Dilan Perera", "10:00", "12:00", "Lab 01", 2, "LAB", "CONFIRMED", "Practical SQL queries and relational design."),
            ScheduleSeed("Data Mining and Warehousing", "ICT", "Dr. Hashini Jayawardena", "13:00", "15:00", "SF 02", 3, "LECTURE", "CONFIRMED", "Data warehouse architectures and introductory mining."),
            ScheduleSeed("Cryptography", "ICT", "Mr. Ruwan Dias", "15:00", "17:00", "Lab 02", 3, "LAB", "CONFIRMED", "Hands-on symmetric encryption exercises."),
            ScheduleSeed("Engineering Mathematics", "Engineering Technology", "Dr. Sahan Wijesinghe", "10:00", "12:00", "SF 04", 1, "LECTURE", "CONFIRMED", "Applied calculus and engineering problem solving."),
            ScheduleSeed("Biotechnology", "Biosystems Technology", "Dr. Malini de Silva", "13:00", "15:00", "Lab 03", 2, "LAB", "CONFIRMED", "Laboratory methods in applied biotechnology."),
        )

        db.beginTransaction()
        try {
            for (offset in 0L..7L) {
                val date = DateTimeUtils.formatDate(LocalDate.now().plusDays(offset))
                templates.forEachIndexed { index, item ->
                    val status = when {
                        offset > 0 && offset % 3L == 0L && index == 1 -> "PENDING"
                        offset > 0 && offset % 4L == 0L && index == 5 -> "CANCELLED"
                        else -> item.status
                    }
                    val values = ContentValues().apply {
                        put(schedules.SUBJECT, item.subject)
                        put(schedules.COURSE, item.course)
                        put(schedules.LECTURER, item.lecturer)
                        put(schedules.DATE, date)
                        put(schedules.START_TIME, item.startTime)
                        put(schedules.END_TIME, item.endTime)
                        put(schedules.HALL, item.hall)
                        put(schedules.ACADEMIC_YEAR, item.academicYear)
                        put(schedules.TYPE, item.type)
                        put(schedules.STATUS, status)
                        put(schedules.DESCRIPTION, item.description)
                    }
                    db.insertWithOnConflict(
                        schedules.TABLE,
                        null,
                        values,
                        SQLiteDatabase.CONFLICT_IGNORE,
                    )
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private data class ScheduleSeed(
        val subject: String,
        val course: String,
        val lecturer: String,
        val startTime: String,
        val endTime: String,
        val hall: String,
        val academicYear: Int,
        val type: String,
        val status: String,
        val description: String,
    )
}
