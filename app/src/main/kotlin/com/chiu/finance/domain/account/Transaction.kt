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
 * [amountMinorUnits] is always positive; direction lives in [type]. [categoryId] points at
 * the category catalog; [note] and [merchant] are optional.
 */
data class Transaction(
  val id: String,
  val accountId: String,
  val categoryId: String,
  val amountMinorUnits: Long,
  val type: TransactionType,
  val date: LocalDate,
  val note: String? = null,
  val merchant: String? = null,
) {
  init {
    require(id.isNotBlank()) { "Transaction id must not be blank" }
    require(accountId.isNotBlank()) { "Transaction accountId must not be blank" }
    require(categoryId.isNotBlank()) { "Transaction categoryId must not be blank" }
    require(amountMinorUnits > 0) { "Transaction amount must be positive, was $amountMinorUnits" }
  }
}
