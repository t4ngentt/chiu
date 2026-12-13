package com.chiu.finance.domain.account

import java.time.LocalDate

/**
 * Computes an [AccountBalance] from an account and its transactions.
 *
 * Assets: opening + income - expense.
 * Liabilities: opening owed + expense - income. Paying a card or loan reduces what is owed.
 * Transfer legs move money between accounts: out reduces, in increases.
 */
object BalanceCalculator {

  fun balance(account: Account, transactions: List<Transaction>): AccountBalance =
    balanceAsOf(account, transactions, LocalDate.MAX, includeAdjustment = true)

  fun balanceAsOf(
    account: Account,
    transactions: List<Transaction>,
    date: LocalDate,
    includeAdjustment: Boolean = true,
  ): AccountBalance {
    val relevant =
      transactions.filter { it.accountId == account.id && !it.date.isAfter(date) }
    val signed =
      relevant.sumOf(::signedAssetDelta) +
        if (includeAdjustment) account.adjustmentMinorUnits else 0
    return if (account.type.isLiability) {
      val owed = account.openingBalanceMinorUnits - signed
      AccountBalance(netMinorUnits = -owed, owedMinorUnits = owed)
    } else {
      AccountBalance(netMinorUnits = account.openingBalanceMinorUnits + signed, owedMinorUnits = 0)
    }
  }

  fun signedAssetDelta(transaction: Transaction): Long =
    when (transaction.type) {
      TransactionType.INCOME -> transaction.amountMinorUnits
      TransactionType.EXPENSE -> -transaction.amountMinorUnits
      TransactionType.TRANSFER_OUT -> -transaction.amountMinorUnits
      TransactionType.TRANSFER_IN -> transaction.amountMinorUnits
      TransactionType.TRANSFER -> 0
    }
}
