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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ahmedfouad.myquranapp.data.repository.DailyReadingStats
import com.ahmedfouad.myquranapp.presentation.theme.IslamicColors

/**
 * Very compact and subtle progress bar that doesn't dominate the screen
 * Just shows essential progress info in minimal space
 */
@Composable
fun CompactProgressBar(
    dailyStats: DailyReadingStats,
    streak: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp), // Even more compact
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (dailyStats.goalCompleted) {
                IslamicColors.SoftGreen.copy(alpha = 0.2f)
            } else {
                IslamicColors.SoftOffWhite.copy(alpha = 0.8f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp) // Very subtle
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Minimal status icon
            Icon(
                if (dailyStats.goalCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (dailyStats.goalCompleted) IslamicColors.SuccessGreen else IslamicColors.IslamicGold.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp)
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // Progress info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${dailyStats.versesReadToday}/${dailyStats.dailyGoal} آية يومية",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Normal
                    ),
                    color = IslamicColors.ArabicTextSecondary
                )
                
                // Very subtle progress bar
                val animatedProgress by animateFloatAsState(
                    targetValue = dailyStats.progressPercentage / 100f,
                    animationSpec = tween(durationMillis = 600),
                    label = "progress_animation"
                )
                
                LinearProgressIndicator(
                    progress = animatedProgress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = if (dailyStats.goalCompleted) {
                        IslamicColors.SuccessGreen.copy(alpha = 0.8f)
                    } else {
                        IslamicColors.IslamicGold.copy(alpha = 0.6f)
                    },
                    trackColor = IslamicColors.DividerColor.copy(alpha = 0.2f)
                )
            }
            
            // Minimal streak or percentage
            if (streak > 0) {
                Text(
                    text = "${streak}🔥",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = IslamicColors.IslamicGreen.copy(alpha = 0.8f)
                )
            } else if (!dailyStats.goalCompleted) {
                Text(
                    text = "${dailyStats.progressPercentage}%",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Normal
                    ),
                    color = IslamicColors.ArabicTextSecondary
                )
            }
        }
    }
}
