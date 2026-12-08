package com.chiu.finance.domain.account

/**
 * Computes an [AccountBalance] from an account and its transactions.
 *
 * Assets: opening + income - expense.
 * Liabilities: opening owed + expense - income. Paying a card or loan reduces what is owed.
 * Transfers are ignored here; their legs are resolved before this point.
 */
object BalanceCalculator {

  fun balance(account: Account, transactions: List<Transaction>): AccountBalance {
    val relevant = transactions.filter { it.accountId == account.id }
    val signed = relevant.sumOf(::signedAssetDelta) + account.adjustmentMinorUnits
    return if (account.type.isLiability) {
      val owed = account.openingBalanceMinorUnits - signed
      AccountBalance(netMinorUnits = -owed, owedMinorUnits = owed)
    } else {
      AccountBalance(netMinorUnits = account.openingBalanceMinorUnits + signed, owedMinorUnits = 0)
    }
  }

  private fun signedAssetDelta(transaction: Transaction): Long =
    when (transaction.type) {
      TransactionType.INCOME -> transaction.amountMinorUnits
      TransactionType.EXPENSE -> -transaction.amountMinorUnits
      TransactionType.TRANSFER -> 0
    }
}
