package com.ahmedfouad.myquranapp.data.repository

import com.ahmedfouad.myquranapp.data.local.BookmarkEntity
import com.ahmedfouad.myquranapp.data.local.QuranDatabase
import com.ahmedfouad.myquranapp.domain.model.*
import com.ahmedfouad.myquranapp.domain.repository.BookmarkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of BookmarkRepository following defensive programming principles
 */
@Singleton
class BookmarkRepositoryImpl @Inject constructor(
    private val database: QuranDatabase
) : BookmarkRepository {
    
    private val bookmarkDao = database.bookmarkDao()
    
    override fun getAllBookmarks(): Flow<List<Bookmark>> {
        return try {
            bookmarkDao.getAllBookmarks().map { entities ->
                entities.map { it.toDomainModel() }
            }
        } catch (e: Exception) {
            throw BookmarkDataException("Failed to fetch all bookmarks", e)
        }
    }
    
    override fun getBookmarksByType(type: BookmarkType): Flow<List<Bookmark>> {
        return try {
            bookmarkDao.getBookmarksByType(type.name.lowercase()).map { entities ->
                entities.map { it.toDomainModel() }
            }
        } catch (e: Exception) {
            throw BookmarkDataException("Failed to fetch bookmarks by type $type", e)
        }
    }
    
    override suspend fun addBookmark(bookmark: Bookmark): Long {
        return try {
            validateBookmark(bookmark)
            val entity = bookmark.toEntity()
            bookmarkDao.insertBookmark(entity)
        } catch (e: Exception) {
            throw BookmarkDataException("Failed to add bookmark", e)
        }
    }
    
    override suspend fun updateBookmark(bookmark: Bookmark) {
        try {
            validateBookmark(bookmark)
            require(bookmark.id > 0) { "Bookmark ID must be positive for updates" }
            
            val entity = bookmark.toEntity()
            bookmarkDao.updateBookmark(entity)
        } catch (e: Exception) {
            throw BookmarkDataException("Failed to update bookmark", e)
        }
    }
    
    override suspend fun deleteBookmark(bookmarkId: Long) {
        try {
            validateBookmarkId(bookmarkId)
            bookmarkDao.deleteBookmarkById(bookmarkId)
        } catch (e: Exception) {
            throw BookmarkDataException("Failed to delete bookmark $bookmarkId", e)
        }
    }
    
    override suspend fun isVerseBookmarked(verseId: Long): Boolean {
        return try {
            validateVerseId(verseId)
            bookmarkDao.isVerseBookmarked(verseId)
        } catch (e: Exception) {
            throw BookmarkDataException("Failed to check if verse $verseId is bookmarked", e)
        }
    }
    
    override suspend fun isTafsirBookmarked(tafsirId: Long): Boolean {
        return try {
            validateTafsirId(tafsirId)
            bookmarkDao.isTafsirBookmarked(tafsirId)
        } catch (e: Exception) {
            throw BookmarkDataException("Failed to check if tafsir $tafsirId is bookmarked", e)
        }
    }
    
    override suspend fun getBookmarkedVersesWithDetails(): Flow<List<Pair<Bookmark, Verse>>> {
        return try {
            bookmarkDao.getBookmarkedVersesWithDetails().map { entities ->
                entities.map { entity ->
                    val bookmark = Bookmark(
                        id = entity.id,
                        verseId = entity.verseId,
                        bookmarkType = BookmarkType.valueOf(entity.bookmarkType.uppercase()),
                        notes = entity.notes,
                        createdAt = LocalDateTime.parse(entity.createdAt)
                    )
                    
                    val verse = Verse(
                        id = entity.verseId!!,
                        surahNumber = entity.chapterNumber,
                        verseNumber = 1, // Simplified - would need proper calculation
                        arabicText = entity.verseText
                    )
                    
                    Pair(bookmark, verse)
                }
            }
        } catch (e: Exception) {
            throw BookmarkDataException("Failed to fetch bookmarked verses with details", e)
        }
    }
    
    override suspend fun getBookmarkedTafsirsWithDetails(): Flow<List<Pair<Bookmark, TafsirWithSource>>> {
        return try {
            bookmarkDao.getBookmarkedTafsirsWithDetails().map { entities ->
                entities.map { entity ->
                    val bookmark = Bookmark(
                        id = entity.id,
                        tafsirId = entity.tafsirId,
                        bookmarkType = BookmarkType.valueOf(entity.bookmarkType.uppercase()),
                        notes = entity.notes,
                        createdAt = LocalDateTime.parse(entity.createdAt)
                    )
                    
                    val tafsir = Tafsir(
                        id = entity.tafsirId!!,
                        verseId = 0, // Would need to be fetched separately
                        sourceId = 0, // Would need to be fetched separately
                        text = entity.tafsirText
                    )
                    
                    val source = TafsirSource(
                        id = 0, // Would need to be fetched separately
                        name = entity.sourceName
                    )
                    
                    val tafsirWithSource = TafsirWithSource(tafsir, source)
                    
                    Pair(bookmark, tafsirWithSource)
                }
            }
        } catch (e: Exception) {
            throw BookmarkDataException("Failed to fetch bookmarked tafsirs with details", e)
        }
    }
    
    // Validation methods - defensive programming
    private fun validateBookmark(bookmark: Bookmark) {
        when (bookmark.bookmarkType) {
            BookmarkType.VERSE -> {
                require(bookmark.verseId != null && bookmark.verseId > 0) {
                    "Verse ID must be provided for verse bookmarks"
                }
                require(bookmark.tafsirId == null) {
                    "Tafsir ID must be null for verse bookmarks"
                }
            }
            BookmarkType.TAFSIR -> {
                require(bookmark.tafsirId != null && bookmark.tafsirId > 0) {
                    "Tafsir ID must be provided for tafsir bookmarks"
                }
                require(bookmark.verseId == null) {
                    "Verse ID must be null for tafsir bookmarks"
                }
            }
        }
    }
    
    private fun validateBookmarkId(bookmarkId: Long) {
        require(bookmarkId > 0) { "Bookmark ID must be positive" }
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
private fun BookmarkEntity.toDomainModel(): Bookmark {
    return Bookmark(
        id = this.id,
        verseId = this.verseId,
        tafsirId = this.tafsirId,
        bookmarkType = BookmarkType.valueOf(this.bookmarkType.uppercase()),
        notes = this.notes,
        createdAt = parseTimestamp(this.createdAt)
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

private fun Bookmark.toEntity(): BookmarkEntity {
    return BookmarkEntity(
        id = this.id,
        verseId = this.verseId,
        tafsirId = this.tafsirId,
        bookmarkType = this.bookmarkType.name.lowercase(),
        notes = this.notes,
        createdAt = this.createdAt.toString() // Convert LocalDateTime to String
    )
}

/**
 * Custom exception for bookmark data operations
 */
class BookmarkDataException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)
