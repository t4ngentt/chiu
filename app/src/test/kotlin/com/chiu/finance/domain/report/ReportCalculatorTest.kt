package com.chiu.finance.domain.report

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Categories
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportCalculatorTest {

  private val bank = account("bank", "Bank", Currencies.INR)
  private val cash = account("cash", "Cash", Currencies.INR)
  private val usd = account("usd", "US", Currencies.USD)
  private val december = ReportPeriod.Month(YearMonth.of(2026, 12))

  @Test
  fun monthly_dashboard_totals_match_the_ledger() {
    val transactions =
      listOf(
        tx("salary", 1_00_000, TransactionType.INCOME, LocalDate.of(2026, 12, 1), "salary"),
        tx("food", 30_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 2), "food"),
        tx("p2p", 10_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 3), "other", SpendClass.P2P),
        transfer("out", 5_000, TransactionType.TRANSFER_OUT, LocalDate.of(2026, 12, 4), "bank"),
        transfer("in", 5_000, TransactionType.TRANSFER_IN, LocalDate.of(2026, 12, 4), "cash"),
      )

    val report = build(transactions).currencies.single { it.currency == Currencies.INR }

    assertEquals(1_00_000L, report.incomeMinorUnits)
    assertEquals(40_000L, report.expenseMinorUnits)
    assertEquals(30_000L, report.spendingMinorUnits)
    assertEquals(10_000L, report.p2pMinorUnits)
    assertEquals(60_000L, report.netMinorUnits)
  }

  @Test
  fun uncategorized_spending_is_its_own_bucket() {
    val transactions =
      listOf(
        tx("uncat-1", 10_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 2), null),
        tx("uncat-2", 5_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 3), null),
        tx("food", 20_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 4), "food"),
      )

    val report = build(transactions).currencies.single()
    val uncategorized = report.categories.single { it.name == "Uncategorized" }

    assertNull(uncategorized.categoryId)
    assertEquals(15_000L, uncategorized.amountMinorUnits)
  }

  @Test
  fun uncategorized_is_last_on_a_tie() {
    val transactions =
      listOf(
        tx("zebra", 20_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 2), "zebra"),
        tx("uncat", 20_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 3), null),
      )

    val report =
      build(
        transactions,
        Categories.all + com.chiu.finance.domain.category.Category(
          "zebra",
          "Zebra",
          com.chiu.finance.domain.category.CategoryKind.EXPENSE,
        ),
      ).currencies.single()

    assertEquals(listOf("Zebra", "Uncategorized"), report.categories.map { it.name })
  }

  @Test
  fun category_breakdown_sums_to_the_total_expense() {
    val transactions =
      listOf(
        tx("food", 20_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 2), "food"),
        tx("rent", 50_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 3), "rent"),
        tx("p2p", 9_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 4), "other", SpendClass.P2P),
      )

    val report = build(transactions).currencies.single()

    assertEquals(report.spendingMinorUnits, report.categories.sumOf { it.amountMinorUnits })
    assertEquals(listOf("Rent", "Food"), report.categories.map { it.name })
  }

  @Test
  fun month_over_month_handles_an_empty_previous_month() {
    val report =
      build(listOf(tx("food", 10_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 2), "food")))
        .currencies
        .single()

    assertNull(report.previousSpendingMinorUnits)
    assertNull(report.spendingDeltaMinorUnits)
  }

  @Test
  fun month_over_month_reports_the_delta_when_the_previous_month_has_data() {
    val transactions =
      listOf(
        tx("dec", 30_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 2), "food"),
        tx("nov", 20_000, TransactionType.EXPENSE, LocalDate.of(2026, 11, 2), "food"),
      )

    val report = build(transactions).currencies.single()

    assertEquals(20_000L, report.previousSpendingMinorUnits)
    assertEquals(10_000L, report.spendingDeltaMinorUnits)
  }

  @Test
  fun trend_series_zero_fills_sparse_data() {
    val transactions =
      listOf(tx("food", 25_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 5), "food"))

    val trend = build(transactions).currencies.single().trend

    assertEquals(31, trend.size)
    assertEquals(25_000L, trend[4].amountMinorUnits)
    assertTrue(trend.filterIndexed { index, _ -> index != 4 }.all { it.amountMinorUnits == 0L })
  }

  @Test
  fun a_category_carries_its_own_sparse_trend() {
    val transactions =
      listOf(tx("food", 25_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 5), "food"))

    val category = build(transactions).currencies.single().categories.single()

    assertEquals(31, category.trend.size)
    assertEquals(25_000L, category.trend[4].amountMinorUnits)
  }

  @Test
  fun top_merchants_are_sorted_by_descending_amount() {
    val transactions =
      listOf(
        tx("a", 10_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 2), "food", merchant = "Cafe"),
        tx("b", 30_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 3), "food", merchant = "Uber"),
        tx("c", 20_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 4), "food", merchant = "Cafe"),
      )

    val merchants = build(transactions).currencies.single().topMerchants

    assertEquals(listOf("Cafe", "Uber"), merchants.map { it.merchant })
    assertEquals(30_000L, merchants.first().amountMinorUnits)
  }

  @Test
  fun custom_range_includes_both_boundaries() {
    val period = ReportPeriod.Custom(LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 10))
    val transactions =
      listOf(
        tx("start", 10_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 5), "food"),
        tx("end", 20_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 10), "food"),
        tx("outside", 90_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 11), "food"),
      )

    val report = ReportCalculator.build(period, listOf(bank), transactions, Categories.all)
      .currencies.single()

    assertEquals(30_000L, report.spendingMinorUnits)
  }

  @Test
  fun yearly_view_sums_twelve_months() {
    val period = ReportPeriod.Year(2026)
    val transactions =
      (1..12).map { month ->
        tx("m$month", 1_000L * month, TransactionType.EXPENSE, LocalDate.of(2026, month, 15), "food")
      }

    val report = ReportCalculator.build(period, listOf(bank), transactions, Categories.all)
      .currencies.single()

    assertEquals(12, report.trend.size)
    assertEquals(78_000L, report.spendingMinorUnits)
    assertEquals(report.spendingMinorUnits, report.trend.sumOf { it.amountMinorUnits })
  }

  @Test
  fun long_series_is_downsampled_without_changing_its_shape() {
    val points =
      (0 until 200).map { day ->
        TrendPoint(LocalDate.of(2026, 1, 1).plusDays(day.toLong()), if (day == 100) 99_999L else day.toLong())
      }

    val sampled = ReportCalculator.downsample(points, threshold = 24)

    assertEquals(24, sampled.size)
    assertEquals(points.first(), sampled.first())
    assertEquals(points.last(), sampled.last())
    assertEquals(99_999L, sampled.maxOf { it.amountMinorUnits })
  }

  @Test
  fun every_chart_has_an_accessible_text_summary() {
    val report =
      build(listOf(tx("food", 10_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 2), "food")))
        .currencies
        .single()

    assertTrue(report.summary.contains("Dec 2026"))
    assertTrue(report.summary.contains("₹100"))
    assertTrue(report.categories.isNotEmpty())
  }

  @Test
  fun drilldown_repeats_the_period_and_total() {
    val drilldown =
      ReportCalculator.drilldown(
        period = december,
        currency = Currencies.INR,
        categoryId = "food",
        categoryName = "Food",
        accounts = listOf(bank),
        transactions = listOf(tx("food", 12_300, TransactionType.EXPENSE, LocalDate.of(2026, 12, 2), "food")),
      )

    assertEquals("Dec 2026", drilldown.periodLabel)
    assertEquals(12_300L, drilldown.totalMinorUnits)
    assertTrue(drilldown.summary.contains("Dec 2026"))
    assertTrue(drilldown.summary.contains("₹123"))
  }

  @Test
  fun currencies_are_reported_separately_with_no_fx() {
    val transactions =
      listOf(
        tx("inr", 10_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 2), "food", accountId = "bank"),
        tx("usd", 2_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 2), "food", accountId = "usd"),
      )

    val report = ReportCalculator.build(december, listOf(bank, usd), transactions, Categories.all)

    assertEquals(
      listOf(Currencies.INR, Currencies.USD),
      report.currencies.map { it.currency },
    )
    assertEquals(10_000L, report.currencies.first().spendingMinorUnits)
    assertEquals(2_000L, report.currencies.last().spendingMinorUnits)
  }

  @Test
  fun account_reports_carry_a_balance_and_a_trend() {
    val transactions =
      listOf(tx("food", 10_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 2), "food"))

    val accountReport = build(transactions).accounts.first { it.account.id == "bank" }

    assertEquals(90_000L, accountReport.balance.netMinorUnits)
    assertNotNull(accountReport.trend)
  }

  private fun build(
    transactions: List<Transaction>,
    categories: List<com.chiu.finance.domain.category.Category> = Categories.all,
  ) = ReportCalculator.build(december, listOf(bank, cash), transactions, categories)

  private fun account(id: String, name: String, currency: com.chiu.finance.core.money.Currency) =
    Account(
      id = id,
      name = name,
      type = AccountType.BANK,
      currency = currency,
      openingBalanceMinorUnits = 1_00_000,
    )

  private fun tx(
    id: String,
    amount: Long,
    type: TransactionType,
    date: LocalDate,
    categoryId: String?,
    spendClass: SpendClass = SpendClass.SPEND,
    accountId: String = "bank",
    merchant: String? = null,
  ) =
    Transaction(
      id = id,
      accountId = accountId,
      categoryId = categoryId,
      amountMinorUnits = amount,
      type = type,
      date = date,
      merchant = merchant,
      spendClass = spendClass,
    )

  private fun transfer(
    id: String,
    amount: Long,
    type: TransactionType,
    date: LocalDate,
    accountId: String,
  ) =
    Transaction(
      id = id,
      accountId = accountId,
      categoryId = "transfer",
      amountMinorUnits = amount,
      type = type,
      date = date,
      transferGroupId = "transfer-group",
    )
}
