package com.ahmedfouad.myquranapp.domain.model

import java.time.LocalDateTime

/**
 * Domain model representing a text highlight for verses or tafsirs
 * 
 * @property id Unique identifier for the highlight
 * @property verseId Optional verse ID (for verse highlights)
 * @property tafsirId Optional tafsir ID (for tafsir highlights)
 * @property highlightType Type of highlight (verse or tafsir)
 * @property startPosition Start character position of the highlight (optional for full verse/tafsir)
 * @property endPosition End character position of the highlight (optional for full verse/tafsir)
 * @property color Highlight color in hex format
 * @property createdAt Timestamp when highlight was created
 */
data class Highlight(
    val id: Long = 0,
    val verseId: Long? = null,
    val tafsirId: Long? = null,
    val highlightType: HighlightType,
    val startPosition: Int? = null,
    val endPosition: Int? = null,
    val color: String = "#D4AF37", // Default Islamic gold color
    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    init {
        when (highlightType) {
            HighlightType.VERSE -> {
                require(verseId != null && verseId > 0) { "Verse ID must be provided for verse highlights" }
                require(tafsirId == null) { "Tafsir ID must be null for verse highlights" }
            }
            HighlightType.TAFSIR -> {
                require(tafsirId != null && tafsirId > 0) { "Tafsir ID must be provided for tafsir highlights" }
                require(verseId == null) { "Verse ID must be null for tafsir highlights" }
            }
        }
        
        // Validate position range if provided
        if (startPosition != null && endPosition != null) {
            require(startPosition >= 0) { "Start position must be non-negative" }
            require(endPosition > startPosition) { "End position must be greater than start position" }
        }
        
        // Validate color format
        require(color.matches(Regex("#[0-9A-Fa-f]{6}"))) { "Color must be in hex format (#RRGGBB)" }
    }
    
    /**
     * Checks if this is a partial text highlight (has position range)
     */
    val isPartialHighlight: Boolean
        get() = startPosition != null && endPosition != null
    
    /**
     * Checks if this is a full text highlight (entire verse/tafsir)
     */
    val isFullHighlight: Boolean
        get() = !isPartialHighlight
}

/**
 * Enum representing the type of highlight
 */
enum class HighlightType {
    VERSE,
    TAFSIR
}

/**
 * Predefined highlight colors following the Islamic design theme
 */
object HighlightColors {
    const val GOLD = "#D4AF37"
    const val LIGHT_GOLD = "#F4E4BC"
    const val DEEP_BLUE = "#1E3A8A"
    const val LIGHT_BLUE = "#BFDBFE"
    const val TEAL = "#0D9488"
    const val LIGHT_TEAL = "#CCFBF1"
    
    val ALL_COLORS = listOf(GOLD, LIGHT_GOLD, DEEP_BLUE, LIGHT_BLUE, TEAL, LIGHT_TEAL)
}
