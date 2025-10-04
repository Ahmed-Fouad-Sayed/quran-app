package com.ahmedfouad.myquranapp.data.repository

import android.content.Context
import android.content.SharedPreferences
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Simple repository to track reading progress using SharedPreferences
 * Bypasses complex database dependencies
 */
@Singleton
class ReadingProgressRepository @Inject constructor(
    private val context: Context
) {
    
    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences("reading_progress", Context.MODE_PRIVATE)
    }
    
    /**
     * Get the current verse position (0-based index)
     * Default starts from verse 1 (Al-Fatihah)
     */
    fun getCurrentVersePosition(): Int {
        return prefs.getInt(KEY_CURRENT_VERSE_POSITION, 0)
    }
    
    /**
     * Save the current verse position
     */
    fun saveCurrentVersePosition(position: Int) {
        prefs.edit()
            .putInt(KEY_CURRENT_VERSE_POSITION, position)
            .apply()
    }
    
    /**
     * Get the next 20 verse positions for reading
     * Does NOT automatically advance position (call advancePosition separately)
     */
    fun getNext20VersePositions(): IntRange {
        return getNextVersePositions(20)
    }
    
    /**
     * Get the next N verse positions for reading
     * Supports flexible batch sizes for verse buffering
     * @param count Number of verses to get positions for (max 30 for buffering)
     */
    fun getNextVersePositions(count: Int): IntRange {
        val current = getCurrentVersePosition()
        val actualCount = minOf(count, 30).coerceAtLeast(1) // Max 30, min 1
        val start = current
        val end = (current + actualCount - 1).coerceAtMost(TOTAL_VERSES - 1)
        
        return start..end
    }
    
    /**
     * Advance position by specified number of verses
     */
    fun advancePosition(versesRead: Int) {
        val current = getCurrentVersePosition()
        val newPosition = (current + versesRead) % TOTAL_VERSES
        saveCurrentVersePosition(newPosition)
    }
    
    /**
     * Jump to specific verse position
     */
    fun jumpToPosition(position: Int) {
        val validPosition = position.coerceIn(0, TOTAL_VERSES - 1)
        saveCurrentVersePosition(validPosition)
    }
    
    /**
     * Jump to specific chapter and verse
     */
    fun jumpToChapterAndVerse(chapterNumber: Int, verseNumber: Int): Int {
        // Simplified calculation - in real app you'd query database for exact positions
        // This is approximate based on average chapter sizes
        val estimatedPosition = when (chapterNumber) {
            1 -> 0 + (verseNumber - 1) // Al-Fatihah starts at 0
            2 -> 7 + (verseNumber - 1) // Al-Baqarah starts at verse 7
            3 -> 293 + (verseNumber - 1) // Ali Imran starts around verse 293
            else -> {
                // Rough estimation for other chapters
                val avgVersesPerChapter = TOTAL_VERSES / 114
                (chapterNumber - 1) * avgVersesPerChapter + (verseNumber - 1)
            }
        }.coerceIn(0, TOTAL_VERSES - 1)
        
        saveCurrentVersePosition(estimatedPosition)
        return estimatedPosition
    }
    
    /**
     * Mark verses as completed and move to next batch
     * ONLY when user explicitly marks them as done
     */
    fun markCurrentBatchCompleted() {
        val current = getCurrentVersePosition()
        val next = (current + 20) % TOTAL_VERSES
        saveCurrentVersePosition(next)
    }
    
    /**
     * Mark specific verses as completed (user explicitly marked them as done)
     */
    fun markVersesAsCompleted(verseCount: Int) {
        advancePosition(verseCount)
    }
    
    /**
     * Reset progress to beginning
     */
    fun resetProgress() {
        saveCurrentVersePosition(0)
    }
    
    /**
     * Get reading statistics
     */
    fun getReadingStats(): ReadingStats {
        val currentPosition = getCurrentVersePosition()
        val totalRead = currentPosition
        val percentageComplete = if (TOTAL_VERSES > 0) {
            (totalRead.toFloat() / TOTAL_VERSES * 100).toInt()
        } else 0
        
        return ReadingStats(
            currentPosition = currentPosition,
            totalVersesRead = totalRead,
            totalVerses = TOTAL_VERSES,
            percentageComplete = percentageComplete,
            currentChapter = estimateChapterFromPosition(currentPosition),
            currentVerse = estimateVerseFromPosition(currentPosition)
        )
    }
    
    private fun estimateChapterFromPosition(position: Int): Int {
        // Simplified chapter estimation
        return when {
            position < 7 -> 1 // Al-Fatihah
            position < 293 -> 2 // Al-Baqarah  
            position < 493 -> 3 // Ali Imran
            else -> ((position / 53) + 1).coerceAtMost(114) // Rough average
        }
    }
    
    private fun estimateVerseFromPosition(position: Int): Int {
        // Simplified verse estimation within chapter
        return when {
            position < 7 -> position + 1 // Al-Fatihah verses 1-7
            position < 293 -> (position - 7) + 1 // Al-Baqarah verses
            position < 493 -> (position - 293) + 1 // Ali Imran verses
            else -> ((position % 53) + 1) // Rough average
        }.coerceAtLeast(1)
    }
    
    companion object {
        private const val KEY_CURRENT_VERSE_POSITION = "current_verse_position"
        private const val TOTAL_VERSES = 6019 // Total verses in Quran
    }
}

/**
 * Simple data class for reading statistics
 */
data class ReadingStats(
    val currentPosition: Int,
    val totalVersesRead: Int,
    val totalVerses: Int,
    val percentageComplete: Int,
    val currentChapter: Int = 1,
    val currentVerse: Int = 1
)
