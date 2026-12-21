package com.chiu.finance.ui.compare

import androidx.lifecycle.SavedStateHandle
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.domain.report.ComparisonCalculator
import com.chiu.finance.domain.report.ComparisonMode
import com.chiu.finance.domain.report.ComparisonRow
import com.chiu.finance.domain.report.ComparisonTarget
import com.chiu.finance.domain.report.ReportPeriod
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakeTagRepository
import com.chiu.finance.testing.FakeTransactionRepository
import com.chiu.finance.ui.transactions.TransactionFilter
import com.chiu.finance.ui.transactions.TransactionsUiState
import com.chiu.finance.ui.transactions.TransactionsViewModel
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ComparisonNavigationTest {

  private val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
  private val today = LocalDate.of(2026, 12, 9)
  private val anchor = YearMonth.of(2026, 12)

  @Test
  fun drilldown_filters_scope_dimension_period_spending_and_currency() {
    val period = ReportPeriod.Month(anchor)
    val category =
      comparisonDrilldownFilters(
        ComparisonRow(
          key = "category:food",
          label = "Food",
          currentMinorUnits = 100,
          comparisonMinorUnits = 50,
          target = ComparisonTarget.Category(Categories.Food.id),
        ),
        period,
        "USD",
      )!!
    assertEquals(Categories.Food.id, category.categoryId)
    assertNull(category.merchant)
    assertNull(category.tagId)
    assertEquals(period.start, category.startDate)
    assertEquals(period.endInclusive, category.endDate)
    assertEquals(SpendClass.SPEND, category.spendClass)
    assertEquals("USD", category.currencyCode)

    val merchant =
      comparisonDrilldownFilters(
        ComparisonRow(
          key = "merchant:Cafe",
          label = "Cafe",
          currentMinorUnits = 100,
          comparisonMinorUnits = 50,
          target = ComparisonTarget.Merchant("Cafe"),
        ),
        period,
        "USD",
      )!!
    assertEquals("Cafe", merchant.merchant)

    val tag =
      comparisonDrilldownFilters(
        ComparisonRow(
          key = "tag:work",
          label = "Work",
          currentMinorUnits = 100,
          comparisonMinorUnits = 50,
          target = ComparisonTarget.Tag("work"),
        ),
        period,
        "USD",
      )!!
    assertEquals("work", tag.tagId)
  }

  @Test
  fun comparison_only_rows_do_not_produce_drilldown_filters() {
    val row =
      ComparisonRow(
        key = "merchant:Cafe",
        label = "Cafe",
        currentMinorUnits = 0,
        comparisonMinorUnits = 100,
        target = ComparisonTarget.Merchant("Cafe"),
      )
    assertNull(comparisonDrilldownFilters(row, ReportPeriod.Month(anchor), "USD"))
  }

  @Test
  fun multi_currency_drilldown_matches_the_report_row_total() = runBlocking {
    val accounts = listOf(account("bank", Currencies.INR), account("usd", Currencies.USD))
    val categories = FakeCategoryRepository()
    val tags = FakeTagRepository(listOf(Tag("work", "Work")))
    val transactions =
      listOf(
        tx("usd-food", "usd", 30_000, Categories.Food.id, LocalDate.of(2026, 12, 2), "Cafe", listOf("work")),
        tx("usd-p2p", "usd", 10_000, Categories.Food.id, LocalDate.of(2026, 12, 3), "Cafe", emptyList(), SpendClass.P2P),
        tx("inr-food", "bank", 99_000, Categories.Food.id, LocalDate.of(2026, 12, 4), "Cafe", listOf("work")),
        tx("usd-old", "usd", 5_000, Categories.Food.id, LocalDate.of(2026, 11, 4), "Cafe", listOf("work")),
      )
    val ranges = ComparisonCalculator.ranges(ComparisonMode.MONTH_OVER_MONTH, anchor, today)
    val report =
      ComparisonCalculator.build(
        ranges,
        Currencies.USD,
        accounts,
        transactions,
        categories.categories.value,
        tags.tags.value,
      )
    val food = report.categories.first { it.label == "Food" }
    assertEquals(30_000L, food.currentMinorUnits)
    val filters = comparisonDrilldownFilters(food, ranges.current, report.currency.code)!!

    val accountRepo = FakeAccountRepository()
    accountRepo.accounts.value = accounts
    val transactionRepo = FakeTransactionRepository()
    transactionRepo.transactions.value = transactions
    val viewModel =
      TransactionsViewModel(
        accountRepo,
        transactionRepo,
        categories,
        tags,
        clock,
        Dispatchers.Unconfined,
        SavedStateHandle(),
      )
    viewModel.onQueryChange("")
    viewModel.onFilterChange(TransactionFilter.EXPENSE)
    viewModel.onFiltersChange(filters)

    val state = viewModel.uiState.first { it is TransactionsUiState.Content } as TransactionsUiState.Content
    val rows = state.days.flatMap { it.rows }
    assertEquals(listOf("usd-food"), rows.map { it.transaction.id })
    assertEquals(food.currentMinorUnits, rows.sumOf { it.transaction.amountMinorUnits })
  }

  private fun account(id: String, currency: Currency) =
    Account(id, id, AccountType.BANK, currency, openingBalanceMinorUnits = 0)

  private fun tx(
    id: String,
    accountId: String,
    amount: Long,
    categoryId: String,
    date: LocalDate,
    merchant: String,
    tagIds: List<String>,
    spendClass: SpendClass = SpendClass.SPEND,
  ) =
    Transaction(
      id = id,
      accountId = accountId,
      categoryId = categoryId,
      amountMinorUnits = amount,
      type = TransactionType.EXPENSE,
      date = date,
      merchant = merchant,
      tagIds = tagIds,
      spendClass = spendClass,
    )
}
