package com.chiu.finance.ui.transactions

import com.chiu.finance.domain.account.TransactionType
import java.time.LocalDate

data class AddTransactionForm(
  val transactionId: String? = null,
  val amountInput: String = "",
  val type: TransactionType = TransactionType.EXPENSE,
  val accountId: String? = null,
  val categoryId: String? = null,
  val date: LocalDate,
  val merchant: String = "",
  val note: String = "",
  val isSaving: Boolean = false,
  val error: AddTransactionError? = null,
) {
  val isEditing: Boolean
    get() = transactionId != null
}

enum class AddTransactionError {
  InvalidAmount,
  AccountRequired,
  CategoryRequired,
  SaveFailed,
}
