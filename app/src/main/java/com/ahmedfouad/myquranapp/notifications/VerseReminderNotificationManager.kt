package com.ahmedfouad.myquranapp.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ahmedfouad.myquranapp.R
import com.ahmedfouad.myquranapp.data.repository.DailyProgressRepository
import com.ahmedfouad.myquranapp.data.repository.DailyReadingStats
import com.ahmedfouad.myquranapp.presentation.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manager for handling verse reading reminder notifications
 * Displays beautiful Islamic-themed notifications to encourage daily reading
 */
@Singleton
class VerseReminderNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dailyProgressRepository: DailyProgressRepository
) {
    
    private val notificationManager: NotificationManagerCompat by lazy {
        NotificationManagerCompat.from(context)
    }
    
    init {
        createNotificationChannel()
    }
    
    /**
     * Create notification channel for verse reminders
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                setSound(null, null) // Disable sound for peaceful reminders
            }
            
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
    
    /**
     * Check if notifications are enabled and app has permission
     */
    fun canShowNotifications(): Boolean {
        // Check if notifications are enabled in our app preferences
        if (!dailyProgressRepository.areNotificationsEnabled()) {
            return false
        }
        
        // Check system permission
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            notificationManager.areNotificationsEnabled()
        }
    }
    
    /**
     * Show verse reading reminder notification
     */
    fun showVerseReminderNotification() {
        if (!canShowNotifications()) {
            return
        }
        
        val stats = dailyProgressRepository.getDailyStats()
        
        // Don't show notification if daily goal is already completed
        if (stats.goalCompleted) {
            return
        }
        
        val notification = createReminderNotification(stats)
        
        try {
            notificationManager.notify(NOTIFICATION_ID_REMINDER, notification)
        } catch (e: SecurityException) {
            // Permission was revoked, ignore
        }
    }
    
    /**
     * Show congratulations notification when daily goal is completed
     */
    fun showGoalCompletedNotification() {
        if (!canShowNotifications()) {
            return
        }
        
        val stats = dailyProgressRepository.getDailyStats()
        val streak = dailyProgressRepository.getReadingStreak()
        
        val notification = createGoalCompletedNotification(stats, streak)
        
        try {
            notificationManager.notify(NOTIFICATION_ID_GOAL_COMPLETED, notification)
        } catch (e: SecurityException) {
            // Permission was revoked, ignore
        }
    }
    
    /**
     * Create reminder notification based on current progress
     */
    private fun createReminderNotification(stats: DailyReadingStats): android.app.Notification {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val (title, content) = getReminderNotificationContent(stats)
        
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // You may want to create a custom icon
            .setContentTitle(title)
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()
    }
    
    /**
     * Create goal completed notification
     */
    private fun createGoalCompletedNotification(
        stats: DailyReadingStats, 
        streak: Int
    ): android.app.Notification {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val title = "🎉 أحسنت! تم إكمال الهدف اليومي"
        val content = if (streak > 0) {
            "بارك الله فيك! لقد أكملت ${stats.versesReadToday} آيات اليوم. سلسلة قراءة متتالية: ${streak + 1} أيام!"
        } else {
            "بارك الله فيك! لقد أكملت ${stats.versesReadToday} آيات اليوم. استمر في القراءة!"
        }
        
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()
    }
    
    /**
     * Get appropriate notification content based on progress
     */
    private fun getReminderNotificationContent(stats: DailyReadingStats): Pair<String, String> {
        val remaining = stats.remainingVerses
        val read = stats.versesReadToday
        
        return when {
            read == 0 -> {
                "📖 وقت قراءة القرآن الكريم" to 
                "ابدأ يومك بقراءة ${DailyProgressRepository.DAILY_GOAL_VERSES} آيات من القرآن الكريم. اضغط للمتابعة."
            }
            
            read < DailyProgressRepository.DAILY_GOAL_VERSES / 2 -> {
                "📚 واصل القراءة" to 
                "لقد قرأت $read آية اليوم. باقي $remaining آية لإكمال الهدف اليومي."
            }
            
            remaining <= 3 -> {
                "🎯 أوشكت على الإنجاز!" to 
                "ممتاز! باقي $remaining آيات فقط لإكمال هدفك اليومي. اضغط لإنهاء المهمة."
            }
            
            else -> {
                "📱 تذكير بالقراءة" to 
                "قرأت $read من أصل ${DailyProgressRepository.DAILY_GOAL_VERSES} آيات. باقي $remaining آيات لإكمال الهدف."
            }
        }
    }
    
    /**
     * Cancel all notifications
     */
    fun cancelAllNotifications() {
        notificationManager.cancelAll()
    }
    
    /**
     * Cancel specific notification
     */
    fun cancelReminderNotification() {
        notificationManager.cancel(NOTIFICATION_ID_REMINDER)
    }
    
    companion object {
        private const val CHANNEL_ID = "verse_reminder_channel"
        private const val CHANNEL_NAME = "تذكير بقراءة القرآن"
        private const val CHANNEL_DESCRIPTION = "تذكيرات لقراءة الآيات القرآنية يومياً"
        
        private const val NOTIFICATION_ID_REMINDER = 1001
        private const val NOTIFICATION_ID_GOAL_COMPLETED = 1002
    }
}
