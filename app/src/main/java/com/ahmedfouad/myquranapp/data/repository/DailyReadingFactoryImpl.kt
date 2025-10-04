package com.ahmedfouad.myquranapp.data.repository

import com.ahmedfouad.myquranapp.domain.model.*
import com.ahmedfouad.myquranapp.domain.repository.QuranRepository
import com.ahmedfouad.myquranapp.domain.repository.TafsirRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of DailyReadingFactory following factory pattern
 * Creates daily reading objects with proper composition
 */
@Singleton
class DailyReadingFactoryImpl @Inject constructor(
    private val quranRepository: QuranRepository,
    private val tafsirRepository: TafsirRepository,
    private val readingStrategy: DailyReadingStrategy
) : DailyReadingFactory {
    
    override suspend fun createDailyReading(date: LocalDate): DailyReading {
        return try {
            android.util.Log.d("DailyReadingFactory", "Creating daily reading for $date")
            
            // Use strategy to select verses
            val verses = readingStrategy.selectVerses(date)
            android.util.Log.d("DailyReadingFactory", "Strategy selected ${verses.size} verses")
            
            // Validate we have exactly 20 verses
            require(verses.size == 20) { "Daily reading must contain exactly 20 verses, got ${verses.size}" }
            
            // Collect tafsirs for all verses
            val tafsirMap = mutableMapOf<Long, List<TafsirWithSource>>()
            
            verses.forEach { verse ->
                try {
                    val tafsirs = tafsirRepository.getTafsirsForVerse(verse.id).first()
                    tafsirMap[verse.id] = tafsirs
                    android.util.Log.d("DailyReadingFactory", "Found ${tafsirs.size} tafsirs for verse ${verse.id}")
                } catch (e: Exception) {
                    android.util.Log.w("DailyReadingFactory", "Failed to get tafsirs for verse ${verse.id}: ${e.message}")
                    tafsirMap[verse.id] = emptyList()
                }
            }
            
            android.util.Log.d("DailyReadingFactory", "Successfully created daily reading")
            DailyReading(date, verses, tafsirMap)
            
        } catch (e: Exception) {
            android.util.Log.e("DailyReadingFactory", "Failed to create daily reading for $date", e)
            throw DailyReadingCreationException("Failed to create daily reading for $date: ${e.message}", e)
        }
    }
    
    override suspend fun createCustomReading(verses: List<Verse>): DailyReading {
        return try {
            require(verses.isNotEmpty()) { "Custom reading cannot be empty" }
            require(verses.size <= 20) { "Custom reading cannot contain more than 20 verses" }
            
            // Collect tafsirs for all verses
            val tafsirMap = mutableMapOf<Long, List<TafsirWithSource>>()
            
            verses.forEach { verse ->
                val tafsirs = tafsirRepository.getTafsirsForVerse(verse.id).first()
                tafsirMap[verse.id] = tafsirs
            }
            
            DailyReading(LocalDate.now(), verses, tafsirMap)
            
        } catch (e: Exception) {
            throw DailyReadingCreationException("Failed to create custom reading", e)
        }
    }
}

/**
 * Implementation of SequentialReadingStrategy
 * Selects verses in sequential order based on date
 */
class SequentialReadingStrategyImpl @Inject constructor(
    private val quranRepository: QuranRepository
) : SequentialReadingStrategy() {
    
    override suspend fun selectVerses(date: LocalDate): List<Verse> {
        return try {
            android.util.Log.d("SequentialReadingStrategy", "Selecting verses for $date")
            
            // Calculate offset based on date
            // This is a simplified implementation - you can enhance the algorithm
            val daysSinceEpoch = date.toEpochDay()
            val totalVerses = getTotalVerseCount()
            val offset = ((daysSinceEpoch * 20) % totalVerses).toInt()
            
            android.util.Log.d("SequentialReadingStrategy", "Calculated offset: $offset from total: $totalVerses")
            
            // Get 20 verses starting from the calculated offset
            val verses = getVersesPaginated(offset, 20)
            
            // If we don't have enough verses from the offset, wrap around
            if (verses.size < 20) {
                android.util.Log.d("SequentialReadingStrategy", "Need to wrap around, got ${verses.size} verses")
                val remainingCount = 20 - verses.size
                val additionalVerses = getVersesPaginated(0, remainingCount)
                val finalVerses = verses + additionalVerses
                android.util.Log.d("SequentialReadingStrategy", "Final verse count: ${finalVerses.size}")
                finalVerses
            } else {
                android.util.Log.d("SequentialReadingStrategy", "Got ${verses.size} verses successfully")
                verses
            }
            
        } catch (e: Exception) {
            android.util.Log.e("SequentialReadingStrategy", "Failed to select verses for $date", e)
            throw VerseSelectionException("Failed to select verses for $date: ${e.message}", e)
        }
    }
    
    // Helper methods that interact with repository
    private suspend fun getTotalVerseCount(): Long {
        return 6019 // Our database has 6019 verses
    }
    
    private suspend fun getVersesPaginated(offset: Int, limit: Int): List<Verse> {
        return try {
            android.util.Log.d("SequentialReadingStrategy", "Getting verses with offset=$offset, limit=$limit")
            
            // Use verse range to get consecutive verses
            val startVerseId = offset.toLong() + 1 // Verse IDs start at 1
            val endVerseId = startVerseId + limit - 1
            
            android.util.Log.d("SequentialReadingStrategy", "Getting verses from ID $startVerseId to $endVerseId")
            
            val verses = quranRepository.getVersesByRange(startVerseId, endVerseId).first()
            android.util.Log.d("SequentialReadingStrategy", "Retrieved ${verses.size} verses from range")
            
            verses
        } catch (e: Exception) {
            android.util.Log.e("SequentialReadingStrategy", "Failed to get paginated verses", e)
            // Fallback: try to get individual verses by ID
            try {
                val verses = mutableListOf<Verse>()
                for (i in 0 until limit) {
                    val verseId = (offset + i + 1).toLong()
                    val verse = quranRepository.getVerseById(verseId)
                    if (verse != null) {
                        verses.add(verse)
                    } else {
                        break // Stop if we can't find more verses
                    }
                }
                android.util.Log.d("SequentialReadingStrategy", "Fallback method got ${verses.size} verses")
                verses
            } catch (fallbackException: Exception) {
                android.util.Log.e("SequentialReadingStrategy", "Fallback method also failed", fallbackException)
                emptyList()
            }
        }
    }
}

/**
 * Custom exception for daily reading creation
 */
class DailyReadingCreationException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)

/**
 * Custom exception for verse selection
 */
class VerseSelectionException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)
