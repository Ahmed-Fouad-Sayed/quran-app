package com.ahmedfouad.myquranapp.domain.model

import java.time.LocalDateTime

/**
 * Domain model representing a Tafsir (interpretation) for a specific verse
 * 
 * @property id Unique identifier for the tafsir
 * @property verseId The verse this tafsir explains
 * @property sourceId The source/author of this tafsir
 * @property text The tafsir content
 * @property createdAt Timestamp when this tafsir was added
 */
data class Tafsir(
    val id: Long = 0,
    val verseId: Long,
    val sourceId: Long,
    val text: String,
    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    init {
        require(verseId > 0) { "Verse ID must be positive" }
        require(sourceId > 0) { "Source ID must be positive" }
        require(text.isNotBlank()) { "Tafsir text cannot be blank" }
    }
}

/**
 * Aggregated view combining Tafsir with its source information
 * Used for display purposes in the UI
 */
data class TafsirWithSource(
    val tafsir: Tafsir,
    val source: TafsirSource
) {
    val sourceName: String
        get() = source.name
    
    val sourceAuthor: String?
        get() = source.author
    
    val language: Language
        get() = source.language
}
