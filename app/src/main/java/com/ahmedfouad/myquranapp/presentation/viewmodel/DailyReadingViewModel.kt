package com.ahmedfouad.myquranapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahmedfouad.myquranapp.domain.model.DailyReading
import com.ahmedfouad.myquranapp.domain.usecase.GetDailyReadingUseCase
import com.ahmedfouad.myquranapp.domain.usecase.ManageBookmarksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/**
 * ViewModel for the Daily Reading screen
 * Manages UI state and coordinates with use cases
 */
@HiltViewModel
class DailyReadingViewModel @Inject constructor(
    private val getDailyReadingUseCase: GetDailyReadingUseCase,
    private val manageBookmarksUseCase: ManageBookmarksUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<DailyReadingUiState>(DailyReadingUiState(isLoading = true))
    val uiState: StateFlow<DailyReadingUiState> = _uiState.asStateFlow()
    
    private var currentDate = LocalDate.now()
    private var showTafsirFilter = false
    
    init {
        loadTodayReading()
    }
    
    /**
     * Load today's daily reading
     */
    fun loadTodayReading() {
        currentDate = LocalDate.now()
        loadDailyReading(currentDate)
    }
    
    /**
     * Load previous day's reading
     */
    fun loadPreviousDay() {
        currentDate = currentDate.minusDays(1)
        loadDailyReading(currentDate)
    }
    
    /**
     * Load next day's reading
     */
    fun loadNextDay() {
        currentDate = currentDate.plusDays(1)
        loadDailyReading(currentDate)
    }
    
    /**
     * Toggle tafsir filter visibility
     */
    fun toggleTafsirFilter() {
        showTafsirFilter = !showTafsirFilter
        // Emit current state with updated filter visibility
        _uiState.value = _uiState.value.copy(showTafsirFilter = showTafsirFilter)
    }
    
    /**
     * Bookmark a verse
     */
    fun bookmarkVerse(verseId: Long) {
        viewModelScope.launch {
            try {
                val result = manageBookmarksUseCase.bookmarkVerse(verseId)
                result.fold(
                    onSuccess = {
                        // Show success message or update UI state
                        showBookmarkSuccess("Verse bookmarked successfully")
                    },
                    onFailure = { exception ->
                        showBookmarkError(exception.message ?: "Failed to bookmark verse")
                    }
                )
            } catch (e: Exception) {
                showBookmarkError(e.message ?: "Failed to bookmark verse")
            }
        }
    }
    
    /**
     * Bookmark a tafsir
     */
    fun bookmarkTafsir(tafsirId: Long) {
        viewModelScope.launch {
            try {
                val result = manageBookmarksUseCase.bookmarkTafsir(tafsirId)
                result.fold(
                    onSuccess = {
                        showBookmarkSuccess("Tafsir bookmarked successfully")
                    },
                    onFailure = { exception ->
                        showBookmarkError(exception.message ?: "Failed to bookmark tafsir")
                    }
                )
            } catch (e: Exception) {
                showBookmarkError(e.message ?: "Failed to bookmark tafsir")
            }
        }
    }
    
    /**
     * Load daily reading for a specific date
     */
    private fun loadDailyReading(date: LocalDate) {
        _uiState.value = _uiState.value.copy(isLoading = true)
        
        viewModelScope.launch {
            try {
                val result = getDailyReadingUseCase.getDailyReading(date)
                result.fold(
                    onSuccess = { dailyReading ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            dailyReading = dailyReading,
                            error = null
                        )
                    },
                    onFailure = { exception ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = exception.message ?: "Failed to load daily reading"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }
    
    private fun showBookmarkSuccess(message: String) {
        // In a real implementation, you might want to show a snackbar or toast
        // For now, we'll just log the success
        println("Bookmark success: $message")
    }
    
    private fun showBookmarkError(message: String) {
        // In a real implementation, you might want to show a snackbar or toast
        // For now, we'll just log the error
        println("Bookmark error: $message")
    }
}

/**
 * UI State for the Daily Reading screen
 */
data class DailyReadingUiState(
    val isLoading: Boolean = false,
    val dailyReading: DailyReading? = null,
    val error: String? = null,
    val showTafsirFilter: Boolean = false,
    val selectedTafsirSources: Set<String> = emptySet(),
    val isRefreshing: Boolean = false
)
