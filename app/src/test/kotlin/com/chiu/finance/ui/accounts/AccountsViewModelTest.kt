package com.chiu.finance.ui.accounts

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.BalanceCalculator
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.preferences.UserPreferences
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakePreferencesRepository
import com.chiu.finance.testing.FakeTransactionRepository
import java.time.LocalDate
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountsViewModelTest {

  private val dispatcher = StandardTestDispatcher()
  private val repository = FakeAccountRepository()
  private val transactions = FakeTransactionRepository()
  private val preferences = FakePreferencesRepository()
  private lateinit var viewModel: AccountsViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    viewModel = AccountsViewModel(repository, transactions, preferences, dispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun empty_repository_shows_the_empty_state() = runTest(dispatcher) {
    assertEquals(AccountsUiState.Empty, viewModel.uiState.first { it !is AccountsUiState.Loading })
  }

  @Test
  fun accounts_are_mapped_to_rows_with_balances() = runTest(dispatcher) {
    repository.accounts.value = listOf(bankAccount())

    val state =
      viewModel.uiState.first { it is AccountsUiState.Content } as AccountsUiState.Content

    assertEquals(1, state.accounts.size)
    assertEquals("Bank", state.accounts.single().account.name)
    assertEquals(1_00_000L, state.accounts.single().balance.netMinorUnits)
  }

  @Test
  fun start_add_uses_the_default_currency_from_settings() = runTest(dispatcher) {
    preferences.preferences.value = UserPreferences(defaultCurrency = Currencies.USD)
    advanceUntilIdle()

    viewModel.startAdd()

    assertEquals(Currencies.USD, viewModel.formState.value?.currency)
  }

  @Test
  fun transactions_reduce_the_account_balance() = runTest(dispatcher) {
    repository.accounts.value = listOf(bankAccount())
    transactions.transactions.value =
      listOf(
        Transaction(
          id = "tx",
          accountId = "bank-1",
          categoryId = "food",
          amountMinorUnits = 25_000,
          type = TransactionType.EXPENSE,
          date = LocalDate.of(2026, 12, 8),
        )
      )

    val state =
      viewModel.uiState.first { it is AccountsUiState.Content } as AccountsUiState.Content

    assertEquals(75_000L, state.accounts.single().balance.netMinorUnits)
  }

  @Test
  fun save_rejects_a_blank_name() = runTest(dispatcher) {    viewModel.startAdd()
    viewModel.onNameChange("   ")
    viewModel.onOpeningBalanceChange("100")

    viewModel.save()

    assertEquals(AccountFormError.NameRequired, viewModel.formState.value?.error)
    assertTrue(repository.saved.isEmpty())
  }

  @Test
  fun save_rejects_a_malformed_opening_balance() = runTest(dispatcher) {
    viewModel.startAdd()
    viewModel.onNameChange("Bank")
    viewModel.onOpeningBalanceChange("abc")

    viewModel.save()

    assertEquals(AccountFormError.InvalidOpeningBalance, viewModel.formState.value?.error)
    assertTrue(repository.saved.isEmpty())
  }

  @Test
  fun save_creates_an_account_and_closes_the_form() = runTest(dispatcher) {
    viewModel.startAdd()
    viewModel.onNameChange("US checking")
    viewModel.onCurrencyChange(Currencies.USD)
    viewModel.onOpeningBalanceChange("1,234.56")

    viewModel.save()
    advanceUntilIdle()

    val saved = repository.saved.single()
    assertEquals("US checking", saved.name)
    assertEquals(Currencies.USD, saved.currency)
    assertEquals(123_456L, saved.openingBalanceMinorUnits)
    assertTrue(saved.id.isNotBlank())
    assertNull(viewModel.formState.value)
  }

  @Test
  fun save_keeps_a_credit_limit_for_cards() = runTest(dispatcher) {
    viewModel.startAdd()
    viewModel.onNameChange("Card")
    viewModel.onTypeChange(AccountType.CREDIT_CARD)
    viewModel.onOpeningBalanceChange("0")
    viewModel.onCreditLimitChange("50,000")

    viewModel.save()
    advanceUntilIdle()

    assertEquals(50_00_000L, repository.saved.single().creditLimitMinorUnits)
  }

  @Test
  fun edit_updates_the_existing_account() = runTest(dispatcher) {
    val account = bankAccount()
    repository.accounts.value = listOf(account)
    viewModel.startEdit(ui(account))
    viewModel.onNameChange("Renamed")

    viewModel.save()
    advanceUntilIdle()

    assertEquals(account.id, repository.saved.single().id)
    assertEquals("Renamed", repository.saved.single().name)
  }

  @Test
  fun archive_removes_the_account_currently_being_edited() = runTest(dispatcher) {
    val account = bankAccount()
    viewModel.startEdit(ui(account))

    viewModel.archive()
    advanceUntilIdle()

    assertEquals(listOf(account.id), repository.archived)
    assertNull(viewModel.formState.value)
  }

  @Test
  fun reconcile_sets_an_adjustment_so_an_asset_matches_the_actual_balance() = runTest(dispatcher) {
    val account = bankAccount()
    repository.accounts.value = listOf(account)
    viewModel.startEdit(ui(account))
    viewModel.startReconcile()
    viewModel.onReconcileInputChange("800")

    viewModel.confirmReconcile()
    advanceUntilIdle()

    assertEquals(-20_000L, repository.saved.single().adjustmentMinorUnits)
    assertEquals(80_000L, viewModel.formState.value?.currentBalanceMinorUnits)
    assertNull(viewModel.formState.value?.reconcileInput)
  }

  @Test
  fun reconcile_uses_the_amount_owed_for_a_liability() = runTest(dispatcher) {
    val card =
      Account(
        id = "card-1",
        name = "Card",
        type = AccountType.CREDIT_CARD,
        currency = Currencies.INR,
        openingBalanceMinorUnits = 1_00_000,
        creditLimitMinorUnits = 5_00_000,
      )
    repository.accounts.value = listOf(card)
    viewModel.startEdit(ui(card))
    viewModel.startReconcile()
    viewModel.onReconcileInputChange("800")

    viewModel.confirmReconcile()
    advanceUntilIdle()

    assertEquals(20_000L, repository.saved.single().adjustmentMinorUnits)
    assertEquals(-80_000L, viewModel.formState.value?.currentBalanceMinorUnits)
  }

  @Test
  fun reconcile_rejects_invalid_input() = runTest(dispatcher) {
    val account = bankAccount()
    viewModel.startEdit(ui(account))
    viewModel.startReconcile()
    viewModel.onReconcileInputChange("abc")

    viewModel.confirmReconcile()

    assertEquals(AccountFormError.InvalidReconcileBalance, viewModel.formState.value?.error)
    assertTrue(repository.saved.isEmpty())
  }

  @Test
  fun editing_keeps_the_reconciliation_adjustment() = runTest(dispatcher) {
    val account = bankAccount().copy(adjustmentMinorUnits = -20_000)
    repository.accounts.value = listOf(account)
    viewModel.startEdit(ui(account))
    viewModel.onNameChange("Renamed")

    viewModel.save()
    advanceUntilIdle()

    assertEquals(-20_000L, repository.saved.single().adjustmentMinorUnits)
  }

  @Test
  fun editing_starts_from_the_balance_that_includes_transactions() = runTest(dispatcher) {
    val account = bankAccount()
    repository.accounts.value = listOf(account)
    transactions.transactions.value =
      listOf(
        Transaction(
          id = "tx",
          accountId = account.id,
          categoryId = "food",
          amountMinorUnits = 25_000,
          type = TransactionType.EXPENSE,
          date = LocalDate.of(2026, 12, 8),
        )
      )
    advanceUntilIdle()

    viewModel.startEdit(ui(account))

    assertEquals(75_000L, viewModel.formState.value?.currentBalanceMinorUnits)
  }

  @Test
  fun reconciling_against_the_ledger_sets_the_adjustment_from_the_real_delta() = runTest(dispatcher) {
    val account = bankAccount()
    repository.accounts.value = listOf(account)
    transactions.transactions.value =
      listOf(
        Transaction(
          id = "tx",
          accountId = account.id,
          categoryId = "food",
          amountMinorUnits = 25_000,
          type = TransactionType.EXPENSE,
          date = LocalDate.of(2026, 12, 8),
        )
      )
    advanceUntilIdle()
    viewModel.startEdit(ui(account))
    viewModel.startReconcile()
    viewModel.onReconcileInputChange("800")

    viewModel.confirmReconcile()
    advanceUntilIdle()

    assertEquals(5_000L, repository.saved.single().adjustmentMinorUnits)
    assertEquals(80_000L, viewModel.formState.value?.currentBalanceMinorUnits)
  }

  @Test
  fun saving_a_card_persists_its_billing_cycle() = runTest(dispatcher) {
    viewModel.startAdd()
    viewModel.onNameChange("Card")
    viewModel.onTypeChange(AccountType.CREDIT_CARD)
    viewModel.onOpeningBalanceChange("1000")
    viewModel.onStatementDayChange("5")
    viewModel.onDueDayChange("20")
    viewModel.onMinimumPercentChange("5")
    viewModel.onMinimumFloorChange("500")
    viewModel.save()
    advanceUntilIdle()

    val saved = repository.saved.single()
    assertEquals(AccountType.CREDIT_CARD, saved.type)
    assertEquals(5, saved.statementDayOfMonth)
    assertEquals(20, saved.paymentDueDayOfMonth)
    assertEquals(5, saved.minimumDuePercent)
    assertEquals(500_00L, saved.minimumDueFloorMinorUnits)
  }

  @Test
  fun saving_a_loan_persists_its_terms() = runTest(dispatcher) {
    viewModel.startAdd()
    viewModel.onNameChange("Car loan")
    viewModel.onTypeChange(AccountType.LOAN)
    viewModel.onOpeningBalanceChange("10,000")
    viewModel.onOriginalPrincipalChange("20,000")
    viewModel.onEmiAmountChange("2,500")
    viewModel.onTenureChange("60")
    viewModel.onEmiDayChange("15")
    viewModel.save()
    advanceUntilIdle()

    val saved = repository.saved.single()
    assertEquals(AccountType.LOAN, saved.type)
    assertEquals(20_00_000L, saved.originalPrincipalMinorUnits)
    assertEquals(2_50_000L, saved.emiAmountMinorUnits)
    assertEquals(60, saved.tenureMonths)
    assertEquals(15, saved.emiDayOfMonth)
  }

  @Test
  fun invalid_statement_day_is_rejected_before_saving() = runTest(dispatcher) {
    viewModel.startAdd()
    viewModel.onNameChange("Card")
    viewModel.onTypeChange(AccountType.CREDIT_CARD)
    viewModel.onStatementDayChange("32")
    viewModel.save()
    advanceUntilIdle()

    assertEquals(emptyList<Account>(), repository.saved)
    assertEquals(AccountFormError.InvalidStatementDay, viewModel.formState.value?.error)
  }

  private fun bankAccount() =
    Account(
      id = "bank-1",
      name = "Bank",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 1_00_000,
    )

  private fun ui(account: Account) =
    AccountUi(account, BalanceCalculator.balance(account, transactions.transactions.value))
}
