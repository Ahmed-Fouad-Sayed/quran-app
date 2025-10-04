package com.ahmedfouad.myquranapp.debug

import android.util.Log
import com.ahmedfouad.myquranapp.data.local.QuranDatabase
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Debug utility to diagnose database connectivity issues
 * This helps identify why daily reading is failing
 */
@Singleton
class DatabaseDiagnostic @Inject constructor(
    private val database: QuranDatabase
) {
    
    companion object {
        private const val TAG = "DatabaseDiagnostic"
    }
    
    suspend fun runDiagnostic(): DiagnosticResult {
        val results = mutableListOf<String>()
        var hasErrors = false
        
        try {
            // Test 1: Check if DAOs are accessible
            results.add("✅ Database instance created successfully")
            val chapterDao = database.chapterDao()
            val verseDao = database.verseDao()
            val tafsirDao = database.tafsirDao()
            results.add("✅ DAOs retrieved successfully")
            
            // Test 2: Check if we can query chapters
            try {
                val chapterCount = chapterDao.getAllChapters()
                results.add("✅ Chapter query executed (Flow created)")
                
                // Try to get first chapter
                val firstChapter = chapterDao.getChapterById(1)
                if (firstChapter != null) {
                    results.add("✅ First chapter found: ${firstChapter.surahName}")
                } else {
                    results.add("❌ First chapter not found")
                    hasErrors = true
                }
            } catch (e: Exception) {
                results.add("❌ Chapter query failed: ${e.message}")
                hasErrors = true
            }
            
            // Test 3: Check if we can query verses
            try {
                val verseCount = verseDao.getTotalVerseCount()
                results.add("✅ Total verses: $verseCount")
                
                if (verseCount > 0) {
                    // Try to get first few verses
                    val firstVerses = verseDao.getVersesPaginated(0)
                    results.add("✅ First verse batch size: ${firstVerses.size}")
                    
                    if (firstVerses.isNotEmpty()) {
                        val firstVerse = firstVerses.first()
                        results.add("✅ First verse: chapter_id=${firstVerse.chapterId}, text=${firstVerse.verseText.take(20)}...")
                        
                        // Test chapter lookup for first verse
                        val verseChapter = chapterDao.getChapterById(firstVerse.chapterId)
                        if (verseChapter != null) {
                            results.add("✅ Chapter lookup successful: ${verseChapter.surahName}")
                        } else {
                            results.add("❌ Chapter lookup failed for chapter_id=${firstVerse.chapterId}")
                            hasErrors = true
                        }
                    } else {
                        results.add("❌ No verses found in paginated query")
                        hasErrors = true
                    }
                } else {
                    results.add("❌ No verses found in database")
                    hasErrors = true
                }
            } catch (e: Exception) {
                results.add("❌ Verse query failed: ${e.message}")
                hasErrors = true
            }
            
            // Test 4: Check if we can query tafsirs  
            try {
                val tafsirBooks = tafsirDao.getAllTafsirBooks()
                results.add("✅ Tafsir books query executed (Flow created)")
            } catch (e: Exception) {
                results.add("❌ Tafsir books query failed: ${e.message}")
                hasErrors = true
            }
            
        } catch (e: Exception) {
            results.add("❌ Critical database error: ${e.message}")
            hasErrors = true
        }
        
        // Log all results
        results.forEach { result ->
            Log.d(TAG, result)
        }
        
        return DiagnosticResult(
            success = !hasErrors,
            details = results,
            summary = if (hasErrors) "Database has issues" else "Database is working correctly"
        )
    }
}

data class DiagnosticResult(
    val success: Boolean,
    val details: List<String>,
    val summary: String
)
