package com.chiu.finance.ui.calendar

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.preferences.UserPreferences
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakePreferencesRepository
import com.chiu.finance.testing.FakeRecurringBillRepository
import com.chiu.finance.testing.FakeTagRepository
import com.chiu.finance.testing.FakeTransactionRepository
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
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
class CalendarViewModelTest {

  private val dispatcher = StandardTestDispatcher()
  private val accounts = FakeAccountRepository()
  private val transactions = FakeTransactionRepository()
  private val categories = FakeCategoryRepository()
  private val tags = FakeTagRepository()
  private val preferences = FakePreferencesRepository()
  private val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
  private lateinit var viewModel: CalendarViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    accounts.accounts.value =
      listOf(
        Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0),
        Account("usd", "US", AccountType.BANK, Currencies.USD, 0),
      )
    transactions.transactions.value =
      listOf(
        tx("food", 30_000, TransactionType.EXPENSE, "food", LocalDate.of(2026, 12, 2), "bank"),
        tx("usd", 2_000, TransactionType.EXPENSE, "food", LocalDate.of(2026, 12, 2), "usd"),
        tx(
          "p2p",
          10_000,
          TransactionType.EXPENSE,
          "other",
          LocalDate.of(2026, 12, 3),
          "bank",
          SpendClass.P2P,
        ),
      )
    viewModel = CalendarViewModel(accounts, transactions, categories, tags, preferences, FakeRecurringBillRepository(), clock, dispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun content_uses_the_default_currency_and_builds_day_rows() = runTest(dispatcher) {
    val state = content()

    assertEquals(YearMonth.of(2026, 12), state.month.yearMonth)
    assertEquals(Currencies.INR, state.month.currency)
    assertEquals(30_000L, state.month.days.first { it.date.dayOfMonth == 2 }.spendMinorUnits)
    assertEquals(1, state.rowsByDay.getValue(LocalDate.of(2026, 12, 2)).size)
    assertEquals(1, state.rowsByDay.getValue(LocalDate.of(2026, 12, 3)).size)
  }

  @Test
  fun previous_next_and_today_move_the_month() = runTest(dispatcher) {
    viewModel.next()
    advanceUntilIdle()
    assertEquals(YearMonth.of(2027, 1), content().month.yearMonth)

    viewModel.previous()
    advanceUntilIdle()
    assertEquals(YearMonth.of(2026, 12), content().month.yearMonth)

    viewModel.next()
    viewModel.next()
    viewModel.today()
    advanceUntilIdle()
    assertEquals(YearMonth.of(2026, 12), content().month.yearMonth)
  }

  @Test
  fun opening_a_month_applies_every_call() = runTest(dispatcher) {
    viewModel.openMonth(YearMonth.of(2026, 10))
    advanceUntilIdle()
    assertEquals(YearMonth.of(2026, 10), content().month.yearMonth)

    viewModel.openMonth(YearMonth.of(2026, 1))
    advanceUntilIdle()
    assertEquals(YearMonth.of(2026, 1), content().month.yearMonth)

    viewModel.next()
    advanceUntilIdle()
    assertEquals(YearMonth.of(2026, 2), content().month.yearMonth)
  }

  @Test
  fun preferences_choose_a_non_default_currency() = runTest(dispatcher) {
    viewModel =
      CalendarViewModel(
        accounts,
        transactions,
        categories,
        tags,
        FakePreferencesRepository(UserPreferences(defaultCurrency = Currencies.USD)),
        FakeRecurringBillRepository(),
        clock,
        dispatcher,
      )

    val state = content()
    assertEquals(Currencies.USD, state.month.currency)
    assertEquals(2_000L, state.month.monthSpendMinorUnits)
  }

  @Test
  fun empty_when_no_account_matches_the_currency() = runTest(dispatcher) {
    accounts.accounts.value = listOf(Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0))
    viewModel =
      CalendarViewModel(
        accounts,
        transactions,
        categories,
        tags,
        FakePreferencesRepository(UserPreferences(defaultCurrency = Currencies.USD)),
        FakeRecurringBillRepository(),
        clock,
        dispatcher,
      )

    val state = viewModel.uiState.first { it is CalendarUiState.Empty } as CalendarUiState.Empty
    assertEquals(Currencies.USD, state.currency)
  }

  private suspend fun content(): CalendarUiState.Content =
    viewModel.uiState.first { it is CalendarUiState.Content } as CalendarUiState.Content

  private fun tx(
    id: String,
    amount: Long,
    type: TransactionType,
    categoryId: String,
    date: LocalDate,
    accountId: String,
    spendClass: SpendClass = SpendClass.SPEND,
  ) =
    Transaction(
      id = id,
      accountId = accountId,
      categoryId = categoryId,
      amountMinorUnits = amount,
      type = type,
      date = date,
      spendClass = spendClass,
    )
}
