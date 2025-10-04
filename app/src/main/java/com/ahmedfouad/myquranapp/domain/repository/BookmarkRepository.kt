package com.ahmedfouad.myquranapp.domain.repository

import com.ahmedfouad.myquranapp.domain.model.Bookmark
import com.ahmedfouad.myquranapp.domain.model.BookmarkType
import com.ahmedfouad.myquranapp.domain.model.Verse
import com.ahmedfouad.myquranapp.domain.model.TafsirWithSource
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for bookmark operations
 * Follows interface segregation principle from SOLID
 */
interface BookmarkRepository {
    
    /**
     * Add a new bookmark
     */
    suspend fun addBookmark(bookmark: Bookmark): Long
    
    /**
     * Update an existing bookmark
     */
    suspend fun updateBookmark(bookmark: Bookmark)
    
    /**
     * Delete a bookmark
     */
    suspend fun deleteBookmark(bookmarkId: Long)
    
    /**
     * Get all bookmarks
     */
    fun getAllBookmarks(): Flow<List<Bookmark>>
    
    /**
     * Get bookmarks by type
     */
    fun getBookmarksByType(type: BookmarkType): Flow<List<Bookmark>>
    
    /**
     * Check if verse is bookmarked
     */
    suspend fun isVerseBookmarked(verseId: Long): Boolean
    
    /**
     * Check if tafsir is bookmarked
     */
    suspend fun isTafsirBookmarked(tafsirId: Long): Boolean
    
    /**
     * Get bookmarked verses with details
     */
    suspend fun getBookmarkedVersesWithDetails(): Flow<List<Pair<Bookmark, Verse>>>
    
    /**
     * Get bookmarked tafsirs with details
     */
    suspend fun getBookmarkedTafsirsWithDetails(): Flow<List<Pair<Bookmark, TafsirWithSource>>>
}
