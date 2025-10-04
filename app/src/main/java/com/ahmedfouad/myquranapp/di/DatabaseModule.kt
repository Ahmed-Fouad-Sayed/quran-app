package com.ahmedfouad.myquranapp.di

import android.content.Context
import com.ahmedfouad.myquranapp.data.local.QuranDatabase
import com.ahmedfouad.myquranapp.data.repository.*
import com.ahmedfouad.myquranapp.domain.model.DailyReadingFactory
import com.ahmedfouad.myquranapp.domain.model.DailyReadingStrategy
import com.ahmedfouad.myquranapp.data.repository.SequentialReadingStrategyImpl
import com.ahmedfouad.myquranapp.domain.repository.BookmarkRepository
import com.ahmedfouad.myquranapp.domain.repository.HighlightRepository
import com.ahmedfouad.myquranapp.domain.repository.QuranRepository
import com.ahmedfouad.myquranapp.domain.repository.TafsirRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for database and repository dependencies
 * Follows dependency injection principles with interface segregation
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    /**
     * Provides the QuranDatabase instance
     * Singleton to ensure single database instance throughout the app
     */
    @Provides
    @Singleton
    fun provideQuranDatabase(@ApplicationContext context: Context): QuranDatabase {
        return QuranDatabase.getDatabase(context)
    }
    
    /**
     * Provides QuranRepository implementation
     * Uses interface segregation principle
     */
    @Provides
    @Singleton
    fun provideQuranRepository(database: QuranDatabase): QuranRepository {
        return QuranRepositoryImpl(database)
    }
    
    /**
     * Provides TafsirRepository implementation
     */
    @Provides
    @Singleton
    fun provideTafsirRepository(database: QuranDatabase): TafsirRepository {
        return TafsirRepositoryImpl(database)
    }
    
    /**
     * Provides BookmarkRepository implementation
     */
    @Provides
    @Singleton
    fun provideBookmarkRepository(database: QuranDatabase): BookmarkRepository {
        return BookmarkRepositoryImpl(database)
    }
    
    /**
     * Provides HighlightRepository implementation
     */
    @Provides
    @Singleton
    fun provideHighlightRepository(database: QuranDatabase): HighlightRepository {
        return HighlightRepositoryImpl(database)
    }
    
    /**
     * Provides DailyReadingStrategy implementation
     * Using Sequential strategy as default
     */
    @Provides
    @Singleton
    fun provideDailyReadingStrategy(
        quranRepository: QuranRepository
    ): DailyReadingStrategy {
        return SequentialReadingStrategyImpl(quranRepository)
    }
    
    /**
     * Provides DailyReadingFactory implementation
     */
    @Provides
    @Singleton
    fun provideDailyReadingFactory(
        quranRepository: QuranRepository,
        tafsirRepository: TafsirRepository,
        strategy: DailyReadingStrategy
    ): DailyReadingFactory {
        return com.ahmedfouad.myquranapp.data.repository.DailyReadingFactoryImpl(quranRepository, tafsirRepository, strategy)
    }
}
