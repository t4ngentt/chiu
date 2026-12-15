package com.chiu.finance.ui.onboarding

import androidx.lifecycle.SavedStateHandle
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.preferences.ThemeMode
import com.chiu.finance.domain.preferences.UserPreferences
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakePreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

  private val dispatcher = StandardTestDispatcher()
  private val accounts = FakeAccountRepository()
  private val preferences = FakePreferencesRepository()
  private lateinit var viewModel: OnboardingViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    viewModel = OnboardingViewModel(accounts, preferences, SavedStateHandle())
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun fresh_install_shows_onboarding_with_light_staged() = runTest(dispatcher) {
    val state = viewModel.uiState.first { it is OnboardingUiState.Show } as OnboardingUiState.Show

    assertEquals(OnboardingStep.WELCOME, state.content.step)
    assertEquals(ThemeMode.LIGHT, state.content.themeMode)
    assertEquals(Currencies.INR, state.content.currency)
  }

  @Test
  fun finishing_with_biometric_enabled_writes_the_lock_preference() = runTest(dispatcher) {
    viewModel.uiState.first { it is OnboardingUiState.Show }
    viewModel.setBiometricEnabled(true)
    viewModel.finish()
    advanceUntilIdle()

    assertTrue(preferences.biometricChanges.contains(true))
    assertEquals(OnboardingUiState.App, viewModel.uiState.value)
  }

  @Test
  fun existing_install_backfills_system_and_never_shows_the_flow() = runTest(dispatcher) {
    accounts.accounts.value = listOf(Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0))

    advanceUntilIdle()

    assertEquals(OnboardingUiState.App, viewModel.uiState.first { it != OnboardingUiState.Loading })
    assertEquals(
      Triple(ThemeMode.SYSTEM, Currencies.INR, null as com.chiu.finance.core.money.Grouping?),
      preferences.completions.single(),
    )
  }

  @Test
  fun completed_flag_goes_straight_to_the_app() = runTest(dispatcher) {
    preferences.preferences.value = UserPreferences(onboardingCompleted = true)

    advanceUntilIdle()

    assertEquals(OnboardingUiState.App, viewModel.uiState.first { it != OnboardingUiState.Loading })
  }

  @Test
  fun clearing_preferences_returns_a_finished_app_to_onboarding() = runTest(dispatcher) {
    preferences.preferences.value = UserPreferences(onboardingCompleted = true)
    advanceUntilIdle()
    assertEquals(OnboardingUiState.App, viewModel.uiState.first { it != OnboardingUiState.Loading })

    preferences.preferences.value = UserPreferences()
    advanceUntilIdle()

    val state = viewModel.uiState.first { it is OnboardingUiState.Show } as OnboardingUiState.Show
    assertEquals(ThemeMode.LIGHT, state.content.themeMode)
  }

  @Test
  fun skip_persists_staged_choices() = runTest(dispatcher) {
    viewModel.uiState.first { it is OnboardingUiState.Show }
    viewModel.selectTheme(ThemeMode.DARK)
    viewModel.selectCurrency(Currencies.USD)
    viewModel.skip()
    advanceUntilIdle()

    assertEquals(
      Triple(ThemeMode.DARK, Currencies.USD, null as com.chiu.finance.core.money.Grouping?),
      preferences.completions.single(),
    )
    assertEquals(OnboardingUiState.App, viewModel.uiState.first { it != OnboardingUiState.Loading })
  }

  @Test
  fun adding_an_account_saves_it_and_reaches_ready() = runTest(dispatcher) {
    viewModel.uiState.first { it is OnboardingUiState.Show }
    viewModel.onNameChange("HDFC Savings")
    viewModel.onOpeningChange("1,000")
    viewModel.addAccount()
    advanceUntilIdle()

    assertEquals("HDFC Savings", accounts.saved.single().name)
    val state =
      viewModel.uiState.first { it is OnboardingUiState.Show && it.content.step == OnboardingStep.READY }
        as OnboardingUiState.Show
    assertEquals("HDFC Savings", state.content.createdAccountName)
  }

  @Test
  fun adding_a_credit_card_saves_cycle_and_minimum_due_fields() = runTest(dispatcher) {
    viewModel.uiState.first { it is OnboardingUiState.Show }
    viewModel.onNameChange("HDFC Card")
    viewModel.onTypeChange(AccountType.CREDIT_CARD)
    viewModel.onOpeningChange("1,000")
    viewModel.onCreditLimitChange("50,000")
    viewModel.onStatementDayChange("5")
    viewModel.onDueDayChange("20")
    viewModel.onMinimumPercentChange("5")
    viewModel.addAccount()
    advanceUntilIdle()

    val card = accounts.saved.single()
    assertEquals(AccountType.CREDIT_CARD, card.type)
    assertEquals(50_00_000L, card.creditLimitMinorUnits)
    assertEquals(5, card.statementDayOfMonth)
    assertEquals(20, card.paymentDueDayOfMonth)
    assertEquals(5, card.minimumDuePercent)
  }

  @Test
  fun adding_a_loan_saves_emi_terms() = runTest(dispatcher) {
    viewModel.uiState.first { it is OnboardingUiState.Show }
    viewModel.onNameChange("Car loan")
    viewModel.onTypeChange(AccountType.LOAN)
    viewModel.onOpeningChange("2,00,000")
    viewModel.onEmiAmountChange("25,000")
    viewModel.onTenureChange("60")
    viewModel.onEmiDayChange("15")
    viewModel.addAccount()
    advanceUntilIdle()

    val loan = accounts.saved.single()
    assertEquals(AccountType.LOAN, loan.type)
    assertEquals(25_00_000L, loan.emiAmountMinorUnits)
    assertEquals(60, loan.tenureMonths)
    assertEquals(15, loan.emiDayOfMonth)
  }

  @Test
  fun invalid_card_details_are_rejected() = runTest(dispatcher) {
    viewModel.uiState.first { it is OnboardingUiState.Show }
    viewModel.onNameChange("Card")
    viewModel.onTypeChange(AccountType.CREDIT_CARD)
    viewModel.onStatementDayChange("42")
    viewModel.addAccount()
    advanceUntilIdle()

    assertTrue(accounts.saved.isEmpty())
    val state =
      viewModel.uiState.first {
        it is OnboardingUiState.Show && it.content.error == OnboardingError.InvalidDetails
      } as OnboardingUiState.Show
    assertEquals(OnboardingError.InvalidDetails, state.content.error)
  }

  @Test
  fun failed_account_save_keeps_the_form_and_can_be_retried() = runTest(dispatcher) {
    viewModel.uiState.first { it is OnboardingUiState.Show }
    viewModel.next()
    viewModel.next()
    viewModel.onNameChange("HDFC Savings")
    accounts.failSave = true
    viewModel.addAccount()
    advanceUntilIdle()
    val failed =
      viewModel.uiState.first {
        it is OnboardingUiState.Show && it.content.error == OnboardingError.SaveFailed
      } as OnboardingUiState.Show
    assertEquals(OnboardingStep.ACCOUNT, failed.content.step)

    accounts.failSave = false
    viewModel.addAccount()
    advanceUntilIdle()
    assertEquals("HDFC Savings", accounts.saved.single().name)
  }

  @Test
  fun empty_account_name_is_rejected() = runTest(dispatcher) {
    viewModel.uiState.first { it is OnboardingUiState.Show }
    viewModel.addAccount()
    advanceUntilIdle()

    assertTrue(accounts.saved.isEmpty())
    val state =
      viewModel.uiState.first {
        it is OnboardingUiState.Show && it.content.error == OnboardingError.NameRequired
      } as OnboardingUiState.Show
    assertEquals(OnboardingError.NameRequired, state.content.error)
  }

  @Test
  fun process_death_restores_the_onboarding_step_and_fields() = runTest(dispatcher) {
    val handle = SavedStateHandle()
    val first = OnboardingViewModel(accounts, preferences, handle)
    first.uiState.first { it is OnboardingUiState.Show }
    first.selectTheme(ThemeMode.DARK)
    first.selectCurrency(Currencies.USD)
    first.next()
    first.next()
    first.onNameChange("HDFC Card")
    first.onTypeChange(AccountType.CREDIT_CARD)
    first.onOpeningChange("1,200")
    first.onCreditLimitChange("50,000")
    first.onStatementDayChange("5")
    first.onDueDayChange("20")
    first.onMinimumPercentChange("5")
    first.setBiometricEnabled(true)

    val restored = OnboardingViewModel(accounts, preferences, handle)
    val state =
      restored.uiState.first { it is OnboardingUiState.Show } as OnboardingUiState.Show
    assertEquals(OnboardingStep.ACCOUNT, state.content.step)
    assertEquals(ThemeMode.DARK, state.content.themeMode)
    assertEquals(Currencies.USD, state.content.currency)
    assertEquals("HDFC Card", state.content.name)
    assertEquals(AccountType.CREDIT_CARD, state.content.type)
    assertEquals("1,200", state.content.openingInput)
    assertEquals("50,000", state.content.creditLimitInput)
    assertEquals("5", state.content.statementDayInput)
    assertEquals("20", state.content.dueDayInput)
    assertEquals("5", state.content.minimumPercentInput)
  }

  @Test
  fun preference_failure_keeps_the_flow_open() = runTest(dispatcher) {
    viewModel.uiState.first { it is OnboardingUiState.Show }
    preferences.failComplete = true
    viewModel.skip()
    advanceUntilIdle()

    val state =
      viewModel.uiState.first {
        it is OnboardingUiState.Show && it.content.error == OnboardingError.PreferencesFailed
      } as OnboardingUiState.Show
    assertEquals(OnboardingError.PreferencesFailed, state.content.error)
    assertTrue(preferences.completions.isEmpty())
  }
}
