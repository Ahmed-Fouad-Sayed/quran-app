package com.ahmedfouad.myquranapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahmedfouad.myquranapp.domain.usecase.GetSimpleReadingUseCase
import com.ahmedfouad.myquranapp.domain.usecase.SimpleReading
import com.ahmedfouad.myquranapp.service.DailyReminderService
import com.ahmedfouad.myquranapp.data.repository.DailyReadingStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

/**
 * Simple ViewModel for reading verses without complex dependencies
 * Bypasses Room database schema validation issues
 */
@HiltViewModel
class SimpleReadingViewModel @Inject constructor(
    private val getSimpleReadingUseCase: GetSimpleReadingUseCase,
    val dailyReminderService: DailyReminderService
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<SimpleReadingUiState>(
        SimpleReadingUiState(isLoading = true)
    )
    
    private val _dailyStats = MutableStateFlow(dailyReminderService.getDailyStats())
    private val _readingStreak = MutableStateFlow(dailyReminderService.getReadingStreak())
    private val _notificationsEnabled = MutableStateFlow(dailyReminderService.areNotificationsEnabled())
    
    val uiState: StateFlow<SimpleReadingUiState> = combine(
        _uiState,
        _dailyStats,
        _readingStreak,
        _notificationsEnabled
    ) { uiState, dailyStats, streak, notificationsEnabled ->
        uiState.copy(
            dailyStats = dailyStats,
            readingStreak = streak,
            notificationsEnabled = notificationsEnabled
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, _uiState.value)
    
    init {
        loadReading()
    }
    
    /**
     * Load current reading batch
     * Enhanced with proper error handling and timeout
     */
    fun loadReading() {
        viewModelScope.launch {
            // Set loading state
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                // Add timeout to prevent infinite loading
                val reading = kotlinx.coroutines.withTimeoutOrNull(10000) {
                    getSimpleReadingUseCase.getNextReading()
                }
                
                if (reading != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        reading = reading,
                        error = if (reading.isEmpty) "No verses available" else null
                    )
                } else {
                    // Timeout occurred
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Loading timeout - please check your database file"
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("SimpleReadingViewModel", "Error loading reading", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load reading: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Mark current batch as completed (user clicked "Mark as Done")
     * Only then load next batch
     */
    fun markBatchAsCompleted() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val newReading = withTimeoutOrNull(5000) {
                    getSimpleReadingUseCase.markBatchAsCompleted()
                }
                
                if (newReading != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        reading = newReading,
                        error = if (newReading.isEmpty) "No more verses available" else null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Timeout marking batch as completed"
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("SimpleReadingViewModel", "Error marking batch completed", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to mark batch as completed: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Mark single verse as completed (user clicked "Mark Verse as Done")
     */
    fun markVerseAsCompleted() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val newReading = withTimeoutOrNull(5000) {
                    getSimpleReadingUseCase.markVerseAsCompleted()
                }
                
                if (newReading != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        reading = newReading,
                        error = if (newReading.isEmpty) "No more verses available" else null
                    )
                    // Record single verse completed for daily progress
                    dailyReminderService.recordVersesRead(1)
                    // Update daily stats
                    updateDailyStats()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Timeout marking verse as completed"
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("SimpleReadingViewModel", "Error marking verse completed", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to mark verse as completed: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Jump to specific chapter by name and verse
     */
    fun jumpToChapterAndVerse(chapterName: String, verseNumber: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val reading = withTimeoutOrNull(5000) {
                    getSimpleReadingUseCase.jumpToChapterAndVerse(chapterName, verseNumber)
                }
                
                if (reading != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        reading = reading,
                        error = if (reading.isEmpty) "No verses found" else null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Timeout jumping to chapter $chapterName"
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("SimpleReadingViewModel", "Error jumping to chapter", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to jump to chapter $chapterName: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Jump to specific chapter and verse (legacy method for backwards compatibility)
     */
    fun jumpToChapterAndVerse(chapterNumber: Int, verseNumber: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val reading = withTimeoutOrNull(5000) {
                    getSimpleReadingUseCase.jumpToChapterAndVerse(chapterNumber, verseNumber)
                }
                
                if (reading != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        reading = reading,
                        error = if (reading.isEmpty) "No verses found" else null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Timeout jumping to chapter $chapterNumber"
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("SimpleReadingViewModel", "Error jumping to chapter", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to jump to chapter $chapterNumber: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Reset progress to beginning
     */
    fun resetProgress() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val reading = withTimeoutOrNull(5000) {
                    getSimpleReadingUseCase.resetProgress()
                }
                
                if (reading != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        reading = reading,
                        error = if (reading.isEmpty) "No verses found" else null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Timeout resetting progress"
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("SimpleReadingViewModel", "Error resetting progress", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to reset progress: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Retry loading reading
     */
    fun retry() {
        loadReading()
    }
    
    /**
     * Clear error message
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    /**
     * Toggle notification settings
     */
    fun toggleNotifications(enabled: Boolean) {
        dailyReminderService.setNotificationsEnabled(enabled)
        _notificationsEnabled.value = enabled
    }
    
    /**
     * Update daily stats
     */
    private fun updateDailyStats() {
        _dailyStats.value = dailyReminderService.getDailyStats()
        _readingStreak.value = dailyReminderService.getReadingStreak()
    }
    
    /**
     * Force update daily stats (for refresh)
     */
    fun refreshDailyStats() {
        updateDailyStats()
    }
    
    /**
     * Show notification settings
     */
    fun showNotificationSettings() {
        // TODO: Implement notification settings dialog
    }
}

/**
 * UI State for Simple Reading
 */
data class SimpleReadingUiState(
    val isLoading: Boolean = false,
    val reading: SimpleReading? = null,
    val error: String? = null,
    val dailyStats: DailyReadingStats? = null,
    val readingStreak: Int = 0,
    val notificationsEnabled: Boolean = true
) {
    val hasData: Boolean get() = reading != null && !reading.isEmpty
    val showError: Boolean get() = error != null
}
