package com.chiu.finance.ui.ledger

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakeTagRepository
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LedgerViewModelTest {

  private val dispatcher = StandardTestDispatcher()
  private val accounts = FakeAccountRepository()
  private val transactions = FakeTransactionRepository()
  private val categories = FakeCategoryRepository()
  private val tags = FakeTagRepository()
  private lateinit var viewModel: LedgerViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    accounts.accounts.value = listOf(bank())
    transactions.transactions.value = listOf(expense(), income())
    viewModel = LedgerViewModel(accounts, transactions, categories, tags, dispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun opening_an_account_exposes_its_ledger_with_running_balances() = runTest(dispatcher) {
    viewModel.open("bank")
    advanceUntilIdle()

    val state = viewModel.uiState.first { it is LedgerUiState.Content } as LedgerUiState.Content

    assertEquals("Bank", state.account.name)
    assertEquals(1_25_000L, state.balance.netMinorUnits)
    assertEquals(listOf(LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 7)), state.days.map { it.date })
    assertEquals(1_25_000L, state.days.first().rows.single().balanceMinorUnits)
    assertEquals(75_000L, state.days.last().rows.single().balanceMinorUnits)
  }

  @Test
  fun an_account_without_transactions_is_empty() = runTest(dispatcher) {
    transactions.transactions.value = emptyList()
    viewModel.open("bank")
    advanceUntilIdle()

    val state = viewModel.uiState.first { it !is LedgerUiState.Loading } as LedgerUiState.Empty

    assertEquals("Bank", state.account.name)
    assertEquals(1_00_000L, state.balance.netMinorUnits)
  }

  @Test
  fun an_unknown_account_is_an_error() = runTest(dispatcher) {
    viewModel.open("missing")
    advanceUntilIdle()

    assertEquals(LedgerUiState.Error, viewModel.uiState.first { it !is LedgerUiState.Loading })
  }

  private fun bank() =
    Account(
      id = "bank",
      name = "Bank",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 1_00_000,
    )

  private fun expense() =
    Transaction(
      id = "expense",
      accountId = "bank",
      categoryId = "food",
      amountMinorUnits = 25_000,
      type = TransactionType.EXPENSE,
      date = LocalDate.of(2026, 12, 7),
      merchant = "Cafe",
    )

  private fun income() =
    Transaction(
      id = "income",
      accountId = "bank",
      categoryId = "salary",
      amountMinorUnits = 50_000,
      type = TransactionType.INCOME,
      date = LocalDate.of(2026, 12, 8),
    )
}
