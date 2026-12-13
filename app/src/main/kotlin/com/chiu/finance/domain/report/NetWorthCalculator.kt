package com.chiu.finance.domain.report

import com.chiu.finance.core.money.Currency
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.BalanceCalculator
import com.chiu.finance.domain.account.Transaction
import java.time.LocalDate
import java.time.YearMonth

/**
 * Net worth is the signed sum of every active account in one currency. No FX conversion is
 * performed, so each currency gets its own snapshot and history.
 */
object NetWorthCalculator {

  const val HISTORY_MONTHS = 12

  fun build(
    accounts: List<Account>,
    transactions: List<Transaction>,
    asOf: LocalDate,
  ): NetWorthReport {
    val active = accounts.filterNot { it.archived }
    if (active.isEmpty()) return NetWorthReport(asOf, emptyList(), emptyMap())

    val byCurrency = active.groupBy { it.currency }
    val snapshots =
      byCurrency.entries
        .sortedBy { it.key.code }
        .map { (currency, currencyAccounts) ->
          val assets =
            currencyAccounts
              .filterNot { it.type.isLiability }
              .sumOf { BalanceCalculator.balanceAsOf(it, transactions, asOf).netMinorUnits }
          val liabilities =
            currencyAccounts
              .filter { it.type.isLiability }
              .sumOf { BalanceCalculator.balanceAsOf(it, transactions, asOf).owedMinorUnits }
          NetWorthSnapshot(currency, assets, liabilities)
        }

    val history =
      byCurrency.entries
        .sortedBy { it.key.code }
        .associate { (currency, currencyAccounts) ->
          currency.code to history(currency, currencyAccounts, transactions, asOf)
        }

    return NetWorthReport(asOf, snapshots, history)
  }

  private fun history(
    currency: Currency,
    accounts: List<Account>,
    transactions: List<Transaction>,
    asOf: LocalDate,
  ): List<TrendPoint> {
    val currentMonth = YearMonth.from(asOf)
    return (HISTORY_MONTHS - 1 downTo 0).map { monthsBack ->
      val month = currentMonth.minusMonths(monthsBack.toLong())
      val date = if (monthsBack == 0) asOf else month.atEndOfMonth()
      val assets =
        accounts
          .filterNot { it.type.isLiability }
          .sumOf {
            BalanceCalculator.balanceAsOf(
              it,
              transactions,
              date,
              includeAdjustment = date == asOf,
            ).netMinorUnits
          }
      val liabilities =
        accounts
          .filter { it.type.isLiability }
          .sumOf {
            BalanceCalculator.balanceAsOf(
              it,
              transactions,
              date,
              includeAdjustment = date == asOf,
            ).owedMinorUnits
          }
      TrendPoint(date, assets - liabilities)
    }
  }
}
