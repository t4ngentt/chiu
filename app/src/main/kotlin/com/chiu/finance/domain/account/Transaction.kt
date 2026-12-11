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
 * [amountMinorUnits] is always positive; direction lives in [type]. [categoryId] is optional
 * and points at the category catalog; [tagIds] point at the user's tag catalog. Both legs of
 * a transfer share a [transferGroupId], which is required for transfer legs and null otherwise.
 */
data class Transaction(
  val id: String,
  val accountId: String,
  val categoryId: String? = null,
  val amountMinorUnits: Long,
  val type: TransactionType,
  val date: LocalDate,
  val note: String? = null,
  val merchant: String? = null,
  val transferGroupId: String? = null,
  val tagIds: List<String> = emptyList(),
  val spendClass: SpendClass = SpendClass.SPEND,
) {
  init {
    require(id.isNotBlank()) { "Transaction id must not be blank" }
    require(accountId.isNotBlank()) { "Transaction accountId must not be blank" }
    require(categoryId == null || categoryId.isNotBlank()) {
      "Transaction categoryId must not be blank when present"
    }
    require(amountMinorUnits > 0) { "Transaction amount must be positive, was $amountMinorUnits" }
    if (type.isTransferLeg) {
      require(!transferGroupId.isNullOrBlank()) { "Transfer legs need a transferGroupId" }
    } else {
      require(transferGroupId == null) { "Only transfer legs may carry a transferGroupId" }
    }
    require(tagIds.none { it.isBlank() }) { "Tag ids must not be blank" }
    require(tagIds.distinct().size == tagIds.size) { "Tag ids must not repeat" }
    require(type == TransactionType.EXPENSE || spendClass == SpendClass.SPEND) {
      "Only expenses may be classified as P2P"
    }
  }

  val isTransferLeg: Boolean
    get() = type.isTransferLeg
}

val TransactionType.isTransferLeg: Boolean
  get() = this == TransactionType.TRANSFER_OUT || this == TransactionType.TRANSFER_IN
