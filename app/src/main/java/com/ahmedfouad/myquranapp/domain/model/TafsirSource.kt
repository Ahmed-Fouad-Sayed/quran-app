package com.ahmedfouad.myquranapp.domain.model

/**
 * Domain model representing a Tafsir source/author
 * 
 * @property id Unique identifier for the tafsir source
 * @property name Name of the tafsir (e.g., "Tafsir Ibn Kathir")
 * @property author Author of the tafsir
 * @property language Language of the tafsir content
 * @property description Brief description of the tafsir
 */
data class TafsirSource(
    val id: Long = 0,
    val name: String,
    val author: String? = null,
    val language: Language = Language.ARABIC,
    val description: String? = null
) {
    init {
        require(name.isNotBlank()) { "Tafsir source name cannot be blank" }
    }
}

/**
 * Enum representing supported languages
 */
enum class Language(val code: String, val displayName: String) {
    ARABIC("ar", "Arabic"),
    ENGLISH("en", "English"),
    URDU("ur", "Urdu"),
    TURKISH("tr", "Turkish"),
    INDONESIAN("id", "Indonesian");
    
    companion object {
        fun fromCode(code: String): Language {
            return entries.find { it.code.equals(code, ignoreCase = true) }
                ?: throw IllegalArgumentException("Unsupported language code: $code")
        }
    }
}
