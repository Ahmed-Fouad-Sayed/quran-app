package com.ahmedfouad.myquranapp.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmedfouad.myquranapp.presentation.theme.IslamicColors
import com.ahmedfouad.myquranapp.presentation.components.TafsirSummaryToggle
import com.ahmedfouad.myquranapp.domain.usecase.VerseWithTafsir

@Composable
fun IslamicVerseCard(
    verseWithTafsir: VerseWithTafsir,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.VerseBackground
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Decorative top border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                IslamicColors.IslamicGold.copy(alpha = 0.3f),
                                IslamicColors.IslamicGold,
                                IslamicColors.IslamicGold.copy(alpha = 0.3f)
                            )
                        ),
                        shape = RoundedCornerShape(2.dp)
                    )
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Verse reference with Islamic decoration
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = IslamicColors.IslamicGold.copy(alpha = 0.1f)
            ) {
                Text(
                    text = "﴿ ${verseWithTafsir.verse.reference} ﴾",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = IslamicColors.IslamicGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Arabic text - main verse
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = IslamicColors.CardBackground
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top decorative line
                    Divider(
                        modifier = Modifier.fillMaxWidth(0.6f),
                        thickness = 2.dp,
                        color = IslamicColors.IslamicGold.copy(alpha = 0.4f)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = verseWithTafsir.verse.arabicText,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 28.sp,
                            lineHeight = 48.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = IslamicColors.ArabicTextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Bottom decorative line
                    Divider(
                        modifier = Modifier.fillMaxWidth(0.6f),
                        thickness = 2.dp,
                        color = IslamicColors.IslamicGold.copy(alpha = 0.4f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Decorative bottom border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                IslamicColors.IslamicGold.copy(alpha = 0.3f),
                                IslamicColors.IslamicGold,
                                IslamicColors.IslamicGold.copy(alpha = 0.3f)
                            )
                        ),
                        shape = RoundedCornerShape(2.dp)
                    )
            )
        }
    }
}

@Composable
fun IslamicTafsirSection(
    tafsirs: List<com.ahmedfouad.myquranapp.data.repository.SimpleTafsir>,
    verseReference: String,
    modifier: Modifier = Modifier
) {
    if (tafsirs.isEmpty()) return
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.TafsirBackground
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Tafsir header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.MenuBook,
                    contentDescription = "التفسير",
                    tint = IslamicColors.IslamicGreen,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "تفسير الآية الكريمة",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = IslamicColors.ArabicTextPrimary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    Icons.Default.MenuBook,
                    contentDescription = "التفسير",
                    tint = IslamicColors.IslamicGreen,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Tafsir count indicator
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = IslamicColors.SoftGreen
            ) {
                Text(
                    text = "عدد التفاسير المتاحة: ${tafsirs.size}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = IslamicColors.DarkGreen,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Group Tafsir by Book and create separate sections
            val tafsirsByBook = tafsirs.groupBy { it.bookTitle }
            
            tafsirsByBook.entries.forEachIndexed { bookIndex, (bookTitle, bookTafsirs) ->
                IslamicTafsirBookSection(
                    bookTitle = bookTitle,
                    author = bookTafsirs.first().author,
                    tafsirs = bookTafsirs,
                    isFirstBook = bookIndex == 0
                )
                
                // Spacer between different books
                if (bookIndex < tafsirsByBook.size - 1) {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun CollapsibleTafsirCard(
    tafsir: com.ahmedfouad.myquranapp.data.repository.SimpleTafsir,
    index: Int,
    totalCount: Int
) {
    var isExpanded by remember { mutableStateOf(index == 1) } // First tafsir expanded by default
    var showSummary by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.CardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Tafsir header (clickable to expand/collapse)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                color = IslamicColors.HeaderBackground.copy(alpha = 0.7f),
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
                    // Expand/collapse icon
                    Icon(
                        if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "إخفاء" else "عرض",
                        tint = IslamicColors.IslamicGreen
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    // Tafsir source info
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = IslamicColors.IslamicGold.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "$index",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = IslamicColors.DarkGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            Text(
                                text = tafsir.bookTitle,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = IslamicColors.ArabicTextPrimary
                            )
                        }
                        
                        if (!tafsir.author.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "المؤلف: ${tafsir.author}",
                                style = MaterialTheme.typography.bodySmall,
                                color = IslamicColors.ArabicTextSecondary
                            )
                        }
                    }
                    
                    // Status indicator
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isExpanded) IslamicColors.SuccessGreen.copy(alpha = 0.2f)
                               else IslamicColors.DividerColor.copy(alpha = 0.3f)
                    ) {
                        Text(
                            text = if (isExpanded) "مفتوح" else "مغلق",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isExpanded) IslamicColors.SuccessGreen
                                   else IslamicColors.ArabicTextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            
            // Tafsir content (collapsible)
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    // Decorative line
                    Divider(
                        color = IslamicColors.DividerColor,
                        thickness = 1.dp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Toggle for Summary/Full Text - Force show for testing until database has summary column
                    TafsirSummaryToggle(
                        showSummary = showSummary,
                        onToggle = { showSummary = it },
                        hasSummary = tafsir.hasSummary, // Now using actual database summary availability
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Tafsir text - show summary or full text based on toggle
                    Text(
                        text = if (showSummary) {
                            // Use actual summary from database if available
                            if (!tafsir.summary.isNullOrBlank()) {
                                tafsir.summary!!
                            } else {
                                // Fallback if no summary in database
                                "لا يتوفر ملخص لهذا التفسير حالياً. يرجى استخدام النص الكامل."
                            }
                        } else {
                            tafsir.text
                        },
                        style = MaterialTheme.typography.bodyLarge.copy(
                            lineHeight = 28.sp,
                            textAlign = TextAlign.Justify
                        ),
                        color = IslamicColors.ArabicTextPrimary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun IslamicTafsirBookSection(
    bookTitle: String,
    author: String?,
    tafsirs: List<com.ahmedfouad.myquranapp.data.repository.SimpleTafsir>,
    isFirstBook: Boolean
) {
    var isExpanded by remember { mutableStateOf(isFirstBook) }
    
    // Get book-specific colors (simplified version for Islamic theme)
    val bookColors = getIslamicBookColors(bookTitle)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 8.dp else 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = bookColors.backgroundColor
        ),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, bookColors.borderColor)
    ) {
        Column {
            // Elegant Book Header
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                color = bookColors.headerColor,
                shape = RoundedCornerShape(
                    topStart = 20.dp, 
                    topEnd = 20.dp,
                    bottomStart = if (isExpanded) 0.dp else 20.dp,
                    bottomEnd = if (isExpanded) 0.dp else 20.dp
                )
            ) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Islamic Book Icon
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = bookColors.iconBackground
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = bookTitle,
                            tint = bookColors.iconColor,
                            modifier = Modifier
                                .size(48.dp)
                                .padding(12.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(20.dp))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bookTitle,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = bookColors.titleColor
                        )
                        
                        if (!author.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "للإمام $author",
                                style = MaterialTheme.typography.bodyLarge,
                                color = bookColors.authorColor
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${tafsirs.size} ${if (tafsirs.size > 1) "تفاسير" else "تفسير"}",
                            style = MaterialTheme.typography.labelLarge,
                            color = bookColors.metaColor
                        )
                    }
                    
                    // Expand Button
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = bookColors.buttonBackground
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded) "طوي" else "توسع",
                            tint = bookColors.buttonIcon,
                            modifier = Modifier
                                .size(40.dp)
                                .padding(8.dp)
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
                Column(modifier = Modifier.padding(24.dp)) {
                    tafsirs.forEachIndexed { index, tafsir ->
                        IslamicTafsirContent(
                            tafsir = tafsir,
                            bookColors = bookColors,
                            showIndex = tafsirs.size > 1,
                            index = index + 1
                        )
                        
                        if (index < tafsirs.lastIndex) {
                            Spacer(modifier = Modifier.height(16.dp))
                            IslamicDivider(bookColors.dividerColor)
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IslamicTafsirContent(
    tafsir: com.ahmedfouad.myquranapp.data.repository.SimpleTafsir,
    bookColors: IslamicBookColors,
    showIndex: Boolean,
    index: Int
) {
    var showSummary by remember { mutableStateOf(false) }
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = bookColors.contentBackground,
        border = BorderStroke(1.dp, bookColors.contentBorder)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            if (showIndex) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = bookColors.indexBackground
                    ) {
                        Text(
                            text = "التفسير $index",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = bookColors.indexText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Summary Toggle
            TafsirSummaryToggle(
                showSummary = showSummary,
                onToggle = { showSummary = it },
                hasSummary = tafsir.hasSummary,
                modifier = Modifier.fillMaxWidth()
            )
            
            if (tafsir.hasSummary) {
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Tafsir Text
            Text(
                text = if (showSummary && !tafsir.summary.isNullOrBlank()) {
                    tafsir.summary!!
                } else if (showSummary) {
                    "لا يتوفر ملخص لهذا التفسير حالياً. يرجى استخدام النص الكامل."
                } else {
                    tafsir.text
                },
                style = MaterialTheme.typography.bodyLarge.copy(
                    lineHeight = 32.sp,
                    textAlign = TextAlign.Justify
                ),
                color = IslamicColors.ArabicTextPrimary
            )
        }
    }
}

@Composable
private fun IslamicDivider(color: androidx.compose.ui.graphics.Color = IslamicColors.DividerColor) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Divider(
            modifier = Modifier.weight(1f),
            color = color,
            thickness = 1.dp
        )
        
        Surface(
            modifier = Modifier.padding(horizontal = 16.dp),
            shape = RoundedCornerShape(50),
            color = IslamicColors.IslamicGold.copy(alpha = 0.2f)
        ) {
            Text(
                text = "۩",
                style = MaterialTheme.typography.titleMedium,
                color = IslamicColors.IslamicGold,
                modifier = Modifier.padding(12.dp)
            )
        }
        
        Divider(
            modifier = Modifier.weight(1f),
            color = color,
            thickness = 1.dp
        )
    }
}

data class IslamicBookColors(
    val backgroundColor: androidx.compose.ui.graphics.Color,
    val headerColor: androidx.compose.ui.graphics.Color,
    val borderColor: androidx.compose.ui.graphics.Color,
    val titleColor: androidx.compose.ui.graphics.Color,
    val authorColor: androidx.compose.ui.graphics.Color,
    val metaColor: androidx.compose.ui.graphics.Color,
    val iconColor: androidx.compose.ui.graphics.Color,
    val iconBackground: androidx.compose.ui.graphics.Color,
    val buttonBackground: androidx.compose.ui.graphics.Color,
    val buttonIcon: androidx.compose.ui.graphics.Color,
    val contentBackground: androidx.compose.ui.graphics.Color,
    val contentBorder: androidx.compose.ui.graphics.Color,
    val dividerColor: androidx.compose.ui.graphics.Color,
    val indexBackground: androidx.compose.ui.graphics.Color,
    val indexText: androidx.compose.ui.graphics.Color
)

@Composable
private fun getIslamicBookColors(bookTitle: String): IslamicBookColors {
    return when {
        bookTitle.contains("ابن كثير", ignoreCase = true) || 
        bookTitle.contains("Ibn Kathir", ignoreCase = true) -> {
            IslamicBookColors(
                backgroundColor = IslamicColors.SoftOffWhite, // Soft off-white background
                headerColor = IslamicColors.SoftOffWhite, // Soft off-white header  
                borderColor = IslamicColors.IslamicGreen.copy(alpha = 0.3f),
                titleColor = IslamicColors.IslamicGreen,
                authorColor = IslamicColors.DarkGreen,
                metaColor = IslamicColors.ArabicTextSecondary,
                iconColor = IslamicColors.IslamicGold,
                iconBackground = IslamicColors.IslamicGold.copy(alpha = 0.15f),
                buttonBackground = IslamicColors.IslamicGreen.copy(alpha = 0.1f),
                buttonIcon = IslamicColors.IslamicGreen,
                contentBackground = IslamicColors.CardBackground,
                contentBorder = IslamicColors.IslamicGreen.copy(alpha = 0.2f),
                dividerColor = IslamicColors.IslamicGreen.copy(alpha = 0.3f),
                indexBackground = IslamicColors.IslamicGreen.copy(alpha = 0.15f),
                indexText = IslamicColors.DarkGreen
            )
        }
        
        bookTitle.contains("الجلالين", ignoreCase = true) ||
        bookTitle.contains("Jalalayn", ignoreCase = true) -> {
            IslamicBookColors(
                backgroundColor = Color(0xFFF0F4FF), // Very light blue
                headerColor = Color(0xFFE3F2FD), // Soft blue tint
                borderColor = IslamicColors.AccentBlue.copy(alpha = 0.3f),
                titleColor = IslamicColors.AccentBlue,
                authorColor = IslamicColors.AccentBlue.copy(alpha = 0.8f),
                metaColor = IslamicColors.ArabicTextSecondary,
                iconColor = IslamicColors.IslamicGold,
                iconBackground = IslamicColors.IslamicGold.copy(alpha = 0.15f),
                buttonBackground = IslamicColors.AccentBlue.copy(alpha = 0.1f),
                buttonIcon = IslamicColors.AccentBlue,
                contentBackground = IslamicColors.CardBackground,
                contentBorder = IslamicColors.AccentBlue.copy(alpha = 0.2f),
                dividerColor = IslamicColors.AccentBlue.copy(alpha = 0.3f),
                indexBackground = IslamicColors.AccentBlue.copy(alpha = 0.15f),
                indexText = IslamicColors.AccentBlue
            )
        }
        
        bookTitle.contains("الطبري", ignoreCase = true) ||
        bookTitle.contains("Tabari", ignoreCase = true) -> {
            IslamicBookColors(
                backgroundColor = Color(0xFFFDF8F0), // Very light amber/brown
                headerColor = Color(0xFFFFF3E0), // Soft amber tint
                borderColor = IslamicColors.AccentBrown.copy(alpha = 0.3f),
                titleColor = IslamicColors.AccentBrown,
                authorColor = IslamicColors.AccentBrown.copy(alpha = 0.8f),
                metaColor = IslamicColors.ArabicTextSecondary,
                iconColor = IslamicColors.IslamicGold,
                iconBackground = IslamicColors.IslamicGold.copy(alpha = 0.15f),
                buttonBackground = IslamicColors.AccentBrown.copy(alpha = 0.1f),
                buttonIcon = IslamicColors.AccentBrown,
                contentBackground = IslamicColors.CardBackground,
                contentBorder = IslamicColors.AccentBrown.copy(alpha = 0.2f),
                dividerColor = IslamicColors.AccentBrown.copy(alpha = 0.3f),
                indexBackground = IslamicColors.AccentBrown.copy(alpha = 0.15f),
                indexText = IslamicColors.AccentBrown
            )
        }
        
        else -> {
            IslamicBookColors(
                backgroundColor = IslamicColors.SoftOffWhite, // Soft off-white background
                headerColor = IslamicColors.SoftOffWhite, // Soft off-white header
                borderColor = IslamicColors.DividerColor.copy(alpha = 0.4f),
                titleColor = IslamicColors.ArabicTextPrimary,
                authorColor = IslamicColors.ArabicTextSecondary,
                metaColor = IslamicColors.ArabicTextSecondary.copy(alpha = 0.7f),
                iconColor = IslamicColors.IslamicGold,
                iconBackground = IslamicColors.IslamicGold.copy(alpha = 0.15f),
                buttonBackground = IslamicColors.WarmSand.copy(alpha = 0.1f), // Light warm sand
                buttonIcon = IslamicColors.ArabicTextPrimary,
                contentBackground = IslamicColors.CardBackground,
                contentBorder = IslamicColors.DividerColor.copy(alpha = 0.3f),
                dividerColor = IslamicColors.DividerColor,
                indexBackground = IslamicColors.WarmSand.copy(alpha = 0.1f), // Light warm sand
                indexText = IslamicColors.ArabicTextPrimary
            )
        }
    }
}

@Composable
fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                color = IslamicColors.IslamicGold,
                strokeWidth = 4.dp,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = "جاري تحميل الآيات الكريمة...",
                style = MaterialTheme.typography.bodyLarge,
                color = IslamicColors.ArabicTextSecondary
            )
        }
    }
}

@Composable
fun ErrorContent(
    error: String,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.ErrorRed.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.ErrorOutline,
                contentDescription = "خطأ",
                tint = IslamicColors.ErrorRed,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "حدث خطأ في تحميل الآيات",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = IslamicColors.ErrorRed,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = IslamicColors.ArabicTextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = IslamicColors.IslamicGreen
                )
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "إعادة المحاولة"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("إعادة المحاولة")
            }
        }
    }
}

@Composable
fun EmptyContent(onRetry: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.CardBackground
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.BookmarkBorder,
                contentDescription = "لا توجد آيات",
                tint = IslamicColors.ArabicTextSecondary,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "لا توجد آيات متاحة",
                style = MaterialTheme.typography.titleMedium,
                color = IslamicColors.ArabicTextPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = IslamicColors.IslamicGreen
                )
            ) {
                Text("المحاولة مرة أخرى")
            }
        }
    }
}

@Composable
fun NextBatchScreen(onNextBatch: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.SoftGreen
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.NavigateNext,
                contentDescription = "المجموعة التالية",
                tint = IslamicColors.IslamicGreen,
                modifier = Modifier.size(64.dp)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "أحسنت! لقد أكملت قراءة هذه المجموعة",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = IslamicColors.ArabicTextPrimary,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "انقر للانتقال إلى المجموعة التالية من الآيات الكريمة",
                style = MaterialTheme.typography.bodyLarge,
                color = IslamicColors.ArabicTextSecondary,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = onNextBatch,
                modifier = Modifier.fillMaxWidth(0.8f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = IslamicColors.IslamicGreen
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    Icons.Default.ArrowForward,
                    contentDescription = "التالي"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "المجموعة التالية (٢٠ آية)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
