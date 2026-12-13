package com.chiu.finance.ui.settings

import com.chiu.finance.testing.FakePreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class BiometricSettingViewModelTest {

  private val dispatcher = StandardTestDispatcher()
  private val preferences = FakePreferencesRepository()
  private lateinit var viewModel: SettingsViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    viewModel = SettingsViewModel(preferences, com.chiu.finance.testing.FakeLocalDataRepository(), com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun the_biometric_setting_delegates_to_preferences() = runTest(dispatcher) {
    viewModel.setBiometricLock(true)
    viewModel.setBiometricLock(false)
    advanceUntilIdle()

    assertEquals(listOf(true, false), preferences.biometricChanges)
  }
}
