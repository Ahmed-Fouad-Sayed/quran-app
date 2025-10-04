package com.ahmedfouad.myquranapp.work

import androidx.work.ListenableWorker
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoMap

/**
 * Hilt module for WorkManager integration
 * This module is handled automatically by Hilt when using @HiltWorker
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class WorkerModule
