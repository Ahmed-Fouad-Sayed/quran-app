package com.ahmedfouad.myquranapp.domain.repository

import com.ahmedfouad.myquranapp.domain.model.Highlight
import com.ahmedfouad.myquranapp.domain.model.HighlightType
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for highlight operations
 */
interface HighlightRepository {
    
    suspend fun getAllHighlights(): Flow<List<Highlight>>
    suspend fun getHighlightsByType(type: HighlightType): Flow<List<Highlight>>
    suspend fun getHighlightsForVerse(verseId: Long): Flow<List<Highlight>>
    suspend fun getHighlightsForTafsir(tafsirId: Long): Flow<List<Highlight>>
    
    suspend fun addHighlight(highlight: Highlight): Long
    suspend fun updateHighlight(highlight: Highlight)
    suspend fun deleteHighlight(highlightId: Long)
    suspend fun deleteAllHighlightsForVerse(verseId: Long)
    suspend fun deleteAllHighlightsForTafsir(tafsirId: Long)
    
    // Highlight colors management
    suspend fun getUsedColors(): List<String>
}
