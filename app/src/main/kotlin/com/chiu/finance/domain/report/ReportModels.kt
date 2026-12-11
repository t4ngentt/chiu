package com.chiu.finance.domain.report

import com.chiu.finance.core.money.Currency
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountBalance
import java.time.LocalDate

data class TrendPoint(val date: LocalDate, val amountMinorUnits: Long)

data class CategoryTotal(
  val categoryId: String?,
  val name: String,
  val amountMinorUnits: Long,
  /** Per-category trend for the same period, zero-filled and downsampled. */
  val trend: List<TrendPoint> = emptyList(),
)

data class MerchantTotal(val merchant: String, val amountMinorUnits: Long)

data class AccountReport(
  val account: Account,
  val balance: AccountBalance,
  val trend: List<TrendPoint>,
)

data class CurrencyReport(
  val currency: Currency,
  val incomeMinorUnits: Long,
  val expenseMinorUnits: Long,
  val spendingMinorUnits: Long,
  val p2pMinorUnits: Long,
  val netMinorUnits: Long,
  val previousSpendingMinorUnits: Long?,
  val categories: List<CategoryTotal>,
  val trend: List<TrendPoint>,
  val topMerchants: List<MerchantTotal>,
  /** Plain-language takeaway used as the chart's accessible text equivalent. */
  val summary: String,
) {
  val spendingDeltaMinorUnits: Long?
    get() = previousSpendingMinorUnits?.let { spendingMinorUnits - it }
}

data class DashboardReport(
  val period: ReportPeriod,
  val currencies: List<CurrencyReport>,
  val accounts: List<AccountReport>,
)

/** A category drill-down always repeats the period and total it came from. */
data class CategoryDrilldown(
  val categoryId: String,
  val categoryName: String,
  val periodLabel: String,
  val currency: Currency,
  val totalMinorUnits: Long,
  val summary: String,
)
