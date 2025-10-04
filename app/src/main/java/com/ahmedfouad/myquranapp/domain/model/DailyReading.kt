package com.ahmedfouad.myquranapp.domain.model

import java.time.LocalDate

/**
 * Domain model representing a daily reading session with 20 verses and their tafsirs
 * 
 * @property date The date for this reading session
 * @property verses List of 20 verses for daily reading
 * @property tafsirs Map of verse ID to list of tafsirs for that verse
 */
data class DailyReading(
    val date: LocalDate,
    val verses: List<Verse>,
    val tafsirs: Map<Long, List<TafsirWithSource>>
) {
    init {
        require(verses.size == 20) { "Daily reading must contain exactly 20 verses" }
        require(verses.all { verse -> tafsirs.containsKey(verse.id) }) { 
            "All verses must have corresponding tafsirs" 
        }
    }
    
    /**
     * Get all unique surahs represented in this daily reading
     */
    val surahs: Set<Int>
        get() = verses.map { it.surahNumber }.toSet()
    
    /**
     * Get the range of verses covered (first to last)
     */
    val verseRange: String
        get() {
            val firstVerse = verses.first()
            val lastVerse = verses.last()
            return "${firstVerse.reference} - ${lastVerse.reference}"
        }
    
    /**
     * Get tafsirs for a specific verse
     */
    fun getTafsirsForVerse(verseId: Long): List<TafsirWithSource> {
        return tafsirs[verseId] ?: emptyList()
    }
}

/**
 * Factory interface for creating daily readings
 * Follows factory pattern for object creation as per SOLID principles
 */
interface DailyReadingFactory {
    /**
     * Create a daily reading for a specific date
     */
    suspend fun createDailyReading(date: LocalDate): DailyReading
    
    /**
     * Create a daily reading with custom verse selection
     */
    suspend fun createCustomReading(verses: List<Verse>): DailyReading
}

/**
 * Strategy interface for different daily reading algorithms
 * Allows for different verse selection strategies
 */
interface DailyReadingStrategy {
    /**
     * Select 20 verses based on the given date and strategy
     */
    suspend fun selectVerses(date: LocalDate): List<Verse>
}

/**
 * Sequential reading strategy - reads Quran in order
 */
abstract class SequentialReadingStrategy : DailyReadingStrategy {
    abstract override suspend fun selectVerses(date: LocalDate): List<Verse>
}

/**
 * Random reading strategy - selects verses randomly
 */
class RandomReadingStrategy : DailyReadingStrategy {
    override suspend fun selectVerses(date: LocalDate): List<Verse> {
        // Implementation would select 20 random verses
        // Could be weighted by surah importance or user preferences
        TODO("Implementation will be done in repository layer")
    }
}
