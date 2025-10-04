package com.ahmedfouad.myquranapp.domain.usecase

import com.ahmedfouad.myquranapp.domain.model.Bookmark
import com.ahmedfouad.myquranapp.domain.model.BookmarkType
import com.ahmedfouad.myquranapp.domain.repository.BookmarkRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for managing bookmarks
 * Handles business logic for bookmark operations
 * 
 * @property bookmarkRepository Repository for bookmark data
 */
class ManageBookmarksUseCase @Inject constructor(
    private val bookmarkRepository: BookmarkRepository
) {
    
    /**
     * Add a verse bookmark
     */
    suspend fun bookmarkVerse(verseId: Long, notes: String? = null): Result<Long> {
        return try {
            validateVerseId(verseId)
            
            // Check if already bookmarked
            if (bookmarkRepository.isVerseBookmarked(verseId)) {
                return Result.failure(BookmarkException("Verse is already bookmarked"))
            }
            
            val bookmark = Bookmark(
                verseId = verseId,
                bookmarkType = BookmarkType.VERSE,
                notes = notes
            )
            
            val bookmarkId = bookmarkRepository.addBookmark(bookmark)
            Result.success(bookmarkId)
        } catch (e: Exception) {
            Result.failure(BookmarkException("Failed to bookmark verse", e))
        }
    }
    
    /**
     * Add a tafsir bookmark
     */
    suspend fun bookmarkTafsir(tafsirId: Long, notes: String? = null): Result<Long> {
        return try {
            validateTafsirId(tafsirId)
            
            // Check if already bookmarked
            if (bookmarkRepository.isTafsirBookmarked(tafsirId)) {
                return Result.failure(BookmarkException("Tafsir is already bookmarked"))
            }
            
            val bookmark = Bookmark(
                tafsirId = tafsirId,
                bookmarkType = BookmarkType.TAFSIR,
                notes = notes
            )
            
            val bookmarkId = bookmarkRepository.addBookmark(bookmark)
            Result.success(bookmarkId)
        } catch (e: Exception) {
            Result.failure(BookmarkException("Failed to bookmark tafsir", e))
        }
    }
    
    /**
     * Remove a bookmark
     */
    suspend fun removeBookmark(bookmarkId: Long): Result<Unit> {
        return try {
            validateBookmarkId(bookmarkId)
            bookmarkRepository.deleteBookmark(bookmarkId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(BookmarkException("Failed to remove bookmark", e))
        }
    }
    
    /**
     * Update bookmark notes
     */
    suspend fun updateBookmarkNotes(bookmarkId: Long, notes: String): Result<Unit> {
        return try {
            validateBookmarkId(bookmarkId)
            // Implementation would get existing bookmark, update notes, and save
            // This requires getting the bookmark first, which needs to be added to repository
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(BookmarkException("Failed to update bookmark notes", e))
        }
    }
    
    /**
     * Get all bookmarks
     */
    fun getAllBookmarks(): Flow<List<Bookmark>> {
        return bookmarkRepository.getAllBookmarks()
    }
    
    /**
     * Get bookmarks by type
     */
    fun getBookmarksByType(type: BookmarkType): Flow<List<Bookmark>> {
        return bookmarkRepository.getBookmarksByType(type)
    }
    
    /**
     * Check if verse is bookmarked
     */
    suspend fun isVerseBookmarked(verseId: Long): Boolean {
        return try {
            validateVerseId(verseId)
            bookmarkRepository.isVerseBookmarked(verseId)
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Check if tafsir is bookmarked
     */
    suspend fun isTafsirBookmarked(tafsirId: Long): Boolean {
        return try {
            validateTafsirId(tafsirId)
            bookmarkRepository.isTafsirBookmarked(tafsirId)
        } catch (e: Exception) {
            false
        }
    }
    
    // Validation methods - defensive programming
    private fun validateVerseId(verseId: Long) {
        require(verseId > 0) { "Verse ID must be positive" }
    }
    
    private fun validateTafsirId(tafsirId: Long) {
        require(tafsirId > 0) { "Tafsir ID must be positive" }
    }
    
    private fun validateBookmarkId(bookmarkId: Long) {
        require(bookmarkId > 0) { "Bookmark ID must be positive" }
    }
}

/**
 * Custom exception for bookmark operations
 */
class BookmarkException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)
