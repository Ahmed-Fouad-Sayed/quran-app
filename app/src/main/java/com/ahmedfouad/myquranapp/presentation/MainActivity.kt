package com.ahmedfouad.myquranapp.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.ahmedfouad.myquranapp.presentation.theme.MyQuranAppTheme
import com.ahmedfouad.myquranapp.presentation.screens.DailyReadingScreen
import com.ahmedfouad.myquranapp.presentation.screen.SimpleReadingScreen
import com.ahmedfouad.myquranapp.presentation.screen.IslamicVerseReaderScreen
import com.ahmedfouad.myquranapp.service.DailyReminderService
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Main activity for the Quran app
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var dailyReminderService: DailyReminderService
    
    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permission granted, initialize notifications
            dailyReminderService.startPeriodicReminders()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Request notification permission on Android 13+
        requestNotificationPermissionIfNeeded()
        
        setContent {
            MyQuranAppTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Main app content - Islamic themed verse reader with user-controlled progress
                    IslamicVerseReaderScreen()
                }
            }
        }
    }
    
    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // Permission already granted
                    dailyReminderService.startPeriodicReminders()
                }
                else -> {
                    // Request permission
                    requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            // Pre-Android 13, no runtime permission needed
            dailyReminderService.startPeriodicReminders()
        }
    }
}
