package com.chiu.finance.ui.transactions

import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.attachment.AttachmentError
import com.chiu.finance.domain.attachment.StagedAttachment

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
  val tagIds: List<String> = emptyList(),
  val isTransfer: Boolean = false,
  val destinationAccountId: String? = null,
  val saveAsFavourite: Boolean = false,
  val favouriteLabel: String = "",
  val isSaving: Boolean = false,
  val isCreatingCategory: Boolean = false,
  val error: AddTransactionError? = null,
  val entryGeneration: Int = 0,
) {
  val isEditing: Boolean
    get() = transactionId != null
}

enum class AddTransactionError {
  InvalidAmount,
  AccountRequired,
  DestinationRequired,
  SameAccount,
  CurrencyMismatch,
  SaveFailed,
}

data class AttachmentEditState(
  val staged: List<StagedAttachment> = emptyList(),
  val removedIds: Set<String> = emptySet(),
  val busy: Boolean = false,
  val error: AttachmentError? = null,
)
