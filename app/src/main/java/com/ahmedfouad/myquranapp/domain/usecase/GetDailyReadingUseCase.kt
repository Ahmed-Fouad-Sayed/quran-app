package com.ahmedfouad.myquranapp.domain.usecase

import com.ahmedfouad.myquranapp.domain.model.DailyReading
import com.ahmedfouad.myquranapp.domain.model.DailyReadingFactory
import com.ahmedfouad.myquranapp.domain.model.DailyReadingStrategy
import com.ahmedfouad.myquranapp.domain.repository.QuranRepository
import java.time.LocalDate
import javax.inject.Inject

/**
 * Use case for getting daily reading content
 * Implements business logic for daily reading feature
 * 
 * @property quranRepository Repository for Quran data
 * @property dailyReadingFactory Factory for creating daily reading objects
 * @property readingStrategy Strategy for verse selection
 */
class GetDailyReadingUseCase @Inject constructor(
    private val quranRepository: QuranRepository,
    private val dailyReadingFactory: DailyReadingFactory,
    private val readingStrategy: DailyReadingStrategy
) {
    
    /**
     * Get daily reading for today
     */
    suspend fun getTodayReading(): Result<DailyReading> {
        return getDailyReading(LocalDate.now())
    }
    
    /**
     * Get daily reading for specific date
     */
    suspend fun getDailyReading(date: LocalDate): Result<DailyReading> {
        return try {
            android.util.Log.d("GetDailyReadingUseCase", "Getting daily reading for $date")
            
            // First try to get existing daily reading
            val existingReading = quranRepository.getDailyReading(date)
            if (existingReading != null) {
                android.util.Log.d("GetDailyReadingUseCase", "Found existing daily reading with ${existingReading.verses.size} verses")
                Result.success(existingReading)
            } else {
                android.util.Log.d("GetDailyReadingUseCase", "No existing reading found, creating new one using factory")
                
                // Create new daily reading using factory
                val newReading = dailyReadingFactory.createDailyReading(date)
                android.util.Log.d("GetDailyReadingUseCase", "Factory created reading with ${newReading.verses.size} verses")
                Result.success(newReading)
            }
        } catch (e: Exception) {
            android.util.Log.e("GetDailyReadingUseCase", "Failed to get daily reading for $date", e)
            Result.failure(DailyReadingException("Failed to get daily reading for $date: ${e.message}", e))
        }
    }
    
    /**
     * Get next day's reading
     */
    suspend fun getNextReading(currentDate: LocalDate): Result<DailyReading> {
        return try {
            val nextDate = currentDate.plusDays(1)
            val nextReading = quranRepository.getNextDailyReading(currentDate)
                ?: dailyReadingFactory.createDailyReading(nextDate)
            
            Result.success(nextReading)
        } catch (e: Exception) {
            Result.failure(DailyReadingException("Failed to get next reading", e))
        }
    }
    
    /**
     * Get previous day's reading
     */
    suspend fun getPreviousReading(currentDate: LocalDate): Result<DailyReading> {
        return try {
            val previousDate = currentDate.minusDays(1)
            val previousReading = quranRepository.getPreviousDailyReading(currentDate)
                ?: dailyReadingFactory.createDailyReading(previousDate)
            
            Result.success(previousReading)
        } catch (e: Exception) {
            Result.failure(DailyReadingException("Failed to get previous reading", e))
        }
    }
}

/**
 * Custom exception for daily reading operations
 */
class DailyReadingException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)
