package com.ahmedfouad.myquranapp.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmedfouad.myquranapp.data.repository.DailyReadingStats
import com.ahmedfouad.myquranapp.presentation.theme.IslamicColors

/**
 * Compact progress bar showing daily reading progress - subtle and non-intrusive
 */
@Composable
fun DailyProgressCard(
    dailyStats: DailyReadingStats,
    streak: Int,
    notificationsEnabled: Boolean,
    onToggleNotifications: (Boolean) -> Unit,
    onShowSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp), // Much more compact
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (dailyStats.goalCompleted) {
                IslamicColors.SoftGreen.copy(alpha = 0.3f)
            } else {
                IslamicColors.SoftOffWhite
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp) // Subtle elevation
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Compact status icon
            Icon(
                if (dailyStats.goalCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = "حالة الهدف",
                tint = if (dailyStats.goalCompleted) IslamicColors.SuccessGreen else IslamicColors.IslamicGold,
                modifier = Modifier.size(20.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Compact progress info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${dailyStats.versesReadToday}/${dailyStats.dailyGoal} آية",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = IslamicColors.ArabicTextPrimary
                )
                
                // Compact progress bar
                val animatedProgress by animateFloatAsState(
                    targetValue = dailyStats.progressPercentage / 100f,
                    animationSpec = tween(durationMillis = 800),
                    label = "progress_animation"
                )
                
                LinearProgressIndicator(
                    progress = animatedProgress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    color = if (dailyStats.goalCompleted) IslamicColors.SuccessGreen else IslamicColors.IslamicGold,
                    trackColor = IslamicColors.DividerColor.copy(alpha = 0.3f)
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Compact streak info or percentage
            Column(
                horizontalAlignment = Alignment.End
            ) {
                if (streak > 0) {
                    Text(
                        text = "${streak}🔥",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = IslamicColors.IslamicGreen
                    )
                } else {
                    Text(
                        text = "${dailyStats.progressPercentage}%",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = IslamicColors.IslamicGreen
                    )
                }
            }
        }
    }
}

/**
 * Get motivational message based on progress
 */
private fun getMotivationalMessage(versesRead: Int, remaining: Int): String {
    return when {
        versesRead == 0 -> "ابدأ رحلتك اليوم مع القرآن الكريم 📖"
        remaining <= 2 -> "أوشكت على الإنجاز! $remaining آيات فقط 🎯"
        remaining <= 5 -> "ممتاز! باقي القليل لإنجاز هدفك 👍"
        versesRead >= 5 -> "بارك الله فيك! واصل القراءة 🌟"
        else -> "كل آية بركة وأجر 💫"
    }
}
