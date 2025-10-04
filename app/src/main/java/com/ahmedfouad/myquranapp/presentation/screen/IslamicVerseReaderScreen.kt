package com.ahmedfouad.myquranapp.presentation.screen

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.LayoutDirection
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.ahmedfouad.myquranapp.presentation.viewmodel.SimpleReadingViewModel
import com.ahmedfouad.myquranapp.presentation.viewmodel.SimpleReadingUiState
import com.ahmedfouad.myquranapp.presentation.theme.IslamicColors
import com.ahmedfouad.myquranapp.presentation.components.TafsirSummaryToggle
import com.ahmedfouad.myquranapp.presentation.components.*
import com.ahmedfouad.myquranapp.data.repository.SimpleChapter
import com.ahmedfouad.myquranapp.domain.usecase.VerseWithTafsir

/**
 * Islamic-themed Quran reader with horizontal verse navigation
 * Full Arabic support with proper RTL layout
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IslamicVerseReaderScreen(
    modifier: Modifier = Modifier,
    viewModel: SimpleReadingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    // Full screen mode state
    var isFullScreenMode by remember { mutableStateOf(false) }
    
    // Force RTL layout for Arabic content
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            IslamicColors.HeaderBackground,
                            IslamicColors.BackgroundGradientEnd
                        )
                    )
                )
        ) {
            if (isFullScreenMode) {
                // Full screen reading mode - distraction free
                FullScreenVerseReader(
                    verses = uiState.reading?.verses ?: emptyList(),
                    progress = uiState.reading?.progress,
                    onMarkVerseCompleted = viewModel::markVerseAsCompleted,
                    onExitFullScreen = { isFullScreenMode = false },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Normal mode with header and navigation
                Box(modifier = Modifier.fillMaxSize()) {
                    Column {
                        // Islamic Header without menu button
                        IslamicHeader(
                            title = "القرآن الكريم",
                            progress = uiState.reading?.progress?.percentageComplete?.toFloat() ?: 0f,
                            onMenuClick = null, // Remove menu button completely
                            onSettingsClick = null,
                            onFullScreenClick = null // Remove from header, will add as floating
                        )
                        
                        // Compact Daily Progress Bar
                        uiState.dailyStats?.let { dailyStats ->
                            CompactProgressBar(
                                dailyStats = dailyStats,
                                streak = uiState.readingStreak,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        
                        // Main Content
                        when {
                            uiState.isLoading -> IslamicLoadingContent()
                            uiState.showError -> IslamicErrorContent(
                                error = uiState.error!!,
                                onRetry = viewModel::retry
                            )
                            uiState.hasData -> {
                                EnhancedHorizontalVerseReader(
                                    verses = uiState.reading!!.verses,
                                    progress = uiState.reading!!.progress,
                                    onMarkBatchCompleted = viewModel::markBatchAsCompleted,
                                    onMarkVerseCompleted = viewModel::markVerseAsCompleted,
                                    onJumpToChapter = viewModel::jumpToChapterAndVerse,
                                    onResetProgress = viewModel::resetProgress
                                )
                            }
                            else -> IslamicEmptyContent(onRetry = viewModel::retry)
                        }
                    }
                    
                    // Floating full screen button at bottom
                    FloatingActionButton(
                        onClick = { isFullScreenMode = true },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp),
                        containerColor = IslamicColors.IslamicBlue,
                        contentColor = Color.White
                    ) {
                        Icon(
                            Icons.Default.Fullscreen,
                            contentDescription = "وضع ملء الشاشة"
                        )
                    }
                }
            }
        }
    }
}

// Extension properties for UI state
private val SimpleReadingUiState.isLoading: Boolean
    get() = this.isLoading

private val SimpleReadingUiState.showError: Boolean
    get() = this.error != null

private val SimpleReadingUiState.hasData: Boolean
    get() = this.reading != null && this.reading!!.verses.isNotEmpty()

@Composable
private fun IslamicHeader(
    title: String,
    progress: Float,
    onMenuClick: (() -> Unit)? = null,
    onSettingsClick: (() -> Unit)? = null,
    onFullScreenClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.HeaderBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Only show action buttons if there are any callbacks
                if (onMenuClick != null || onFullScreenClick != null || onSettingsClick != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Menu button - only if callback provided
                        if (onMenuClick != null) {
                            IconButton(
                                onClick = onMenuClick,
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        IslamicColors.IslamicGold.copy(alpha = 0.2f),
                                        RoundedCornerShape(8.dp)
                                    )
                            ) {
                                Icon(
                                    Icons.Default.Menu,
                                    contentDescription = "القائمة",
                                    tint = IslamicColors.DarkGold
                                )
                            }
                        }
                        
                        // Full screen button - only if callback provided
                        if (onFullScreenClick != null) {
                            IconButton(
                                onClick = onFullScreenClick,
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        IslamicColors.IslamicBlue.copy(alpha = 0.2f),
                                        RoundedCornerShape(8.dp)
                                    )
                            ) {
                                Icon(
                                    Icons.Default.Fullscreen,
                                    contentDescription = "وضع ملء الشاشة",
                                    tint = IslamicColors.IslamicBlue
                                )
                            }
                        }
                        
                        // Settings button - only if callback provided
                        if (onSettingsClick != null) {
                            IconButton(
                                onClick = onSettingsClick,
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        IslamicColors.IslamicGreen.copy(alpha = 0.2f),
                                        RoundedCornerShape(8.dp)
                                    )
                            ) {
                                Icon(
                                    Icons.Default.Settings,
                                    contentDescription = "الإعدادات",
                                    tint = IslamicColors.DarkGreen
                                )
                            }
                        }
                    }
                }
                
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = IslamicColors.ArabicTextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                
                // Empty space to balance the layout when no right-side buttons
                Spacer(modifier = Modifier.size(40.dp))
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Default.MenuBook,
                    contentDescription = "التقدم",
                    tint = IslamicColors.IslamicGold,
                    modifier = Modifier.size(18.dp)
                )
                LinearProgressIndicator(
                    progress = progress / 100f,
                    modifier = Modifier.weight(1f),
                    color = IslamicColors.SuccessGreen,
                    trackColor = IslamicColors.DividerColor.copy(alpha = 0.3f)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EnhancedHorizontalVerseReader(
    verses: List<VerseWithTafsir>,
    progress: com.ahmedfouad.myquranapp.data.repository.ReadingStats,
    onMarkBatchCompleted: () -> Unit,
    onMarkVerseCompleted: () -> Unit,
    onJumpToChapter: (Int, Int) -> Unit,
    onResetProgress: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { verses.size + 1 }) // +1 for next batch page
    val coroutineScope = rememberCoroutineScope()
    
    Column {
        // Subtle navigation bar
        if (verses.isNotEmpty()) {
            SubtleNavigationBar(
                currentPage = pagerState.currentPage,
                totalVerses = verses.size,
                progress = progress,
                onPreviousVerse = {
                    coroutineScope.launch {
                        if (pagerState.currentPage > 0) {
                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                        }
                    }
                },
                onNextVerse = {
                    coroutineScope.launch {
                        if (pagerState.currentPage < verses.size) {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                onJumpToChapter = onJumpToChapter,
                onResetProgress = onResetProgress
            )
        }
        
        // Horizontal pager for verses
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            if (page < verses.size) {
                EnhancedSingleVerseScreen(
                    verseWithTafsir = verses[page],
                    onMarkVerseCompleted = onMarkVerseCompleted
                )
            } else {
                // Mark batch completed page
                MarkBatchCompletedScreen(
                    onMarkBatchCompleted = onMarkBatchCompleted,
                    totalVerses = verses.size
                )
            }
        }
    }
}

@Composable
private fun EnhancedSingleVerseScreen(
    verseWithTafsir: VerseWithTafsir,
    onMarkVerseCompleted: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            IslamicVerseCard(verseWithTafsir = verseWithTafsir)
        }
        
        item {
            IslamicTafsirSection(
                tafsirs = verseWithTafsir.tafsirs,
                verseReference = verseWithTafsir.verse.reference
            )
        }
        
        item {
            // Mark verse as completed button
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = IslamicColors.SuccessGreen.copy(alpha = 0.1f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Button(
                    onClick = onMarkVerseCompleted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IslamicColors.SuccessGreen
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "تم الانتهاء",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "تم الانتهاء من هذه الآية ✓",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SubtleNavigationBar(
    currentPage: Int,
    totalVerses: Int,
    progress: com.ahmedfouad.myquranapp.data.repository.ReadingStats,
    onPreviousVerse: () -> Unit,
    onNextVerse: () -> Unit,
    onJumpToChapter: (Int, Int) -> Unit,
    onResetProgress: () -> Unit
) {
    var showJumpDialog by remember { mutableStateOf(false) }
    
    // Much more subtle navigation bar
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.SoftOffWhite.copy(alpha = 0.8f)
        ),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Previous/Next verse buttons and controls
            IconButton(
                onClick = onPreviousVerse,
                enabled = currentPage > 0
            ) {
                Icon(
                    Icons.Default.KeyboardArrowRight,
                    contentDescription = "السابق",
                    tint = if (currentPage > 0) IslamicColors.DarkGold else IslamicColors.ArabicTextSecondary
                )
            }
            
            // Enhanced navigation center with larger, clearer icons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (currentPage < totalVerses) 
                        "${currentPage + 1}/${totalVerses}"
                    else "التالية",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = IslamicColors.ArabicTextPrimary
                )
                
                // Enhanced jump to verse button - much more prominent
                IconButton(
                    onClick = { showJumpDialog = true },
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            IslamicColors.IslamicGold.copy(alpha = 0.15f),
                            CircleShape
                        )
                ) {
                    Icon(
                        Icons.Default.SwapHoriz, // More descriptive icon for jumping/navigation
                        contentDescription = "الانتقال إلى آية",
                        tint = IslamicColors.IslamicGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            IconButton(
                onClick = onNextVerse,
                enabled = currentPage < totalVerses
            ) {
                Icon(
                    Icons.Default.KeyboardArrowLeft,
                    contentDescription = "التالي",
                    tint = if (currentPage < totalVerses) IslamicColors.DarkGold else IslamicColors.ArabicTextSecondary
                )
            }
        }
    }
    
    if (showJumpDialog) {
        SubtleJumpDialog(
            currentProgress = progress,
            onDismiss = { showJumpDialog = false },
            onJump = { chapterNumber, verse ->
                onJumpToChapter(chapterNumber, verse)
                showJumpDialog = false
            },
            onResetProgress = {
                onResetProgress()
                showJumpDialog = false
            }
        )
    }
}

@Composable
private fun MarkBatchCompletedScreen(
    onMarkBatchCompleted: () -> Unit,
    totalVerses: Int
) {
    Card(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.SoftGreen
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "بارك الله فيك!",
                style = MaterialTheme.typography.headlineLarge,
                color = IslamicColors.ArabicTextPrimary,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "لقد أكملت قراءة ${totalVerses} آية",
                style = MaterialTheme.typography.titleLarge,
                color = IslamicColors.ArabicTextSecondary,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = onMarkBatchCompleted,
                modifier = Modifier.fillMaxWidth(0.8f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = IslamicColors.SuccessGreen
                )
            ) {
                Text("تم الانتهاء - المجموعة التالية ←")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JumpToChapterDialog(
    currentProgress: com.ahmedfouad.myquranapp.data.repository.ReadingStats,
    onDismiss: () -> Unit,
    onJump: (Int, Int) -> Unit // Changed back to accept chapter number for reliability
) {
    // Use fallback hardcoded list in case database is not accessible
    val chapters = remember { 
        // Complete list of Quran chapters with their Arabic names as fallback
        listOf(
            SimpleChapter(1, "الفاتحة", 1),
            SimpleChapter(2, "البقرة", 2),
            SimpleChapter(3, "آل عمران", 3),
            SimpleChapter(4, "النساء", 4),
            SimpleChapter(5, "المائدة", 5),
            SimpleChapter(6, "الأنعام", 6),
            SimpleChapter(7, "الأعراف", 7),
            SimpleChapter(8, "الأنفال", 8),
            SimpleChapter(9, "التوبة", 9),
            SimpleChapter(10, "يونس", 10),
            SimpleChapter(11, "هود", 11),
            SimpleChapter(12, "يوسف", 12),
            SimpleChapter(13, "الرعد", 13),
            SimpleChapter(14, "إبراهيم", 14),
            SimpleChapter(15, "الحجر", 15),
            SimpleChapter(16, "النحل", 16),
            SimpleChapter(17, "الإسراء", 17),
            SimpleChapter(18, "الكهف", 18),
            SimpleChapter(19, "مريم", 19),
            SimpleChapter(20, "طه", 20),
            SimpleChapter(21, "الأنبياء", 21),
            SimpleChapter(22, "الحج", 22),
            SimpleChapter(23, "المؤمنون", 23),
            SimpleChapter(24, "النور", 24),
            SimpleChapter(25, "الفرقان", 25),
            SimpleChapter(26, "الشعراء", 26),
            SimpleChapter(27, "النمل", 27),
            SimpleChapter(28, "القصص", 28),
            SimpleChapter(29, "العنكبوت", 29),
            SimpleChapter(30, "الروم", 30),
            SimpleChapter(31, "لقمان", 31),
            SimpleChapter(32, "السجدة", 32),
            SimpleChapter(33, "الأحزاب", 33),
            SimpleChapter(34, "سبأ", 34),
            SimpleChapter(35, "فاطر", 35),
            SimpleChapter(36, "يس", 36),
            SimpleChapter(37, "الصافات", 37),
            SimpleChapter(38, "ص", 38),
            SimpleChapter(39, "الزمر", 39),
            SimpleChapter(40, "غافر", 40),
            SimpleChapter(41, "فصلت", 41),
            SimpleChapter(42, "الشورى", 42),
            SimpleChapter(43, "الزخرف", 43),
            SimpleChapter(44, "الدخان", 44),
            SimpleChapter(45, "الجاثية", 45),
            SimpleChapter(46, "الأحقاف", 46),
            SimpleChapter(47, "محمد", 47),
            SimpleChapter(48, "الفتح", 48),
            SimpleChapter(49, "الحجرات", 49),
            SimpleChapter(50, "ق", 50),
            SimpleChapter(51, "الذاريات", 51),
            SimpleChapter(52, "الطور", 52),
            SimpleChapter(53, "النجم", 53),
            SimpleChapter(54, "القمر", 54),
            SimpleChapter(55, "الرحمن", 55),
            SimpleChapter(56, "الواقعة", 56),
            SimpleChapter(57, "الحديد", 57),
            SimpleChapter(58, "المجادلة", 58),
            SimpleChapter(59, "الحشر", 59),
            SimpleChapter(60, "الممتحنة", 60),
            SimpleChapter(61, "الصف", 61),
            SimpleChapter(62, "الجمعة", 62),
            SimpleChapter(63, "المنافقون", 63),
            SimpleChapter(64, "التغابن", 64),
            SimpleChapter(65, "الطلاق", 65),
            SimpleChapter(66, "التحريم", 66),
            SimpleChapter(67, "الملك", 67),
            SimpleChapter(68, "القلم", 68),
            SimpleChapter(69, "الحاقة", 69),
            SimpleChapter(70, "المعارج", 70),
            SimpleChapter(71, "نوح", 71),
            SimpleChapter(72, "الجن", 72),
            SimpleChapter(73, "المزمل", 73),
            SimpleChapter(74, "المدثر", 74),
            SimpleChapter(75, "القيامة", 75),
            SimpleChapter(76, "الإنسان", 76),
            SimpleChapter(77, "المرسلات", 77),
            SimpleChapter(78, "النبأ", 78),
            SimpleChapter(79, "النازعات", 79),
            SimpleChapter(80, "عبس", 80),
            SimpleChapter(81, "التكوير", 81),
            SimpleChapter(82, "الانفطار", 82),
            SimpleChapter(83, "المطففين", 83),
            SimpleChapter(84, "الانشقاق", 84),
            SimpleChapter(85, "البروج", 85),
            SimpleChapter(86, "الطارق", 86),
            SimpleChapter(87, "الأعلى", 87),
            SimpleChapter(88, "الغاشية", 88),
            SimpleChapter(89, "الفجر", 89),
            SimpleChapter(90, "البلد", 90),
            SimpleChapter(91, "الشمس", 91),
            SimpleChapter(92, "الليل", 92),
            SimpleChapter(93, "الضحى", 93),
            SimpleChapter(94, "الشرح", 94),
            SimpleChapter(95, "التين", 95),
            SimpleChapter(96, "العلق", 96),
            SimpleChapter(97, "القدر", 97),
            SimpleChapter(98, "البينة", 98),
            SimpleChapter(99, "الزلزلة", 99),
            SimpleChapter(100, "العاديات", 100),
            SimpleChapter(101, "القارعة", 101),
            SimpleChapter(102, "التكاثر", 102),
            SimpleChapter(103, "العصر", 103),
            SimpleChapter(104, "الهمزة", 104),
            SimpleChapter(105, "الفيل", 105),
            SimpleChapter(106, "قريش", 106),
            SimpleChapter(107, "الماعون", 107),
            SimpleChapter(108, "الكوثر", 108),
            SimpleChapter(109, "الكافرون", 109),
            SimpleChapter(110, "النصر", 110),
            SimpleChapter(111, "المسد", 111),
            SimpleChapter(112, "الإخلاص", 112),
            SimpleChapter(113, "الفلق", 113),
            SimpleChapter(114, "الناس", 114)
        )
    }
    
    var selectedChapter by remember { 
        mutableStateOf(
            chapters.find { it.number == currentProgress.currentChapter } 
                ?: chapters.firstOrNull() 
                ?: SimpleChapter(1, "الفاتحة", 1)
        ) 
    }
    var verseNumber by remember { mutableStateOf("${currentProgress.currentVerse}") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val verse = verseNumber.toIntOrNull() ?: 1
                    onJump(selectedChapter.number, verse)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = IslamicColors.IslamicGreen
                )
            ) {
                Text("انتقل")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", color = IslamicColors.ArabicTextSecondary)
            }
        },
        title = {
            Text("الانتقال إلى سورة وآية")
        },
        text = {
            Column {
                var expanded by remember { mutableStateOf(false) }
                
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedChapter.displayName,
                        onValueChange = { },
                        readOnly = true,
                        label = { Text("اختر السورة") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = expanded
                            )
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        chapters.forEach { chapter ->
                            DropdownMenuItem(
                                text = { Text(chapter.displayName) },
                                onClick = {
                                    selectedChapter = chapter
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = verseNumber,
                    onValueChange = { verseNumber = it },
                    label = { Text("رقم الآية") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    )
}

// Loading, Error, and Empty Content Components
@Composable
private fun IslamicLoadingContent() {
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
                strokeWidth = 3.dp
            )
            Text(
                text = "جاري التحميل...",
                style = MaterialTheme.typography.bodyLarge,
                color = IslamicColors.ArabicTextSecondary
            )
        }
    }
}

@Composable
private fun IslamicErrorContent(
    error: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    Icons.Default.Error,
                    contentDescription = "خطأ",
                    tint = IslamicColors.WarningAmber,
                    modifier = Modifier.size(48.dp)
                )
                
                Text(
                    text = "حدث خطأ",
                    style = MaterialTheme.typography.headlineSmall,
                    color = IslamicColors.ArabicTextPrimary,
                    textAlign = TextAlign.Center
                )
                
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = IslamicColors.ArabicTextSecondary,
                    textAlign = TextAlign.Center
                )
                
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IslamicColors.IslamicGreen
                    )
                ) {
                    Text("إعادة المحاولة")
                }
            }
        }
    }
}

@Composable
private fun IslamicEmptyContent(
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                Icons.Default.BookmarkBorder,
                contentDescription = "فارغ",
                tint = IslamicColors.ArabicTextSecondary,
                modifier = Modifier.size(48.dp)
            )
            
            Text(
                text = "لا توجد آيات",
                style = MaterialTheme.typography.headlineSmall,
                color = IslamicColors.ArabicTextSecondary
            )
            
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = IslamicColors.IslamicGreen
                )
            ) {
                Text("إعادة المحاولة")
            }
        }
    }
}

// Islamic Verse and Tafsir Components
@Composable
private fun IslamicVerseCard(
    verseWithTafsir: VerseWithTafsir
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.CardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Verse reference header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = IslamicColors.IslamicGold.copy(alpha = 0.2f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, IslamicColors.IslamicGold.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "﴿ ${verseWithTafsir.verse.reference} ﴾",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = IslamicColors.DarkGold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
            
            // Decorative divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                IslamicColors.IslamicGold.copy(alpha = 0.1f),
                                IslamicColors.IslamicGold,
                                IslamicColors.IslamicGold.copy(alpha = 0.1f)
                            )
                        ),
                        shape = RoundedCornerShape(1.dp)
                    )
            )
            
            // Arabic verse text
            Text(
                text = verseWithTafsir.verse.arabicText,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 26.sp,
                    lineHeight = 48.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                ),
                color = IslamicColors.ArabicTextPrimary,
                modifier = Modifier.fillMaxWidth()
            )
            
            // Bottom decorative divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                IslamicColors.IslamicGold.copy(alpha = 0.1f),
                                IslamicColors.IslamicGold,
                                IslamicColors.IslamicGold.copy(alpha = 0.1f)
                            )
                        ),
                        shape = RoundedCornerShape(1.dp)
                    )
            )
        }
    }
}

@Composable
private fun IslamicTafsirSection(
    tafsirs: List<com.ahmedfouad.myquranapp.data.repository.SimpleTafsir>,
    verseReference: String
) {
    if (tafsirs.isEmpty()) return
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.SoftCream
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Tafsir header
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = IslamicColors.IslamicGreen.copy(alpha = 0.1f),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.MenuBook,
                        contentDescription = "التفسير",
                        tint = IslamicColors.IslamicGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "التفسير • Interpretation",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = IslamicColors.ArabicTextPrimary
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "${tafsirs.size} source${if (tafsirs.size > 1) "s" else ""}",
                        style = MaterialTheme.typography.labelMedium,
                        color = IslamicColors.ArabicTextSecondary
                    )
                }
            }
            
            // Group Tafsir by Book and create separate sections
            val tafsirsByBook = tafsirs.groupBy { it.bookTitle }
            
            tafsirsByBook.entries.forEachIndexed { bookIndex, (bookTitle, bookTafsirs) ->
                TafsirBookSection(
                    bookTitle = bookTitle,
                    author = bookTafsirs.first().author,
                    tafsirs = bookTafsirs,
                    isFirstBook = bookIndex == 0,
                    modifier = Modifier.fillMaxWidth()
                )
                
                // Spacer between different books
                if (bookIndex < tafsirsByBook.size - 1) {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TafsirCardWithToggle(
    tafsir: com.ahmedfouad.myquranapp.data.repository.SimpleTafsir,
    modifier: Modifier = Modifier
) {
    var showSummary by remember { mutableStateOf(false) }
    
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.CardBackground
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Source info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tafsir.bookTitle,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = IslamicColors.AccentBlue
                )
                if (!tafsir.author.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = IslamicColors.AccentBlue.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = tafsir.author!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = IslamicColors.AccentBlue,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Toggle for Summary/Full Text - Force show for testing until database has summary column
            TafsirSummaryToggle(
                showSummary = showSummary,
                onToggle = { showSummary = it },
                hasSummary = tafsir.hasSummary, // Now using actual database summary availability
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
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
                color = IslamicColors.ArabicTextSecondary
            )
        }
    }
}