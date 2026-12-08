package com.chiu.finance.domain.account

/** One ledger row: the transaction and the signed net after it was applied. */
data class LedgerEntry(val transaction: Transaction, val balanceMinorUnits: Long)

/**
 * Builds a chronological ledger with a running balance.
 *
 * The running balance is the same signed net [BalanceCalculator] reports: positive for
 * assets, negative for liabilities. The account's opening balance and reconciliation
 * adjustment form the baseline, so the last entry always matches the account balance.
 */
object LedgerCalculator {

  fun entries(account: Account, transactions: List<Transaction>): List<LedgerEntry> {
    val baseline =
      if (account.type.isLiability) {
        -account.openingBalanceMinorUnits + account.adjustmentMinorUnits
      } else {
        account.openingBalanceMinorUnits + account.adjustmentMinorUnits
      }
    var running = baseline
    return transactions
      .filter { it.accountId == account.id }
      .sortedWith(compareBy({ it.date }, { it.id }))
      .map { transaction ->
        running += BalanceCalculator.signedAssetDelta(transaction)
        LedgerEntry(transaction, running)
      }
  }
}
