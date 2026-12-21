package com.chiu.finance.domain.report

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.domain.tag.Tag
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ComparisonCalculatorTest {

  private val today = LocalDate.of(2026, 12, 21)
  private val anchor = YearMonth.of(2026, 12)
  private val inrAccount = account("bank", Currencies.INR)
  private val usdAccount = account("usd", Currencies.USD)
  private val food = Category("food", "Food", CategoryKind.EXPENSE)
  private val rent = Category("rent", "Rent", CategoryKind.EXPENSE)
  private val transport = Category("transport", "Transport", CategoryKind.EXPENSE)
  private val salary = Category("salary", "Salary", CategoryKind.INCOME)
  private val work = Tag("work", "Work")
  private val trip = Tag("trip", "Trip", archived = true)
  private val categories = listOf(food, rent, transport, salary)
  private val tags = listOf(work, trip)

  @Test
  fun month_over_month_ranges_compare_the_previous_month() {
    val ranges = ComparisonCalculator.ranges(ComparisonMode.MONTH_OVER_MONTH, anchor, today)

    assertEquals(ReportPeriod.Month(YearMonth.of(2026, 12)), ranges.current)
    assertEquals(ReportPeriod.Month(YearMonth.of(2026, 11)), ranges.comparison)
    assertEquals("Dec 2026", ranges.currentLabel)
    assertEquals("Nov 2026", ranges.comparisonLabel)
  }

  @Test
  fun same_month_last_year_ranges_compare_the_same_month_a_year_earlier() {
    val ranges = ComparisonCalculator.ranges(ComparisonMode.SAME_MONTH_LAST_YEAR, anchor, today)

    assertEquals(ReportPeriod.Month(YearMonth.of(2026, 12)), ranges.current)
    assertEquals(ReportPeriod.Month(YearMonth.of(2025, 12)), ranges.comparison)
  }

  @Test
  fun year_over_year_ranges_compare_full_calendar_years() {
    val ranges = ComparisonCalculator.ranges(ComparisonMode.YEAR_OVER_YEAR, anchor, today)

    assertEquals(ReportPeriod.Year(2026), ranges.current)
    assertEquals(ReportPeriod.Year(2025), ranges.comparison)
  }

  @Test
  fun year_to_date_ends_today_for_the_current_year_and_matches_the_previous_span() {
    val ranges = ComparisonCalculator.ranges(ComparisonMode.YEAR_TO_DATE, anchor, today)

    assertEquals(LocalDate.of(2026, 1, 1), ranges.current.start)
    assertEquals(LocalDate.of(2026, 12, 21), ranges.current.endInclusive)
    assertEquals(LocalDate.of(2025, 1, 1), ranges.comparison.start)
    assertEquals(LocalDate.of(2025, 12, 21), ranges.comparison.endInclusive)
    assertTrue(ranges.currentLabel.contains("2026"))
    assertTrue(ranges.comparisonLabel.contains("2025"))
  }

  @Test
  fun year_to_date_clamps_leap_day_for_the_previous_year() {
    val leapToday = LocalDate.of(2024, 2, 29)
    val ranges =
      ComparisonCalculator.ranges(
        ComparisonMode.YEAR_TO_DATE,
        YearMonth.of(2024, 2),
        leapToday,
      )

    assertEquals(LocalDate.of(2024, 2, 29), ranges.current.endInclusive)
    assertEquals(LocalDate.of(2023, 2, 28), ranges.comparison.endInclusive)
  }

  @Test
  fun year_to_date_for_a_past_year_uses_the_full_year() {
    val ranges =
      ComparisonCalculator.ranges(
        ComparisonMode.YEAR_TO_DATE,
        YearMonth.of(2025, 6),
        today,
      )

    assertEquals(LocalDate.of(2025, 12, 31), ranges.current.endInclusive)
    assertEquals(LocalDate.of(2024, 12, 31), ranges.comparison.endInclusive)
  }

  @Test
  fun summary_metrics_exclude_p2p_and_transfers_from_spending_and_isolate_currency() {
    val ranges = ComparisonCalculator.ranges(ComparisonMode.MONTH_OVER_MONTH, anchor, today)
    val transactions =
      listOf(
        tx("in-c", 100_000, TransactionType.INCOME, salary.id, LocalDate.of(2026, 12, 1)),
        tx("food-c", 30_000, TransactionType.EXPENSE, food.id, LocalDate.of(2026, 12, 2)),
        tx("rent-c", 20_000, TransactionType.EXPENSE, rent.id, LocalDate.of(2026, 12, 3)),
        tx("p2p-c", 5_000, TransactionType.EXPENSE, food.id, LocalDate.of(2026, 12, 4), SpendClass.P2P),
        tx("in-p", 90_000, TransactionType.INCOME, salary.id, LocalDate.of(2026, 11, 1)),
        tx("food-p", 25_000, TransactionType.EXPENSE, food.id, LocalDate.of(2026, 11, 2)),
        tx(
          "transfer-a",
          10_000,
          TransactionType.TRANSFER_OUT,
          null,
          LocalDate.of(2026, 12, 5),
          transferGroupId = "g",
        ),
        tx(
          "transfer-b",
          10_000,
          TransactionType.TRANSFER_IN,
          null,
          LocalDate.of(2026, 12, 5),
          transferGroupId = "g",
          accountId = "bank",
        ),
        tx(
          "usd-food",
          99_000,
          TransactionType.EXPENSE,
          food.id,
          LocalDate.of(2026, 12, 6),
          accountId = "usd",
        ),
      )

    val report =
      ComparisonCalculator.build(
        ranges,
        Currencies.INR,
        listOf(inrAccount, usdAccount),
        transactions,
        categories,
        tags,
      )

    assertEquals(100_000L, report.income.currentMinorUnits)
    assertEquals(90_000L, report.income.comparisonMinorUnits)
    assertEquals(50_000L, report.spending.currentMinorUnits)
    assertEquals(25_000L, report.spending.comparisonMinorUnits)
    assertEquals(45_000L, report.net.currentMinorUnits)
    assertEquals(65_000L, report.net.comparisonMinorUnits)
    assertEquals(10_000L, report.income.deltaMinorUnits)
    assertEquals(25_000L, report.spending.deltaMinorUnits)
    assertEquals(-20_000L, report.net.deltaMinorUnits)
  }

  @Test
  fun category_rows_union_both_periods_sort_and_mark_drillability() {
    val ranges = ComparisonCalculator.ranges(ComparisonMode.MONTH_OVER_MONTH, anchor, today)
    val transactions =
      listOf(
        tx("c-food", 30_000, TransactionType.EXPENSE, food.id, LocalDate.of(2026, 12, 2)),
        tx("c-uncat", 5_000, TransactionType.EXPENSE, null, LocalDate.of(2026, 12, 3)),
        tx("p-food", 20_000, TransactionType.EXPENSE, food.id, LocalDate.of(2026, 11, 2)),
        tx("p-transport", 10_000, TransactionType.EXPENSE, transport.id, LocalDate.of(2026, 11, 3)),
        tx("p-rent", 7_000, TransactionType.EXPENSE, rent.id, LocalDate.of(2026, 11, 4)),
      )

    val report =
      ComparisonCalculator.build(
        ranges,
        Currencies.INR,
        listOf(inrAccount),
        transactions,
        categories,
        tags,
      )

    assertEquals(
      listOf("Food", "Uncategorized", "Transport", "Rent"),
      report.categories.map { it.label },
    )
    val transportRow = report.categories.first { it.label == "Transport" }
    assertEquals(0L, transportRow.currentMinorUnits)
    assertEquals(10_000L, transportRow.comparisonMinorUnits)
    assertEquals(-10_000L, transportRow.deltaMinorUnits)
    assertFalse(transportRow.isDrillable)
    assertTrue(report.categories.first { it.label == "Food" }.isDrillable)
    assertEquals(ComparisonTarget.Category(food.id), report.categories.first { it.label == "Food" }.target)
    assertNull(report.categories.first { it.label == "Uncategorized" }.target)
  }

  @Test
  fun merchant_rows_trim_names_union_periods_and_skip_blank_merchants() {
    val ranges = ComparisonCalculator.ranges(ComparisonMode.MONTH_OVER_MONTH, anchor, today)
    val transactions =
      listOf(
        tx("c-1", 20_000, TransactionType.EXPENSE, food.id, LocalDate.of(2026, 12, 2), merchant = " Cafe "),
        tx("c-2", 10_000, TransactionType.EXPENSE, food.id, LocalDate.of(2026, 12, 3), SpendClass.P2P, merchant = "Cafe"),
        tx("c-3", 5_000, TransactionType.EXPENSE, food.id, LocalDate.of(2026, 12, 4), merchant = "  "),
        tx("p-1", 12_000, TransactionType.EXPENSE, food.id, LocalDate.of(2026, 11, 2), merchant = "Cafe"),
        tx("p-2", 8_000, TransactionType.EXPENSE, food.id, LocalDate.of(2026, 11, 3), merchant = "Uber"),
      )

    val report =
      ComparisonCalculator.build(
        ranges,
        Currencies.INR,
        listOf(inrAccount),
        transactions,
        categories,
        tags,
      )

    assertEquals(listOf("Cafe", "Uber"), report.merchants.map { it.label })
    val cafe = report.merchants.first()
    assertEquals(20_000L, cafe.currentMinorUnits)
    assertEquals(12_000L, cafe.comparisonMinorUnits)
    assertEquals(ComparisonTarget.Merchant("Cafe"), cafe.target)
    assertEquals(0L, report.merchants.last().currentMinorUnits)
  }

  @Test
  fun tag_rows_overlap_and_include_archived_tags() {
    val ranges = ComparisonCalculator.ranges(ComparisonMode.MONTH_OVER_MONTH, anchor, today)
    val transactions =
      listOf(
        tx("c-1", 10_000, TransactionType.EXPENSE, food.id, LocalDate.of(2026, 12, 2), tagIds = listOf("work", "trip")),
        tx("c-2", 5_000, TransactionType.EXPENSE, food.id, LocalDate.of(2026, 12, 3), tagIds = listOf("trip")),
        tx("p-1", 7_000, TransactionType.EXPENSE, food.id, LocalDate.of(2026, 11, 2), tagIds = listOf("work")),
      )

    val report =
      ComparisonCalculator.build(
        ranges,
        Currencies.INR,
        listOf(inrAccount),
        transactions,
        categories,
        tags,
      )

    assertEquals(listOf("Trip", "Work"), report.tags.map { it.label })
    assertEquals(15_000L, report.tags.first { it.label == "Trip" }.currentMinorUnits)
    assertEquals(0L, report.tags.first { it.label == "Trip" }.comparisonMinorUnits)
    assertEquals(10_000L, report.tags.first { it.label == "Work" }.currentMinorUnits)
    assertEquals(7_000L, report.tags.first { it.label == "Work" }.comparisonMinorUnits)
    assertEquals(ComparisonTarget.Tag("trip"), report.tags.first { it.label == "Trip" }.target)
  }

  @Test
  fun percent_change_uses_positive_baselines_only_and_omits_zero_baselines() {
    assertEquals(500, ComparisonCalculator.percentChangeTenths(150, 100))
    assertEquals(-1_000, ComparisonCalculator.percentChangeTenths(0, 100))
    assertNull(ComparisonCalculator.percentChangeTenths(50, 0))
    assertNull(ComparisonCalculator.percentChangeTenths(0, 0))
    assertEquals(-833, ComparisonCalculator.percentChangeTenths(50, 300))
  }

  @Test
  fun a_report_with_no_transactions_in_either_period_is_empty() {
    val ranges = ComparisonCalculator.ranges(ComparisonMode.MONTH_OVER_MONTH, anchor, today)
    val report =
      ComparisonCalculator.build(
        ranges,
        Currencies.INR,
        listOf(inrAccount),
        emptyList(),
        categories,
        tags,
      )

    assertTrue(report.isEmpty)
    assertTrue(report.categories.isEmpty())
    assertTrue(report.merchants.isEmpty())
    assertTrue(report.tags.isEmpty())
  }

  private fun account(id: String, currency: com.chiu.finance.core.money.Currency) =
    Account(
      id = id,
      name = id,
      type = AccountType.BANK,
      currency = currency,
      openingBalanceMinorUnits = 0,
    )

  private fun tx(
    id: String,
    amount: Long,
    type: TransactionType,
    categoryId: String?,
    date: LocalDate,
    spendClass: SpendClass = SpendClass.SPEND,
    merchant: String? = null,
    tagIds: List<String> = emptyList(),
    accountId: String = "bank",
    transferGroupId: String? = null,
  ) =
    Transaction(
      id = id,
      accountId = accountId,
      categoryId = categoryId,
      amountMinorUnits = amount,
      type = type,
      date = date,
      merchant = merchant,
      tagIds = tagIds,
      spendClass = spendClass,
      transferGroupId = transferGroupId,
    )
}
