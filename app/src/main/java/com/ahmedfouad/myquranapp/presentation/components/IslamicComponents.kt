package com.ahmedfouad.myquranapp.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmedfouad.myquranapp.domain.model.TafsirWithSource
import com.ahmedfouad.myquranapp.domain.model.Verse
import com.ahmedfouad.myquranapp.presentation.theme.*

/**
 * Islamic-inspired card component with golden accents and geometric patterns
 */
@Composable
fun IslamicCard(
    modifier: Modifier = Modifier,
    elevation: Int = 4,
    content: @Composable () -> Unit
) {
    // Cache expensive gradient calculations
    val borderBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                IslamicGold.copy(alpha = 0.3f),
                DeepTealGreen.copy(alpha = 0.1f)
            )
        )
    }
    
    // Use lighter elevation for better performance
    val optimizedElevation = minOf(elevation, 6)
    
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = optimizedElevation.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            brush = borderBrush
        )
    ) {
        content()
    }
}

/**
 * Verse card component displaying Arabic text with Islamic styling
 */
@Composable
fun VerseCard(
    verse: Verse,
    onBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isBookmarked by remember { mutableStateOf(false) }
    
    IslamicCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Verse Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Surah ${verse.surahNumber}, Verse ${verse.verseNumber}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Medium,
                        color = DeepTealGreen
                    )
                )
                
                IconButton(
                    onClick = {
                        isBookmarked = !isBookmarked
                        onBookmark()
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Outlined.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark Verse",
                        tint = if (isBookmarked) IslamicGold else MediumText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            // Divider with Islamic pattern
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                IslamicGold.copy(alpha = 0.1f),
                                IslamicGold,
                                IslamicGold.copy(alpha = 0.1f)
                            )
                        ),
                        shape = RoundedCornerShape(1.dp)
                    )
            )
            
            // Arabic Text
            Text(
                text = verse.arabicText,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = ArabicFontFamily,
                    fontSize = 20.sp,
                    textDirection = TextDirection.Rtl,
                    textAlign = TextAlign.End,
                    lineHeight = 40.sp
                ),
                color = DarkText,
                modifier = Modifier.fillMaxWidth()
            )
            
            // Translation if available
            if (verse.hasTranslation) {
                Text(
                    text = verse.translationText ?: "",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = 22.sp
                    ),
                    color = MediumText,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Tafsir card component with collapsible headers and Islamic styling
 */
@Composable
fun TafsirCard(
    tafsirWithSource: TafsirWithSource,
    onBookmark: () -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false
) {
    var isBookmarked by remember { mutableStateOf(false) }
    var isExpanded by remember { mutableStateOf(initiallyExpanded) }
    
    IslamicCard(
        modifier = modifier.fillMaxWidth(),
        elevation = 2
    ) {
        Column {
            // Collapsible Header
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                color = IslamicTeal.copy(alpha = 0.05f),
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isExpanded) 0.dp else 16.dp,
                    bottomEnd = if (isExpanded) 0.dp else 16.dp
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Expand/Collapse Icon
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = IslamicTeal,
                        modifier = Modifier.size(24.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    // Tafsir Source Info
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = tafsirWithSource.sourceName,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = DeepTealGreen
                            )
                        )
                        
                        if (tafsirWithSource.sourceAuthor != null) {
                            Text(
                                text = "by ${tafsirWithSource.sourceAuthor}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MediumText
                            )
                        }
                    }
                    
                    // Bookmark Button
                    IconButton(
                        onClick = {
                            isBookmarked = !isBookmarked
                            onBookmark()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Outlined.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark Tafsir",
                            tint = if (isBookmarked) IslamicGold else MediumText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    
                    // Status Indicator
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isExpanded) IslamicTeal.copy(alpha = 0.2f)
                               else MediumText.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = if (isExpanded) "Open" else "Closed",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isExpanded) IslamicTeal else MediumText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            
            // Collapsible Content
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    // Decorative Divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        IslamicGold.copy(alpha = 0.1f),
                                        IslamicGold,
                                        IslamicGold.copy(alpha = 0.1f)
                                    )
                                )
                            )
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Tafsir Content
                    Text(
                        text = tafsirWithSource.tafsir.text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            lineHeight = 22.sp,
                            textDirection = if (tafsirWithSource.language.code == "ar") TextDirection.Rtl else TextDirection.Ltr
                        ),
                        color = DarkText,
                        textAlign = if (tafsirWithSource.language.code == "ar") TextAlign.End else TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/**
 * Islamic-inspired button with golden gradient
 */
@Composable
fun IslamicButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp)),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = IslamicGold,
            contentColor = DarkText,
            disabledContainerColor = MediumText.copy(alpha = 0.3f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 2.dp
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

/**
 * Geometric Islamic pattern separator
 */
@Composable
fun IslamicDivider(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(3.dp)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        SecondaryBackground,
                        IslamicGold.copy(alpha = 0.6f),
                        DeepTealGreen.copy(alpha = 0.3f),
                        IslamicGold.copy(alpha = 0.6f),
                        SecondaryBackground
                    )
                ),
                shape = RoundedCornerShape(1.5.dp)
            )
    )
}

/**
 * Islamic-styled toggle component for switching between Tafsir full text and summary
 */
@Composable
fun TafsirSummaryToggle(
    showSummary: Boolean,
    onToggle: (Boolean) -> Unit,
    hasSummary: Boolean,
    modifier: Modifier = Modifier
) {
    // Don't show toggle if there's no summary available
    if (!hasSummary) return
    
    // Enhanced Islamic design with better integration
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = IslamicTeal.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, IslamicGold.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Full Text Option
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onToggle(false) },
                shape = RoundedCornerShape(12.dp),
                color = if (!showSummary) IslamicGold.copy(alpha = 0.2f) else Color.Transparent
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.TextSnippet,
                        contentDescription = "Full Text",
                        tint = if (!showSummary) IslamicGold else IslamicTeal.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "تفصيل",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (!showSummary) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (!showSummary) IslamicGold else IslamicTeal.copy(alpha = 0.7f)
                    )
                }
            }
            
            // Divider
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(24.dp)
                    .background(IslamicGold.copy(alpha = 0.3f))
            )
            Spacer(modifier = Modifier.width(8.dp))
            
            // Summary Option
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onToggle(true) },
                shape = RoundedCornerShape(12.dp),
                color = if (showSummary) IslamicGold.copy(alpha = 0.2f) else Color.Transparent
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Summarize,
                        contentDescription = "Summary",
                        tint = if (showSummary) IslamicGold else IslamicTeal.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ملخص",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (showSummary) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (showSummary) IslamicGold else IslamicTeal.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}
