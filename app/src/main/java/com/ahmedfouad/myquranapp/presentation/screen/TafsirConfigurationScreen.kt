package com.ahmedfouad.myquranapp.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedfouad.myquranapp.domain.model.TafsirSourceSelection
import com.ahmedfouad.myquranapp.presentation.theme.IslamicColors
import com.ahmedfouad.myquranapp.presentation.theme.PrimaryBackground
import com.ahmedfouad.myquranapp.presentation.theme.SecondaryBackground
import com.ahmedfouad.myquranapp.presentation.viewmodel.TafsirConfigurationViewModel
import com.ahmedfouad.myquranapp.presentation.viewmodel.TafsirConfigurationUiState

/**
 * Screen for configuring tafsir preferences
 * Allows users to select which tafsir sources they want to see when reading verses
 */
@Composable
fun TafsirConfigurationScreen(
    onBackPressed: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TafsirConfigurationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    Column(
        modifier = modifier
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
        // Header with back button
        TafsirConfigurationHeader(
            onBackPressed = onBackPressed,
            selectedCount = when (val state = uiState) {
                is TafsirConfigurationUiState.Success -> state.selectedSources.count { it.isSelected }
                else -> 0
            }
        )
        
        when (val state = uiState) {
            is TafsirConfigurationUiState.Loading -> {
                LoadingContent()
            }
            is TafsirConfigurationUiState.Error -> {
                ErrorContent(
                    error = state.message,
                    onRetry = { viewModel.loadTafsirSources() }
                )
            }
            is TafsirConfigurationUiState.Success -> {
                TafsirSourcesList(
                    sources = state.selectedSources,
                    onToggleSelection = { sourceId ->
                        viewModel.toggleSourceSelection(sourceId)
                    },
                    onSelectAll = { viewModel.selectAllSources() },
                    onSelectNone = { viewModel.selectNoSources() },
                    onResetToDefault = { viewModel.resetToDefault() },
                    modifier = Modifier.weight(1f)
                )
                
                // Action buttons
                TafsirConfigurationActions(
                    onSave = { 
                        viewModel.savePreferences()
                        onBackPressed()
                    },
                    onCancel = onBackPressed,
                    hasChanges = state.hasChanges
                )
            }
        }
    }
}

@Composable
private fun TafsirConfigurationHeader(
    onBackPressed: () -> Unit,
    selectedCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.HeaderBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackPressed,
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = IslamicColors.IslamicGold
                    )
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "رجوع",
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "إعدادات التفسير",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = IslamicColors.ArabicTextPrimary
                    )
                    
                    Text(
                        text = "اختر التفاسير المفضلة لديك",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IslamicColors.ArabicTextSecondary
                    )
                }
                
                // Selection count indicator
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = IslamicColors.IslamicGreen.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "المختار: $selectedCount",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = IslamicColors.IslamicGreen,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Decorative divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                IslamicColors.IslamicGold,
                                Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(1.dp)
                    )
            )
        }
    }
}

@Composable
private fun TafsirSourcesList(
    sources: List<TafsirSourceSelection>,
    onToggleSelection: (Long) -> Unit,
    onSelectAll: () -> Unit,
    onSelectNone: () -> Unit,
    onResetToDefault: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick action buttons
        item {
            QuickActionButtons(
                onSelectAll = onSelectAll,
                onSelectNone = onSelectNone,
                onResetToDefault = onResetToDefault
            )
        }
        
        // Sources list
        items(
            items = sources,
            key = { it.source.id }
        ) { sourceSelection ->
            TafsirSourceItem(
                sourceSelection = sourceSelection,
                onToggle = { onToggleSelection(sourceSelection.source.id) }
            )
        }
        
        // Bottom spacing
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun QuickActionButtons(
    onSelectAll: () -> Unit,
    onSelectNone: () -> Unit,
    onResetToDefault: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.SoftGreen
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "إجراءات سريعة",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = IslamicColors.DarkGreen,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onSelectAll,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = IslamicColors.IslamicGreen
                    ),
                    border = BorderStroke(1.dp, IslamicColors.IslamicGreen)
                ) {
                    Icon(
                        Icons.Default.SelectAll,
                        contentDescription = "اختيار الكل",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("اختيار الكل", fontSize = 12.sp)
                }
                
                OutlinedButton(
                    onClick = onSelectNone,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = IslamicColors.AccentBrown
                    ),
                    border = BorderStroke(1.dp, IslamicColors.AccentBrown)
                ) {
                    Icon(
                        Icons.Default.Deselect,
                        contentDescription = "إلغاء الكل",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إلغاء الكل", fontSize = 12.sp)
                }
                
                OutlinedButton(
                    onClick = onResetToDefault,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = IslamicColors.AccentBlue
                    ),
                    border = BorderStroke(1.dp, IslamicColors.AccentBlue)
                ) {
                    Icon(
                        Icons.Default.Restore,
                        contentDescription = "الافتراضي",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("افتراضي", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun TafsirSourceItem(
    sourceSelection: TafsirSourceSelection,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (sourceSelection.isSelected) 8.dp else 4.dp,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (sourceSelection.isSelected) {
                IslamicColors.IslamicGreen.copy(alpha = 0.1f)
            } else {
                IslamicColors.CardBackground
            }
        ),
        border = if (sourceSelection.isSelected) {
            BorderStroke(2.dp, IslamicColors.IslamicGreen.copy(alpha = 0.5f))
        } else {
            null
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = sourceSelection.isSelected,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = IslamicColors.IslamicGreen,
                    uncheckedColor = IslamicColors.ArabicTextSecondary,
                    checkmarkColor = Color.White
                )
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sourceSelection.source.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (sourceSelection.isSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (sourceSelection.isSelected) {
                        IslamicColors.IslamicGreen
                    } else {
                        IslamicColors.ArabicTextPrimary
                    }
                )
                
                if (!sourceSelection.source.author.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "المؤلف: ${sourceSelection.source.author}",
                        style = MaterialTheme.typography.bodySmall,
                        color = IslamicColors.ArabicTextSecondary
                    )
                }
                
                if (!sourceSelection.source.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = sourceSelection.source.description!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = IslamicColors.ArabicTextSecondary.copy(alpha = 0.8f),
                        maxLines = 2
                    )
                }
            }
            
            if (sourceSelection.isSelected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "محدد",
                    tint = IslamicColors.IslamicGreen,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun TafsirConfigurationActions(
    onSave: () -> Unit,
    onCancel: () -> Unit,
    hasChanges: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        colors = CardDefaults.cardColors(
            containerColor = IslamicColors.HeaderBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = IslamicColors.ArabicTextSecondary
                )
            ) {
                Icon(
                    Icons.Default.Cancel,
                    contentDescription = "إلغاء"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("إلغاء")
            }
            
            Button(
                onClick = onSave,
                modifier = Modifier.weight(1f),
                enabled = hasChanges,
                colors = ButtonDefaults.buttonColors(
                    containerColor = IslamicColors.IslamicGreen,
                    disabledContainerColor = IslamicColors.IslamicGreen.copy(alpha = 0.5f)
                )
            ) {
                Icon(
                    Icons.Default.Save,
                    contentDescription = "حفظ"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("حفظ التغييرات")
            }
        }
    }
}

@Composable
private fun LoadingContent() {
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
                text = "جاري تحميل مصادر التفسير...",
                style = MaterialTheme.typography.bodyLarge,
                color = IslamicColors.ArabicTextSecondary
            )
        }
    }
}

@Composable
private fun ErrorContent(
    error: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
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
                    text = "خطأ في تحميل مصادر التفسير",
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
}
