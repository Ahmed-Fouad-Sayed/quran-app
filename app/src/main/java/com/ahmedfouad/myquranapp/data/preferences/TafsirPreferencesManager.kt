package com.ahmedfouad.myquranapp.data.preferences

import android.content.Context
import android.content.SharedPreferences
import com.ahmedfouad.myquranapp.domain.model.TafsirPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages user preferences for tafsir filtering and display
 * Uses SharedPreferences for persistence and provides reactive updates via Flow
 */
@Singleton
class TafsirPreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val PREFS_NAME = "tafsir_preferences"
        private const val KEY_SELECTED_TAFSIR_IDS = "selected_tafsir_ids"
        private const val KEY_SHOW_ALL_IF_EMPTY = "show_all_if_empty"
        private const val KEY_MAX_TAFSIRS_PER_VERSE = "max_tafsirs_per_verse"
        private const val DELIMITER = ","
    }
    
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )
    
    private val _preferencesFlow = MutableStateFlow(loadPreferences())
    val preferencesFlow: Flow<TafsirPreferences> = _preferencesFlow.asStateFlow()
    
    /**
     * Get current tafsir preferences
     */
    fun getCurrentPreferences(): TafsirPreferences = _preferencesFlow.value
    
    /**
     * Update tafsir preferences
     */
    suspend fun updatePreferences(preferences: TafsirPreferences) {
        savePreferences(preferences)
        _preferencesFlow.value = preferences
    }
    
    /**
     * Update only selected tafsir IDs
     */
    suspend fun updateSelectedTafsirs(selectedIds: Set<Long>) {
        val currentPrefs = getCurrentPreferences()
        val updatedPrefs = currentPrefs.copy(selectedTafsirIds = selectedIds)
        updatePreferences(updatedPrefs)
    }
    
    /**
     * Toggle selection of a specific tafsir
     */
    suspend fun toggleTafsirSelection(tafsirId: Long) {
        val currentPrefs = getCurrentPreferences()
        val updatedIds = if (currentPrefs.selectedTafsirIds.contains(tafsirId)) {
            currentPrefs.selectedTafsirIds - tafsirId
        } else {
            currentPrefs.selectedTafsirIds + tafsirId
        }
        updateSelectedTafsirs(updatedIds)
    }
    
    /**
     * Reset preferences to default
     */
    suspend fun resetToDefault() {
        updatePreferences(TafsirPreferences.DEFAULT)
    }
    
    /**
     * Set whether to show all tafsirs when none are specifically selected
     */
    suspend fun setShowAllIfEmpty(showAll: Boolean) {
        val currentPrefs = getCurrentPreferences()
        val updatedPrefs = currentPrefs.copy(showAllIfEmpty = showAll)
        updatePreferences(updatedPrefs)
    }
    
    /**
     * Set maximum number of tafsirs to show per verse
     */
    suspend fun setMaxTafsirsPerVerse(maxCount: Int) {
        val currentPrefs = getCurrentPreferences()
        val updatedPrefs = currentPrefs.copy(maxTafsirsPerVerse = maxCount)
        updatePreferences(updatedPrefs)
    }
    
    /**
     * Check if a specific tafsir is selected
     */
    fun isTafsirSelected(tafsirId: Long): Boolean {
        return getCurrentPreferences().selectedTafsirIds.contains(tafsirId)
    }
    
    /**
     * Get count of selected tafsirs
     */
    fun getSelectedTafsirsCount(): Int {
        return getCurrentPreferences().selectedTafsirIds.size
    }
    
    private fun loadPreferences(): TafsirPreferences {
        val selectedIdsString = sharedPreferences.getString(KEY_SELECTED_TAFSIR_IDS, "")
        val selectedIds = if (selectedIdsString.isNullOrEmpty()) {
            emptySet()
        } else {
            selectedIdsString.split(DELIMITER)
                .mapNotNull { it.toLongOrNull() }
                .toSet()
        }
        
        val showAllIfEmpty = sharedPreferences.getBoolean(KEY_SHOW_ALL_IF_EMPTY, true)
        val maxTafsirsPerVerse = sharedPreferences.getInt(KEY_MAX_TAFSIRS_PER_VERSE, 10)
        
        return TafsirPreferences(
            selectedTafsirIds = selectedIds,
            showAllIfEmpty = showAllIfEmpty,
            maxTafsirsPerVerse = maxTafsirsPerVerse
        )
    }
    
    private fun savePreferences(preferences: TafsirPreferences) {
        val selectedIdsString = preferences.selectedTafsirIds.joinToString(DELIMITER)
        
        sharedPreferences.edit().apply {
            putString(KEY_SELECTED_TAFSIR_IDS, selectedIdsString)
            putBoolean(KEY_SHOW_ALL_IF_EMPTY, preferences.showAllIfEmpty)
            putInt(KEY_MAX_TAFSIRS_PER_VERSE, preferences.maxTafsirsPerVerse)
            apply()
        }
    }
}
