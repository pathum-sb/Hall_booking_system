package com.example.hallbookingsystem

import android.app.Application
import android.content.Context
import com.example.hallbookingsystem.data.local.DatabaseHelper
import com.example.hallbookingsystem.data.repository.AuthRepository
import com.example.hallbookingsystem.data.repository.ScheduleRepository
import com.example.hallbookingsystem.data.session.SessionManager

class HallReservationApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(applicationContext)
    }
}

class AppContainer(context: Context) {
    val databaseHelper = DatabaseHelper(context.applicationContext)
    val authRepository = AuthRepository(databaseHelper)
    val scheduleRepository = ScheduleRepository(databaseHelper)
    val sessionManager = SessionManager(context.applicationContext)
}
