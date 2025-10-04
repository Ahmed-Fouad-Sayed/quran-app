package com.ahmedfouad.myquranapp.service

import android.content.Context
import com.ahmedfouad.myquranapp.data.repository.DailyProgressRepository
import com.ahmedfouad.myquranapp.notifications.VerseReminderNotificationManager
import com.ahmedfouad.myquranapp.work.VerseReminderWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Service to manage daily verse reading reminders and progress tracking
 * Coordinates between progress tracking, notifications, and background work
 */
@Singleton
class DailyReminderService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dailyProgressRepository: DailyProgressRepository,
    private val notificationManager: VerseReminderNotificationManager
) {
    
    /**
     * Initialize the daily reminder system
     * Should be called when the app starts
     */
    fun initialize() {
        // Schedule periodic notifications if enabled
        if (dailyProgressRepository.areNotificationsEnabled()) {
            startPeriodicReminders()
        }
        
        // Clean up old data on startup
        dailyProgressRepository.cleanupOldData()
    }
    
    /**
     * Start periodic reminder notifications
     */
    fun startPeriodicReminders() {
        val frequencyHours = dailyProgressRepository.getNotificationFrequencyHours()
        VerseReminderWorker.schedulePeriodicReminders(context, frequencyHours)
    }
    
    /**
     * Stop periodic reminder notifications
     */
    fun stopPeriodicReminders() {
        VerseReminderWorker.cancelPeriodicReminders(context)
        notificationManager.cancelAllNotifications()
    }
    
    /**
     * Toggle notification settings
     */
    fun setNotificationsEnabled(enabled: Boolean) {
        dailyProgressRepository.setNotificationsEnabled(enabled)
        
        if (enabled) {
            startPeriodicReminders()
        } else {
            stopPeriodicReminders()
        }
    }
    
    /**
     * Update notification frequency
     */
    fun setNotificationFrequency(hours: Int) {
        dailyProgressRepository.setNotificationFrequencyHours(hours)
        
        // Restart with new frequency if notifications are enabled
        if (dailyProgressRepository.areNotificationsEnabled()) {
            stopPeriodicReminders()
            startPeriodicReminders()
        }
    }
    
    /**
     * Record that user has read verses
     * This should be called when user completes reading verses
     */
    fun recordVersesRead(versesCount: Int) {
        val wasGoalCompleted = dailyProgressRepository.isDailyGoalCompleted()
        
        // Add verses to daily count
        dailyProgressRepository.markVersesCompleted(versesCount)
        
        // Check if goal was just completed
        val isGoalNowCompleted = dailyProgressRepository.isDailyGoalCompleted()
        
        if (!wasGoalCompleted && isGoalNowCompleted) {
            // Goal just completed, show congratulations
            notificationManager.showGoalCompletedNotification()
        }
    }
    
    /**
     * Get current daily progress statistics
     */
    fun getDailyStats() = dailyProgressRepository.getDailyStats()
    
    /**
     * Get reading streak
     */
    fun getReadingStreak() = dailyProgressRepository.getReadingStreak()
    
    /**
     * Check if notifications are currently enabled
     */
    fun areNotificationsEnabled() = dailyProgressRepository.areNotificationsEnabled()
    
    /**
     * Get current notification frequency in hours
     */
    fun getNotificationFrequency() = dailyProgressRepository.getNotificationFrequencyHours()
    
    /**
     * Force show a reminder notification (for testing)
     */
    fun showReminderNow() {
        notificationManager.showVerseReminderNotification()
    }
    
    /**
     * Reset today's progress (for testing)
     */
    fun resetTodaysProgress() {
        dailyProgressRepository.resetTodaysProgress()
    }
    
    /**
     * Check if reminder work is currently scheduled
     */
    fun isReminderScheduled(): Boolean {
        return VerseReminderWorker.isReminderWorkScheduled(context)
    }
}
