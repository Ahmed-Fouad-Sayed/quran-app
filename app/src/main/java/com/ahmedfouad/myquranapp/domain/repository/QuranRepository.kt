package com.ahmedfouad.myquranapp.domain.repository

import com.ahmedfouad.myquranapp.domain.model.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Repository interface for Quran data operations
 * Follows interface segregation principle by separating concerns
 */
interface QuranRepository {
    
    // Surah operations
    suspend fun getAllSurahs(): Flow<List<Surah>>
    suspend fun getSurahByNumber(surahNumber: Int): Surah?
    
    // Verse operations
    suspend fun getVersesBysurahNumber(surahNumber: Int): Flow<List<Verse>>
    suspend fun getVerseById(verseId: Long): Verse?
    suspend fun getVersesByRange(startVerseId: Long, endVerseId: Long): Flow<List<Verse>>
    
    // Daily reading operations
    suspend fun getDailyReading(date: LocalDate): DailyReading?
    suspend fun getNextDailyReading(currentDate: LocalDate): DailyReading?
    suspend fun getPreviousDailyReading(currentDate: LocalDate): DailyReading?
    
    // Search operations
    suspend fun searchVerses(query: String): Flow<List<Verse>>
    suspend fun searchInArabicText(query: String): Flow<List<Verse>>
    suspend fun searchInTranslation(query: String): Flow<List<Verse>>
}

/**
 * Repository interface for Tafsir operations
 * Separated for better interface segregation
 */
interface TafsirRepository {
    
    // Tafsir source operations
    suspend fun getAllTafsirSources(): Flow<List<TafsirSource>>
    suspend fun getTafsirSourceById(sourceId: Long): TafsirSource?
    suspend fun getTafsirSourcesByLanguage(language: Language): Flow<List<TafsirSource>>
    
    // Tafsir operations
    suspend fun getTafsirsForVerse(verseId: Long): Flow<List<TafsirWithSource>>
    suspend fun getTafsirsForVerseBySource(verseId: Long, sourceId: Long): Flow<List<TafsirWithSource>>
    suspend fun getTafsirById(tafsirId: Long): Tafsir?
    
    // Filtering operations
    suspend fun filterTafsirsBySource(verseId: Long, sourceIds: List<Long>): Flow<List<TafsirWithSource>>
    suspend fun filterTafsirsByLanguage(verseId: Long, languages: List<Language>): Flow<List<TafsirWithSource>>
    
    // Search in tafsirs
    suspend fun searchTafsirs(query: String): Flow<List<TafsirWithSource>>
}

