package com.ahmedfouad.myquranapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahmedfouad.myquranapp.data.preferences.TafsirPreferencesManager
import com.ahmedfouad.myquranapp.data.repository.SimpleVerseReader
import com.ahmedfouad.myquranapp.domain.model.TafsirPreferences
import com.ahmedfouad.myquranapp.domain.model.TafsirSource
import com.ahmedfouad.myquranapp.domain.model.TafsirSourceSelection
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for TafsirConfigurationScreen
 * Handles loading tafsir sources, managing selections, and saving preferences
 */
@HiltViewModel
class TafsirConfigurationViewModel @Inject constructor(
    private val verseReader: SimpleVerseReader,
    private val preferencesManager: TafsirPreferencesManager
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<TafsirConfigurationUiState>(TafsirConfigurationUiState.Loading)
    val uiState: StateFlow<TafsirConfigurationUiState> = _uiState.asStateFlow()
    
    private var originalPreferences: TafsirPreferences? = null
    
    init {
        loadTafsirSources()
    }
    
    fun loadTafsirSources() {
        viewModelScope.launch {
            _uiState.value = TafsirConfigurationUiState.Loading
            
            try {
                // Get current preferences
                val currentPreferences = preferencesManager.getCurrentPreferences()
                originalPreferences = currentPreferences
                
                // Get all available tafsir sources
                val sources = verseReader.getAllTafsirSources()
                
                if (sources.isEmpty()) {
                    _uiState.value = TafsirConfigurationUiState.Error("لا توجد مصادر تفسير متاحة")
                    return@launch
                }
                
                // Convert to domain models and create selections
                val sourceSelections = sources.map { simpleTafsirSource ->
                    val tafsirSource = TafsirSource(
                        id = simpleTafsirSource.id,
                        name = simpleTafsirSource.name,
                        author = simpleTafsirSource.author,
                        description = simpleTafsirSource.description
                    )
                    
                    TafsirSourceSelection(
                        source = tafsirSource,
                        isSelected = currentPreferences.selectedTafsirIds.contains(simpleTafsirSource.id)
                    )
                }
                
                _uiState.value = TafsirConfigurationUiState.Success(
                    selectedSources = sourceSelections,
                    hasChanges = false
                )
                
            } catch (e: Exception) {
                _uiState.value = TafsirConfigurationUiState.Error(
                    "خطأ في تحميل مصادر التفسير: ${e.localizedMessage ?: "خطأ غير معروف"}"
                )
            }
        }
    }
    
    fun toggleSourceSelection(sourceId: Long) {
        val currentState = _uiState.value
        if (currentState !is TafsirConfigurationUiState.Success) return
        
        val updatedSources = currentState.selectedSources.map { selection ->
            if (selection.source.id == sourceId) {
                selection.copy(isSelected = !selection.isSelected)
            } else {
                selection
            }
        }
        
        _uiState.value = currentState.copy(
            selectedSources = updatedSources,
            hasChanges = hasChangesFromOriginal(updatedSources)
        )
    }
    
    fun selectAllSources() {
        val currentState = _uiState.value
        if (currentState !is TafsirConfigurationUiState.Success) return
        
        val updatedSources = currentState.selectedSources.map { selection ->
            selection.copy(isSelected = true)
        }
        
        _uiState.value = currentState.copy(
            selectedSources = updatedSources,
            hasChanges = hasChangesFromOriginal(updatedSources)
        )
    }
    
    fun selectNoSources() {
        val currentState = _uiState.value
        if (currentState !is TafsirConfigurationUiState.Success) return
        
        val updatedSources = currentState.selectedSources.map { selection ->
            selection.copy(isSelected = false)
        }
        
        _uiState.value = currentState.copy(
            selectedSources = updatedSources,
            hasChanges = hasChangesFromOriginal(updatedSources)
        )
    }
    
    fun resetToDefault() {
        val currentState = _uiState.value
        if (currentState !is TafsirConfigurationUiState.Success) return
        
        val defaultIds = TafsirPreferences.DEFAULT_TAFSIR_IDS
        val updatedSources = currentState.selectedSources.map { selection ->
            selection.copy(isSelected = defaultIds.contains(selection.source.id))
        }
        
        _uiState.value = currentState.copy(
            selectedSources = updatedSources,
            hasChanges = hasChangesFromOriginal(updatedSources)
        )
    }
    
    fun savePreferences() {
        val currentState = _uiState.value
        if (currentState !is TafsirConfigurationUiState.Success) return
        
        viewModelScope.launch {
            try {
                val selectedIds = currentState.selectedSources
                    .filter { it.isSelected }
                    .map { it.source.id }
                    .toSet()
                
                val newPreferences = TafsirPreferences(
                    selectedTafsirIds = selectedIds,
                    showAllIfEmpty = selectedIds.isEmpty(), // Show all if none selected
                    maxTafsirsPerVerse = originalPreferences?.maxTafsirsPerVerse ?: 10
                )
                
                preferencesManager.updatePreferences(newPreferences)
                
                // Update original preferences after successful save
                originalPreferences = newPreferences
                
                // Mark as no changes after save
                _uiState.value = currentState.copy(hasChanges = false)
                
            } catch (e: Exception) {
                // Could show a snackbar or error state here
                // For now, just log the error
                e.printStackTrace()
            }
        }
    }
    
    private fun hasChangesFromOriginal(selections: List<TafsirSourceSelection>): Boolean {
        val originalSelectedIds = originalPreferences?.selectedTafsirIds ?: emptySet()
        val currentSelectedIds = selections
            .filter { it.isSelected }
            .map { it.source.id }
            .toSet()
        
        return originalSelectedIds != currentSelectedIds
    }
}

/**
 * UI State for TafsirConfigurationScreen
 */
sealed class TafsirConfigurationUiState {
    object Loading : TafsirConfigurationUiState()
    
    data class Error(
        val message: String
    ) : TafsirConfigurationUiState()
    
    data class Success(
        val selectedSources: List<TafsirSourceSelection>,
        val hasChanges: Boolean
    ) : TafsirConfigurationUiState()
}
