package com.example.hallbookingsystem

import android.app.Application
import android.content.Context

class HallReservationApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(applicationContext)
    }
}

class AppContainer(context: Context) {
    @Suppress("unused")
    val applicationContext: Context = context.applicationContext
}
