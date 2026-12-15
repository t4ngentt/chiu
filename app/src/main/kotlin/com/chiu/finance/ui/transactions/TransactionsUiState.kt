package com.chiu.finance.ui.transactions

import com.chiu.finance.core.money.Currency
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.tag.Tag
import java.time.LocalDate

data class TransactionRowUi(
  val transaction: Transaction,
  val account: Account,
  val category: Category?,
  val tags: List<Tag> = emptyList(),
) {
  val currency: Currency
    get() = account.currency
}

data class TransactionDayUi(
  val date: LocalDate,
  val netMinorUnits: Long,
  val rows: List<TransactionRowUi>,
)

sealed interface TransactionsUiState {
  data object Loading : TransactionsUiState

  data object Empty : TransactionsUiState

  /** Transactions exist, but the current search/filter excludes all of them. */
  data object NoMatches : TransactionsUiState

  data class Content(val days: List<TransactionDayUi>) : TransactionsUiState

  data object Error : TransactionsUiState
}

enum class TransactionFilter {
  ALL,
  EXPENSE,
  INCOME,
}


data class CategorizedTransaction(
  val transactionId: String,
  val previousCategoryId: String?,
)

sealed interface BulkCategorizeEvent {
  data class Success(
    val count: Int,
    val categoryName: String,
    val items: List<CategorizedTransaction>,
  ) : BulkCategorizeEvent

  data class Undone(val count: Int) : BulkCategorizeEvent

  data class Failed(val undoing: Boolean = false) : BulkCategorizeEvent
}
