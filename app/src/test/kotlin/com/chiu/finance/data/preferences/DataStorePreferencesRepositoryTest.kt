package com.chiu.finance.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.chiu.finance.domain.preferences.LockTimeout
import com.chiu.finance.domain.preferences.ThemeMode
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStorePreferencesRepositoryTest {

  @get:Rule val tempFolder = TemporaryFolder()

  @Test
  fun theme_mode_survives_a_new_repository_instance() = runBlocking {
    val file = File(tempFolder.root, "settings.preferences_pb")
    val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    try {
      val store = PreferenceDataStoreFactory.create(scope = scope, produceFile = { file })
      val repository = DataStorePreferencesRepository(store)
      repository.setThemeMode(ThemeMode.DARK)
      assertEquals(ThemeMode.DARK, repository.preferences.first().themeMode)
    } finally {
      scope.cancel()
    }
  }

  @Test
  fun privacy_mode_survives_a_restart() = runBlocking {
    val file = File(tempFolder.root, "privacy.preferences_pb")
    val firstScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    try {
      val firstStore =
        PreferenceDataStoreFactory.create(scope = firstScope, produceFile = { file })
      DataStorePreferencesRepository(firstStore).setPrivacyMode(true)
      delay(200)
    } finally {
      firstScope.cancel()
    }

    val secondScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    try {
      val secondStore =
        PreferenceDataStoreFactory.create(scope = secondScope, produceFile = { file })
      assertTrue(DataStorePreferencesRepository(secondStore).preferences.first().privacyMode)
    } finally {
      secondScope.cancel()
    }
  }

  @Test
  fun biometric_lock_survives_a_restart() = runBlocking {
    val file = File(tempFolder.root, "biometric.preferences_pb")
    val firstScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    try {
      val firstStore =
        PreferenceDataStoreFactory.create(scope = firstScope, produceFile = { file })
      DataStorePreferencesRepository(firstStore).setBiometricLock(true)
      delay(200)
    } finally {
      firstScope.cancel()
    }

    val secondScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    try {
      val secondStore =
        PreferenceDataStoreFactory.create(scope = secondScope, produceFile = { file })
      assertTrue(DataStorePreferencesRepository(secondStore).preferences.first().biometricLock)
    } finally {
      secondScope.cancel()
    }
  }

  @Test
  fun privacy_and_lock_settings_survive_a_restart() = runBlocking {
    val file = File(tempFolder.root, "security.preferences_pb")
    val firstScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    try {
      val firstStore =
        PreferenceDataStoreFactory.create(scope = firstScope, produceFile = { file })
      DataStorePreferencesRepository(firstStore).apply {
        setScreenProtection(true)
        setHideInRecents(false)
        setLockTimeout(LockTimeout.ONE_MINUTE)
        setRequireAuthForSensitiveActions(false)
      }
      delay(100)
    } finally {
      firstScope.cancel()
    }

    val secondScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    try {
      val secondStore =
        PreferenceDataStoreFactory.create(scope = secondScope, produceFile = { file })
      val preferences = DataStorePreferencesRepository(secondStore).preferences.first()
      assertTrue(preferences.screenProtection)
      assertTrue(!preferences.hideInRecents)
      assertEquals(LockTimeout.ONE_MINUTE, preferences.lockTimeout)
      assertTrue(!preferences.requireAuthForSensitiveActions)
    } finally {
      secondScope.cancel()
    }
  }

  @Test
  fun reminder_settings_and_dedupe_marks_survive_a_restart() = runBlocking {
    val file = File(tempFolder.root, "reminders.preferences_pb")
    val firstScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    try {
      val firstStore =
        PreferenceDataStoreFactory.create(scope = firstScope, produceFile = { file })
      DataStorePreferencesRepository(firstStore).apply {
        setNotificationsEnabled(true)
        markDueReminder(LocalDate.of(2026, 12, 13))
        markBudgetReminder(YearMonth.of(2026, 12))
        markMonthlyReview(YearMonth.of(2026, 12))
        markBackupReminder(YearMonth.of(2026, 12))
        markBackupExported(Instant.parse("2026-12-13T10:00:00Z"))
        setWidgetUseThemeColors(true)
      }
      delay(100)
    } finally {
      firstScope.cancel()
    }

    val secondScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    try {
      val secondStore =
        PreferenceDataStoreFactory.create(scope = secondScope, produceFile = { file })
      val preferences = DataStorePreferencesRepository(secondStore).preferences.first()
      assertTrue(preferences.notificationsEnabled)
      assertEquals(LocalDate.of(2026, 12, 13).toEpochDay(), preferences.lastDueReminderEpochDay)
      assertEquals("2026-12", preferences.lastBudgetReminderMonth)
      assertEquals("2026-12", preferences.lastMonthlyReviewMonth)
      assertEquals("2026-12", preferences.lastBackupReminderMonth)
      assertEquals(
        Instant.parse("2026-12-13T10:00:00Z").toEpochMilli(),
        preferences.lastBackupAtEpochMillis,
      )
      assertTrue(preferences.widgetUseThemeColors)
    } finally {
      secondScope.cancel()
    }
  }
}
