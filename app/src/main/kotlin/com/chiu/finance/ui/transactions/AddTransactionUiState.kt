package com.chiu.finance.ui.transactions

import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.TransactionType

data class AddTransactionForm(
  val transactionId: String? = null,
  val amountInput: String = "",
  val type: TransactionType = TransactionType.EXPENSE,
  val spendClass: SpendClass = SpendClass.SPEND,
  val accountId: String? = null,
  val categoryId: String? = null,
  val date: java.time.LocalDate,
  val merchant: String = "",
  val note: String = "",
  val tagsInput: String = "",
  val isTransfer: Boolean = false,
  val destinationAccountId: String? = null,
  val saveAsFavourite: Boolean = false,
  val favouriteLabel: String = "",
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
  DestinationRequired,
  SameAccount,
  CurrencyMismatch,
  SaveFailed,
}
