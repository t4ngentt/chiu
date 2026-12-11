package com.chiu.finance.domain.saved

import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import java.time.LocalDate

/**
 * A reusable transaction template. Repeating one creates a normal transaction for today,
 * so the ledger remains the single source of financial truth.
 */
data class SavedTransaction(
  val id: String,
  val label: String,
  val accountId: String,
  val categoryId: String? = null,
  val amountMinorUnits: Long,
  val type: TransactionType,
  val merchant: String? = null,
  val note: String? = null,
  val sortOrder: Int = 0,
  val tagIds: List<String> = emptyList(),
) {
  init {
    require(id.isNotBlank()) { "Saved transaction id must not be blank" }
    require(label.isNotBlank()) { "Saved transaction label must not be blank" }
    require(accountId.isNotBlank()) { "Saved transaction accountId must not be blank" }
    require(categoryId == null || categoryId.isNotBlank()) {
      "Saved transaction categoryId must not be blank when present"
    }
    require(amountMinorUnits > 0) { "Saved transaction amount must be positive" }
    require(type == TransactionType.EXPENSE || type == TransactionType.INCOME) {
      "Saved transactions are expenses or income, not transfers"
    }
    require(tagIds.none { it.isBlank() }) { "Saved transaction tag ids must not be blank" }
    require(tagIds.distinct().size == tagIds.size) { "Saved transaction tag ids must not repeat" }
  }

  fun toTransaction(transactionId: String, date: LocalDate): Transaction =
    Transaction(
      id = transactionId,
      accountId = accountId,
      categoryId = categoryId,
      amountMinorUnits = amountMinorUnits,
      type = type,
      date = date,
      merchant = merchant,
      note = note,
      tagIds = tagIds,
    )
}
