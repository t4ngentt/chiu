package com.chiu.finance.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.chiu.finance.core.logging.CrashLogger
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.data.ChiuDatabase
import com.chiu.finance.data.category.CategoryEntity
import com.chiu.finance.domain.preferences.ThemeMode
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LocalDataResetterTest {

  @get:Rule val tempFolder = TemporaryFolder()

  @Test
  fun clears_every_table_preference_and_attachment_file() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database =
      Room.inMemoryDatabaseBuilder(context, ChiuDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    val store =
      PreferenceDataStoreFactory.create(
        scope = scope,
        produceFile = { File(tempFolder.root, "reset-files.preferences_pb") },
      )
    val root = File(context.filesDir, "attachments")
    try {
      root.deleteRecursively()
      val staged = File(root, "staging/tx/staged.png").apply {
        parentFile?.mkdirs()
        writeText("staged")
      }
      val finalFile = File(root, "tx/final.png").apply {
        parentFile?.mkdirs()
        writeText("final")
      }
      val attachments =
        com.chiu.finance.data.attachment.RoomTransactionAttachmentRepository(
          context,
          database.attachmentDao(),
          database.transactionDao(),
          database,
          object : com.chiu.finance.data.attachment.AttachmentSourceReader {
            override fun open(uri: String) = null
          },
        )

      LocalDataResetter(context, database, store, attachments).deleteAll()

      assertFalse(staged.exists())
      assertFalse(finalFile.exists())
      assertTrue(root.list().isNullOrEmpty())
    } finally {
      root.deleteRecursively()
      scope.cancel()
      database.close()
    }
  }

  @Test
  fun clears_every_table_and_preference() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database =
      Room.inMemoryDatabaseBuilder(context, ChiuDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    val store =
      PreferenceDataStoreFactory.create(
        scope = scope,
        produceFile = { File(tempFolder.root, "reset.preferences_pb") },
      )
    try {
      database.categoryDao().upsert(
        CategoryEntity(
          id = "food",
          name = "Food",
          kind = "EXPENSE",
          parentId = null,
          icon = "food",
          color = "#E99537",
          sortOrder = 0,
          archived = false,
        )
      )
      val preferences = DataStorePreferencesRepository(store)
      preferences.setThemeMode(ThemeMode.DARK)
      preferences.setDefaultCurrency(Currencies.USD)
      preferences.setPrivacyMode(true)

      CrashLogger.record(context, RuntimeException("boom"))
      val attachments = com.chiu.finance.testing.FakeAttachmentRepository()
      LocalDataResetter(context, database, store, attachments).deleteAll()
      assertEquals(1, attachments.cleanupCalls)

      assertNull(CrashLogger.read(context))
      assertTrue(database.categoryDao().observeAll().first().isEmpty())
      val reset = preferences.preferences.first()
      assertEquals(Currencies.INR, reset.defaultCurrency)
      assertNull(reset.themeMode)
      assertNull(reset.onboardingCompleted)
      assertEquals(false, reset.privacyMode)
    } finally {
      scope.cancel()
      database.close()
    }
  }
}
