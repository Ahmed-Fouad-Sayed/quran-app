package com.ahmedfouad.myquranapp.data.repository

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository to track daily verse reading progress for notifications
 * Tracks daily goal progress (10 verses per day) and notification preferences
 */
@Singleton
class DailyProgressRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences("daily_progress", Context.MODE_PRIVATE)
    }
    
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    /**
     * Get today's date in string format for storage
     */
    private fun getTodayString(): String {
        return dateFormat.format(Date())
    }
    
    /**
     * Get the number of verses read today
     */
    fun getVersesReadToday(): Int {
        val today = getTodayString()
        return prefs.getInt(KEY_VERSES_READ_PREFIX + today, 0)
    }
    
    /**
     * Add verses to today's count
     */
    fun addVersesReadToday(versesCount: Int) {
        val today = getTodayString()
        val currentCount = getVersesReadToday()
        val newCount = currentCount + versesCount
        
        prefs.edit()
            .putInt(KEY_VERSES_READ_PREFIX + today, newCount)
            .putLong(KEY_LAST_READING_TIME, System.currentTimeMillis())
            .apply()
    }
    
    /**
     * Mark verses as completed (called when user finishes reading verses)
     */
    fun markVersesCompleted(versesCount: Int) {
        addVersesReadToday(versesCount)
    }
    
    /**
     * Check if daily goal (10 verses) is completed
     */
    fun isDailyGoalCompleted(): Boolean {
        return getVersesReadToday() >= DAILY_GOAL_VERSES
    }
    
    /**
     * Get progress towards daily goal as percentage (0-100)
     */
    fun getDailyProgressPercentage(): Int {
        val versesRead = getVersesReadToday()
        return ((versesRead.toFloat() / DAILY_GOAL_VERSES) * 100).toInt().coerceAtMost(100)
    }
    
    /**
     * Get remaining verses to complete daily goal
     */
    fun getRemainingVersesToday(): Int {
        return (DAILY_GOAL_VERSES - getVersesReadToday()).coerceAtLeast(0)
    }
    
    /**
     * Get last reading time
     */
    fun getLastReadingTime(): Long {
        return prefs.getLong(KEY_LAST_READING_TIME, 0L)
    }
    
    /**
     * Check if notifications are enabled
     */
    fun areNotificationsEnabled(): Boolean {
        return prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true) // Default enabled
    }
    
    /**
     * Set notification preference
     */
    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit()
            .putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled)
            .apply()
    }
    
    /**
     * Get notification frequency in hours
     */
    fun getNotificationFrequencyHours(): Int {
        return prefs.getInt(KEY_NOTIFICATION_FREQUENCY_HOURS, NOTIFICATION_FREQUENCY_HOURS_DEFAULT)
    }
    
    /**
     * Set notification frequency in hours
     */
    fun setNotificationFrequencyHours(hours: Int) {
        prefs.edit()
            .putInt(KEY_NOTIFICATION_FREQUENCY_HOURS, hours)
            .apply()
    }
    
    /**
     * Get daily reading statistics
     */
    fun getDailyStats(): DailyReadingStats {
        val versesRead = getVersesReadToday()
        val progressPercentage = getDailyProgressPercentage()
        val remaining = getRemainingVersesToday()
        val goalCompleted = isDailyGoalCompleted()
        
        return DailyReadingStats(
            versesReadToday = versesRead,
            dailyGoal = DAILY_GOAL_VERSES,
            progressPercentage = progressPercentage,
            remainingVerses = remaining,
            goalCompleted = goalCompleted,
            lastReadingTime = getLastReadingTime()
        )
    }
    
    /**
     * Get reading streak (consecutive days with completed goals)
     */
    fun getReadingStreak(): Int {
        var streak = 0
        val calendar = Calendar.getInstance()
        
        // Start from yesterday and go backwards
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        
        for (i in 0 until MAX_STREAK_CALCULATION_DAYS) {
            val dateString = dateFormat.format(calendar.time)
            val versesRead = prefs.getInt(KEY_VERSES_READ_PREFIX + dateString, 0)
            
            if (versesRead >= DAILY_GOAL_VERSES) {
                streak++
                calendar.add(Calendar.DAY_OF_YEAR, -1) // Go to previous day
            } else {
                break // Streak broken
            }
        }
        
        return streak
    }
    
    /**
     * Clean up old progress data (keep only last 30 days)
     */
    fun cleanupOldData() {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -DATA_RETENTION_DAYS)
        val cutoffDate = calendar.time
        
        val editor = prefs.edit()
        val keysToRemove = mutableListOf<String>()
        
        // Find keys older than cutoff date
        prefs.all.keys.forEach { key ->
            if (key.startsWith(KEY_VERSES_READ_PREFIX)) {
                val dateString = key.removePrefix(KEY_VERSES_READ_PREFIX)
                try {
                    val date = dateFormat.parse(dateString)
                    if (date != null && date.before(cutoffDate)) {
                        keysToRemove.add(key)
                    }
                } catch (e: Exception) {
                    // Invalid date format, remove it
                    keysToRemove.add(key)
                }
            }
        }
        
        // Remove old keys
        keysToRemove.forEach { key ->
            editor.remove(key)
        }
        
        editor.apply()
    }
    
    /**
     * Reset today's progress (for testing purposes)
     */
    fun resetTodaysProgress() {
        val today = getTodayString()
        prefs.edit()
            .remove(KEY_VERSES_READ_PREFIX + today)
            .apply()
    }
    
    companion object {
        private const val KEY_VERSES_READ_PREFIX = "verses_read_"
        private const val KEY_LAST_READING_TIME = "last_reading_time"
        private const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
        private const val KEY_NOTIFICATION_FREQUENCY_HOURS = "notification_frequency_hours"
        
        const val DAILY_GOAL_VERSES = 10
        const val NOTIFICATION_FREQUENCY_HOURS_DEFAULT = 2
        const val MAX_STREAK_CALCULATION_DAYS = 365 // Calculate streak for up to 1 year
        const val DATA_RETENTION_DAYS = 30 // Keep data for 30 days
    }
}

/**
 * Data class representing daily reading statistics
 */
data class DailyReadingStats(
    val versesReadToday: Int,
    val dailyGoal: Int,
    val progressPercentage: Int,
    val remainingVerses: Int,
    val goalCompleted: Boolean,
    val lastReadingTime: Long
)
