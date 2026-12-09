package com.chiu.finance.domain.account

import java.time.LocalDate

/** Direction of a single transaction leg. */
enum class TransactionType {
  INCOME,
  EXPENSE,
  /** Legacy, unused. Transfer legs use [TRANSFER_OUT] and [TRANSFER_IN]. */
  TRANSFER,
  TRANSFER_OUT,
  TRANSFER_IN,
}

/**
 * One movement of money on one account.
 *
 * [amountMinorUnits] is always positive; direction lives in [type]. [categoryId] points at
 * the category catalog; [note] and [merchant] are optional. Both legs of a transfer share
 * a [transferGroupId], which is required for transfer legs and null otherwise.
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
  val transferGroupId: String? = null,
  val tags: List<String> = emptyList(),
  val spendClass: SpendClass = SpendClass.SPEND,
) {
  init {
    require(id.isNotBlank()) { "Transaction id must not be blank" }
    require(accountId.isNotBlank()) { "Transaction accountId must not be blank" }
    require(categoryId.isNotBlank()) { "Transaction categoryId must not be blank" }
    require(amountMinorUnits > 0) { "Transaction amount must be positive, was $amountMinorUnits" }
    if (type.isTransferLeg) {
      require(!transferGroupId.isNullOrBlank()) { "Transfer legs need a transferGroupId" }
    } else {
      require(transferGroupId == null) { "Only transfer legs may carry a transferGroupId" }
    }
    require(tags.none { it.isBlank() }) { "Tags must not be blank" }
    require(tags.distinct().size == tags.size) { "Tags must not repeat" }
    require(type == TransactionType.EXPENSE || spendClass == SpendClass.SPEND) {
      "Only expenses may be classified as P2P"
    }
  }

  val isTransferLeg: Boolean
    get() = type.isTransferLeg
}

val TransactionType.isTransferLeg: Boolean
  get() = this == TransactionType.TRANSFER_OUT || this == TransactionType.TRANSFER_IN
