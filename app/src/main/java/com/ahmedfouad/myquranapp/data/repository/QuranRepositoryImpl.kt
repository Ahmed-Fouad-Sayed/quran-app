package com.ahmedfouad.myquranapp.data.repository

import com.ahmedfouad.myquranapp.data.local.QuranDatabase
import com.ahmedfouad.myquranapp.data.local.ChapterEntity
import com.ahmedfouad.myquranapp.data.local.VerseEntity
import com.ahmedfouad.myquranapp.data.local.toDomainModel
import com.ahmedfouad.myquranapp.domain.model.*
import com.ahmedfouad.myquranapp.domain.repository.QuranRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of QuranRepository following defensive programming principles
 * Updated to work with the new optimized database schema
 * Includes input validation and error handling
 */
@Singleton
class QuranRepositoryImpl @Inject constructor(
    private val database: QuranDatabase
) : QuranRepository {
    
    private val chapterDao = database.chapterDao()
    private val verseDao = database.verseDao()
    
    override suspend fun getAllSurahs(): Flow<List<Surah>> {
        return try {
            chapterDao.getAllChapters().map { entities ->
                entities.map { chapterEntity ->
                    // Calculate verse count for each chapter
                    val verseCount = verseDao.getVerseCountByChapter(chapterEntity.chapterId)
                    chapterEntity.toDomainModel().copy(verseCount = verseCount)
                }
            }
        } catch (e: Exception) {
            throw QuranDataException("Failed to fetch surahs", e)
        }
    }
    
    override suspend fun getSurahByNumber(surahNumber: Int): Surah? {
        return try {
            validateSurahNumber(surahNumber)
            val chapterEntity = chapterDao.getChapterByNumber(surahNumber)
            chapterEntity?.let { chapter ->
                val verseCount = verseDao.getVerseCountByChapter(chapter.chapterId)
                chapter.toDomainModel().copy(verseCount = verseCount)
            }
        } catch (e: Exception) {
            throw QuranDataException("Failed to fetch surah $surahNumber", e)
        }
    }
    
    override suspend fun getVersesBysurahNumber(surahNumber: Int): Flow<List<Verse>> {
        return try {
            validateSurahNumber(surahNumber)
            val chapter = chapterDao.getChapterByNumber(surahNumber)
            if (chapter != null) {
                verseDao.getVersesByChapterId(chapter.chapterId).map { entities ->
                    entities.mapIndexed { index, verseEntity ->
                        // Calculate verse number based on position (index + 1)
                        verseEntity.toDomainModel(surahNumber, index + 1)
                    }
                }
            } else {
                kotlinx.coroutines.flow.flowOf(emptyList())
            }
        } catch (e: Exception) {
            throw QuranDataException("Failed to fetch verses for surah $surahNumber", e)
        }
    }
    
    override suspend fun getVerseById(verseId: Long): Verse? {
        return try {
            validateVerseId(verseId)
            val verseEntity = verseDao.getVerseById(verseId)
            verseEntity?.let { verse ->
                // Get chapter info to determine surah number
                val chapter = chapterDao.getChapterById(verse.chapterId)
                if (chapter != null) {
                    // Calculate verse number within chapter
                    val versesInChapter = verseDao.getVersesByChapterId(verse.chapterId).first()
                    val verseIndex = versesInChapter.indexOfFirst { it.verseId == verseId }
                    val verseNumber = if (verseIndex >= 0) verseIndex + 1 else 1
                    
                    verse.toDomainModel(chapter.getChapterNumber(), verseNumber)
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            throw QuranDataException("Failed to fetch verse $verseId", e)
        }
    }
    
    override suspend fun getVersesByRange(startVerseId: Long, endVerseId: Long): Flow<List<Verse>> {
        return try {
            validateVerseRange(startVerseId, endVerseId)
            verseDao.getVersesByRange(startVerseId, endVerseId).map { entities ->
                entities.map { verseEntity ->
                    // Get chapter info for each verse
                    val chapter = chapterDao.getChapterById(verseEntity.chapterId)
                    val chapterNumber = chapter?.getChapterNumber() ?: 1
                    
                    // Calculate verse number (simplified - just use position for now)
                    val verseNumber = 1 // TODO: Implement proper verse numbering
                    verseEntity.toDomainModel(chapterNumber, verseNumber)
                }
            }
        } catch (e: Exception) {
            throw QuranDataException("Failed to fetch verses in range $startVerseId-$endVerseId", e)
        }
    }
    
    override suspend fun getDailyReading(date: LocalDate): DailyReading? {
        return try {
            validateDate(date)
            android.util.Log.d("QuranRepository", "Getting daily reading for $date")
            
            // Implementation for daily reading algorithm
            // For now, return first 20 verses as a placeholder
            val verseEntities = verseDao.getVersesPaginated(0).take(20)
            android.util.Log.d("QuranRepository", "Retrieved ${verseEntities.size} verse entities")
            
            if (verseEntities.isNotEmpty()) {
                val verses = verseEntities.mapIndexed { index, verseEntity ->
                    android.util.Log.d("QuranRepository", "Processing verse ${verseEntity.verseId} from chapter ${verseEntity.chapterId}")
                    
                    // Get chapter info for each verse
                    val chapter = chapterDao.getChapterById(verseEntity.chapterId)
                    android.util.Log.d("QuranRepository", "Chapter lookup result: ${chapter?.surahName ?: "null"}")
                    
                    val chapterNumber = chapter?.getChapterNumber() ?: verseEntity.chapterId.toInt()
                    verseEntity.toDomainModel(chapterNumber, index + 1)
                }
                
                android.util.Log.d("QuranRepository", "Successfully mapped ${verses.size} verses")
                
                // Get tafsirs for each verse
                val tafsirRepository = TafsirRepositoryImpl(database)
                val verseTafsirs = mutableMapOf<Long, List<TafsirWithSource>>()
                
                verses.forEach { verse ->
                    try {
                        val tafsirs = tafsirRepository.getTafsirsForVerse(verse.id).first()
                        verseTafsirs[verse.id] = tafsirs
                        android.util.Log.d("QuranRepository", "Found ${tafsirs.size} tafsirs for verse ${verse.id}")
                    } catch (e: Exception) {
                        // If tafsirs fail to load, continue with empty list
                        android.util.Log.w("QuranRepository", "Failed to load tafsirs for verse ${verse.id}: ${e.message}")
                        verseTafsirs[verse.id] = emptyList()
                    }
                }
                
                android.util.Log.d("QuranRepository", "Successfully created daily reading")
                DailyReading(date, verses, verseTafsirs)
            } else {
                android.util.Log.e("QuranRepository", "No verse entities found!")
                null
            }
        } catch (e: Exception) {
            android.util.Log.e("QuranRepository", "Failed to get daily reading", e)
            throw QuranDataException("Failed to get daily reading for $date", e)
        }
    }
    
    override suspend fun getNextDailyReading(currentDate: LocalDate): DailyReading? {
        return getDailyReading(currentDate.plusDays(1))
    }
    
    override suspend fun getPreviousDailyReading(currentDate: LocalDate): DailyReading? {
        return getDailyReading(currentDate.minusDays(1))
    }
    
    override suspend fun searchVerses(query: String): Flow<List<Verse>> {
        return try {
            validateSearchQuery(query)
            verseDao.searchVerses(query).map { entities ->
                entities.map { verseEntity ->
                    // Get chapter info for each verse
                    val chapter = chapterDao.getChapterById(verseEntity.chapterId)
                    val chapterNumber = chapter?.getChapterNumber() ?: 1
                    verseEntity.toDomainModel(chapterNumber, 1) // Simplified verse numbering
                }
            }
        } catch (e: Exception) {
            throw QuranDataException("Failed to search verses with query: $query", e)
        }
    }
    
    override suspend fun searchInArabicText(query: String): Flow<List<Verse>> {
        return try {
            validateSearchQuery(query)
            verseDao.searchInArabicText(query).map { entities ->
                entities.map { verseEntity ->
                    // Get chapter info for each verse
                    val chapter = chapterDao.getChapterById(verseEntity.chapterId)
                    val chapterNumber = chapter?.getChapterNumber() ?: 1
                    verseEntity.toDomainModel(chapterNumber, 1) // Simplified verse numbering
                }
            }
        } catch (e: Exception) {
            throw QuranDataException("Failed to search Arabic text with query: $query", e)
        }
    }
    
    override suspend fun searchInTranslation(query: String): Flow<List<Verse>> {
        return try {
            validateSearchQuery(query)
            // Since new schema doesn't have translations, return empty flow
            kotlinx.coroutines.flow.flowOf(emptyList())
        } catch (e: Exception) {
            throw QuranDataException("Failed to search translation with query: $query", e)
        }
    }
    
    // Validation methods - defensive programming
    private fun validateSurahNumber(surahNumber: Int) {
        require(surahNumber in 1..114) { "Surah number must be between 1 and 114" }
    }
    
    private fun validateVerseId(verseId: Long) {
        require(verseId > 0) { "Verse ID must be positive" }
    }
    
    private fun validateVerseRange(startVerseId: Long, endVerseId: Long) {
        require(startVerseId > 0) { "Start verse ID must be positive" }
        require(endVerseId > 0) { "End verse ID must be positive" }
        require(startVerseId <= endVerseId) { "Start verse ID must be less than or equal to end verse ID" }
    }
    
    private fun validateDate(date: LocalDate) {
        require(date <= LocalDate.now()) { "Date cannot be in the future" }
    }
    
    private fun validateSearchQuery(query: String) {
        require(query.isNotBlank()) { "Search query cannot be blank" }
        require(query.length >= 2) { "Search query must be at least 2 characters" }
    }
}

/**
 * Helper extension function for ChapterEntity
 */
private fun ChapterEntity.getChapterNumber(): Int {
    return chapterNumber ?: 1 // Default to 1 if null
}

/**
 * Custom exception for Quran data operations
 */
class QuranDataException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)