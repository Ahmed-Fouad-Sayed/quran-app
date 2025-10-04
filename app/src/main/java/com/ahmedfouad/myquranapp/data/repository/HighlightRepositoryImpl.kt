package com.ahmedfouad.myquranapp.data.repository

import com.ahmedfouad.myquranapp.data.local.HighlightEntity
import com.ahmedfouad.myquranapp.data.local.QuranDatabase
import com.ahmedfouad.myquranapp.domain.model.*
import com.ahmedfouad.myquranapp.domain.repository.HighlightRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of HighlightRepository following defensive programming principles
 */
@Singleton
class HighlightRepositoryImpl @Inject constructor(
    private val database: QuranDatabase
) : HighlightRepository {
    
    private val highlightDao = database.highlightDao()
    
    override suspend fun getAllHighlights(): Flow<List<Highlight>> {
        return try {
            highlightDao.getAllHighlights().map { entities ->
                entities.map { it.toDomainModel() }
            }
        } catch (e: Exception) {
            throw HighlightDataException("Failed to fetch all highlights", e)
        }
    }
    
    override suspend fun getHighlightsByType(type: HighlightType): Flow<List<Highlight>> {
        return try {
            highlightDao.getHighlightsByType(type.name.lowercase()).map { entities ->
                entities.map { it.toDomainModel() }
            }
        } catch (e: Exception) {
            throw HighlightDataException("Failed to fetch highlights by type $type", e)
        }
    }
    
    override suspend fun getHighlightsForVerse(verseId: Long): Flow<List<Highlight>> {
        return try {
            validateVerseId(verseId)
            highlightDao.getHighlightsForVerse(verseId).map { entities ->
                entities.map { it.toDomainModel() }
            }
        } catch (e: Exception) {
            throw HighlightDataException("Failed to fetch highlights for verse $verseId", e)
        }
    }
    
    override suspend fun getHighlightsForTafsir(tafsirId: Long): Flow<List<Highlight>> {
        return try {
            validateTafsirId(tafsirId)
            highlightDao.getHighlightsForTafsir(tafsirId).map { entities ->
                entities.map { it.toDomainModel() }
            }
        } catch (e: Exception) {
            throw HighlightDataException("Failed to fetch highlights for tafsir $tafsirId", e)
        }
    }
    
    override suspend fun addHighlight(highlight: Highlight): Long {
        return try {
            validateHighlight(highlight)
            val entity = highlight.toEntity()
            highlightDao.insertHighlight(entity)
        } catch (e: Exception) {
            throw HighlightDataException("Failed to add highlight", e)
        }
    }
    
    override suspend fun updateHighlight(highlight: Highlight) {
        try {
            validateHighlight(highlight)
            require(highlight.id > 0) { "Highlight ID must be positive for updates" }
            
            val entity = highlight.toEntity()
            highlightDao.updateHighlight(entity)
        } catch (e: Exception) {
            throw HighlightDataException("Failed to update highlight", e)
        }
    }
    
    override suspend fun deleteHighlight(highlightId: Long) {
        try {
            validateHighlightId(highlightId)
            highlightDao.deleteHighlightById(highlightId)
        } catch (e: Exception) {
            throw HighlightDataException("Failed to delete highlight $highlightId", e)
        }
    }
    
    override suspend fun deleteAllHighlightsForVerse(verseId: Long) {
        try {
            validateVerseId(verseId)
            highlightDao.deleteAllHighlightsForVerse(verseId)
        } catch (e: Exception) {
            throw HighlightDataException("Failed to delete highlights for verse $verseId", e)
        }
    }
    
    override suspend fun deleteAllHighlightsForTafsir(tafsirId: Long) {
        try {
            validateTafsirId(tafsirId)
            highlightDao.deleteAllHighlightsForTafsir(tafsirId)
        } catch (e: Exception) {
            throw HighlightDataException("Failed to delete highlights for tafsir $tafsirId", e)
        }
    }
    
    override suspend fun getUsedColors(): List<String> {
        return try {
            highlightDao.getUsedColors()
        } catch (e: Exception) {
            throw HighlightDataException("Failed to fetch used colors", e)
        }
    }
    
    // Validation methods - defensive programming
    private fun validateHighlight(highlight: Highlight) {
        when (highlight.highlightType) {
            HighlightType.VERSE -> {
                require(highlight.verseId != null && highlight.verseId > 0) {
                    "Verse ID must be provided for verse highlights"
                }
                require(highlight.tafsirId == null) {
                    "Tafsir ID must be null for verse highlights"
                }
            }
            HighlightType.TAFSIR -> {
                require(highlight.tafsirId != null && highlight.tafsirId > 0) {
                    "Tafsir ID must be provided for tafsir highlights"
                }
                require(highlight.verseId == null) {
                    "Verse ID must be null for tafsir highlights"
                }
            }
        }
        
        // Validate position range if provided
        if (highlight.startPosition != null && highlight.endPosition != null) {
            require(highlight.startPosition >= 0) { "Start position must be non-negative" }
            require(highlight.endPosition > highlight.startPosition) {
                "End position must be greater than start position"
            }
        }
        
        // Validate color format
        require(highlight.color.matches(Regex("#[0-9A-Fa-f]{6}"))) {
            "Color must be in hex format (#RRGGBB)"
        }
    }
    
    private fun validateHighlightId(highlightId: Long) {
        require(highlightId > 0) { "Highlight ID must be positive" }
    }
    
    private fun validateVerseId(verseId: Long) {
        require(verseId > 0) { "Verse ID must be positive" }
    }
    
    private fun validateTafsirId(tafsirId: Long) {
        require(tafsirId > 0) { "Tafsir ID must be positive" }
    }
}

/**
 * Extension functions for model conversion
 */
private fun HighlightEntity.toDomainModel(): Highlight {
    return Highlight(
        id = this.id,
        verseId = this.verseId,
        tafsirId = this.tafsirId,
        highlightType = HighlightType.valueOf(this.highlightType.uppercase()),
        startPosition = this.startPosition,
        endPosition = this.endPosition,
        color = this.color,
        createdAt = parseTimestamp(this.createdAt)
    )
}

private fun Highlight.toEntity(): HighlightEntity {
    return HighlightEntity(
        id = this.id,
        verseId = this.verseId,
        tafsirId = this.tafsirId,
        highlightType = this.highlightType.name.lowercase(),
        startPosition = this.startPosition,
        endPosition = this.endPosition,
        color = this.color,
        createdAt = this.createdAt.toString() // Convert LocalDateTime to String
    )
}

/**
 * Helper function to parse database timestamp strings to LocalDateTime
 */
private fun parseTimestamp(timestamp: String?): java.time.LocalDateTime {
    return if (timestamp.isNullOrBlank()) {
        java.time.LocalDateTime.now()
    } else {
        try {
            when {
                timestamp.contains('T') -> java.time.LocalDateTime.parse(timestamp.substringBefore('.'))
                timestamp.contains(' ') -> java.time.LocalDateTime.parse(timestamp.replace(' ', 'T'))
                else -> java.time.LocalDateTime.now()
            }
        } catch (e: Exception) {
            java.time.LocalDateTime.now()
        }
    }
}

/**
 * Custom exception for highlight data operations
 */
class HighlightDataException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)
