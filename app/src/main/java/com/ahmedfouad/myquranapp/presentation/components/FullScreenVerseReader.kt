package com.ahmedfouad.myquranapp.presentation.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ahmedfouad.myquranapp.data.repository.ReadingStats
import com.ahmedfouad.myquranapp.domain.usecase.VerseWithTafsir
import com.ahmedfouad.myquranapp.presentation.theme.IslamicColors
import com.ahmedfouad.myquranapp.presentation.components.TafsirSummaryToggle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Immersive full screen verse reader for distraction-free reading experience
 * Features:
 * - Clean, minimal interface
 * - Tap to show/hide controls
 * - Gesture navigation
 * - Intuitive exit mechanism
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FullScreenVerseReader(
    verses: List<VerseWithTafsir>,
    progress: ReadingStats?,
    onMarkVerseCompleted: () -> Unit,
    onExitFullScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (verses.isEmpty()) {
        // Empty state
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(IslamicColors.BackgroundGradientEnd),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "لا توجد آيات للعرض",
                    style = MaterialTheme.typography.headlineSmall,
                    color = IslamicColors.ArabicTextSecondary
                )
                
                FilledTonalButton(
                    onClick = onExitFullScreen,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = IslamicColors.IslamicGreen
                    )
                ) {
                    Icon(Icons.Default.ExitToApp, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("العودة")
                }
            }
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { verses.size })
    val coroutineScope = rememberCoroutineScope()
    
    // UI state
    var showControls by remember { mutableStateOf(true) }
    
    // Auto-hide controls after 3 seconds
    LaunchedEffect(showControls) {
        if (showControls) {
            delay(3000)
            showControls = false
        }
    }

    // Force RTL for Arabic content
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            IslamicColors.BackgroundGradientEnd,
                            IslamicColors.HeaderBackground.copy(alpha = 0.3f)
                        ),
                        radius = 800f
                    )
                )
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { 
                            showControls = !showControls 
                        }
                    )
                }
        ) {
            // Main verse content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                FullScreenVerse(
                    verseWithTafsir = verses[page],
                    isControlsVisible = showControls,
                    onMarkCompleted = onMarkVerseCompleted
                )
            }
            
            // Top controls overlay - slide in/out
            AnimatedVisibility(
                visible = showControls,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                TopControlsBar(
                    currentPage = pagerState.currentPage,
                    totalVerses = verses.size,
                    onExit = onExitFullScreen // Direct exit without confirmation
                )
            }
            
            // Bottom navigation overlay - slide in/out  
            AnimatedVisibility(
                visible = showControls,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                BottomNavigationBar(
                    currentPage = pagerState.currentPage,
                    totalVerses = verses.size,
                    canNavigateBack = pagerState.currentPage > 0,
                    canNavigateForward = pagerState.currentPage < verses.size - 1,
                    onPrevious = {
                        coroutineScope.launch {
                            if (pagerState.currentPage > 0) {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        }
                    },
                    onNext = {
                        coroutineScope.launch {
                            if (pagerState.currentPage < verses.size - 1) {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    }
                )
            }
        }
    }
    
    // No confirmation dialog - exit immediately when X is pressed
}

@Composable
private fun FullScreenVerse(
    verseWithTafsir: VerseWithTafsir,
    isControlsVisible: Boolean,
    onMarkCompleted: () -> Unit
) {
    val verse = verseWithTafsir.verse
    val tafsirs = verseWithTafsir.tafsirs
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = 24.dp,
                vertical = if (isControlsVisible) 80.dp else 32.dp
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
        
        // Main verse card - beautiful and prominent
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = IslamicColors.CardBackground.copy(alpha = 0.9f)
                ),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Verse reference - subtle
                    Text(
                        text = "${verse.chapterName} (${verse.chapterNumber}:${verse.verseNumber})",
                        style = MaterialTheme.typography.labelLarge,
                        color = IslamicColors.IslamicGreen.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Main Arabic verse - large and beautiful
                    Text(
                        text = verse.arabicText,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 28.sp,
                            lineHeight = 48.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = IslamicColors.ArabicTextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Mark completed button - elegant
                    FilledTonalButton(
                        onClick = onMarkCompleted,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = IslamicColors.SoftGreen
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = IslamicColors.SuccessGreen
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "تم القراءة",
                            color = IslamicColors.SuccessGreen,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
        
        // Tafsir section - properly scrollable with individual cards
        if (tafsirs.isNotEmpty()) {
            item {
                Text(
                    text = "📖 التفسير (${tafsirs.size})",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = IslamicColors.IslamicBlue,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                )
            }
            
            // Display each tafsir in its own card, just like the original screen
            items(tafsirs.size) { index ->
                FullScreenTafsirCard(
                    tafsir = tafsirs[index],
                    isFirstTafsir = index == 0,
                    tafsirIndex = index + 1
                )
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun FullScreenTafsirCard(
    tafsir: com.ahmedfouad.myquranapp.data.repository.SimpleTafsir,
    isFirstTafsir: Boolean,
    tafsirIndex: Int
) {
    var isExpanded by remember { mutableStateOf(isFirstTafsir) } // First tafsir expanded by default
    var showSummary by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.CardBackground.copy(alpha = 0.95f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Tafsir header (clickable to expand/collapse)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                color = IslamicColors.HeaderBackground.copy(alpha = 0.8f),
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isExpanded) 0.dp else 16.dp,
                    bottomEnd = if (isExpanded) 0.dp else 16.dp
                )
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Book icon
                    Icon(
                        Icons.Default.MenuBook,
                        contentDescription = "كتاب التفسير",
                        tint = IslamicColors.IslamicBlue,
                        modifier = Modifier.size(24.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tafsir.bookTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = IslamicColors.ArabicTextPrimary
                        )
                        
                        if (tafsir.author != null) {
                            Text(
                                text = "المؤلف: ${tafsir.author}",
                                style = MaterialTheme.typography.bodySmall,
                                color = IslamicColors.ArabicTextSecondary
                            )
                        }
                    }
                    
                    // Expand/Collapse indicator
                    Icon(
                        if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "طي" else "توسيع",
                        tint = IslamicColors.ArabicTextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            // Tafsir content (animated expand/collapse)
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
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
                    
                    // Toggle for Summary/Full Text (if summary is available)
                    if (tafsir.hasSummary) {
                        TafsirSummaryToggle(
                            showSummary = showSummary,
                            onToggle = { showSummary = it },
                            hasSummary = tafsir.hasSummary,
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    
                    // Tafsir text - show summary or full text based on toggle
                    Text(
                        text = if (showSummary && tafsir.hasSummary) {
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
private fun TopControlsBar(
    currentPage: Int,
    totalVerses: Int,
    onExit: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Black.copy(alpha = 0.7f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Exit button
            IconButton(
                onClick = onExit,
                modifier = Modifier
                    .background(
                        Color.White.copy(alpha = 0.1f),
                        CircleShape
                    )
                    .size(40.dp)
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "إغلاق ملء الشاشة",
                    tint = Color.White
                )
            }
            
            // Page indicator
            Text(
                text = "${currentPage + 1} من $totalVerses",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun BottomNavigationBar(
    currentPage: Int,
    totalVerses: Int,
    canNavigateBack: Boolean,
    canNavigateForward: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Card(
        modifier = Modifier
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Black.copy(alpha = 0.7f)
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Previous button
            IconButton(
                onClick = onPrevious,
                enabled = canNavigateBack,
                modifier = Modifier
                    .background(
                        if (canNavigateBack) Color.White.copy(alpha = 0.1f) else Color.Transparent,
                        CircleShape
                    )
                    .size(48.dp)
            ) {
                Icon(
                    Icons.Default.KeyboardArrowRight,
                    contentDescription = "السابق",
                    tint = if (canNavigateBack) Color.White else Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(24.dp)
                )
            }
            
            // Page dots indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(minOf(totalVerses, 5)) { index ->
                    val actualIndex = when {
                        currentPage < 2 -> index
                        currentPage > totalVerses - 3 -> totalVerses - 5 + index
                        else -> currentPage - 2 + index
                    }
                    
                    Box(
                        modifier = Modifier
                            .size(
                                if (actualIndex == currentPage) 12.dp else 8.dp
                            )
                            .background(
                                if (actualIndex == currentPage) 
                                    Color.White 
                                else 
                                    Color.White.copy(alpha = 0.3f),
                                CircleShape
                            )
                    )
                }
            }
            
            // Next button  
            IconButton(
                onClick = onNext,
                enabled = canNavigateForward,
                modifier = Modifier
                    .background(
                        if (canNavigateForward) Color.White.copy(alpha = 0.1f) else Color.Transparent,
                        CircleShape
                    )
                    .size(48.dp)
            ) {
                Icon(
                    Icons.Default.KeyboardArrowLeft,
                    contentDescription = "التالي",
                    tint = if (canNavigateForward) Color.White else Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
