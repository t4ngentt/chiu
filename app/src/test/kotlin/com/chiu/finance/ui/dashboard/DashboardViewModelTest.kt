package com.chiu.finance.ui.dashboard

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.report.ReportPeriod
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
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
class DashboardViewModelTest {

  private val dispatcher = StandardTestDispatcher()
  private val accounts = FakeAccountRepository()
  private val transactions = FakeTransactionRepository()
  private val categories = FakeCategoryRepository()
  private val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
  private lateinit var viewModel: DashboardViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    accounts.accounts.value = listOf(bank(), usd())
    transactions.transactions.value =
      listOf(
        tx("salary", 1_00_000, TransactionType.INCOME, "salary", LocalDate.of(2026, 12, 1), "bank"),
        tx("food", 30_000, TransactionType.EXPENSE, "food", LocalDate.of(2026, 12, 2), "bank"),
        tx("p2p", 10_000, TransactionType.EXPENSE, "other", LocalDate.of(2026, 12, 3), "bank", SpendClass.P2P),
        tx("nov", 20_000, TransactionType.EXPENSE, "food", LocalDate.of(2026, 11, 2), "bank"),
        tx("usd", 2_000, TransactionType.EXPENSE, "food", LocalDate.of(2026, 12, 2), "usd"),
      )
    viewModel = DashboardViewModel(accounts, transactions, categories, clock, dispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun defaults_to_the_current_month_and_first_currency() = runTest(dispatcher) {
    val state = content()

    assertEquals(YearMonth.of(2026, 12), (state.report.period as ReportPeriod.Month).yearMonth)
    assertEquals(Currencies.INR, state.selected.currency)
    assertEquals(30_000L, state.selected.spendingMinorUnits)
    assertEquals(10_000L, state.selected.p2pMinorUnits)
  }

  @Test
  fun next_and_previous_move_the_period() = runTest(dispatcher) {
    viewModel.next()
    advanceUntilIdle()
    assertEquals(YearMonth.of(2027, 1), (content().report.period as ReportPeriod.Month).yearMonth)

    viewModel.previous()
    advanceUntilIdle()
    assertEquals(YearMonth.of(2026, 12), (content().report.period as ReportPeriod.Month).yearMonth)
  }

  @Test
  fun selecting_a_year_switches_to_the_yearly_view() = runTest(dispatcher) {
    viewModel.selectRange(DashboardRange.YEAR)
    advanceUntilIdle()

    val state = content()
    assertEquals(ReportPeriod.Year(2026), state.report.period)
    assertEquals(12, state.report.currencies.first().trend.size)
  }

  @Test
  fun switching_back_to_month_keeps_the_last_month_of_the_year() = runTest(dispatcher) {
    viewModel.selectRange(DashboardRange.YEAR)
    advanceUntilIdle()

    viewModel.selectRange(DashboardRange.MONTH)
    advanceUntilIdle()

    assertEquals(YearMonth.of(2026, 12), (content().report.period as ReportPeriod.Month).yearMonth)
  }

  @Test
  fun a_custom_range_is_inclusive() = runTest(dispatcher) {
    viewModel.setCustomRange(LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 2))
    advanceUntilIdle()

    val state = content()
    assertEquals(DashboardRange.CUSTOM, viewModel.selectedRange.value)
    assertEquals(30_000L, state.selected.spendingMinorUnits)
  }

  @Test
  fun selecting_a_currency_switches_the_hero_and_flow() = runTest(dispatcher) {
    viewModel.selectCurrency(Currencies.USD.code)
    advanceUntilIdle()

    val state = content()
    assertEquals(Currencies.USD, state.selected.currency)
    assertEquals(2_000L, state.selected.spendingMinorUnits)
    assertEquals(Currencies.USD, state.flow.currency)
  }

  @Test
  fun no_accounts_is_the_empty_state() = runTest(dispatcher) {
    accounts.accounts.value = emptyList()
    advanceUntilIdle()

    assertEquals(DashboardUiState.Empty, viewModel.uiState.first { it !is DashboardUiState.Loading })
  }

  @Test
  fun dues_are_included_for_the_selected_currency() = runTest(dispatcher) {
    accounts.accounts.value = listOf(bank(), card())
    transactions.transactions.value =
      listOf(tx("card-spend", 10_000, TransactionType.EXPENSE, "other", LocalDate.of(2026, 12, 2), "card"))
    viewModel = DashboardViewModel(accounts, transactions, categories, clock, dispatcher)

    val state = content()
    assertEquals(1, state.dues?.cards?.size)
    assertEquals(10_000L, state.dues?.cards?.single()?.amountDueMinorUnits)
  }

  @Test
  fun net_worth_is_included_for_every_currency() = runTest(dispatcher) {
    val state = content()

    val inr = state.netWorth.snapshot(Currencies.INR)!!
    assertEquals(1_40_000L, inr.assetsMinorUnits)
    assertEquals(0L, inr.liabilitiesMinorUnits)
    assertEquals(1_40_000L, inr.netMinorUnits)

    val usd = state.netWorth.snapshot(Currencies.USD)!!
    assertEquals(-1_000L, usd.netMinorUnits)
    assertEquals(12, state.netWorth.history(Currencies.INR).size)
  }

  private suspend fun content(): DashboardUiState.Content =
    viewModel.uiState.first { it is DashboardUiState.Content } as DashboardUiState.Content

  private fun bank() =
    Account(
      id = "bank",
      name = "Bank",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 1_00_000,
    )

  private fun usd() =
    Account(
      id = "usd",
      name = "US",
      type = AccountType.BANK,
      currency = Currencies.USD,
      openingBalanceMinorUnits = 1_000,
    )

  private fun card() =
    Account(
      id = "card",
      name = "Card",
      type = AccountType.CREDIT_CARD,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 0,
      statementDayOfMonth = 5,
      paymentDueDayOfMonth = 20,
      minimumDuePercent = 5,
    )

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
