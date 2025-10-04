package com.ahmedfouad.myquranapp.data.repository

import com.ahmedfouad.myquranapp.data.local.QuranDatabase
import com.ahmedfouad.myquranapp.data.local.TafsirTextEntity
import com.ahmedfouad.myquranapp.data.local.TafsirBookEntity
import com.ahmedfouad.myquranapp.data.local.TafsirWithBookEntity
import com.ahmedfouad.myquranapp.data.local.toDomainModel
import com.ahmedfouad.myquranapp.domain.model.*
import com.ahmedfouad.myquranapp.domain.repository.TafsirRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of TafsirRepository following defensive programming principles
 * Updated to work with the new optimized database schema (tafsir_book and tafsir_text tables)
 */
@Singleton
class TafsirRepositoryImpl @Inject constructor(
    private val database: QuranDatabase
) : TafsirRepository {
    
    private val tafsirDao = database.tafsirDao()
    
    override suspend fun getAllTafsirSources(): Flow<List<TafsirSource>> {
        return try {
            tafsirDao.getAllTafsirBooks().map { entities ->
                entities.map { it.toDomainModel() }
            }
        } catch (e: Exception) {
            throw TafsirDataException("Failed to fetch tafsir sources", e)
        }
    }
    
    override suspend fun getTafsirSourceById(sourceId: Long): TafsirSource? {
        return try {
            validateSourceId(sourceId)
            tafsirDao.getTafsirBookById(sourceId)?.toDomainModel()
        } catch (e: Exception) {
            throw TafsirDataException("Failed to fetch tafsir source $sourceId", e)
        }
    }
    
    override suspend fun getTafsirSourcesByLanguage(language: Language): Flow<List<TafsirSource>> {
        return try {
            // Since the new schema doesn't have language field in tafsir_book,
            // we'll return all sources and filter in memory if needed
            tafsirDao.getAllTafsirBooks().map { entities ->
                entities.map { it.toDomainModel() }
                    .filter { it.language == language }
            }
        } catch (e: Exception) {
            throw TafsirDataException("Failed to fetch tafsir sources for language ${language.code}", e)
        }
    }
    
    override suspend fun getTafsirsForVerse(verseId: Long): Flow<List<TafsirWithSource>> {
        return try {
            validateVerseId(verseId)
            tafsirDao.getTafsirsForVerse(verseId).map { entities ->
                entities.map { it.toDomainModel() }
            }
        } catch (e: Exception) {
            throw TafsirDataException("Failed to fetch tafsirs for verse $verseId", e)
        }
    }
    
    override suspend fun getTafsirsForVerseBySource(verseId: Long, sourceId: Long): Flow<List<TafsirWithSource>> {
        return try {
            validateVerseId(verseId)
            validateSourceId(sourceId)
            tafsirDao.getTafsirsForVerseByBook(verseId, sourceId).map { entities ->
                entities.map { it.toDomainModel() }
            }
        } catch (e: Exception) {
            throw TafsirDataException("Failed to fetch tafsirs for verse $verseId from source $sourceId", e)
        }
    }
    
    override suspend fun getTafsirById(tafsirId: Long): Tafsir? {
        return try {
            validateTafsirId(tafsirId)
            tafsirDao.getTafsirById(tafsirId)?.toDomainModel()
        } catch (e: Exception) {
            throw TafsirDataException("Failed to fetch tafsir $tafsirId", e)
        }
    }
    
    override suspend fun filterTafsirsBySource(verseId: Long, sourceIds: List<Long>): Flow<List<TafsirWithSource>> {
        return try {
            validateVerseId(verseId)
            validateSourceIds(sourceIds)
            tafsirDao.filterTafsirsByBook(verseId, sourceIds).map { entities ->
                entities.map { it.toDomainModel() }
            }
        } catch (e: Exception) {
            throw TafsirDataException("Failed to filter tafsirs by sources for verse $verseId", e)
        }
    }
    
    override suspend fun filterTafsirsByLanguage(verseId: Long, languages: List<Language>): Flow<List<TafsirWithSource>> {
        return try {
            validateVerseId(verseId)
            require(languages.isNotEmpty()) { "Languages list cannot be empty" }
            
            // Since the new schema doesn't support filtering by language at DB level,
            // we'll get all tafsirs for the verse and filter in memory
            tafsirDao.getTafsirsForVerse(verseId).map { entities ->
                entities.map { it.toDomainModel() }
                    .filter { tafsirWithSource ->
                        languages.contains(tafsirWithSource.language)
                    }
            }
        } catch (e: Exception) {
            throw TafsirDataException("Failed to filter tafsirs by languages for verse $verseId", e)
        }
    }
    
    override suspend fun searchTafsirs(query: String): Flow<List<TafsirWithSource>> {
        return try {
            validateSearchQuery(query)
            tafsirDao.searchTafsirs(query).map { entities ->
                entities.map { it.toDomainModel() }
            }
        } catch (e: Exception) {
            throw TafsirDataException("Failed to search tafsirs with query: $query", e)
        }
    }
    
    /**
     * New method specific to the optimized schema
     * Get tafsirs for an entire chapter
     */
    suspend fun getTafsirsForChapter(chapterId: Long): Flow<List<TafsirWithSource>> {
        return try {
            require(chapterId > 0) { "Chapter ID must be positive" }
            tafsirDao.getTafsirsForChapter(chapterId).map { entities ->
                entities.map { it.toDomainModel() }
            }
        } catch (e: Exception) {
            throw TafsirDataException("Failed to fetch tafsirs for chapter $chapterId", e)
        }
    }
    
    /**
     * Get tafsirs by author name
     */
    suspend fun getTafsirsByAuthor(author: String): Flow<List<TafsirWithSource>> {
        return try {
            require(author.isNotBlank()) { "Author name cannot be blank" }
            tafsirDao.getTafsirsByAuthor(author).map { entities ->
                entities.map { it.toDomainModel() }
            }
        } catch (e: Exception) {
            throw TafsirDataException("Failed to fetch tafsirs by author: $author", e)
        }
    }
    
    // Validation methods - defensive programming
    private fun validateVerseId(verseId: Long) {
        require(verseId > 0) { "Verse ID must be positive" }
    }
    
    private fun validateSourceId(sourceId: Long) {
        require(sourceId > 0) { "Source ID must be positive" }
    }
    
    private fun validateTafsirId(tafsirId: Long) {
        require(tafsirId > 0) { "Tafsir ID must be positive" }
    }
    
    private fun validateSourceIds(sourceIds: List<Long>) {
        require(sourceIds.isNotEmpty()) { "Source IDs list cannot be empty" }
        require(sourceIds.all { it > 0 }) { "All source IDs must be positive" }
    }
    
    private fun validateSearchQuery(query: String) {
        require(query.isNotBlank()) { "Search query cannot be blank" }
        require(query.length >= 2) { "Search query must be at least 2 characters" }
    }
}

/**
 * Custom exception for Tafsir data operations
 */
class TafsirDataException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)