package com.ahmedfouad.myquranapp.domain.model

/**
 * Domain model representing a Surah (Chapter) of the Quran
 * 
 * @property id Unique identifier for the surah
 * @property number Surah number (1-114)
 * @property nameArabic Arabic name of the surah
 * @property nameEnglish English transliteration of the surah name
 * @property revelationType Type of revelation (meccan or medinan)
 * @property verseCount Total number of verses in this surah
 */
data class Surah(
    val id: Long = 0,
    val number: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val revelationType: RevelationType,
    val verseCount: Int
) {
    init {
        require(number in 1..114) { "Surah number must be between 1 and 114" }
        require(nameArabic.isNotBlank()) { "Arabic name cannot be blank" }
        require(nameEnglish.isNotBlank()) { "English name cannot be blank" }
        require(verseCount > 0) { "Verse count must be positive" }
    }
}

/**
 * Enum representing the type of revelation
 */
enum class RevelationType {
    MECCAN,
    MEDINAN;
    
    companion object {
        fun fromString(value: String): RevelationType {
            return when (value.lowercase()) {
                "meccan", "mecca" -> MECCAN
                "medinan", "medina" -> MEDINAN
                else -> throw IllegalArgumentException("Invalid revelation type: $value")
            }
        }
    }
}
