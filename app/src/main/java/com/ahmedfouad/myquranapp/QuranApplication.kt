package com.ahmedfouad.myquranapp

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.ahmedfouad.myquranapp.service.DailyReminderService
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Application class for the Quran app
 * Configured with Hilt for dependency injection
 */
@HiltAndroidApp
class QuranApplication : Application(), Configuration.Provider {
    
    @Inject
    lateinit var workerFactory: HiltWorkerFactory
    
    @Inject
    lateinit var dailyReminderService: DailyReminderService
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize daily reminder service for verse notifications
        dailyReminderService.initialize()
    }
    
    override fun getWorkManagerConfiguration(): Configuration =
        Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
