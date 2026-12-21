package com.chiu.finance.domain.report

import com.chiu.finance.core.money.Currency
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.SpendingCalculator
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.tag.Tag
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class ComparisonMode {
  MONTH_OVER_MONTH,
  SAME_MONTH_LAST_YEAR,
  YEAR_OVER_YEAR,
  YEAR_TO_DATE,
}

data class ComparisonRanges(
  val mode: ComparisonMode,
  val current: ReportPeriod,
  val comparison: ReportPeriod,
  val currentLabel: String,
  val comparisonLabel: String,
)

enum class ComparisonMetricKind {
  INCOME,
  SPENDING,
  NET,
}

data class ComparisonMetric(
  val kind: ComparisonMetricKind,
  val currentMinorUnits: Long,
  val comparisonMinorUnits: Long,
) {
  val deltaMinorUnits: Long
    get() = currentMinorUnits - comparisonMinorUnits
}

sealed interface ComparisonTarget {
  data class Category(val categoryId: String) : ComparisonTarget

  data class Merchant(val merchant: String) : ComparisonTarget

  data class Tag(val tagId: String) : ComparisonTarget
}

data class ComparisonRow(
  val key: String,
  val label: String,
  val currentMinorUnits: Long,
  val comparisonMinorUnits: Long,
  val target: ComparisonTarget? = null,
) {
  val deltaMinorUnits: Long
    get() = currentMinorUnits - comparisonMinorUnits

  val isDrillable: Boolean
    get() = target != null && currentMinorUnits > 0
}

data class ComparisonReport(
  val mode: ComparisonMode,
  val ranges: ComparisonRanges,
  val currency: Currency,
  val income: ComparisonMetric,
  val spending: ComparisonMetric,
  val net: ComparisonMetric,
  val categories: List<ComparisonRow>,
  val merchants: List<ComparisonRow>,
  val tags: List<ComparisonRow>,
) {
  val metrics: List<ComparisonMetric>
    get() = listOf(income, spending, net)

  val isEmpty: Boolean
    get() =
      metrics.all { it.currentMinorUnits == 0L && it.comparisonMinorUnits == 0L } &&
        categories.isEmpty() &&
        merchants.isEmpty() &&
        tags.isEmpty()
}

object ComparisonCalculator {

  fun ranges(
    mode: ComparisonMode,
    anchorMonth: YearMonth,
    today: LocalDate,
  ): ComparisonRanges {
    val (current, comparison) =
      when (mode) {
        ComparisonMode.MONTH_OVER_MONTH ->
          ReportPeriod.Month(anchorMonth) to ReportPeriod.Month(anchorMonth.minusMonths(1))
        ComparisonMode.SAME_MONTH_LAST_YEAR ->
          ReportPeriod.Month(anchorMonth) to ReportPeriod.Month(anchorMonth.minusYears(1))
        ComparisonMode.YEAR_OVER_YEAR ->
          ReportPeriod.Year(anchorMonth.year) to ReportPeriod.Year(anchorMonth.year - 1)
        ComparisonMode.YEAR_TO_DATE -> {
          val year = anchorMonth.year
          val currentEnd =
            if (year == today.year) today else LocalDate.of(year, 12, 31)
          val previousYear = year - 1
          val previousEnd =
            LocalDate.of(
              previousYear,
              currentEnd.monthValue,
              minOf(
                currentEnd.dayOfMonth,
                YearMonth.of(previousYear, currentEnd.monthValue).lengthOfMonth(),
              ),
            )
          ReportPeriod.Custom(LocalDate.of(year, 1, 1), currentEnd) to
            ReportPeriod.Custom(LocalDate.of(previousYear, 1, 1), previousEnd)
        }
      }
    return ComparisonRanges(
      mode = mode,
      current = current,
      comparison = comparison,
      currentLabel = rangeLabel(current),
      comparisonLabel = rangeLabel(comparison),
    )
  }

  fun build(
    ranges: ComparisonRanges,
    currency: Currency,
    accounts: List<Account>,
    transactions: List<Transaction>,
    categories: List<Category>,
    tags: List<Tag>,
  ): ComparisonReport {
    val accountIds = accounts.filter { it.currency == currency }.map { it.id }.toSet()
    val relevant = transactions.filter { it.accountId in accountIds }
    val current = relevant.filter { ranges.current.contains(it.date) }
    val comparison = relevant.filter { ranges.comparison.contains(it.date) }

    val income =
      metric(
        ComparisonMetricKind.INCOME,
        current.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinorUnits },
        comparison.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinorUnits },
      )
    val spending =
      metric(
        ComparisonMetricKind.SPENDING,
        SpendingCalculator.total(current, currency),
        SpendingCalculator.total(comparison, currency),
      )
    val net =
      metric(
        ComparisonMetricKind.NET,
        income.currentMinorUnits -
          current.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinorUnits },
        income.comparisonMinorUnits -
          comparison.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinorUnits },
      )

    val categoriesById = categories.associateBy { it.id }
    val tagsById = tags.associateBy { it.id }

    return ComparisonReport(
      mode = ranges.mode,
      ranges = ranges,
      currency = currency,
      income = income,
      spending = spending,
      net = net,
      categories = categoryRows(current, comparison, categoriesById),
      merchants = merchantRows(current, comparison),
      tags = tagRows(current, comparison, tagsById),
    )
  }

  /** Percentage change in tenths of a percent; null when there is no positive baseline. */
  fun percentChangeTenths(currentMinorUnits: Long, comparisonMinorUnits: Long): Int? {
    if (comparisonMinorUnits <= 0L) return null
    val value =
      BigDecimal.valueOf(currentMinorUnits - comparisonMinorUnits)
        .multiply(BigDecimal.valueOf(1000))
        .divide(BigDecimal.valueOf(comparisonMinorUnits), 0, RoundingMode.HALF_UP)
    return value.coerceIn(BigDecimal(Int.MIN_VALUE), BigDecimal(Int.MAX_VALUE)).toInt()
  }

  private fun metric(kind: ComparisonMetricKind, current: Long, comparison: Long) =
    ComparisonMetric(kind, current, comparison)

  private fun categoryRows(
    current: List<Transaction>,
    comparison: List<Transaction>,
    categoriesById: Map<String, Category>,
  ): List<ComparisonRow> {
    val currentTotals = spendingByCategory(current)
    val comparisonTotals = spendingByCategory(comparison)
    val keys = currentTotals.keys + comparisonTotals.keys
    return sortedRows(
      keys.map { categoryId ->
        val category = categoryId?.let(categoriesById::get)
        ComparisonRow(
          key = "category:${categoryId ?: "__uncategorized__"}",
          label = category?.name ?: "Uncategorized",
          currentMinorUnits = currentTotals[categoryId] ?: 0L,
          comparisonMinorUnits = comparisonTotals[categoryId] ?: 0L,
          target = categoryId?.takeIf { category != null }?.let { ComparisonTarget.Category(it) },
        )
      }
    )
  }

  private fun spendingByCategory(transactions: List<Transaction>): Map<String?, Long> =
    transactions
      .filter(SpendingCalculator::isSpending)
      .groupBy { it.categoryId }
      .mapValues { (_, rows) -> rows.sumOf { it.amountMinorUnits } }
      .filterValues { it > 0L }

  private fun merchantRows(
    current: List<Transaction>,
    comparison: List<Transaction>,
  ): List<ComparisonRow> {
    val currentTotals = spendingByMerchant(current)
    val comparisonTotals = spendingByMerchant(comparison)
    val names = currentTotals.keys + comparisonTotals.keys
    return sortedRows(
      names.map { name ->
        ComparisonRow(
          key = "merchant:$name",
          label = name,
          currentMinorUnits = currentTotals[name] ?: 0L,
          comparisonMinorUnits = comparisonTotals[name] ?: 0L,
          target = ComparisonTarget.Merchant(name),
        )
      }
    )
  }

  private fun spendingByMerchant(transactions: List<Transaction>): Map<String, Long> =
    transactions
      .filter(SpendingCalculator::isSpending)
      .mapNotNull { transaction ->
        transaction.merchant?.trim()?.takeIf { it.isNotEmpty() }?.let { it to transaction.amountMinorUnits }
      }
      .groupBy({ it.first }, { it.second })
      .mapValues { (_, amounts) -> amounts.sum() }
      .filterValues { it > 0L }

  private fun tagRows(
    current: List<Transaction>,
    comparison: List<Transaction>,
    tagsById: Map<String, Tag>,
  ): List<ComparisonRow> {
    val currentTotals = spendingByTag(current, tagsById)
    val comparisonTotals = spendingByTag(comparison, tagsById)
    val ids = currentTotals.keys + comparisonTotals.keys
    return sortedRows(
      ids.mapNotNull { tagId ->
        val tag = tagsById[tagId] ?: return@mapNotNull null
        ComparisonRow(
          key = "tag:$tagId",
          label = tag.name,
          currentMinorUnits = currentTotals[tagId] ?: 0L,
          comparisonMinorUnits = comparisonTotals[tagId] ?: 0L,
          target = ComparisonTarget.Tag(tagId),
        )
      }
    )
  }

  private fun spendingByTag(
    transactions: List<Transaction>,
    tagsById: Map<String, Tag>,
  ): Map<String, Long> {
    val totals = LinkedHashMap<String, Long>()
    transactions.filter(SpendingCalculator::isSpending).forEach { transaction ->
      transaction.tagIds.distinct().forEach { tagId ->
        if (tagId in tagsById) {
          totals[tagId] = (totals[tagId] ?: 0L) + transaction.amountMinorUnits
        }
      }
    }
    return totals.filterValues { it > 0L }
  }

  private fun sortedRows(rows: List<ComparisonRow>): List<ComparisonRow> =
    rows
      .filter { it.currentMinorUnits > 0L || it.comparisonMinorUnits > 0L }
      .sortedWith(
        compareByDescending<ComparisonRow> { it.currentMinorUnits }
          .thenByDescending { it.comparisonMinorUnits }
          .thenBy { it.label.lowercase(Locale.ROOT) }
          .thenBy { it.key }
      )

  private fun rangeLabel(period: ReportPeriod): String =
    when (period) {
      is ReportPeriod.Month -> period.label
      is ReportPeriod.Year -> period.label
      is ReportPeriod.Custom -> {
        val locale = Locale.getDefault()
        val dayMonth = DateTimeFormatter.ofPattern("d MMM", locale)
        val dayMonthYear = DateTimeFormatter.ofPattern("d MMM yyyy", locale)
        "${period.start.format(dayMonth)} – ${period.endInclusive.format(dayMonthYear)}"
      }
    }
}
