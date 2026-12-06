package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.preferences.UserPreferences
import com.example.data.repository.AppRepository
import com.example.notifications.ReminderScheduler

class FabulousApplication : Application() {
    val database: AppDatabase by lazy {
        Room.databaseBuilder(this, AppDatabase::class.java, "fabulous_life.db")
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()
    }
    val repository: AppRepository by lazy { AppRepository(database) }
    val preferences: UserPreferences by lazy { UserPreferences(this) }

    override fun onCreate() {
        super.onCreate()
        ReminderScheduler.createNotificationChannel(this)
    }
}
