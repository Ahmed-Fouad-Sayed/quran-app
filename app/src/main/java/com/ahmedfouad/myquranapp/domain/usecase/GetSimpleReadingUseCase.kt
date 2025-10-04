package com.ahmedfouad.myquranapp.domain.usecase

import android.util.Log
import com.ahmedfouad.myquranapp.data.repository.SimpleVerseReader
import com.ahmedfouad.myquranapp.data.repository.SimpleVerse
import com.ahmedfouad.myquranapp.data.repository.SimpleTafsir
import com.ahmedfouad.myquranapp.data.repository.ReadingStats
import com.ahmedfouad.myquranapp.data.preferences.TafsirPreferencesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Simple use case to get verses for reading without complex dependencies
 * Enhanced with verse buffering (max 30 verses) and better error handling
 */
@Singleton
class GetSimpleReadingUseCase @Inject constructor(
    private val verseReader: SimpleVerseReader,
    private val tafsirPreferencesManager: TafsirPreferencesManager
) {
    
    private val maxBufferSize = 30 // Buffer up to 30 verses max as requested
    private var cachedVerses: List<VerseWithTafsir> = emptyList()
    private var cachePosition = 0
    
    /**
     * Get the next batch of verses to read with smart buffering
     */
    suspend fun getNextReading(): SimpleReading {
        return withContext(Dispatchers.IO) {
            try {
                Log.d("GetSimpleReadingUseCase", "Getting next reading batch")
                
                // Check if we need to load more verses from cache or database
                if (needsMoreVerses()) {
                    loadMoreVerses()
                }
                
                // Get next batch from cache (usually 20 verses)
                val batchSize = minOf(20, cachedVerses.size - cachePosition)
                val versesForReading = if (batchSize > 0) {
                    cachedVerses.subList(cachePosition, cachePosition + batchSize)
                } else {
                    // If no cached verses, try to load directly
                    loadDirectFromDatabase()
                }
                
                Log.d("GetSimpleReadingUseCase", "Returning ${versesForReading.size} verses")
                
                val progress = verseReader.getReadingProgress()
                
                SimpleReading(
                    verses = versesForReading,
                    progress = progress
                )
                
            } catch (e: Exception) {
                Log.e("GetSimpleReadingUseCase", "Error getting reading", e)
                // Return test data as fallback to ensure app loads
                createTestReading()
            }
        }
    }
    
    /**
     * Create a test reading with minimal data to ensure app loads
     */
    private fun createTestReading(): SimpleReading {
        Log.w("GetSimpleReadingUseCase", "Creating test reading as fallback")
        
        val testVerse = SimpleVerse(
            id = 1L,
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            chapterId = 1L,
            chapterName = "Al-Fatihah",
            chapterNumber = 1,
            verseNumber = 1,
            position = 0
        )
        
        val testTafsir = SimpleTafsir(
            text = "In the name of Allah, the Most Gracious, the Most Merciful.",
            bookTitle = "Test Tafsir",
            author = "System Generated"
        )
        
        val verseWithTafsir = VerseWithTafsir(testVerse, listOf(testTafsir))
        
        return SimpleReading(
            verses = listOf(verseWithTafsir),
            progress = ReadingStats(0, 0, 6019, 0)
        )
    }
    
    /**
     * Load verses directly from database as fallback
     */
    private fun loadDirectFromDatabase(): List<VerseWithTafsir> {
        return try {
            val verses = verseReader.getNextVersesBatch(20)
            Log.d("GetSimpleReadingUseCase", "Loaded ${verses.size} verses directly from database")
            
            verses.map { verse ->
                val preferences = tafsirPreferencesManager.getCurrentPreferences()
                val tafsirs = verseReader.getTafsirForVerse(
                    verse.id,
                    preferences.effectiveSelectedIds,
                    preferences.maxTafsirsPerVerse
                )
                VerseWithTafsir(verse, tafsirs)
            }
        } catch (e: Exception) {
            Log.e("GetSimpleReadingUseCase", "Error loading directly from database", e)
            emptyList()
        }
    }
    
    /**
     * Check if we need to load more verses into the buffer
     */
    private fun needsMoreVerses(): Boolean {
        val remainingInCache = cachedVerses.size - cachePosition
        return remainingInCache < 20 // Load more if less than a full batch remaining
    }
    
    /**
     * Load more verses into the buffer (up to maxBufferSize)
     */
    private fun loadMoreVerses() {
        try {
            // Calculate how many new verses we need
            val currentSize = cachedVerses.size - cachePosition
            val neededSize = maxBufferSize - currentSize
            
            if (neededSize > 0) {
                Log.d("GetSimpleReadingUseCase", "Loading $neededSize more verses into buffer")
                
                // Remove old verses that have been consumed
                if (cachePosition > 0) {
                    cachedVerses = cachedVerses.subList(cachePosition, cachedVerses.size)
                    cachePosition = 0
                }
                
                // Load new verses
                val newVerses = verseReader.getNextVersesBatch(neededSize)
                Log.d("GetSimpleReadingUseCase", "Loaded ${newVerses.size} new verses from database")
                
                // Add tafsir for each new verse
                val preferences = tafsirPreferencesManager.getCurrentPreferences()
                val newVersesWithTafsir = newVerses.map { verse ->
                    val tafsirs = verseReader.getTafsirForVerse(
                        verse.id,
                        preferences.effectiveSelectedIds,
                        preferences.maxTafsirsPerVerse
                    )
                    VerseWithTafsir(verse, tafsirs)
                }
                
                // Add to cache
                cachedVerses = cachedVerses + newVersesWithTafsir
                
                Log.d("GetSimpleReadingUseCase", "Buffer now contains ${cachedVerses.size} verses")
            }
        } catch (e: Exception) {
            Log.e("GetSimpleReadingUseCase", "Error loading more verses", e)
        }
    }
    
    /**
     * Mark current batch as completed (user explicitly marked as done)
     * Returns new reading after advancing
     */
    suspend fun markBatchAsCompleted(): SimpleReading {
        return withContext(Dispatchers.IO) {
            try {
                verseReader.markBatchCompleted()
                cachePosition += 20 // Move forward in cache
                Log.d("GetSimpleReadingUseCase", "Batch marked as completed by user")
                getNextReading() // Load next batch after marking as done
            } catch (e: Exception) {
                Log.e("GetSimpleReadingUseCase", "Error marking batch completed", e)
                createTestReading() // Return test reading on error
            }
        }
    }
    
    /**
     * Mark single verse as completed (user explicitly marked as done)
     * Returns new reading after advancing
     */
    suspend fun markVerseAsCompleted(): SimpleReading {
        return withContext(Dispatchers.IO) {
            try {
                verseReader.markVerseCompleted()
                cachePosition += 1 // Move forward one verse in cache
                Log.d("GetSimpleReadingUseCase", "Verse marked as completed by user")
                getNextReading() // Load next verse after marking as done
            } catch (e: Exception) {
                Log.e("GetSimpleReadingUseCase", "Error marking verse completed", e)
                createTestReading() // Return test reading on error
            }
        }
    }
    
    /**
     * Jump to specific chapter by name and verse
     */
    suspend fun jumpToChapterAndVerse(chapterName: String, verseNumber: Int): SimpleReading {
        return withContext(Dispatchers.IO) {
            try {
                verseReader.jumpToChapterAndVerse(chapterName, verseNumber)
                // Clear cache when jumping to new position
                cachedVerses = emptyList()
                cachePosition = 0
                getNextReading()
            } catch (e: Exception) {
                Log.e("GetSimpleReadingUseCase", "Error jumping to chapter $chapterName verse $verseNumber", e)
                createTestReading() // Return test reading on error
            }
        }
    }
    
    /**
     * Jump to specific chapter and verse (legacy method for backwards compatibility)
     */
    suspend fun jumpToChapterAndVerse(chapterNumber: Int, verseNumber: Int): SimpleReading {
        return withContext(Dispatchers.IO) {
            try {
                verseReader.jumpToChapterAndVerse(chapterNumber, verseNumber)
                // Clear cache when jumping to new position
                cachedVerses = emptyList()
                cachePosition = 0
                getNextReading()
            } catch (e: Exception) {
                Log.e("GetSimpleReadingUseCase", "Error jumping to chapter $chapterNumber verse $verseNumber", e)
                createTestReading() // Return test reading on error
            }
        }
    }
    
    /**
     * Reset reading progress to beginning
     */
    suspend fun resetProgress(): SimpleReading {
        return withContext(Dispatchers.IO) {
            try {
                verseReader.resetToBeginning()
                // Clear cache when resetting
                cachedVerses = emptyList()
                cachePosition = 0
                getNextReading()
            } catch (e: Exception) {
                Log.e("GetSimpleReadingUseCase", "Error resetting progress", e)
                createTestReading() // Return test reading on error
            }
        }
    }
}

/**
 * Simple reading container
 */
data class SimpleReading(
    val verses: List<VerseWithTafsir>,
    val progress: ReadingStats
) {
    val isEmpty: Boolean get() = verses.isEmpty()
    val verseCount: Int get() = verses.size
}

/**
 * Verse with its tafsirs
 */
data class VerseWithTafsir(
    val verse: SimpleVerse,
    val tafsirs: List<SimpleTafsir>
)