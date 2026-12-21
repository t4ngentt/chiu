package com.chiu.finance.ui.compare

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.domain.report.ComparisonMode
import com.chiu.finance.domain.report.ReportPeriod
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakeTagRepository
import com.chiu.finance.testing.FakeTransactionRepository
import com.chiu.finance.ui.dashboard.DashboardViewModel
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ComparisonViewModelTest {

  private val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
  private val accounts = FakeAccountRepository()
  private val transactions = FakeTransactionRepository()
  private val categories = FakeCategoryRepository()
  private val tags = FakeTagRepository()

  private fun viewModel() =
    ComparisonViewModel(
      accounts,
      transactions,
      categories,
      tags,
      clock,
      Dispatchers.Unconfined,
    )

  private suspend fun content(
    viewModel: ComparisonViewModel,
    predicate: (ComparisonUiState.Content) -> Boolean = { true },
  ): ComparisonUiState.Content {
    val state =
      viewModel.uiState.first { it is ComparisonUiState.Content && predicate(it) }
    return state as ComparisonUiState.Content
  }

  @Test
  fun defaults_to_current_month_over_the_previous_month() = runTest {
    accounts.accounts.value = listOf(bank("bank", "Bank", Currencies.INR))
    transactions.transactions.value = listOf(expense("food", 25_000, LocalDate.of(2026, 12, 2)))
    val viewModel = viewModel()

    val state = content(viewModel)

    assertEquals(ComparisonMode.MONTH_OVER_MONTH, state.report.mode)
    assertEquals(YearMonth.of(2026, 12), state.anchorMonth)
    assertEquals("Dec 2026", state.report.ranges.currentLabel)
    assertEquals("Nov 2026", state.report.ranges.comparisonLabel)
    assertEquals(25_000L, state.report.spending.currentMinorUnits)
    assertEquals(0L, state.report.spending.comparisonMinorUnits)
    assertEquals(Currencies.INR, state.report.currency)
  }

  @Test
  fun selecting_modes_and_navigating_changes_ranges() = runTest {
    accounts.accounts.value = listOf(bank("bank", "Bank", Currencies.INR))
    val viewModel = viewModel()
    content(viewModel)

    viewModel.selectMode(ComparisonMode.SAME_MONTH_LAST_YEAR)
    assertEquals(
      "Dec 2025",
      content(viewModel) { it.report.mode == ComparisonMode.SAME_MONTH_LAST_YEAR }
        .report
        .ranges
        .comparisonLabel,
    )

    viewModel.previous()
    val previousMonth =
      content(viewModel) { it.report.ranges.currentLabel == "Nov 2026" }
    assertEquals("Nov 2026", previousMonth.report.ranges.currentLabel)
    assertEquals("Nov 2025", previousMonth.report.ranges.comparisonLabel)

    viewModel.selectMode(ComparisonMode.YEAR_OVER_YEAR)
    viewModel.previous()
    val previousYear =
      content(viewModel) {
        it.report.mode == ComparisonMode.YEAR_OVER_YEAR &&
          it.report.ranges.current == ReportPeriod.Year(2025)
      }
    assertEquals(ReportPeriod.Year(2025), previousYear.report.ranges.current)
    assertEquals(ReportPeriod.Year(2024), previousYear.report.ranges.comparison)

    viewModel.selectMode(ComparisonMode.YEAR_TO_DATE)
    val ytd =
      content(viewModel) { it.report.mode == ComparisonMode.YEAR_TO_DATE }
        .report
        .ranges
    assertNotNull(ytd.current)
    assertEquals(LocalDate.of(2025, 12, 31), ytd.current.endInclusive)
  }

  @Test
  fun currency_selection_isolates_the_report_and_exposes_available_currencies() = runTest {
    accounts.accounts.value =
      listOf(
        bank("bank", "Bank", Currencies.INR),
        bank("usd", "USD Bank", Currencies.USD),
      )
    transactions.transactions.value =
      listOf(
        expense("inr-food", 25_000, LocalDate.of(2026, 12, 2), accountId = "bank"),
        expense("usd-food", 50_000, LocalDate.of(2026, 12, 2), accountId = "usd"),
      )
    val viewModel = viewModel()
    val initial = content(viewModel)
    assertEquals(listOf(Currencies.INR, Currencies.USD), initial.availableCurrencies)
    assertEquals(25_000L, initial.report.spending.currentMinorUnits)

    viewModel.selectCurrency(Currencies.USD.code)

    val usd = content(viewModel) { it.report.currency == Currencies.USD }
    assertEquals(Currencies.USD, usd.report.currency)
    assertEquals(50_000L, usd.report.spending.currentMinorUnits)
  }

  @Test
  fun comparison_state_is_independent_from_dashboard_period() = runTest {
    accounts.accounts.value = listOf(bank("bank", "Bank", Currencies.INR))
    val dashboard = DashboardViewModel(accounts, transactions, categories, clock, Dispatchers.Unconfined)
    val compare = viewModel()
    val dashboardBefore = (dashboard.uiState.first { it is com.chiu.finance.ui.dashboard.DashboardUiState.Content } as com.chiu.finance.ui.dashboard.DashboardUiState.Content).report.period

    compare.selectMode(ComparisonMode.SAME_MONTH_LAST_YEAR)
    compare.previous()

    val dashboardAfter =
      (dashboard.uiState.first { it is com.chiu.finance.ui.dashboard.DashboardUiState.Content }
        as com.chiu.finance.ui.dashboard.DashboardUiState.Content).report.period
    assertEquals(dashboardBefore, dashboardAfter)
    val compareState = content(compare) { it.report.ranges.currentLabel == "Nov 2026" }
    assertEquals("Nov 2026", compareState.report.ranges.currentLabel)
    assertEquals("Nov 2025", compareState.report.ranges.comparisonLabel)
  }

  @Test
  fun error_state_can_recover_through_retry() = runTest {
    accounts.accounts.value = listOf(bank("bank", "Bank", Currencies.INR))
    val flaky = FlakyAccountRepository(accounts)
    val viewModel =
      ComparisonViewModel(
        flaky,
        transactions,
        categories,
        tags,
        clock,
        Dispatchers.Unconfined,
      )
    assertEquals(
      ComparisonUiState.Error,
      viewModel.uiState.first { it !is ComparisonUiState.Loading },
    )

    flaky.fail = false
    viewModel.retry()

    val recovered = viewModel.uiState.first { it is ComparisonUiState.Content }
    assertTrue(recovered is ComparisonUiState.Content)
  }

  @Test
  fun no_accounts_shows_empty_state() = runTest {
    val viewModel = viewModel()

    assertEquals(ComparisonUiState.Empty, viewModel.uiState.first { it !is ComparisonUiState.Loading })
  }

  private class FlakyAccountRepository(private val delegate: FakeAccountRepository) :
    com.chiu.finance.domain.account.AccountRepository by delegate {
    var fail = true

    override fun observeAllAccounts(): kotlinx.coroutines.flow.Flow<List<Account>> =
      delegate.observeAllAccounts().map { accounts ->
        if (fail) throw IllegalStateException("Simulated account read failure")
        accounts
      }
  }

  private fun bank(id: String, name: String, currency: com.chiu.finance.core.money.Currency) =
    Account(id, name, AccountType.BANK, currency, openingBalanceMinorUnits = 0)

  private fun expense(
    id: String,
    amount: Long,
    date: LocalDate,
    accountId: String = "bank",
  ) =
    Transaction(
      id = id,
      accountId = accountId,
      categoryId = Categories.Food.id,
      amountMinorUnits = amount,
      type = TransactionType.EXPENSE,
      date = date,
      merchant = "Cafe",
    )
}
