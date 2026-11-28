package com.example.hallbookingsystem.data.repository

import android.database.sqlite.SQLiteException
import com.example.hallbookingsystem.data.local.DatabaseContract
import com.example.hallbookingsystem.data.local.DatabaseHelper
import com.example.hallbookingsystem.model.ReservationStatus
import com.example.hallbookingsystem.model.Schedule
import com.example.hallbookingsystem.model.SessionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class ScheduleRepository(private val databaseHelper: DatabaseHelper) {
    suspend fun getAllSchedules(): List<Schedule> = querySchedules()

    suspend fun getSchedulesByDate(date: String): List<Schedule> =
        querySchedules(selection = "${DatabaseContract.Schedules.DATE} = ?", args = arrayOf(date))

    suspend fun getSchedulesByCourse(course: String): List<Schedule> =
        querySchedules(selection = "${DatabaseContract.Schedules.COURSE} = ?", args = arrayOf(course))

    suspend fun getSchedulesByDateAndCourse(date: String, course: String): List<Schedule> =
        querySchedules(
            selection = "${DatabaseContract.Schedules.DATE} = ? AND ${DatabaseContract.Schedules.COURSE} = ?",
            args = arrayOf(date, course),
        )

    suspend fun getConfirmedSchedulesByDate(date: String): List<Schedule> =
        querySchedules(
            selection = "${DatabaseContract.Schedules.DATE} = ? AND ${DatabaseContract.Schedules.STATUS} = ?",
            args = arrayOf(date, ReservationStatus.CONFIRMED.name),
        )

    suspend fun getScheduleById(id: Long): Schedule? = withContext(Dispatchers.IO) {
        try {
            databaseHelper.ensureInitialized()
            val schedules = DatabaseContract.Schedules
            databaseHelper.readableDatabase.query(
                schedules.TABLE,
                SCHEDULE_COLUMNS,
                "${schedules.ID} = ?",
                arrayOf(id.toString()),
                null,
                null,
                null,
                "1",
            ).use { cursor -> if (cursor.moveToFirst()) cursor.toSchedule() else null }
        } catch (_: SQLiteException) {
            null
        }
    }

    suspend fun getCourses(): List<String> = withContext(Dispatchers.IO) {
        try {
            databaseHelper.ensureInitialized()
            val course = DatabaseContract.Schedules.COURSE
            databaseHelper.readableDatabase.query(
                true,
                DatabaseContract.Schedules.TABLE,
                arrayOf(course),
                null,
                null,
                null,
                null,
                "$course COLLATE NOCASE ASC",
                null,
            ).use { cursor ->
                buildList { while (cursor.moveToNext()) add(cursor.getString(0)) }
            }
        } catch (_: SQLiteException) {
            emptyList()
        }
    }

    private suspend fun querySchedules(
        selection: String? = null,
        args: Array<String>? = null,
    ): List<Schedule> = withContext(Dispatchers.IO) {
        try {
            databaseHelper.ensureInitialized()
            val schedules = DatabaseContract.Schedules
            databaseHelper.readableDatabase.query(
                schedules.TABLE,
                SCHEDULE_COLUMNS,
                selection,
                args,
                null,
                null,
                "${schedules.DATE} ASC, ${schedules.START_TIME} ASC",
            ).use { cursor ->
                buildList { while (cursor.moveToNext()) add(cursor.toSchedule()) }
            }
        } catch (_: SQLiteException) {
            emptyList()
        }
    }

    private fun android.database.Cursor.toSchedule(): Schedule {
        val schedules = DatabaseContract.Schedules
        return Schedule(
            id = getLong(getColumnIndexOrThrow(schedules.ID)),
            subject = getString(getColumnIndexOrThrow(schedules.SUBJECT)),
            course = getString(getColumnIndexOrThrow(schedules.COURSE)),
            lecturer = getString(getColumnIndexOrThrow(schedules.LECTURER)),
            date = getString(getColumnIndexOrThrow(schedules.DATE)),
            startTime = getString(getColumnIndexOrThrow(schedules.START_TIME)),
            endTime = getString(getColumnIndexOrThrow(schedules.END_TIME)),
            hall = getString(getColumnIndexOrThrow(schedules.HALL)),
            academicYear = getInt(getColumnIndexOrThrow(schedules.ACADEMIC_YEAR)),
            type = SessionType.valueOf(getString(getColumnIndexOrThrow(schedules.TYPE)).uppercase(Locale.ROOT)),
            status = ReservationStatus.valueOf(getString(getColumnIndexOrThrow(schedules.STATUS)).uppercase(Locale.ROOT)),
            description = getString(getColumnIndexOrThrow(schedules.DESCRIPTION)),
        )
    }

    private companion object {
        val SCHEDULE_COLUMNS = arrayOf(
            DatabaseContract.Schedules.ID,
            DatabaseContract.Schedules.SUBJECT,
            DatabaseContract.Schedules.COURSE,
            DatabaseContract.Schedules.LECTURER,
            DatabaseContract.Schedules.DATE,
            DatabaseContract.Schedules.START_TIME,
            DatabaseContract.Schedules.END_TIME,
            DatabaseContract.Schedules.HALL,
            DatabaseContract.Schedules.ACADEMIC_YEAR,
            DatabaseContract.Schedules.TYPE,
            DatabaseContract.Schedules.STATUS,
            DatabaseContract.Schedules.DESCRIPTION,
        )
    }
}
