package com.ahmedfouad.myquranapp.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.ahmedfouad.myquranapp.data.repository.DailyProgressRepository
import com.ahmedfouad.myquranapp.notifications.VerseReminderNotificationManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/**
 * WorkManager worker for handling verse reading reminder notifications
 * Runs every 2 hours during the day to remind users to read verses
 */
@HiltWorker
class VerseReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val dailyProgressRepository: DailyProgressRepository,
    private val notificationManager: VerseReminderNotificationManager
) : CoroutineWorker(context, workerParams) {
    
    override suspend fun doWork(): Result {
        return try {
            // Check if notifications are enabled
            if (!dailyProgressRepository.areNotificationsEnabled()) {
                return Result.success()
            }
            
            // Check if it's an appropriate time for notifications (6 AM to 10 PM)
            val currentHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
            if (currentHour < NOTIFICATION_START_HOUR || currentHour >= NOTIFICATION_END_HOUR) {
                return Result.success()
            }
            
            // Clean up old data periodically
            dailyProgressRepository.cleanupOldData()
            
            // Get current progress
            val stats = dailyProgressRepository.getDailyStats()
            
            // Show reminder notification if goal is not completed
            if (!stats.goalCompleted) {
                // Check if enough time has passed since last reading
                val lastReadingTime = stats.lastReadingTime
                val currentTime = System.currentTimeMillis()
                val timeSinceLastReading = currentTime - lastReadingTime
                val hoursSinceLastReading = TimeUnit.MILLISECONDS.toHours(timeSinceLastReading)
                
                // Only show notification if user hasn't read in the last hour
                // This prevents spam when user is actively reading
                if (lastReadingTime == 0L || hoursSinceLastReading >= 1) {
                    notificationManager.showVerseReminderNotification()
                }
            }
            
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
    
    companion object {
        const val WORK_NAME = "verse_reminder_work"
        private const val NOTIFICATION_START_HOUR = 6 // 6 AM
        private const val NOTIFICATION_END_HOUR = 22 // 10 PM
        
        /**
         * Schedule periodic reminder notifications
         */
        fun schedulePeriodicReminders(context: Context, intervalHours: Int = 2) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .setRequiresBatteryNotLow(false)
                .setRequiresDeviceIdle(false)
                .build()
            
            val reminderWork = PeriodicWorkRequestBuilder<VerseReminderWorker>(
                intervalHours.toLong(),
                TimeUnit.HOURS,
                15, // 15 minute flex interval
                TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.LINEAR,
                    15000L, // 15 seconds minimum backoff
                    TimeUnit.MILLISECONDS
                )
                .addTag(WORK_NAME)
                .build()
            
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    reminderWork
                )
        }
        
        /**
         * Cancel scheduled reminder notifications
         */
        fun cancelPeriodicReminders(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
        
        /**
         * Check if reminder work is scheduled
         */
        fun isReminderWorkScheduled(context: Context): Boolean {
            val workInfos = WorkManager.getInstance(context)
                .getWorkInfosForUniqueWork(WORK_NAME)
                .get()
            
            return workInfos.any { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING }
        }
    }
}
