package com.chiu.finance.domain.account

import java.time.LocalDate

/** Direction of a single transaction leg. */
enum class TransactionType {
  INCOME,
  EXPENSE,
  TRANSFER,
}

/**
 * One movement of money on one account.
 *
 * [amountMinorUnits] is always positive; direction lives in [type]. Transfers are linked
 * legs, not two unrelated rows.
 */
data class Transaction(
  val id: String,
  val accountId: String,
  val amountMinorUnits: Long,
  val type: TransactionType,
  val date: LocalDate,
) {
  init {
    require(id.isNotBlank()) { "Transaction id must not be blank" }
    require(accountId.isNotBlank()) { "Transaction accountId must not be blank" }
    require(amountMinorUnits > 0) { "Transaction amount must be positive, was $amountMinorUnits" }
  }
}
