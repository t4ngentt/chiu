package com.chiu.finance.ui.settings

import com.chiu.finance.testing.FakeLocalDataRepository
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
class DeleteAllDataViewModelTest {

  private val dispatcher = StandardTestDispatcher()
  private val resetter = FakeLocalDataRepository()

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun deleting_everything_delegates_to_the_reset_boundary() = runTest(dispatcher) {
    val viewModel = SettingsViewModel(FakePreferencesRepository(), resetter, com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())

    viewModel.deleteAllData()
    advanceUntilIdle()

    assertEquals(1, resetter.deleteCalls)
    assertEquals(DataResetState.Done, viewModel.dataResetState.value)
  }

  @Test
  fun a_failed_delete_reports_an_error() = runTest(dispatcher) {
    resetter.fail = true
    val viewModel = SettingsViewModel(FakePreferencesRepository(), resetter, com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())

    viewModel.deleteAllData()
    advanceUntilIdle()

    assertEquals(DataResetState.Error, viewModel.dataResetState.value)
  }
}
