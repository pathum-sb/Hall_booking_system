package com.example.hallbookingsystem.data.local

object DatabaseContract {
    const val DATABASE_NAME = "hall_reservation.db"
    const val DATABASE_VERSION = 2

    object Users {
        const val TABLE = "users"
        const val ID = "id"
        const val USER_ID = "user_id"
        const val NAME = "name"
        const val PASSWORD_HASH = "password_hash"
        const val PASSWORD_SALT = "password_salt"
        const val ROLE = "role"
        const val CREATED_AT = "created_at"
    }

    object Schedules {
        const val TABLE = "schedules"
        const val ID = "id"
        const val SUBJECT = "subject"
        const val COURSE = "course"
        const val LECTURER = "lecturer"
        const val DATE = "date"
        const val START_TIME = "start_time"
        const val END_TIME = "end_time"
        const val HALL = "hall"
        const val ACADEMIC_YEAR = "academic_year"
        const val TYPE = "type"
        const val STATUS = "status"
        const val DESCRIPTION = "description"
        const val BOOKED_BY_USER_ID = "booked_by_user_id"
        const val DATE_COURSE_INDEX = "idx_schedule_date_course"
        const val UNIQUE_SCHEDULE_INDEX = "idx_unique_active_schedule"
    }

    object Halls {
        const val TABLE = "halls"
        const val ID = "id"
        const val NAME = "name"
        const val BUILDING = "building"
        const val TYPE = "type"
        const val CAPACITY = "capacity"
        const val HAS_AC = "has_ac"
    }
}
