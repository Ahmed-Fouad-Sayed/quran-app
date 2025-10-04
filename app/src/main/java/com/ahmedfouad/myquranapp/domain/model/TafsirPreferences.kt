package com.ahmedfouad.myquranapp.domain.model

/**
 * Domain model representing user preferences for tafsir filtering
 * 
 * @property selectedTafsirIds List of tafsir book IDs that the user wants to see
 * @property showAllIfEmpty Whether to show all tafsirs when no specific ones are selected
 * @property maxTafsirsPerVerse Maximum number of tafsirs to show per verse (fallback)
 */
data class TafsirPreferences(
    val selectedTafsirIds: Set<Long> = emptySet(),
    val showAllIfEmpty: Boolean = true,
    val maxTafsirsPerVerse: Int = 10 // Reasonable default, can be adjusted
) {
    companion object {
        val DEFAULT = TafsirPreferences()
        
        /**
         * Default tafsir IDs to show when user hasn't configured preferences
         * These correspond to popular/commonly used tafsirs
         */
        val DEFAULT_TAFSIR_IDS = setOf(1L, 2L, 3L) // Adjust based on your database
    }
    
    /**
     * Returns the effective tafsir IDs to use for filtering
     * If no specific tafsirs are selected and showAllIfEmpty is true,
     * returns empty set (which means show all)
     * If no specific tafsirs are selected and showAllIfEmpty is false,
     * returns default tafsir IDs
     */
    val effectiveSelectedIds: Set<Long>
        get() = when {
            selectedTafsirIds.isNotEmpty() -> selectedTafsirIds
            showAllIfEmpty -> emptySet() // Empty means show all
            else -> DEFAULT_TAFSIR_IDS
        }
    
    /**
     * Whether the preferences indicate all tafsirs should be shown
     */
    val shouldShowAllTafsirs: Boolean
        get() = selectedTafsirIds.isEmpty() && showAllIfEmpty
}

/**
 * Represents a tafsir source with selection status for UI purposes
 */
data class TafsirSourceSelection(
    val source: TafsirSource,
    val isSelected: Boolean
) {
    val displayName: String
        get() = if (source.author.isNullOrBlank()) {
            source.name
        } else {
            "${source.name} - ${source.author}"
        }
}
