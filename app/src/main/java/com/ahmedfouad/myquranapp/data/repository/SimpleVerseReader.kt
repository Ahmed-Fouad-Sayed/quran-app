package com.ahmedfouad.myquranapp.data.repository

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import com.ahmedfouad.myquranapp.domain.model.Verse
import com.ahmedfouad.myquranapp.domain.model.TafsirWithSource
import com.ahmedfouad.myquranapp.domain.model.Tafsir
import com.ahmedfouad.myquranapp.domain.model.TafsirSource
import com.ahmedfouad.myquranapp.domain.model.Language
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Simple verse reader that directly accesses SQLite database
 * Bypasses Room schema validation issues
 */
@Singleton
class SimpleVerseReader @Inject constructor(
    private val context: Context,
    private val progressRepository: ReadingProgressRepository
) {
    
    private val dbHelper = QuranDatabaseHelper(context)
    
    /**
     * Get the next batch of verses to read
     * @param count Number of verses to load (default 20, max 30 for buffering)
     */
    fun getNextVersesBatch(count: Int = 20): List<SimpleVerse> {
        val actualCount = minOf(count, 30) // Limit to max 30 as requested
        val positions = progressRepository.getNextVersePositions(actualCount)
        return if (!positions.isEmpty()) {
            getVersesByRange(positions.first, positions.last)
        } else {
            emptyList()
        }
    }
    
    /**
     * Get verses by position range (0-based) with enhanced error handling
     */
    private fun getVersesByRange(startPosition: Int, endPosition: Int): List<SimpleVerse> {
        if (startPosition > endPosition || startPosition < 0) {
            Log.w("SimpleVerseReader", "Invalid position range: $startPosition-$endPosition")
            return emptyList()
        }
        
        var db: SQLiteDatabase? = null
        val verses = mutableListOf<SimpleVerse>()
        
        try {
            db = dbHelper.readableDatabase
            if (db == null) {
                Log.e("SimpleVerseReader", "Unable to get readable database")
                return emptyList()
            }
            
            // Check if database has the required tables
            if (!hasRequiredTables(db)) {
                Log.e("SimpleVerseReader", "Database missing required tables")
                return emptyList()
            }
            
            // Use LIMIT and OFFSET to get verses by position
            // First check what columns exist in the chapters table
            val chapterColumns = mutableSetOf<String>()
            val columnQuery = "PRAGMA table_info(chapters)"
            val columnCursor = db.rawQuery(columnQuery, null)
            
            columnCursor.use {
                while (it.moveToNext()) {
                    val columnName = it.getString(1) // Column name is at index 1
                    chapterColumns.add(columnName)
                }
            }
            
            // Build query based on available columns
            val query = if (chapterColumns.contains("chapter_number")) {
                """
                SELECT 
                    v.verse_id,
                    v.verse_text,
                    v.chapter_id,
                    COALESCE(c.surah_name, 'Chapter ' || c.chapter_number, 'Unknown') as surah_name,
                    COALESCE(c.chapter_number, v.chapter_id) as chapter_number
                FROM verses v
                LEFT JOIN chapters c ON v.chapter_id = c.chapter_id
                ORDER BY v.verse_id
                LIMIT ? OFFSET ?
                """.trimIndent()
            } else {
                Log.w("SimpleVerseReader", "chapter_number column not found, using fallback query")
                """
                SELECT 
                    v.verse_id,
                    v.verse_text,
                    v.chapter_id,
                    COALESCE(c.surah_name, 'Unknown Chapter') as surah_name,
                    v.chapter_id as chapter_number
                FROM verses v
                LEFT JOIN chapters c ON v.chapter_id = c.chapter_id
                ORDER BY v.verse_id
                LIMIT ? OFFSET ?
                """.trimIndent()
            }
            
            val count = endPosition - startPosition + 1
            val cursor = db.rawQuery(query, arrayOf(count.toString(), startPosition.toString()))
            
            cursor.use {
                var verseNumber = 1
                while (it.moveToNext()) {
                    try {
                        val verse = SimpleVerse(
                            id = it.getLong(0),
                            arabicText = it.getString(1) ?: "",
                            chapterId = it.getLong(2),
                            chapterName = it.getString(3) ?: "Unknown",
                            chapterNumber = it.getIntOrNull(4) ?: it.getLong(2).toInt(),
                            verseNumber = verseNumber++,
                            position = startPosition + verses.size
                        )
                        verses.add(verse)
                    } catch (e: Exception) {
                        Log.e("SimpleVerseReader", "Error parsing verse row", e)
                        // Skip this row and continue
                    }
                }
            }
            
            Log.d("SimpleVerseReader", "Successfully loaded ${verses.size} verses from positions $startPosition-$endPosition")
            
        } catch (e: Exception) {
            Log.e("SimpleVerseReader", "Error loading verses from database", e)
        } finally {
            // Database connection is managed by SQLiteOpenHelper, no need to close manually
        }
        
        return verses
    }
    
    /**
     * Check if database has the required tables
     */
    private fun hasRequiredTables(db: SQLiteDatabase): Boolean {
        return try {
            val cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name IN ('verses', 'chapters')", null)
            val tableCount = cursor.use { 
                var count = 0
                while (it.moveToNext()) count++
                count
            }
            tableCount >= 2 // Should have at least verses and chapters tables
        } catch (e: Exception) {
            Log.e("SimpleVerseReader", "Error checking database tables", e)
            false
        }
    }
    
    /**
     * Get tafsir for a specific verse with enhanced error handling
     */
    fun getTafsirForVerse(verseId: Long): List<SimpleTafsir> {
        return getTafsirForVerse(verseId, emptySet(), 3)
    }
    
    /**
     * Get tafsir for a specific verse with filtering support
     * 
     * @param verseId The verse ID to get tafsir for
     * @param selectedTafsirIds Set of tafsir book IDs to filter by (empty means show all)
     * @param maxResults Maximum number of results to return
     */
    fun getTafsirForVerse(
        verseId: Long, 
        selectedTafsirIds: Set<Long>, 
        maxResults: Int = 10
    ): List<SimpleTafsir> {
        if (verseId <= 0) {
            Log.w("SimpleVerseReader", "Invalid verse ID: $verseId")
            return emptyList()
        }
        
        var db: SQLiteDatabase? = null
        val tafsirs = mutableListOf<SimpleTafsir>()
        
        try {
            db = dbHelper.readableDatabase
            if (db == null) {
                Log.e("SimpleVerseReader", "Unable to get readable database for tafsir")
                return emptyList()
            }
            
            // Check if summary column exists first
            val columnQuery = "PRAGMA table_info(tafsir_text)"
            val columnCursor = db.rawQuery(columnQuery, null)
            var hasSummaryColumn = false
            
            columnCursor.use {
                while (it.moveToNext()) {
                    val columnName = it.getString(1) // Column name is at index 1
                    if (columnName == "summary") {
                        hasSummaryColumn = true
                        break
                    }
                }
            }
            
            // Build query based on whether summary column exists and selected tafsir filtering
            val whereClause = buildString {
                append("WHERE tt.verse_id = ?")
                
                // Add filtering by selected tafsir IDs if any are specified
                if (selectedTafsirIds.isNotEmpty()) {
                    append(" AND tt.tafsir_book_id IN (")
                    append(selectedTafsirIds.joinToString(","))
                    append(")")
                }
            }
            
            val query = if (hasSummaryColumn) {
                """
                SELECT 
                    COALESCE(tt.tafsir_text, '') as tafsir_text,
                    COALESCE(tb.book_title, 'Unknown Source') as book_title,
                    tb.author_name,
                    tt.summary
                FROM tafsir_text tt
                LEFT JOIN tafsir_book tb ON tt.tafsir_book_id = tb.tafsir_book_id
                $whereClause
                ORDER BY tb.book_title
                LIMIT $maxResults
                """.trimIndent()
            } else {
                Log.w("SimpleVerseReader", "Summary column not found in database, using fallback query")
                """
                SELECT 
                    COALESCE(tt.tafsir_text, '') as tafsir_text,
                    COALESCE(tb.book_title, 'Unknown Source') as book_title,
                    tb.author_name,
                    NULL as summary
                FROM tafsir_text tt
                LEFT JOIN tafsir_book tb ON tt.tafsir_book_id = tb.tafsir_book_id
                $whereClause
                ORDER BY tb.book_title
                LIMIT $maxResults
                """.trimIndent()
            }
            
            val cursor = db.rawQuery(query, arrayOf(verseId.toString()))
            
            cursor.use {
                while (it.moveToNext()) {
                    try {
                        val tafsirText = it.getString(0) ?: ""
                        if (tafsirText.isNotBlank()) {
                            val summary = if (hasSummaryColumn) {
                                try { it.getString(3) } catch (e: Exception) { null }
                            } else {
                                null
                            }
                            
                            val tafsir = SimpleTafsir(
                                text = tafsirText,
                                bookTitle = it.getString(1) ?: "Unknown Source",
                                author = it.getString(2),
                                summary = summary
                            )
                            
                            // Debug logging to check if summary is being retrieved
                            Log.d("SimpleVerseReader", "Tafsir: ${tafsir.bookTitle}, Has Summary: ${tafsir.hasSummary}, Summary Length: ${summary?.length ?: 0}")
                            tafsirs.add(tafsir)
                        }
                    } catch (e: Exception) {
                        Log.e("SimpleVerseReader", "Error parsing tafsir row for verse $verseId", e)
                        // Skip this row and continue
                    }
                }
            }
            
            Log.d("SimpleVerseReader", "Loaded ${tafsirs.size} tafsirs for verse $verseId")
            
        } catch (e: Exception) {
            Log.e("SimpleVerseReader", "Error loading tafsir for verse $verseId", e)
        }
        
        return tafsirs
    }
    
    /**
     * Get reading progress
     */
    /**
     * Get all available chapters for navigation
     */
    fun getAllChapters(): List<SimpleChapter> {
        var db: SQLiteDatabase? = null
        val chapters = mutableListOf<SimpleChapter>()
        
        try {
            db = dbHelper.readableDatabase
            if (db == null) {
                Log.e("SimpleVerseReader", "Unable to get readable database for chapters")
                return emptyList()
            }
            
            // Check what columns exist in the chapters table
            val chapterColumns = mutableSetOf<String>()
            val columnQuery = "PRAGMA table_info(chapters)"
            val columnCursor = db.rawQuery(columnQuery, null)
            
            columnCursor.use {
                while (it.moveToNext()) {
                    val columnName = it.getString(1) // Column name is at index 1
                    chapterColumns.add(columnName)
                }
            }
            
            Log.d("SimpleVerseReader", "Available columns in chapters table: $chapterColumns")
            
            // Build query based on available columns
            val query = if (chapterColumns.contains("chapter_number")) {
                """
                    SELECT 
                        chapter_id,
                        surah_name,
                        COALESCE(chapter_number, chapter_id) as chapter_number
                    FROM chapters
                    ORDER BY COALESCE(chapter_number, chapter_id)
                """.trimIndent()
            } else {
                // Fallback: use chapter_id as the number
                """
                    SELECT 
                        chapter_id,
                        surah_name,
                        chapter_id as chapter_number
                    FROM chapters
                    ORDER BY chapter_id
                """.trimIndent()
            }
            
            val cursor = db.rawQuery(query, null)
            
            cursor.use {
                while (it.moveToNext()) {
                    try {
                        val chapter = SimpleChapter(
                            id = it.getLong(0),
                            name = it.getString(1) ?: "سورة غير معروفة",
                            number = it.getInt(2)
                        )
                        chapters.add(chapter)
                    } catch (e: Exception) {
                        Log.e("SimpleVerseReader", "Error parsing chapter row", e)
                    }
                }
            }
            
            Log.d("SimpleVerseReader", "Found ${chapters.size} chapters")
            
        } catch (e: Exception) {
            Log.e("SimpleVerseReader", "Error fetching chapters", e)
        } finally {
            try {
                db?.close()
            } catch (e: Exception) {
                Log.w("SimpleVerseReader", "Error closing database connection", e)
            }
        }
        
        return chapters
    }

    /**
     * Get all available tafsir sources for user selection
     */
    fun getAllTafsirSources(): List<SimpleTafsirSource> {
        var db: SQLiteDatabase? = null
        val sources = mutableListOf<SimpleTafsirSource>()
        
        try {
            db = dbHelper.readableDatabase
            if (db == null) {
                Log.e("SimpleVerseReader", "Unable to get readable database for tafsir sources")
                return emptyList()
            }
            
            val query = """
                SELECT 
                    tafsir_book_id,
                    COALESCE(book_title, 'Unknown Source') as book_title,
                    author_name,
                    book_description
                FROM tafsir_book
                ORDER BY book_title
            """.trimIndent()
            
            val cursor = db.rawQuery(query, null)
            
            cursor.use {
                while (it.moveToNext()) {
                    try {
                        val source = SimpleTafsirSource(
                            id = it.getLong(0),
                            name = it.getString(1) ?: "Unknown Source",
                            author = it.getString(2),
                            description = it.getString(3)
                        )
                        sources.add(source)
                    } catch (e: Exception) {
                        Log.e("SimpleVerseReader", "Error parsing tafsir source row", e)
                    }
                }
            }
            
            Log.d("SimpleVerseReader", "Found ${sources.size} tafsir sources")
            
        } catch (e: Exception) {
            Log.e("SimpleVerseReader", "Error fetching tafsir sources", e)
        } finally {
            try {
                db?.close()
            } catch (e: Exception) {
                Log.w("SimpleVerseReader", "Error closing database connection", e)
            }
        }
        
        return sources
    }

    fun getReadingProgress(): ReadingStats {
        return progressRepository.getReadingStats()
    }
    
    /**
     * Mark current batch as completed (user explicitly marked as done)
     */
    fun markBatchCompleted() {
        progressRepository.markVersesAsCompleted(20)
    }
    
    /**
     * Mark single verse as completed (user explicitly marked as done)
     */
    fun markVerseCompleted() {
        progressRepository.markVersesAsCompleted(1)
    }
    
    /**
     * Mark specific number of verses as completed (user action)
     */
    fun markVersesCompleted(count: Int) {
        progressRepository.markVersesAsCompleted(count)
    }
    
    /**
     * Jump to specific chapter by name and verse
     */
    fun jumpToChapterAndVerse(chapterName: String, verseNumber: Int) {
        // Find chapter number by name
        val chapters = getAllChapters()
        
        Log.d("SimpleVerseReader", "Looking for chapter: '$chapterName'")
        Log.d("SimpleVerseReader", "Available chapters: ${chapters.map { "${it.name} (${it.number})" }}")
        
        val chapter = chapters.find { it.name.trim() == chapterName.trim() }
        
        if (chapter != null) {
            Log.d("SimpleVerseReader", "Found chapter: ${chapter.name} (${chapter.number}), jumping to verse $verseNumber")
            progressRepository.jumpToChapterAndVerse(chapter.number, verseNumber)
        } else {
            Log.w("SimpleVerseReader", "Chapter not found: '$chapterName'")
            Log.w("SimpleVerseReader", "Available chapter names: ${chapters.map { "'${it.name}'" }}")
            
            // Try to find by number as fallback - extract number from hardcoded list
            val chapterNumber = when (chapterName) {
                "الفاتحة" -> 1
                "البقرة" -> 2
                "آل عمران" -> 3
                "النساء" -> 4
                "المائدة" -> 5
                "الأنعام" -> 6
                "الأعراف" -> 7
                "الأنفال" -> 8
                "التوبة" -> 9
                "يونس" -> 10
                "هود" -> 11
                "يوسف" -> 12
                "الرعد" -> 13
                "إبراهيم" -> 14
                "الحجر" -> 15
                "النحل" -> 16
                "الإسراء" -> 17
                "الكهف" -> 18
                "مريم" -> 19
                "طه" -> 20
                else -> null
            }
            
            if (chapterNumber != null) {
                Log.d("SimpleVerseReader", "Using fallback chapter number: $chapterNumber")
                progressRepository.jumpToChapterAndVerse(chapterNumber, verseNumber)
            } else {
                Log.e("SimpleVerseReader", "Could not resolve chapter: $chapterName")
            }
        }
    }
    
    /**
     * Jump to specific chapter and verse (legacy method for backwards compatibility)
     */
    fun jumpToChapterAndVerse(chapterNumber: Int, verseNumber: Int) {
        progressRepository.jumpToChapterAndVerse(chapterNumber, verseNumber)
    }
    
    /**
     * Reset to beginning
     */
    fun resetToBeginning() {
        progressRepository.resetProgress()
    }
}

/**
 * Simple verse data class without Room dependencies
 */
data class SimpleVerse(
    val id: Long,
    val arabicText: String,
    val chapterId: Long,
    val chapterName: String,
    val chapterNumber: Int,
    val verseNumber: Int,
    val position: Int
) {
    val reference: String get() = "$chapterName ($chapterNumber:$verseNumber)"
}

/**
 * Simple tafsir data class
 */
data class SimpleTafsir(
    val text: String,
    val bookTitle: String,
    val author: String?,
    val summary: String? = null
) {
    /**
     * Returns true if this tafsir has a summary available
     */
    val hasSummary: Boolean get() = !summary.isNullOrBlank()
}

/**
 * Simple chapter data class without Room dependencies
 */
data class SimpleChapter(
    val id: Long,
    val name: String,
    val number: Int
) {
    val displayName: String
        get() = "$name ($number)"
}

/**
 * Simple tafsir source data class without Room dependencies
 */
data class SimpleTafsirSource(
    val id: Long,
    val name: String,
    val author: String? = null,
    val description: String? = null
) {
    val displayName: String
        get() = if (author.isNullOrBlank()) {
            name
        } else {
            "$name - $author"
        }
}

/**
 * Helper to access the database file directly
 */
private class QuranDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    
    private val mContext = context
    
    init {
        // Copy database from assets if needed
        copyDatabaseFromAssets()
    }
    
    private fun copyDatabaseFromAssets() {
        val dbPath = mContext.getDatabasePath(DATABASE_NAME)
        
        if (!dbPath.exists()) {
            // Create directories if they don't exist
            dbPath.parentFile?.mkdirs()
            
            try {
                Log.d("QuranDatabaseHelper", "Copying database from assets...")
                val inputStream: InputStream = mContext.assets.open("databases/quran_tafsir.db")
                val outputStream = FileOutputStream(dbPath)
                
                val buffer = ByteArray(1024)
                var length: Int
                var totalBytes = 0
                while (inputStream.read(buffer).also { length = it } > 0) {
                    outputStream.write(buffer, 0, length)
                    totalBytes += length
                }
                
                outputStream.flush()
                outputStream.close()
                inputStream.close()
                
                Log.d("QuranDatabaseHelper", "Database copied successfully - $totalBytes bytes")
                
            } catch (e: IOException) {
                Log.e("QuranDatabaseHelper", "Error copying database from assets", e)
                // Create a fallback empty database if copy fails
                createFallbackDatabase(dbPath)
            }
        } else {
            Log.d("QuranDatabaseHelper", "Database already exists at: ${dbPath.absolutePath}")
        }
    }
    
    /**
     * Create a basic fallback database if assets copy fails
     */
    private fun createFallbackDatabase(dbPath: File) {
        try {
            Log.w("QuranDatabaseHelper", "Creating fallback database")
            val db = SQLiteDatabase.openOrCreateDatabase(dbPath, null)
            
            // Create basic tables for testing
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS verses (
                    verse_id INTEGER PRIMARY KEY,
                    verse_text TEXT,
                    chapter_id INTEGER
                )
            """)
            
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS chapters (
                    chapter_id INTEGER PRIMARY KEY,
                    surah_name TEXT,
                    chapter_number INTEGER
                )
            """)
            
            // Insert a test verse for immediate functionality
            db.execSQL("""
                INSERT OR IGNORE INTO chapters (chapter_id, surah_name, chapter_number) 
                VALUES (1, 'Al-Fatihah', 1)
            """)
            
            db.execSQL("""
                INSERT OR IGNORE INTO verses (verse_id, verse_text, chapter_id) 
                VALUES (1, 'بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ', 1)
            """)
            
            db.close()
            Log.d("QuranDatabaseHelper", "Fallback database created successfully")
            
        } catch (e: Exception) {
            Log.e("QuranDatabaseHelper", "Failed to create fallback database", e)
        }
    }
    
    override fun onCreate(db: SQLiteDatabase?) {
        // Database is copied from assets, no need to create tables
    }
    
    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        // Handle upgrades if needed
    }
    
    companion object {
        private const val DATABASE_NAME = "quran_tafsir.db"
        private const val DATABASE_VERSION = 1
    }
}

private fun android.database.Cursor.getIntOrNull(columnIndex: Int): Int? {
    return if (isNull(columnIndex)) null else getInt(columnIndex)
}
