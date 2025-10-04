package com.ahmedfouad.myquranapp.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedfouad.myquranapp.presentation.viewmodel.SimpleReadingViewModel
import com.ahmedfouad.myquranapp.presentation.viewmodel.SimpleReadingUiState
import com.ahmedfouad.myquranapp.presentation.components.TafsirSummaryToggle
import com.ahmedfouad.myquranapp.domain.usecase.VerseWithTafsir

/**
 * Simple Reading Screen that bypasses complex database issues
 * Uses direct SQLite access and SharedPreferences for progress tracking
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleReadingScreen(
    modifier: Modifier = Modifier,
    viewModel: SimpleReadingViewModel = hiltViewModel(),
    onNavigateToTafsirConfiguration: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quran Reading",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    // Tafsir Settings Button
                    IconButton(
                        onClick = onNavigateToTafsirConfiguration,
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Tafsir Settings"
                        )
                    }
                }
                
                if (uiState.hasData) {
                    val progress = uiState.reading?.progress
                    progress?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Progress: ${it.totalVersesRead}/${it.totalVerses} verses (${it.percentageComplete}%)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        LinearProgressIndicator(
                            progress = it.percentageComplete / 100f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        when {
            uiState.isLoading -> LoadingContent()
            uiState.showError -> ErrorContent(
                error = uiState.error!!,
                onRetry = viewModel::retry
            )
            uiState.hasData -> ReadingContent(
                verses = uiState.reading!!.verses,
                        onNextBatch = viewModel::markBatchAsCompleted
            )
            else -> EmptyContent(onRetry = viewModel::retry)
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text("Loading verses...")
        }
    }
}

@Composable
private fun ErrorContent(
    error: String,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Error Loading Verses",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

@Composable
private fun ReadingContent(
    verses: List<VerseWithTafsir>,
    onNextBatch: () -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        items(
            items = verses,
            key = { verse -> "${verse.verse.chapterNumber}_${verse.verse.verseNumber}" }
        ) { verseWithTafsir ->
            VerseCard(verseWithTafsir = verseWithTafsir)
        }
        
        item(key = "completion_button") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Completed ${verses.size} verses!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onNextBatch,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Continue to Next 20 Verses")
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyContent(onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "No Verses Available",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onRetry) {
                Text("Try Again")
            }
        }
    }
}

@Composable
private fun VerseCard(verseWithTafsir: VerseWithTafsir) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // VERSE SECTION - Distinct Visual Identity
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                // Verse reference with Islamic styling
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "﴿ ${verseWithTafsir.verse.reference} ﴾",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Decorative top border for Arabic text
                Divider(
                    modifier = Modifier.fillMaxWidth(),
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Arabic text with enhanced styling
                Text(
                    text = verseWithTafsir.verse.arabicText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        lineHeight = 42.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        letterSpacing = 2.sp
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Decorative bottom border
                Divider(
                    modifier = Modifier.fillMaxWidth(),
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                )
            }
        }
        
        // ENHANCED TAFSIR SECTION - Organized by Books
        if (verseWithTafsir.tafsirs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            
            // Main Tafsir Section Header
            IslamicTafsirHeader(tafsirCount = verseWithTafsir.tafsirs.size)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Group Tafsir by Book and create separate sections
            val tafsirsByBook = verseWithTafsir.tafsirs.groupBy { it.bookTitle }
            
            tafsirsByBook.entries.forEachIndexed { bookIndex, (bookTitle, tafsirs) ->
                TafsirBookSection(
                    bookTitle = bookTitle,
                    author = tafsirs.first().author,
                    tafsirs = tafsirs,
                    isFirstBook = bookIndex == 0,
                    modifier = Modifier.fillMaxWidth()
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
private fun TafsirCard(
    tafsir: com.ahmedfouad.myquranapp.data.repository.SimpleTafsir,
    isFirst: Boolean,
    isLast: Boolean,
    initiallyExpanded: Boolean = isFirst, // Expand first tafsir by default
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(initiallyExpanded) }
    var showSummary by remember { mutableStateOf(false) }
    
    // Cache corner radius calculations for better performance
    val cornerRadii = remember(isFirst, isLast, isExpanded) {
        val topCornerRadius = if (isFirst) 0.dp else 8.dp
        val bottomCornerRadius = if (isLast) 12.dp else 8.dp
        Triple(topCornerRadius, bottomCornerRadius, isExpanded)
    }
    
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 0.5.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(
            topStart = cornerRadii.first,
            topEnd = cornerRadii.first,
            bottomStart = if (cornerRadii.third) cornerRadii.second else cornerRadii.first,
            bottomEnd = if (cornerRadii.third) cornerRadii.second else cornerRadii.first
        )
    ) {
        Column {
            // Collapsible Header
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f),
                shape = RoundedCornerShape(
                    topStart = cornerRadii.first,
                    topEnd = cornerRadii.first,
                    bottomStart = if (cornerRadii.third) 0.dp else cornerRadii.first,
                    bottomEnd = if (cornerRadii.third) 0.dp else cornerRadii.first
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
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // Source Icon and Title
                    Icon(
                        imageVector = Icons.Default.AutoStories,
                        contentDescription = "Source",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(6.dp))
                    
                    Text(
                        text = tafsir.bookTitle,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Author Badge
                    if (!tafsir.author.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = tafsir.author!!,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // Status Indicator
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                               else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = if (isExpanded) "Open" else "Closed",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            
            // Collapsible Content - Enhanced animation
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    // Subtle divider before tafsir text
                    Divider(
                        modifier = Modifier.fillMaxWidth(),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Toggle for Summary/Full Text - Force show for testing until database has summary column
                    TafsirSummaryToggle(
                        showSummary = showSummary,
                        onToggle = { showSummary = it },
                        hasSummary = tafsir.hasSummary, // Now using actual database summary availability
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Tafsir text with enhanced readability - show summary or full text based on toggle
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
                        style = MaterialTheme.typography.bodyMedium.copy(
                            lineHeight = 24.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TafsirSeparator() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Left decorative line
            Divider(
                modifier = Modifier.weight(1f),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
            
            // Center decorative element
            Surface(
                modifier = Modifier.padding(horizontal = 16.dp),
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "❋",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
            
            // Right decorative line
            Divider(
                modifier = Modifier.weight(1f),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
        }
    }
}

/**
 * Enhanced Islamic Tafsir Header with beautiful Arabic calligraphy styling
 */
@Composable
private fun IslamicTafsirHeader(tafsirCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // Decorative Islamic Pattern
                Text(
                    text = "۞",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Arabic Title
                    Text(
                        text = "تفسير الآية الكريمة",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    // English Subtitle
                    Text(
                        text = "Verse Interpretation",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Decorative Islamic Pattern
                Text(
                    text = "۞",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Sources Count Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(25.dp),
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "Sources",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$tafsirCount ${if (tafsirCount > 1) "مصادر" else "مصدر"}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Individual Tafsir Book Section with distinct branding and collapsible content
 */
@Composable
internal fun TafsirBookSection(
    bookTitle: String,
    author: String?,
    tafsirs: List<com.ahmedfouad.myquranapp.data.repository.SimpleTafsir>,
    isFirstBook: Boolean,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(isFirstBook) } // First book expanded by default
    
    // Get book-specific styling
    val bookStyling = getTafsirBookStyling(bookTitle)
    
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 8.dp else 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = bookStyling.backgroundColor
        ),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, bookStyling.borderColor)
    ) {
        Column {
            // Book Header - Always Visible and Clickable
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                color = bookStyling.headerColor,
                shape = RoundedCornerShape(
                    topStart = 18.dp, 
                    topEnd = 18.dp,
                    bottomStart = if (isExpanded) 0.dp else 18.dp,
                    bottomEnd = if (isExpanded) 0.dp else 18.dp
                )
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Book Icon
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = bookStyling.iconBackgroundColor
                    ) {
                        Icon(
                            imageVector = bookStyling.icon,
                            contentDescription = bookTitle,
                            tint = bookStyling.iconColor,
                            modifier = Modifier
                                .size(40.dp)
                                .padding(8.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        // Book Title
                        Text(
                            text = bookTitle,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = bookStyling.titleColor
                        )
                        
                        // Author
                        if (!author.isNullOrBlank()) {
                            Text(
                                text = "تأليف: $author",
                                style = MaterialTheme.typography.bodyMedium,
                                color = bookStyling.authorColor
                            )
                        }
                        
                        // Entry count
                        Text(
                            text = "${tafsirs.size} ${if (tafsirs.size > 1) "تفاسير" else "تفسير"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = bookStyling.metaColor
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    // Expand/Collapse Button
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = bookStyling.buttonBackgroundColor
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded) "طوي" else "وسع",
                            tint = bookStyling.buttonIconColor,
                            modifier = Modifier
                                .size(36.dp)
                                .padding(6.dp)
                        )
                    }
                }
            }
            
            // Collapsible Tafsir Content
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    tafsirs.forEachIndexed { index, tafsir ->
                        TafsirContentCard(
                            tafsir = tafsir,
                            bookStyling = bookStyling,
                            index = index + 1,
                            totalCount = tafsirs.size
                        )
                        
                        // Spacer between multiple Tafsir entries from same book
                        if (index < tafsirs.lastIndex) {
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Subtle divider
                            Divider(
                                color = bookStyling.dividerColor,
                                thickness = 1.dp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Individual Tafsir content with summary toggle
 */
@Composable
internal fun TafsirContentCard(
    tafsir: com.ahmedfouad.myquranapp.data.repository.SimpleTafsir,
    bookStyling: TafsirBookStyling,
    index: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    var showSummary by remember { mutableStateOf(false) }
    
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = bookStyling.contentBackgroundColor,
        border = BorderStroke(0.5.dp, bookStyling.contentBorderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Entry Number (if multiple)
            if (totalCount > 1) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = bookStyling.indexBackgroundColor
                    ) {
                        Text(
                            text = "#$index",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = bookStyling.indexTextColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.weight(1f))
                }
                
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            // Summary/Detail Toggle
            TafsirSummaryToggle(
                showSummary = showSummary,
                onToggle = { showSummary = it },
                hasSummary = tafsir.hasSummary,
                modifier = Modifier.fillMaxWidth()
            )
            
            if (tafsir.hasSummary) {
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            // Tafsir Text Content
            Text(
                text = if (showSummary && !tafsir.summary.isNullOrBlank()) {
                    tafsir.summary!!
                } else if (showSummary) {
                    "لا يتوفر ملخص لهذا التفسير حالياً. يرجى استخدام النص الكامل."
                } else {
                    tafsir.text
                },
                style = MaterialTheme.typography.bodyLarge.copy(
                    lineHeight = 28.sp,
                    textAlign = TextAlign.Justify
                ),
                color = bookStyling.textColor
            )
        }
    }
}

/**
 * Data class for Tafsir book styling
 */
internal data class TafsirBookStyling(
    val backgroundColor: androidx.compose.ui.graphics.Color,
    val headerColor: androidx.compose.ui.graphics.Color,
    val borderColor: androidx.compose.ui.graphics.Color,
    val titleColor: androidx.compose.ui.graphics.Color,
    val authorColor: androidx.compose.ui.graphics.Color,
    val metaColor: androidx.compose.ui.graphics.Color,
    val icon: ImageVector,
    val iconColor: androidx.compose.ui.graphics.Color,
    val iconBackgroundColor: androidx.compose.ui.graphics.Color,
    val buttonBackgroundColor: androidx.compose.ui.graphics.Color,
    val buttonIconColor: androidx.compose.ui.graphics.Color,
    val contentBackgroundColor: androidx.compose.ui.graphics.Color,
    val contentBorderColor: androidx.compose.ui.graphics.Color,
    val textColor: androidx.compose.ui.graphics.Color,
    val dividerColor: androidx.compose.ui.graphics.Color,
    val indexBackgroundColor: androidx.compose.ui.graphics.Color,
    val indexTextColor: androidx.compose.ui.graphics.Color
)

/**
 * Get styling for different Tafsir books
 */
@Composable
internal fun getTafsirBookStyling(bookTitle: String): TafsirBookStyling {
    return when {
        bookTitle.contains("ابن كثير", ignoreCase = true) || 
        bookTitle.contains("Ibn Kathir", ignoreCase = true) -> {
            TafsirBookStyling(
                backgroundColor = Color(0xFFF0F8F0), // Very light green
                headerColor = Color(0xFFE8F5E8), // Soft green tint
                borderColor = Color(0xFF4CAF50).copy(alpha = 0.3f),
                titleColor = Color(0xFF2E7D32), // Islamic green
                authorColor = Color(0xFF1B5E20), // Darker green
                metaColor = Color(0xFF5C5C5C), // Neutral text
                icon = Icons.Default.MenuBook,
                iconColor = Color(0xFFD4AF37), // Islamic gold
                iconBackgroundColor = Color(0xFFD4AF37).copy(alpha = 0.15f),
                buttonBackgroundColor = Color(0xFF4CAF50).copy(alpha = 0.1f),
                buttonIconColor = Color(0xFF2E7D32),
                contentBackgroundColor = Color(0xFFFFFBF5), // Warm white
                contentBorderColor = Color(0xFF4CAF50).copy(alpha = 0.2f),
                textColor = Color(0xFF2C2C2C), // Dark text
                dividerColor = Color(0xFF4CAF50).copy(alpha = 0.3f),
                indexBackgroundColor = Color(0xFF4CAF50).copy(alpha = 0.15f),
                indexTextColor = Color(0xFF2E7D32)
            )
        }
        
        bookTitle.contains("الجلالين", ignoreCase = true) ||
        bookTitle.contains("Jalalayn", ignoreCase = true) -> {
            TafsirBookStyling(
                backgroundColor = Color(0xFFF0F4FF), // Very light blue
                headerColor = Color(0xFFE3F2FD), // Soft blue tint
                borderColor = Color(0xFF2196F3).copy(alpha = 0.3f),
                titleColor = Color(0xFF1976D2), // Rich blue
                authorColor = Color(0xFF0D47A1), // Deep blue
                metaColor = Color(0xFF5C5C5C), // Neutral text
                icon = Icons.Default.AutoStories,
                iconColor = Color(0xFFD4AF37), // Islamic gold
                iconBackgroundColor = Color(0xFFD4AF37).copy(alpha = 0.15f),
                buttonBackgroundColor = Color(0xFF2196F3).copy(alpha = 0.1f),
                buttonIconColor = Color(0xFF1976D2),
                contentBackgroundColor = Color(0xFFFFFBF5), // Warm white
                contentBorderColor = Color(0xFF2196F3).copy(alpha = 0.2f),
                textColor = Color(0xFF2C2C2C), // Dark text
                dividerColor = Color(0xFF2196F3).copy(alpha = 0.3f),
                indexBackgroundColor = Color(0xFF2196F3).copy(alpha = 0.15f),
                indexTextColor = Color(0xFF1976D2)
            )
        }
        
        bookTitle.contains("الطبري", ignoreCase = true) ||
        bookTitle.contains("Tabari", ignoreCase = true) -> {
            TafsirBookStyling(
                backgroundColor = Color(0xFFFDF8F0), // Very light amber/brown
                headerColor = Color(0xFFFFF3E0), // Soft amber tint
                borderColor = Color(0xFF8D6E63).copy(alpha = 0.3f),
                titleColor = Color(0xFF6D4C41), // Rich brown
                authorColor = Color(0xFF4E342E), // Deep brown
                metaColor = Color(0xFF5C5C5C), // Neutral text
                icon = Icons.Default.MenuBook,
                iconColor = Color(0xFFD4AF37), // Islamic gold
                iconBackgroundColor = Color(0xFFD4AF37).copy(alpha = 0.15f),
                buttonBackgroundColor = Color(0xFF8D6E63).copy(alpha = 0.1f),
                buttonIconColor = Color(0xFF6D4C41),
                contentBackgroundColor = Color(0xFFFFFBF5), // Warm white
                contentBorderColor = Color(0xFF8D6E63).copy(alpha = 0.2f),
                textColor = Color(0xFF2C2C2C), // Dark text
                dividerColor = Color(0xFF8D6E63).copy(alpha = 0.3f),
                indexBackgroundColor = Color(0xFF8D6E63).copy(alpha = 0.15f),
                indexTextColor = Color(0xFF6D4C41)
            )
        }
        
        else -> {
            // Default styling for unknown books - Light Islamic theme
            TafsirBookStyling(
                backgroundColor = Color(0xFFFAF7F2), // Soft cream
                headerColor = Color(0xFFF5E6D3), // Light beige
                borderColor = Color(0xFFD7C4A0).copy(alpha = 0.4f),
                titleColor = Color(0xFF4A4A4A), // Readable gray
                authorColor = Color(0xFF5C5C5C), // Medium gray
                metaColor = Color(0xFF7A7A7A), // Light gray
                icon = Icons.Default.MenuBook,
                iconColor = Color(0xFFD4AF37), // Islamic gold
                iconBackgroundColor = Color(0xFFD4AF37).copy(alpha = 0.15f),
                buttonBackgroundColor = Color(0xFFE8D5B7).copy(alpha = 0.3f),
                buttonIconColor = Color(0xFF4A4A4A),
                contentBackgroundColor = Color(0xFFFFFBF5), // Warm white
                contentBorderColor = Color(0xFFD7C4A0).copy(alpha = 0.3f),
                textColor = Color(0xFF2C2C2C), // Dark text
                dividerColor = Color(0xFFD7C4A0).copy(alpha = 0.4f),
                indexBackgroundColor = Color(0xFFE8D5B7).copy(alpha = 0.3f),
                indexTextColor = Color(0xFF4A4A4A)
            )
        }
    }
}
