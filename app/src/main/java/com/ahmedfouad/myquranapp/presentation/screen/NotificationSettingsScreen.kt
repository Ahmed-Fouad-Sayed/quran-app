package com.ahmedfouad.myquranapp.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ahmedfouad.myquranapp.data.repository.DailyReadingStats
import com.ahmedfouad.myquranapp.presentation.theme.IslamicColors
import com.ahmedfouad.myquranapp.service.DailyReminderService

/**
 * Dedicated settings screen for notification preferences
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen(
    dailyReminderService: DailyReminderService,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var notificationsEnabled by remember { mutableStateOf(dailyReminderService.areNotificationsEnabled()) }
    var notificationFrequency by remember { mutableStateOf(dailyReminderService.getNotificationFrequency()) }
    val dailyStats by remember { mutableStateOf(dailyReminderService.getDailyStats()) }
    val streak by remember { mutableStateOf(dailyReminderService.getReadingStreak()) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "إعدادات التذكيرات",
                        color = IslamicColors.ArabicTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "رجوع",
                            tint = IslamicColors.ArabicTextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = IslamicColors.HeaderBackground
                )
            )
        },
        containerColor = IslamicColors.BackgroundGradientEnd
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Daily Progress Summary
            DailyProgressSummaryCard(
                dailyStats = dailyStats,
                streak = streak
            )
            
            // Notification Settings
            NotificationPreferencesCard(
                notificationsEnabled = notificationsEnabled,
                notificationFrequency = notificationFrequency,
                onToggleNotifications = { enabled ->
                    notificationsEnabled = enabled
                    dailyReminderService.setNotificationsEnabled(enabled)
                },
                onFrequencyChange = { frequency ->
                    notificationFrequency = frequency
                    dailyReminderService.setNotificationFrequency(frequency)
                }
            )
            
            // How it Works
            HowItWorksCard()
        }
    }
}

@Composable
private fun DailyProgressSummaryCard(
    dailyStats: DailyReadingStats,
    streak: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (dailyStats.goalCompleted) {
                IslamicColors.SoftGreen
            } else {
                IslamicColors.CardBackground
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                if (dailyStats.goalCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = "Progress",
                tint = if (dailyStats.goalCompleted) IslamicColors.SuccessGreen else IslamicColors.IslamicGold,
                modifier = Modifier.size(48.dp)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = if (dailyStats.goalCompleted) {
                    "🎉 تم إنجاز الهدف اليومي!"
                } else {
                    "الهدف اليومي: ${dailyStats.versesReadToday}/${dailyStats.dailyGoal} آية"
                },
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = IslamicColors.ArabicTextPrimary,
                textAlign = TextAlign.Center
            )
            
            if (streak > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "سلسلة القراءة: $streak ${if (streak > 1) "أيام" else "يوم"} 🔥",
                    style = MaterialTheme.typography.bodyLarge,
                    color = IslamicColors.IslamicGreen,
                    textAlign = TextAlign.Center
                )
            }
            
            if (!dailyStats.goalCompleted) {
                Spacer(modifier = Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = dailyStats.progressPercentage / 100f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = IslamicColors.IslamicGold,
                    trackColor = IslamicColors.DividerColor.copy(alpha = 0.3f)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "باقي ${dailyStats.remainingVerses} ${if (dailyStats.remainingVerses > 1) "آيات" else "آية"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = IslamicColors.ArabicTextSecondary
                )
            }
        }
    }
}

@Composable
private fun NotificationPreferencesCard(
    notificationsEnabled: Boolean,
    notificationFrequency: Int,
    onToggleNotifications: (Boolean) -> Unit,
    onFrequencyChange: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.CardBackground
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "⚙️ إعدادات التذكيرات",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = IslamicColors.ArabicTextPrimary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Enable/Disable Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (notificationsEnabled) Icons.Default.Notifications else Icons.Default.NotificationsOff,
                        contentDescription = "التذكيرات",
                        tint = if (notificationsEnabled) IslamicColors.IslamicBlue else IslamicColors.ArabicTextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "تفعيل التذكيرات",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = IslamicColors.ArabicTextPrimary
                        )
                        Text(
                            text = if (notificationsEnabled) "مفعّلة" else "معطّلة",
                            style = MaterialTheme.typography.bodyMedium,
                            color = IslamicColors.ArabicTextSecondary
                        )
                    }
                }
                
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = onToggleNotifications,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = IslamicColors.IslamicGreen,
                        checkedTrackColor = IslamicColors.IslamicGreen.copy(alpha = 0.5f),
                        uncheckedThumbColor = IslamicColors.ArabicTextSecondary,
                        uncheckedTrackColor = IslamicColors.DividerColor
                    )
                )
            }
            
            if (notificationsEnabled) {
                Spacer(modifier = Modifier.height(20.dp))
                Divider(color = IslamicColors.DividerColor)
                Spacer(modifier = Modifier.height(20.dp))
                
                // Frequency Selection
                Text(
                    text = "تكرار التذكيرات",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = IslamicColors.ArabicTextPrimary
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                val frequencies = listOf(
                    1 to "كل ساعة",
                    2 to "كل ساعتين (موصى به)",
                    3 to "كل 3 ساعات",
                    4 to "كل 4 ساعات",
                    6 to "كل 6 ساعات"
                )
                
                frequencies.forEach { (hours, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = notificationFrequency == hours,
                            onClick = { onFrequencyChange(hours) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = IslamicColors.IslamicGreen,
                                unselectedColor = IslamicColors.ArabicTextSecondary
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IslamicColors.ArabicTextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HowItWorksCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.SoftGold
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "ℹ️ كيف تعمل التذكيرات؟",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = IslamicColors.ArabicTextPrimary
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            val howItWorks = listOf(
                "🎯 الهدف اليومي: 10 آيات كريمة",
                "⏰ التذكيرات من 6 صباحاً حتى 10 مساءً فقط",
                "🤝 تذكيرات ذكية حسب تقدمك في القراءة",
                "🔄 إعادة تعيين التقدم تلقائياً كل يوم",
                "🎉 تهنئة عند إنجاز الهدف اليومي",
                "📱 اضغط على التذكير لفتح التطبيق مباشرة"
            )
            
            howItWorks.forEach { item ->
                Text(
                    text = item,
                    style = MaterialTheme.typography.bodyMedium,
                    color = IslamicColors.ArabicTextPrimary,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}
