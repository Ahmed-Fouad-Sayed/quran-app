package com.ahmedfouad.myquranapp.data.local

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Chapter operations (formerly Surah)
 */
@Dao
interface ChapterDao {
    
    @Query("SELECT * FROM chapters ORDER BY chapter_number")
    fun getAllChapters(): Flow<List<ChapterEntity>>
    
    @Query("SELECT * FROM chapters WHERE chapter_number = :chapterNumber")
    suspend fun getChapterByNumber(chapterNumber: Int): ChapterEntity?
    
    @Query("SELECT * FROM chapters WHERE chapter_id = :chapterId")
    suspend fun getChapterById(chapterId: Long): ChapterEntity?
}

/**
 * Data Access Object for Verse operations
 */
@Dao
interface VerseDao {
    
    @Query("SELECT * FROM verses WHERE chapter_id = :chapterId ORDER BY verse_id")
    fun getVersesByChapterId(chapterId: Long): Flow<List<VerseEntity>>
    
    @Query("SELECT * FROM verses WHERE verse_id = :verseId")
    suspend fun getVerseById(verseId: Long): VerseEntity?
    
    @Query("SELECT * FROM verses WHERE verse_id BETWEEN :startVerseId AND :endVerseId ORDER BY verse_id")
    fun getVersesByRange(startVerseId: Long, endVerseId: Long): Flow<List<VerseEntity>>
    
    @Query("""
        SELECT v.* FROM verses v
        INNER JOIN chapters c ON v.chapter_id = c.chapter_id 
        WHERE v.verse_text LIKE '%' || :query || '%'
        ORDER BY c.chapter_number, v.verse_id
    """)
    fun searchVerses(query: String): Flow<List<VerseEntity>>
    
    @Query("""
        SELECT v.* FROM verses v
        INNER JOIN chapters c ON v.chapter_id = c.chapter_id 
        WHERE v.verse_text LIKE '%' || :query || '%'
        ORDER BY c.chapter_number, v.verse_id
    """)
    fun searchInArabicText(query: String): Flow<List<VerseEntity>>
    
    @Query("""
        SELECT * FROM verses 
        ORDER BY verse_id 
        LIMIT 20 OFFSET :offset
    """)
    suspend fun getVersesPaginated(offset: Int): List<VerseEntity>
    
    @Query("""
        SELECT v.*, c.chapter_number, c.surah_name FROM verses v
        INNER JOIN chapters c ON v.chapter_id = c.chapter_id
        WHERE c.chapter_number = :chapterNumber
        ORDER BY v.verse_id
    """)
    fun getVersesByChapterNumber(chapterNumber: Int): Flow<List<VerseEntity>>
    
    @Query("SELECT COUNT(*) FROM verses WHERE chapter_id = :chapterId")
    suspend fun getVerseCountByChapter(chapterId: Long): Int
    
    @Query("SELECT COUNT(*) FROM verses")
    suspend fun getTotalVerseCount(): Int
}

/**
 * Data Access Object for Tafsir operations
 */
@Dao
interface TafsirDao {
    
    @Query("SELECT * FROM tafsir_book ORDER BY book_title")
    fun getAllTafsirBooks(): Flow<List<TafsirBookEntity>>
    
    @Query("SELECT * FROM tafsir_book WHERE tafsir_book_id = :bookId")
    suspend fun getTafsirBookById(bookId: Long): TafsirBookEntity?
    
    @Query("""
        SELECT tt.*, tb.book_title, tb.author_name, tb.book_description
        FROM tafsir_text tt
        INNER JOIN tafsir_book tb ON tt.tafsir_book_id = tb.tafsir_book_id
        WHERE tt.verse_id = :verseId
        ORDER BY tb.book_title
    """)
    fun getTafsirsForVerse(verseId: Long): Flow<List<TafsirWithBookEntity>>
    
    @Query("""
        SELECT tt.*, tb.book_title, tb.author_name, tb.book_description
        FROM tafsir_text tt
        INNER JOIN tafsir_book tb ON tt.tafsir_book_id = tb.tafsir_book_id
        WHERE tt.chapter_id = :chapterId
        ORDER BY tt.verse_id, tb.book_title
    """)
    fun getTafsirsForChapter(chapterId: Long): Flow<List<TafsirWithBookEntity>>
    
    @Query("""
        SELECT tt.*, tb.book_title, tb.author_name, tb.book_description
        FROM tafsir_text tt
        INNER JOIN tafsir_book tb ON tt.tafsir_book_id = tb.tafsir_book_id
        WHERE tt.verse_id = :verseId AND tt.tafsir_book_id = :bookId
        ORDER BY tb.book_title
    """)
    fun getTafsirsForVerseByBook(verseId: Long, bookId: Long): Flow<List<TafsirWithBookEntity>>
    
    @Query("SELECT * FROM tafsir_text WHERE tafsir_text_id = :tafsirId")
    suspend fun getTafsirById(tafsirId: Long): TafsirTextEntity?
    
    @Query("""
        SELECT tt.*, tb.book_title, tb.author_name, tb.book_description
        FROM tafsir_text tt
        INNER JOIN tafsir_book tb ON tt.tafsir_book_id = tb.tafsir_book_id
        WHERE tt.verse_id = :verseId AND tt.tafsir_book_id IN (:bookIds)
        ORDER BY tb.book_title
    """)
    fun filterTafsirsByBook(verseId: Long, bookIds: List<Long>): Flow<List<TafsirWithBookEntity>>
    
    @Query("""
        SELECT tt.*, tb.book_title, tb.author_name, tb.book_description
        FROM tafsir_text tt
        INNER JOIN tafsir_book tb ON tt.tafsir_book_id = tb.tafsir_book_id
        WHERE tb.author_name LIKE '%' || :author || '%'
        ORDER BY tt.chapter_id, tt.verse_id, tb.book_title
    """)
    fun getTafsirsByAuthor(author: String): Flow<List<TafsirWithBookEntity>>
    
    @Query("""
        SELECT tt.*, tb.book_title, tb.author_name, tb.book_description
        FROM tafsir_text tt
        INNER JOIN tafsir_book tb ON tt.tafsir_book_id = tb.tafsir_book_id
        WHERE tt.tafsir_text LIKE '%' || :query || '%'
        ORDER BY tb.book_title
    """)
    fun searchTafsirs(query: String): Flow<List<TafsirWithBookEntity>>
    
    @Query("SELECT COUNT(*) FROM tafsir_text WHERE verse_id = :verseId")
    suspend fun getTafsirCountForVerse(verseId: Long): Int
}

/**
 * Data Access Object for Bookmark operations
 */
@Dao
interface BookmarkDao {
    
    @Query("SELECT * FROM bookmarks ORDER BY created_at DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>
    
    @Query("SELECT * FROM bookmarks WHERE bookmark_type = :type ORDER BY created_at DESC")
    fun getBookmarksByType(type: String): Flow<List<BookmarkEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long
    
    @Update
    suspend fun updateBookmark(bookmark: BookmarkEntity)
    
    @Delete
    suspend fun deleteBookmark(bookmark: BookmarkEntity)
    
    @Query("DELETE FROM bookmarks WHERE id = :bookmarkId")
    suspend fun deleteBookmarkById(bookmarkId: Long)
    
    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE verse_id = :verseId AND bookmark_type = 'verse')")
    suspend fun isVerseBookmarked(verseId: Long): Boolean
    
    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE tafsir_id = :tafsirId AND bookmark_type = 'tafsir')")
    suspend fun isTafsirBookmarked(tafsirId: Long): Boolean
    
    @Query("""
        SELECT b.*, v.verse_text, c.chapter_number, c.surah_name
        FROM bookmarks b
        INNER JOIN verses v ON b.verse_id = v.verse_id
        INNER JOIN chapters c ON v.chapter_id = c.chapter_id
        WHERE b.bookmark_type = 'verse'
        ORDER BY b.created_at DESC
    """)
    fun getBookmarkedVersesWithDetails(): Flow<List<BookmarkWithVerseEntity>>
    
    @Query("""
        SELECT b.*, tt.tafsir_text, tb.book_title as source_name
        FROM bookmarks b
        INNER JOIN tafsir_text tt ON b.tafsir_id = tt.tafsir_text_id
        INNER JOIN tafsir_book tb ON tt.tafsir_book_id = tb.tafsir_book_id
        WHERE b.bookmark_type = 'tafsir'
        ORDER BY b.created_at DESC
    """)
    fun getBookmarkedTafsirsWithDetails(): Flow<List<BookmarkWithTafsirEntity>>
}

/**
 * Data Access Object for Highlight operations
 */
@Dao
interface HighlightDao {
    
    @Query("SELECT * FROM highlights ORDER BY created_at DESC")
    fun getAllHighlights(): Flow<List<HighlightEntity>>
    
    @Query("SELECT * FROM highlights WHERE highlight_type = :type ORDER BY created_at DESC")
    fun getHighlightsByType(type: String): Flow<List<HighlightEntity>>
    
    @Query("SELECT * FROM highlights WHERE verse_id = :verseId ORDER BY start_position")
    fun getHighlightsForVerse(verseId: Long): Flow<List<HighlightEntity>>
    
    @Query("SELECT * FROM highlights WHERE tafsir_id = :tafsirId ORDER BY start_position")
    fun getHighlightsForTafsir(tafsirId: Long): Flow<List<HighlightEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(highlight: HighlightEntity): Long
    
    @Update
    suspend fun updateHighlight(highlight: HighlightEntity)
    
    @Delete
    suspend fun deleteHighlight(highlight: HighlightEntity)
    
    @Query("DELETE FROM highlights WHERE id = :highlightId")
    suspend fun deleteHighlightById(highlightId: Long)
    
    @Query("DELETE FROM highlights WHERE verse_id = :verseId")
    suspend fun deleteAllHighlightsForVerse(verseId: Long)
    
    @Query("DELETE FROM highlights WHERE tafsir_id = :tafsirId")
    suspend fun deleteAllHighlightsForTafsir(tafsirId: Long)
    
    @Query("SELECT DISTINCT color FROM highlights")
    suspend fun getUsedColors(): List<String>
}

// Data classes for joined queries
data class TafsirWithBookEntity(
    @ColumnInfo(name = "tafsir_text_id") val tafsirTextId: Long,
    @ColumnInfo(name = "chapter_id") val chapterId: Long,
    @ColumnInfo(name = "verse_id") val verseId: Long,
    @ColumnInfo(name = "tafsir_book_id") val tafsirBookId: Long,
    @ColumnInfo(name = "tafsir_text") val tafsirText: String,
    @ColumnInfo(name = "summary") val summary: String?,
    @ColumnInfo(name = "created_at") val createdAt: String,
    @ColumnInfo(name = "book_title") val bookTitle: String,
    @ColumnInfo(name = "author_name") val authorName: String?,
    @ColumnInfo(name = "book_description") val bookDescription: String?
)

data class BookmarkWithVerseEntity(
    val id: Long,
    @ColumnInfo(name = "verse_id") val verseId: Long,
    @ColumnInfo(name = "bookmark_type") val bookmarkType: String,
    val notes: String?,
    @ColumnInfo(name = "created_at") val createdAt: String,
    @ColumnInfo(name = "verse_text") val verseText: String,
    @ColumnInfo(name = "chapter_number") val chapterNumber: Int,
    @ColumnInfo(name = "surah_name") val surahName: String
)

data class BookmarkWithTafsirEntity(
    val id: Long,
    @ColumnInfo(name = "tafsir_id") val tafsirId: Long,
    @ColumnInfo(name = "bookmark_type") val bookmarkType: String,
    val notes: String?,
    @ColumnInfo(name = "created_at") val createdAt: String,
    @ColumnInfo(name = "tafsir_text") val tafsirText: String,
    @ColumnInfo(name = "source_name") val sourceName: String
)