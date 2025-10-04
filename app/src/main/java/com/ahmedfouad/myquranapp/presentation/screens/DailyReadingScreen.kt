package com.ahmedfouad.myquranapp.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedfouad.myquranapp.domain.model.DailyReading
import com.ahmedfouad.myquranapp.domain.model.TafsirWithSource
import com.ahmedfouad.myquranapp.domain.model.Verse
import com.ahmedfouad.myquranapp.presentation.components.IslamicCard
import com.ahmedfouad.myquranapp.presentation.components.VerseCard
import com.ahmedfouad.myquranapp.presentation.components.TafsirCard
import com.ahmedfouad.myquranapp.presentation.theme.*
import com.ahmedfouad.myquranapp.presentation.viewmodel.DailyReadingViewModel
import com.ahmedfouad.myquranapp.presentation.viewmodel.DailyReadingUiState
import java.time.format.DateTimeFormatter

/**
 * Main screen for displaying daily Quran reading with 20 verses and aggregated tafsirs
 * Following minimalistic Islamic design principles
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyReadingScreen(
    viewModel: DailyReadingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PrimaryBackground,
                        SecondaryBackground
                    )
                )
            )
    ) {
        // Top App Bar
        TopAppBar(
            title = {
                Text(
                    text = "My Quran App",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = IslamicGold.copy(alpha = 0.1f),
                titleContentColor = DarkText
            ),
            actions = {
                IconButton(onClick = { viewModel.toggleTafsirFilter() }) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filter Tafsirs",
                        tint = DeepTealGreen
                    )
                }
            }
        )
        
        when {
            uiState.isLoading -> {
                LoadingScreen()
            }
            uiState.error != null -> {
                ErrorScreen(
                    message = uiState.error!!, // Safe because we checked null above
                    onRetry = { viewModel.loadTodayReading() }
                )
            }
            uiState.dailyReading != null -> {
                DailyReadingContent(
                    dailyReading = uiState.dailyReading!!, // Safe because we checked null above
                    onPreviousDay = { viewModel.loadPreviousDay() },
                    onNextDay = { viewModel.loadNextDay() },
                    onBookmarkVerse = { verseId -> viewModel.bookmarkVerse(verseId) },
                    onBookmarkTafsir = { tafsirId -> viewModel.bookmarkTafsir(tafsirId) }
                )
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                color = IslamicGold,
                strokeWidth = 3.dp
            )
            Text(
                text = "Loading today's reading...",
                style = MaterialTheme.typography.bodyMedium,
                color = MediumText
            )
        }
    }
}

@Composable
private fun ErrorScreen(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "Something went wrong",
                style = MaterialTheme.typography.titleMedium,
                color = DarkText,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MediumText,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = IslamicGold
                )
            ) {
                Text(
                    text = "Retry",
                    color = DarkText,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun DailyReadingContent(
    dailyReading: DailyReading,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onBookmarkVerse: (Long) -> Unit,
    onBookmarkTafsir: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Date Header with Navigation
        item {
            DateNavigationHeader(
                date = dailyReading.date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")),
                verseRange = dailyReading.verseRange,
                onPreviousDay = onPreviousDay,
                onNextDay = onNextDay
            )
        }
        
        // Verses with Tafsirs
        items(dailyReading.verses) { verse ->
            VerseWithTafsirSection(
                verse = verse,
                tafsirs = dailyReading.getTafsirsForVerse(verse.id),
                onBookmarkVerse = onBookmarkVerse,
                onBookmarkTafsir = onBookmarkTafsir
            )
        }
    }
}

@Composable
private fun DateNavigationHeader(
    date: String,
    verseRange: String,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit
) {
    IslamicCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = date,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                ),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Verses $verseRange",
                style = MaterialTheme.typography.bodyMedium,
                color = MediumText,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onPreviousDay,
                    modifier = Modifier
                        .background(
                            IslamicGold.copy(alpha = 0.1f),
                            RoundedCornerShape(12.dp)
                        )
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NavigateBefore,
                        contentDescription = "Previous Day",
                        tint = DeepTealGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                Text(
                    text = "Today's Reading",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = DeepTealGreen
                )
                )
                
                IconButton(
                    onClick = onNextDay,
                    modifier = Modifier
                        .background(
                            IslamicGold.copy(alpha = 0.1f),
                            RoundedCornerShape(12.dp)
                        )
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NavigateNext,
                        contentDescription = "Next Day",
                        tint = DeepTealGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VerseWithTafsirSection(
    verse: Verse,
    tafsirs: List<TafsirWithSource>,
    onBookmarkVerse: (Long) -> Unit,
    onBookmarkTafsir: (Long) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Verse Card
        VerseCard(
            verse = verse,
            onBookmark = { onBookmarkVerse(verse.id) }
        )
        
        // Tafsir Cards
        if (tafsirs.isNotEmpty()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tafsirs.forEach { tafsirWithSource ->
                    TafsirCard(
                        tafsirWithSource = tafsirWithSource,
                        onBookmark = { onBookmarkTafsir(tafsirWithSource.tafsir.id) }
                    )
                }
            }
        }
    }
}
