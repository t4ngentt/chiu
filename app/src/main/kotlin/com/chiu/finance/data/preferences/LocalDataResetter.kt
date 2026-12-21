package com.chiu.finance.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.chiu.finance.core.logging.CrashLogger
import com.chiu.finance.data.ChiuDatabase
import com.chiu.finance.domain.attachment.AttachmentRepository
import com.chiu.finance.domain.preferences.LocalDataRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The only place that erases everything. The database is cleared first so the preference
 * reset (which re-opens onboarding) cannot race ahead of the data it is hiding.
 */
@Singleton
class LocalDataResetter
@Inject
constructor(
  @ApplicationContext private val context: Context,
  private val database: ChiuDatabase,
  private val dataStore: DataStore<Preferences>,
  private val attachmentRepository: AttachmentRepository,
) : LocalDataRepository {

  override suspend fun deleteAll() {
    withContext(Dispatchers.IO) {
      database.clearAllTables()
      attachmentRepository.cleanupOnStart()
      dataStore.edit { it.clear() }
      CrashLogger.clear(context)
    }
  }
}
