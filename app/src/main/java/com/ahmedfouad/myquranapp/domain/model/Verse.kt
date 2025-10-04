package com.ahmedfouad.myquranapp.domain.model

import java.time.LocalDateTime

/**
 * Domain model representing a Quran verse (Ayah)
 * 
 * @property id Unique identifier for the verse
 * @property surahNumber The surah (chapter) number this verse belongs to
 * @property verseNumber The verse number within the surah
 * @property arabicText The Arabic text of the verse
 * @property translationText Optional translation text
 * @property createdAt Timestamp when this verse was added to the database
 */
data class Verse(
    val id: Long = 0,
    val surahNumber: Int,
    val verseNumber: Int,
    val arabicText: String,
    val translationText: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    init {
        require(surahNumber in 1..114) { "Surah number must be between 1 and 114" }
        require(verseNumber > 0) { "Verse number must be positive" }
        require(arabicText.isNotBlank()) { "Arabic text cannot be blank" }
    }
    
    /**
     * Returns the complete verse reference in format "surah:verse"
     */
    val reference: String
        get() = "$surahNumber:$verseNumber"
    
    /**
     * Checks if this verse has a translation
     */
    val hasTranslation: Boolean
        get() = !translationText.isNullOrBlank()
}
