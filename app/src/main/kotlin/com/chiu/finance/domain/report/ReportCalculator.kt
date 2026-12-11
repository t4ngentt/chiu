package com.chiu.finance.domain.report

import com.chiu.finance.core.money.MoneyFormatter
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.BalanceCalculator
import com.chiu.finance.domain.account.SpendingCalculator
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Category
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.min

/**
 * Builds the dashboard from the ledger. All spending numbers go through
 * [SpendingCalculator], so P2P, income, and transfers never leak into spending.
 */
object ReportCalculator {

  private const val MAX_TREND_POINTS = 40
  private const val DAILY_BUCKET_LIMIT_DAYS = 62L

  fun build(
    period: ReportPeriod,
    accounts: List<Account>,
    transactions: List<Transaction>,
    categories: List<Category>,
  ): DashboardReport {
    val categoriesById = categories.associateBy { it.id }
    val currencies = accounts.map { it.currency }.distinct().sortedBy { it.code }

    val reports =
      currencies.map { currency ->
        val accountIds = accounts.filter { it.currency == currency }.map { it.id }.toSet()
        val relevant = transactions.filter { it.accountId in accountIds }
        val inPeriod = relevant.filter { period.contains(it.date) }
        val previous =
          period.previous()?.let { previous -> relevant.filter { previous.contains(it.date) } }

        val income = inPeriod.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinorUnits }
        val expense = inPeriod.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinorUnits }
        val spending = SpendingCalculator.total(inPeriod, currency)
        val p2p = SpendingCalculator.p2pTotal(inPeriod, currency)
        val net = income - expense
        val previousSpending =
          previous?.takeIf { it.isNotEmpty() }?.let { SpendingCalculator.total(it, currency) }

        CurrencyReport(
          currency = currency,
          incomeMinorUnits = income,
          expenseMinorUnits = expense,
          spendingMinorUnits = spending,
          p2pMinorUnits = p2p,
          netMinorUnits = net,
          previousSpendingMinorUnits = previousSpending,
          categories = categoryTotals(period, inPeriod, categoriesById),
          trend = spendingTrend(period, inPeriod),
          topMerchants = topMerchants(inPeriod),
          summary = summary(period, currency, spending, net),
        )
      }

    val accountReports =
      accounts.map { account ->
        AccountReport(
          account = account,
          balance = BalanceCalculator.balance(account, transactions),
          trend = accountTrend(period, account, transactions),
        )
      }

    return DashboardReport(period = period, currencies = reports, accounts = accountReports)
  }

  fun drilldown(
    period: ReportPeriod,
    currency: com.chiu.finance.core.money.Currency,
    categoryId: String,
    categoryName: String,
    accounts: List<Account>,
    transactions: List<Transaction>,
  ): CategoryDrilldown {
    val accountIds = accounts.filter { it.currency == currency }.map { it.id }.toSet()
    val total =
      transactions
        .filter { it.accountId in accountIds && period.contains(it.date) }
        .filter { it.categoryId == categoryId }
        .filter(SpendingCalculator::isSpending)
        .sumOf { it.amountMinorUnits }
    val formatted = MoneyFormatter.format(total, currency)
    return CategoryDrilldown(
      categoryId = categoryId,
      categoryName = categoryName,
      periodLabel = period.label,
      currency = currency,
      totalMinorUnits = total,
      summary = "$categoryName: $formatted in ${period.label}.",
    )
  }

  /**
   * Largest-Triangle-Three-Buckets downsampling. Keeps the first and last points and
   * preserves peaks, so a long series still looks like itself.
   */
  fun downsample(points: List<TrendPoint>, threshold: Int = MAX_TREND_POINTS): List<TrendPoint> {
    if (threshold >= points.size || threshold < 3) return points

    val sampled = ArrayList<TrendPoint>(threshold)
    val bucketSize = (points.size - 2).toDouble() / (threshold - 2)
    var a = 0
    sampled += points.first()

    for (i in 0 until threshold - 2) {
      val averageStart = min(floor((i + 1) * bucketSize).toInt() + 1, points.size - 1)
      val averageEnd = min(floor((i + 2) * bucketSize).toInt() + 1, points.size)
      var avgX = 0.0
      var avgY = 0.0
      if (averageStart < averageEnd) {
        for (j in averageStart until averageEnd) {
          avgX += points[j].date.toEpochDay().toDouble()
          avgY += points[j].amountMinorUnits.toDouble()
        }
        val count = (averageEnd - averageStart).toDouble()
        avgX /= count
        avgY /= count
      } else {
        avgX = points.last().date.toEpochDay().toDouble()
        avgY = points.last().amountMinorUnits.toDouble()
      }

      val rangeStart = min(floor(i * bucketSize).toInt() + 1, points.size - 1)
      val rangeEnd = min(floor((i + 1) * bucketSize).toInt() + 1, points.size - 1)
      val ax = points[a].date.toEpochDay().toDouble()
      val ay = points[a].amountMinorUnits.toDouble()

      var maxArea = -1.0
      var nextA = rangeStart
      for (j in rangeStart until rangeEnd) {
        val area =
          abs(
            (ax - avgX) * (points[j].amountMinorUnits - ay) -
              (ax - points[j].date.toEpochDay()) * (avgY - ay)
          )
        if (area > maxArea) {
          maxArea = area
          nextA = j
        }
      }
      sampled += points[nextA]
      a = nextA
    }

    sampled += points.last()
    return sampled
  }

  private fun categoryTotals(
    period: ReportPeriod,
    transactions: List<Transaction>,
    categoriesById: Map<String, Category>,
  ): List<CategoryTotal> =
    transactions
      .filter(SpendingCalculator::isSpending)
      .groupBy { it.categoryId }
      .map { (categoryId, rows) ->
        CategoryTotal(
          categoryId = categoryId,
          name = categoryId?.let(categoriesById::get)?.name ?: "Uncategorized",
          amountMinorUnits = rows.sumOf { it.amountMinorUnits },
          trend = spendingTrend(period, rows),
        )
      }
      .filter { it.amountMinorUnits > 0 }
      .sortedWith(
        compareByDescending<CategoryTotal> { it.amountMinorUnits }
          .thenBy { it.categoryId == null }
          .thenBy { it.name }
      )

  private fun topMerchants(transactions: List<Transaction>): List<MerchantTotal> =
    transactions
      .filter(SpendingCalculator::isSpending)
      .mapNotNull { transaction ->
        transaction.merchant?.trim()?.takeIf { it.isNotEmpty() }?.let { it to transaction.amountMinorUnits }
      }
      .groupBy({ it.first }, { it.second })
      .map { (merchant, amounts) -> MerchantTotal(merchant, amounts.sum()) }
      .sortedByDescending { it.amountMinorUnits }
      .take(5)

  private fun spendingTrend(period: ReportPeriod, transactions: List<Transaction>): List<TrendPoint> {
    val amountsByDate = transactions.filter(SpendingCalculator::isSpending)
      .groupBy { it.date }
      .mapValues { (_, rows) -> rows.sumOf { it.amountMinorUnits } }
    return downsample(buckets(period, amountsByDate))
  }

  private fun accountTrend(
    period: ReportPeriod,
    account: Account,
    transactions: List<Transaction>,
  ): List<TrendPoint> {
    val deltas =
      transactions
        .filter { it.accountId == account.id }
        .groupBy { it.date }
        .mapValues { (_, rows) -> rows.sumOf(BalanceCalculator::signedAssetDelta) }
    return downsample(buckets(period, deltas))
  }

  /**
   * Daily buckets for short periods, monthly buckets for long ones. Missing buckets are
   * zero-filled so sparse data still renders a continuous trend.
   */
  private fun buckets(period: ReportPeriod, amountsByDate: Map<LocalDate, Long>): List<TrendPoint> {
    val days = ChronoUnit.DAYS.between(period.start, period.endInclusive)
    return if (days <= DAILY_BUCKET_LIMIT_DAYS) {
      generateSequence(period.start) { it.plusDays(1) }
        .takeWhile { !it.isAfter(period.endInclusive) }
        .map { date -> TrendPoint(date, amountsByDate[date] ?: 0L) }
        .toList()
    } else {
      generateSequence(YearMonth.from(period.start)) { it.plusMonths(1) }
        .takeWhile { !it.atEndOfMonth().isAfter(period.endInclusive) }
        .map { month -> TrendPoint(month.atDay(1), amountsByDate.filterKeys { YearMonth.from(it) == month }.values.sum()) }
        .toList()
    }
  }

  private fun summary(
    period: ReportPeriod,
    currency: com.chiu.finance.core.money.Currency,
    spending: Long,
    net: Long,
  ): String {
    val spent = MoneyFormatter.format(spending, currency)
    val netted = MoneyFormatter.format(net, currency)
    return "In ${period.label} you spent $spent; net cash flow was $netted."
  }
}
