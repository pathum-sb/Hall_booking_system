package com.example.hallbookingsystem.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DatabaseContract.DATABASE_NAME,
    null,
    DatabaseContract.DATABASE_VERSION,
) {
    private val initializationMutex = Mutex()
    @Volatile private var initialized = false

    suspend fun ensureInitialized() = withContext(Dispatchers.IO) {
        if (initialized) return@withContext
        initializationMutex.withLock {
            if (!initialized) {
                val database = writableDatabase
                SeedData.seed(database)
                initialized = true
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE ${DatabaseContract.Users.TABLE} (
                ${DatabaseContract.Users.ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${DatabaseContract.Users.USER_ID} TEXT NOT NULL UNIQUE,
                ${DatabaseContract.Users.NAME} TEXT NOT NULL,
                ${DatabaseContract.Users.PASSWORD_HASH} TEXT NOT NULL,
                ${DatabaseContract.Users.PASSWORD_SALT} TEXT NOT NULL,
                ${DatabaseContract.Users.ROLE} TEXT NOT NULL
                    CHECK (${DatabaseContract.Users.ROLE} IN ('STUDENT', 'LECTURER')),
                ${DatabaseContract.Users.CREATED_AT} TEXT NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE ${DatabaseContract.Schedules.TABLE} (
                ${DatabaseContract.Schedules.ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${DatabaseContract.Schedules.SUBJECT} TEXT NOT NULL,
                ${DatabaseContract.Schedules.COURSE} TEXT NOT NULL,
                ${DatabaseContract.Schedules.LECTURER} TEXT NOT NULL,
                ${DatabaseContract.Schedules.DATE} TEXT NOT NULL,
                ${DatabaseContract.Schedules.START_TIME} TEXT NOT NULL,
                ${DatabaseContract.Schedules.END_TIME} TEXT NOT NULL,
                ${DatabaseContract.Schedules.HALL} TEXT NOT NULL,
                ${DatabaseContract.Schedules.ACADEMIC_YEAR} INTEGER NOT NULL
                    CHECK (${DatabaseContract.Schedules.ACADEMIC_YEAR} BETWEEN 1 AND 4),
                ${DatabaseContract.Schedules.TYPE} TEXT NOT NULL
                    CHECK (${DatabaseContract.Schedules.TYPE} IN ('LECTURE', 'LAB')),
                ${DatabaseContract.Schedules.STATUS} TEXT NOT NULL DEFAULT 'CONFIRMED'
                    CHECK (${DatabaseContract.Schedules.STATUS} IN ('CONFIRMED', 'PENDING', 'CANCELLED')),
                ${DatabaseContract.Schedules.DESCRIPTION} TEXT
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX ${DatabaseContract.Schedules.DATE_COURSE_INDEX} " +
                "ON ${DatabaseContract.Schedules.TABLE}(${DatabaseContract.Schedules.DATE}, ${DatabaseContract.Schedules.COURSE})",
        )
        db.execSQL(
            "CREATE UNIQUE INDEX ${DatabaseContract.Schedules.UNIQUE_SCHEDULE_INDEX} " +
                "ON ${DatabaseContract.Schedules.TABLE}(" +
                "${DatabaseContract.Schedules.SUBJECT}, ${DatabaseContract.Schedules.COURSE}, " +
                "${DatabaseContract.Schedules.DATE}, ${DatabaseContract.Schedules.START_TIME}, " +
                "${DatabaseContract.Schedules.HALL})",
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
}
