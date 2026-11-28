package com.example.hallbookingsystem.data.repository

import android.content.ContentValues
import android.database.sqlite.SQLiteException
import com.example.hallbookingsystem.data.local.DatabaseContract
import com.example.hallbookingsystem.data.local.DatabaseHelper
import com.example.hallbookingsystem.model.ReservationStatus
import com.example.hallbookingsystem.model.DateAvailability
import com.example.hallbookingsystem.model.Hall
import com.example.hallbookingsystem.model.Schedule
import com.example.hallbookingsystem.model.SessionType
import com.example.hallbookingsystem.model.UserRole
import com.example.hallbookingsystem.util.DateTimeUtils
import com.example.hallbookingsystem.util.doTimeRangesOverlap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.time.YearMonth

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

    suspend fun getAllHalls(): List<Hall> = withContext(Dispatchers.IO) {
        databaseHelper.ensureInitialized()
        val halls = DatabaseContract.Halls
        databaseHelper.readableDatabase.query(halls.TABLE, HALL_COLUMNS, null, null, null, null, "${halls.NAME} COLLATE NOCASE ASC")
            .use { cursor -> buildList { while (cursor.moveToNext()) add(cursor.toHall()) } }
    }

    suspend fun getHallById(hallId: Long): Hall? = withContext(Dispatchers.IO) {
        databaseHelper.ensureInitialized()
        val halls = DatabaseContract.Halls
        databaseHelper.readableDatabase.query(halls.TABLE, HALL_COLUMNS, "${halls.ID} = ?", arrayOf(hallId.toString()), null, null, null, "1")
            .use { cursor -> if (cursor.moveToFirst()) cursor.toHall() else null }
    }

    suspend fun getActiveSchedulesForHallAndDate(hallName: String, date: String): List<Schedule> =
        querySchedules(
            selection = "${DatabaseContract.Schedules.HALL} = ? AND ${DatabaseContract.Schedules.DATE} = ? AND ${DatabaseContract.Schedules.STATUS} != ?",
            args = arrayOf(hallName, date, ReservationStatus.CANCELLED.name),
        )

    suspend fun getHallMonthAvailability(hallName: String, yearMonth: String): Map<String, DateAvailability> = withContext(Dispatchers.IO) {
        val month = YearMonth.parse(yearMonth)
        buildMap {
            for (day in 1..month.lengthOfMonth()) {
                val date = DateTimeUtils.formatDate(month.atDay(day))
                val bookings = getActiveSchedulesForHallAndDate(hallName, date)
                val bookedCount = DateTimeUtils.STANDARD_TIME_SLOTS.count { (start, end) ->
                    bookings.any { doTimeRangesOverlap(start, end, it.startTime, it.endTime) }
                }
                put(date, when (bookedCount) {
                    0 -> DateAvailability.AVAILABLE
                    DateTimeUtils.STANDARD_TIME_SLOTS.size -> DateAvailability.FULLY_BOOKED
                    else -> DateAvailability.PARTIALLY_BOOKED
                })
            }
        }
    }

    suspend fun searchAvailableHalls(date: String, startTime: String, endTime: String): List<Hall> = withContext(Dispatchers.IO) {
        val all = getAllHalls()
        all.filter { hall -> getActiveSchedulesForHallAndDate(hall.name, date).none { booking ->
            doTimeRangesOverlap(startTime, endTime, booking.startTime, booking.endTime)
        } }
    }

    suspend fun createBooking(
        hallName: String, subject: String, course: String, lecturerName: String, bookedByUserId: Long,
        date: String, startTime: String, endTime: String, academicYear: Int, type: SessionType, description: String?,
    ): Result<Schedule> = withContext(Dispatchers.IO) {
        databaseHelper.ensureInitialized()
        val db = databaseHelper.writableDatabase
        db.beginTransaction()
        try {
            val user = DatabaseContract.Users
            val isLecturer = db.query(user.TABLE, arrayOf(user.ID), "${user.ID} = ? AND ${user.ROLE} = ?", arrayOf(bookedByUserId.toString(), UserRole.LECTURER.name), null, null, null, "1")
                .use { it.moveToFirst() }
            check(isLecturer) { "Only lecturers can create hall bookings." }
            val schedule = DatabaseContract.Schedules
            val active = db.query(schedule.TABLE, arrayOf(schedule.ID, schedule.START_TIME, schedule.END_TIME),
                "${schedule.HALL} = ? AND ${schedule.DATE} = ? AND ${schedule.STATUS} != ?",
                arrayOf(hallName, date, ReservationStatus.CANCELLED.name), null, null, null)
            val conflict = active.use { cursor ->
                var overlaps = false
                while (cursor.moveToNext()) {
                    if (doTimeRangesOverlap(startTime, endTime, cursor.getString(1), cursor.getString(2))) { overlaps = true; break }
                }
                overlaps
            }
            check(!conflict) { "This hall is already booked during the selected time." }
            val values = ContentValues().apply {
                put(schedule.SUBJECT, subject.trim()); put(schedule.COURSE, course.trim()); put(schedule.LECTURER, lecturerName)
                put(schedule.DATE, date); put(schedule.START_TIME, startTime); put(schedule.END_TIME, endTime); put(schedule.HALL, hallName)
                put(schedule.ACADEMIC_YEAR, academicYear); put(schedule.TYPE, type.name); put(schedule.STATUS, ReservationStatus.CONFIRMED.name)
                put(schedule.DESCRIPTION, description); put(schedule.BOOKED_BY_USER_ID, bookedByUserId)
            }
            val id = db.insertOrThrow(schedule.TABLE, null, values)
            db.setTransactionSuccessful()
            Result.success(Schedule(id, subject.trim(), course.trim(), lecturerName, date, startTime, endTime, hallName, academicYear, type, ReservationStatus.CONFIRMED, description, bookedByUserId))
        } catch (exception: Exception) {
            Result.failure(if (exception is SQLiteException) IllegalStateException("Unable to create this booking right now.", exception) else exception)
        } finally { db.endTransaction() }
    }

    suspend fun cancelBooking(scheduleId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            databaseHelper.ensureInitialized()
            val schedules = DatabaseContract.Schedules
            val users = DatabaseContract.Users
            val values = ContentValues().apply { put(schedules.STATUS, ReservationStatus.CANCELLED.name) }
            val updated = databaseHelper.writableDatabase.update(
                schedules.TABLE, values,
                "${schedules.ID} = ? AND ${schedules.STATUS} != ? AND ${schedules.BOOKED_BY_USER_ID} IN (SELECT ${users.ID} FROM ${users.TABLE} WHERE ${users.ROLE} = ?)",
                arrayOf(scheduleId.toString(), ReservationStatus.CANCELLED.name, UserRole.LECTURER.name),
            )
            if (updated == 1) Result.success(Unit) else Result.failure(IllegalArgumentException("Booking was not found or was not created by a lecturer."))
        } catch (exception: Exception) { Result.failure(exception) }
    }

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
            bookedByUserId = getLong(getColumnIndexOrThrow(schedules.BOOKED_BY_USER_ID)).let { if (isNull(getColumnIndexOrThrow(schedules.BOOKED_BY_USER_ID))) null else it },
        )
    }

    private fun android.database.Cursor.toHall(): Hall {
        val halls = DatabaseContract.Halls
        return Hall(
            id = getLong(getColumnIndexOrThrow(halls.ID)), name = getString(getColumnIndexOrThrow(halls.NAME)),
            building = getString(getColumnIndexOrThrow(halls.BUILDING)),
            type = SessionType.valueOf(getString(getColumnIndexOrThrow(halls.TYPE)).uppercase(Locale.ROOT)),
            capacity = getInt(getColumnIndexOrThrow(halls.CAPACITY)), hasAc = getInt(getColumnIndexOrThrow(halls.HAS_AC)) == 1,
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
            DatabaseContract.Schedules.BOOKED_BY_USER_ID,
        )
        val HALL_COLUMNS = arrayOf(DatabaseContract.Halls.ID, DatabaseContract.Halls.NAME, DatabaseContract.Halls.BUILDING, DatabaseContract.Halls.TYPE, DatabaseContract.Halls.CAPACITY, DatabaseContract.Halls.HAS_AC)
    }
}
