package com.ahmedfouad.myquranapp.domain.model

import java.time.LocalDateTime

/**
 * Domain model representing a bookmark for verses or tafsirs
 * 
 * @property id Unique identifier for the bookmark
 * @property verseId Optional verse ID (for verse bookmarks)
 * @property tafsirId Optional tafsir ID (for tafsir bookmarks)
 * @property bookmarkType Type of bookmark (verse or tafsir)
 * @property notes Optional user notes for the bookmark
 * @property createdAt Timestamp when bookmark was created
 */
data class Bookmark(
    val id: Long = 0,
    val verseId: Long? = null,
    val tafsirId: Long? = null,
    val bookmarkType: BookmarkType,
    val notes: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    init {
        when (bookmarkType) {
            BookmarkType.VERSE -> {
                require(verseId != null && verseId > 0) { "Verse ID must be provided for verse bookmarks" }
                require(tafsirId == null) { "Tafsir ID must be null for verse bookmarks" }
            }
            BookmarkType.TAFSIR -> {
                require(tafsirId != null && tafsirId > 0) { "Tafsir ID must be provided for tafsir bookmarks" }
                require(verseId == null) { "Verse ID must be null for tafsir bookmarks" }
            }
        }
    }
}

/**
 * Enum representing the type of bookmark
 */
enum class BookmarkType {
    VERSE,
    TAFSIR
}
