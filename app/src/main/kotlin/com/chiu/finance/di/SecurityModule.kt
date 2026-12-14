package com.chiu.finance.di

import com.chiu.finance.data.security.DatabaseKeyWrapper
import com.chiu.finance.data.security.KeystoreKeyWrapper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {
  @Provides
  @Singleton
  fun provideDatabaseKeyWrapper(): DatabaseKeyWrapper = KeystoreKeyWrapper()
}
