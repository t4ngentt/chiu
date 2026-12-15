package com.chiu.finance.ui.settings

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Grouping
import com.chiu.finance.domain.preferences.LockTimeout
import com.chiu.finance.domain.preferences.ThemeMode
import com.chiu.finance.domain.preferences.UserPreferences
import com.chiu.finance.testing.FakeLocalDataRepository
import com.chiu.finance.testing.FakePreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

  private val dispatcher = StandardTestDispatcher()
  private val repository = FakePreferencesRepository()
  private val exporter = com.chiu.finance.testing.FakeDataExporter()
  private val scheduler = com.chiu.finance.testing.FakeReminderScheduler()
  private lateinit var viewModel: SettingsViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    viewModel = SettingsViewModel(repository, FakeLocalDataRepository(), exporter, scheduler)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun preferences_are_exposed_as_content() = runTest(dispatcher) {
    repository.preferences.value =
      UserPreferences(defaultCurrency = Currencies.USD, groupingOverride = Grouping.INDIAN)

    val state =
      viewModel.uiState.first { it is SettingsUiState.Content } as SettingsUiState.Content

    assertEquals(Currencies.USD, state.preferences.defaultCurrency)
    assertEquals(Grouping.INDIAN, state.preferences.groupingOverride)
  }

  @Test
  fun setting_a_default_currency_delegates_to_the_repository() = runTest(dispatcher) {
    viewModel.setDefaultCurrency(Currencies.USD)
    advanceUntilIdle()

    assertEquals(listOf(Currencies.USD), repository.currencyChanges)
  }

  @Test
  fun setting_a_grouping_override_delegates_to_the_repository() = runTest(dispatcher) {
    viewModel.setGroupingOverride(Grouping.WESTERN)
    viewModel.setGroupingOverride(null)
    advanceUntilIdle()

    assertEquals(listOf(Grouping.WESTERN, null), repository.groupingChanges)
  }

  @Test
  fun setting_a_theme_mode_delegates_to_the_repository() = runTest(dispatcher) {
    viewModel.setThemeMode(ThemeMode.DARK)
    advanceUntilIdle()

    assertEquals(listOf(ThemeMode.DARK), repository.themeChanges)
  }

  @Test
  fun setting_privacy_mode_delegates_to_the_repository() = runTest(dispatcher) {
    viewModel.setPrivacyMode(true)
    viewModel.setPrivacyMode(false)
    advanceUntilIdle()

    assertEquals(listOf(true, false), repository.privacyChanges)
  }

  @Test
  fun security_settings_delegate_to_the_repository() = runTest(dispatcher) {
    viewModel.setScreenProtection(true)
    viewModel.setHideInRecents(false)
    viewModel.setLockTimeout(LockTimeout.ONE_MINUTE)
    viewModel.setRequireAuthForSensitiveActions(false)
    advanceUntilIdle()

    assertEquals(listOf(true), repository.screenProtectionChanges)
    assertEquals(listOf(false), repository.hideInRecentsChanges)
    assertEquals(listOf(LockTimeout.ONE_MINUTE), repository.lockTimeoutChanges)
    assertEquals(listOf(false), repository.requireAuthChanges)
  }

  @Test
  fun export_delegates_to_the_exporter_and_reports_done() = runTest(dispatcher) {
    viewModel.export("content://test/export.zip")
    advanceUntilIdle()

    assertEquals(listOf("content://test/export.zip"), exporter.exportedUris)
    assertEquals(ExportState.Done, viewModel.exportState.value)
  }

  @Test
  fun export_failure_is_reported_without_crashing() = runTest(dispatcher) {
    exporter.fail = true
    viewModel.export("content://test/export.zip")
    advanceUntilIdle()

    assertEquals(ExportState.Error, viewModel.exportState.value)
  }

  @Test
  fun export_state_can_be_reset_after_the_result_is_shown() = runTest(dispatcher) {
    viewModel.export("content://test/export.zip")
    advanceUntilIdle()
    assertEquals(ExportState.Done, viewModel.exportState.value)

    viewModel.resetExportState()

    assertEquals(ExportState.Idle, viewModel.exportState.value)
  }

  @Test
  fun widget_theme_choice_delegates_to_the_repository() = runTest(dispatcher) {
    viewModel.setWidgetUseThemeColors(true)
    advanceUntilIdle()

    assertEquals(listOf(true), repository.widgetThemeChanges)
  }

  @Test
  fun enabling_reminders_schedules_and_disabling_cancels() = runTest(dispatcher) {
    viewModel.setNotificationsEnabled(true)
    advanceUntilIdle()
    assertEquals(listOf(true), repository.notificationChanges)
    assertEquals(1, scheduler.schedules)

    viewModel.setNotificationsEnabled(false)
    advanceUntilIdle()
    assertEquals(listOf(true, false), repository.notificationChanges)
    assertEquals(1, scheduler.cancels)
  }
}
