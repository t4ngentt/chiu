package com.chiu.finance.domain.account

import com.chiu.finance.core.money.Currency

/** A spending total for one currency. Amounts are never converted (no FX in v1). */
data class SpendingTotal(val currency: Currency, val totalMinorUnits: Long)

/**
 * Answers "how much was actually spent?".
 *
 * Spending counts only [TransactionType.EXPENSE] rows classified as [SpendClass.SPEND].
 * P2P transfers reduce a balance but are excluded, as are income and transfer legs.
 */
object SpendingCalculator {

  fun total(transactions: List<Transaction>, currency: Currency): Long =
    transactions.filter(::isSpending).sumOf { it.amountMinorUnits }

  fun p2pTotal(transactions: List<Transaction>, currency: Currency): Long =
    transactions.filter(::isP2p).sumOf { it.amountMinorUnits }

  /**
   * Spending per currency, resolved from the account that owns each transaction.
   * Currencies with no spending are omitted; the result is sorted by currency code.
   */
  fun byCurrency(transactions: List<Transaction>, accounts: List<Account>): List<SpendingTotal> {
    val currencyByAccount = accounts.associate { it.id to it.currency }
    return transactions
      .filter(::isSpending)
      .mapNotNull { transaction ->
        currencyByAccount[transaction.accountId]?.let { it to transaction.amountMinorUnits }
      }
      .groupBy({ it.first }, { it.second })
      .map { (currency, amounts) -> SpendingTotal(currency, amounts.sum()) }
      .sortedBy { it.currency.code }
  }

  fun isSpending(transaction: Transaction): Boolean =
    transaction.type == TransactionType.EXPENSE &&
      transaction.spendClass == SpendClass.SPEND

  fun isP2p(transaction: Transaction): Boolean =
    transaction.type == TransactionType.EXPENSE && transaction.spendClass == SpendClass.P2P
}
