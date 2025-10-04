package com.ahmedfouad.myquranapp.di

import android.content.Context
import com.ahmedfouad.myquranapp.data.preferences.TafsirPreferencesManager
import com.ahmedfouad.myquranapp.data.repository.ReadingProgressRepository
import com.ahmedfouad.myquranapp.data.repository.SimpleVerseReader
import com.ahmedfouad.myquranapp.domain.usecase.GetSimpleReadingUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Dagger Hilt module for Simple Reading dependencies
 * Provides lightweight reading system that bypasses complex database issues
 */
@Module
@InstallIn(SingletonComponent::class)
object SimpleReadingModule {
    
    @Provides
    @Singleton
    fun provideReadingProgressRepository(
        @ApplicationContext context: Context
    ): ReadingProgressRepository {
        return ReadingProgressRepository(context)
    }
    
    @Provides
    @Singleton
    fun provideSimpleVerseReader(
        @ApplicationContext context: Context,
        progressRepository: ReadingProgressRepository
    ): SimpleVerseReader {
        return SimpleVerseReader(context, progressRepository)
    }
    
    @Provides
    @Singleton
    fun provideGetSimpleReadingUseCase(
        verseReader: SimpleVerseReader,
        tafsirPreferencesManager: TafsirPreferencesManager
    ): GetSimpleReadingUseCase {
        return GetSimpleReadingUseCase(verseReader, tafsirPreferencesManager)
    }
}
