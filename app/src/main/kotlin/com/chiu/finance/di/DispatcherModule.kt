package com.chiu.finance.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** CPU-bound report, filter, and aggregation work, kept off the main thread. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ComputationDispatcher

@Module
@InstallIn(SingletonComponent::class)
object DispatcherModule {
  @Provides
  @ComputationDispatcher
  fun provideComputationDispatcher(): CoroutineDispatcher = Dispatchers.Default
}
