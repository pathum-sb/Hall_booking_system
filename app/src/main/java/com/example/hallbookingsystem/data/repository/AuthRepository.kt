package com.example.hallbookingsystem.data.repository

import android.content.ContentValues
import android.database.sqlite.SQLiteException
import com.example.hallbookingsystem.data.local.DatabaseContract
import com.example.hallbookingsystem.data.local.DatabaseHelper
import com.example.hallbookingsystem.model.User
import com.example.hallbookingsystem.model.UserRole
import com.example.hallbookingsystem.util.DateTimeUtils
import com.example.hallbookingsystem.util.PasswordUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class AuthRepository(private val databaseHelper: DatabaseHelper) {
    suspend fun register(name: String, userId: String, password: String, role: UserRole): Result<User> =
        withContext(Dispatchers.IO) {
            try {
                databaseHelper.ensureInitialized()
                val normalizedId = normalizeUserId(userId)
                val normalizedName = name.trim()
                require(normalizedName.isNotEmpty()) { "Name cannot be empty." }
                require(normalizedId.isNotEmpty()) { "User ID cannot be empty." }
                if (isUserIdTakenInternal(normalizedId)) {
                    return@withContext Result.failure(IllegalArgumentException("That User ID is already registered."))
                }
                val passwordHash = PasswordUtils.createHash(password)
                val values = ContentValues().apply {
                    put(DatabaseContract.Users.USER_ID, normalizedId)
                    put(DatabaseContract.Users.NAME, normalizedName)
                    put(DatabaseContract.Users.PASSWORD_HASH, passwordHash.hash)
                    put(DatabaseContract.Users.PASSWORD_SALT, passwordHash.salt)
                    put(DatabaseContract.Users.ROLE, role.name)
                    put(DatabaseContract.Users.CREATED_AT, DateTimeUtils.todayIsoDate())
                }
                val id = writableDatabase().insertWithOnConflict(
                    DatabaseContract.Users.TABLE,
                    null,
                    values,
                    android.database.sqlite.SQLiteDatabase.CONFLICT_IGNORE,
                )
                if (id == -1L) {
                    Result.failure(IllegalArgumentException("That User ID is already registered."))
                } else {
                    Result.success(User(id, normalizedId, normalizedName, role, DateTimeUtils.todayIsoDate()))
                }
            } catch (exception: Exception) {
                Result.failure(if (exception is SQLiteException) DataLayerException("Unable to register right now.", exception) else exception)
            }
        }

    suspend fun login(userId: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            databaseHelper.ensureInitialized()
            val user = findByUserId(normalizeUserId(userId))
                ?: return@withContext Result.failure(IllegalArgumentException("Invalid user ID or password."))
            val credentials = findPasswordCredentials(user.id)
                ?: return@withContext Result.failure(IllegalArgumentException("Invalid user ID or password."))
            if (!PasswordUtils.verify(password, credentials.first, credentials.second)) {
                Result.failure(IllegalArgumentException("Invalid user ID or password."))
            } else {
                Result.success(user)
            }
        } catch (exception: Exception) {
            Result.failure(if (exception is SQLiteException) DataLayerException("Unable to sign in right now.", exception) else exception)
        }
    }

    suspend fun getUserById(id: Long): User? = withContext(Dispatchers.IO) {
        try {
            databaseHelper.ensureInitialized()
            val users = DatabaseContract.Users
            readableDatabase().query(
                users.TABLE,
                arrayOf(users.ID, users.USER_ID, users.NAME, users.ROLE, users.CREATED_AT),
                "${users.ID} = ?",
                arrayOf(id.toString()),
                null,
                null,
                null,
                "1",
            ).use { cursor -> if (cursor.moveToFirst()) cursor.toUser() else null }
        } catch (_: SQLiteException) {
            null
        }
    }

    suspend fun isUserIdTaken(userId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            databaseHelper.ensureInitialized()
            isUserIdTakenInternal(normalizeUserId(userId))
        } catch (_: SQLiteException) {
            false
        }
    }

    private fun findByUserId(normalizedId: String): User? {
        val users = DatabaseContract.Users
        return readableDatabase().query(
            users.TABLE,
            arrayOf(users.ID, users.USER_ID, users.NAME, users.ROLE, users.CREATED_AT),
            "${users.USER_ID} = ?",
            arrayOf(normalizedId),
            null,
            null,
            null,
            "1",
        ).use { cursor -> if (cursor.moveToFirst()) cursor.toUser() else null }
    }

    private fun findPasswordCredentials(id: Long): Pair<String, String>? {
        val users = DatabaseContract.Users
        return readableDatabase().query(
            users.TABLE,
            arrayOf(users.PASSWORD_HASH, users.PASSWORD_SALT),
            "${users.ID} = ?",
            arrayOf(id.toString()),
            null,
            null,
            null,
            "1",
        ).use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) to cursor.getString(1) else null
        }
    }

    private fun isUserIdTakenInternal(normalizedId: String): Boolean {
        val users = DatabaseContract.Users
        return readableDatabase().query(
            users.TABLE,
            arrayOf(users.ID),
            "${users.USER_ID} = ?",
            arrayOf(normalizedId),
            null,
            null,
            null,
            "1",
        ).use { it.moveToFirst() }
    }

    private fun android.database.Cursor.toUser(): User {
        val role = UserRole.valueOf(getString(getColumnIndexOrThrow(DatabaseContract.Users.ROLE)))
        return User(
            id = getLong(getColumnIndexOrThrow(DatabaseContract.Users.ID)),
            userId = getString(getColumnIndexOrThrow(DatabaseContract.Users.USER_ID)),
            name = getString(getColumnIndexOrThrow(DatabaseContract.Users.NAME)),
            role = role,
            createdAt = getString(getColumnIndexOrThrow(DatabaseContract.Users.CREATED_AT)),
        )
    }

    private fun readableDatabase() = databaseHelper.readableDatabase
    private fun writableDatabase() = databaseHelper.writableDatabase

    private fun normalizeUserId(userId: String): String = userId.trim().uppercase(Locale.ROOT)

    class DataLayerException(message: String, cause: Throwable) : Exception(message, cause)
}
