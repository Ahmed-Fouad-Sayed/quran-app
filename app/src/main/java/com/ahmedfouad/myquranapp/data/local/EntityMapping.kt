package com.ahmedfouad.myquranapp.data.local

import com.ahmedfouad.myquranapp.domain.model.*
import java.time.LocalDateTime

/**
 * Extension functions to convert database entities to domain models
 * Following clean architecture principles
 */

/**
 * Convert ChapterEntity to Surah domain model
 * Maps the new database schema to maintain compatibility with existing domain logic
 */
fun ChapterEntity.toDomainModel(): Surah {
    return Surah(
        id = chapterId,
        number = chapterNumber ?: chapterId.toInt(), // Use chapter_id as chapter number when chapter_number is null
        nameArabic = surahName,
        nameEnglish = surahName, // Since we only have surahName, use it for both
        revelationType = RevelationType.fromString(revelationType),
        verseCount = 0 // Will need to be calculated separately or cached
    )
}

/**
 * Convert VerseEntity to Verse domain model
 * Note: The new schema doesn't have separate verse numbers, so we need to calculate them
 */
fun VerseEntity.toDomainModel(chapterNumber: Int, verseNumber: Int): Verse {
    return Verse(
        id = verseId,
        surahNumber = chapterNumber,
        verseNumber = verseNumber,
        arabicText = verseText,
        translationText = null, // New schema doesn't include translations
        createdAt = parseTimestamp(createdAt)
    )
}

/**
 * Convert TafsirBookEntity to TafsirSource domain model
 */
fun TafsirBookEntity.toDomainModel(): TafsirSource {
    return TafsirSource(
        id = tafsirBookId,
        name = bookTitle,
        author = authorName,
        language = Language.ARABIC, // Assuming Arabic as default since we don't have language field
        description = bookDescription
    )
}

/**
 * Convert TafsirTextEntity to Tafsir domain model
 */
fun TafsirTextEntity.toDomainModel(): Tafsir {
    return Tafsir(
        id = tafsirTextId,
        verseId = verseId,
        sourceId = tafsirBookId,
        text = tafsirText,
        createdAt = parseTimestamp(createdAt)
    )
}

/**
 * Convert TafsirWithBookEntity to TafsirWithSource domain model
 */
fun TafsirWithBookEntity.toDomainModel(): TafsirWithSource {
    val tafsir = Tafsir(
        id = tafsirTextId,
        verseId = verseId,
        sourceId = tafsirBookId,
        text = tafsirText,
        createdAt = parseTimestamp(createdAt)
    )
    
    val source = TafsirSource(
        id = tafsirBookId,
        name = bookTitle,
        author = authorName,
        language = Language.ARABIC,
        description = bookDescription
    )
    
    return TafsirWithSource(
        tafsir = tafsir,
        source = source
    )
}

/**
 * Convert BookmarkEntity to Bookmark domain model
 */
fun BookmarkEntity.toDomainModel(): Bookmark {
    return Bookmark(
        id = id,
        verseId = verseId,
        tafsirId = tafsirId,
        bookmarkType = BookmarkType.valueOf(bookmarkType.uppercase()),
        notes = notes,
        createdAt = parseTimestamp(createdAt)
    )
}

/**
 * Convert HighlightEntity to Highlight domain model
 */
fun HighlightEntity.toDomainModel(): Highlight {
    return Highlight(
        id = id,
        verseId = verseId,
        tafsirId = tafsirId,
        highlightType = HighlightType.valueOf(highlightType.uppercase()),
        startPosition = startPosition,
        endPosition = endPosition,
        color = color,
        createdAt = parseTimestamp(createdAt)
    )
}

/**
 * Helper function to calculate verse number within a chapter
 * Since the new schema doesn't have verse numbers, we need to calculate them
 */
suspend fun calculateVerseNumber(chapterId: Long, verseDao: VerseDao): Int {
    // This would need to be implemented as a synchronous query or cached calculation
    // For now, returning 1 as placeholder
    return 1
}

/**
 * Helper function to get chapter number from chapter entity
 */
fun ChapterEntity.getChapterNumber(): Int {
    return chapterNumber ?: chapterId.toInt() // Use chapter_id when chapter_number is null
}

/**
 * Helper function to parse database timestamp strings to LocalDateTime
 */
private fun parseTimestamp(timestamp: String?): LocalDateTime {
    return if (timestamp.isNullOrBlank()) {
        LocalDateTime.now()
    } else {
        try {
            // Try parsing different timestamp formats
            when {
                timestamp.contains('T') -> LocalDateTime.parse(timestamp.substringBefore('.'))
                timestamp.contains(' ') -> {
                    // Handle "YYYY-MM-DD HH:MM:SS" format
                    LocalDateTime.parse(timestamp.replace(' ', 'T'))
                }
                else -> LocalDateTime.now()
            }
        } catch (e: Exception) {
            LocalDateTime.now()
        }
    }
}
