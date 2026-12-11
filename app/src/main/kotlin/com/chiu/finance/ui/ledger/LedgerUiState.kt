package com.chiu.finance.ui.ledger

import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountBalance
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.core.money.Currency
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.tag.Tag
import java.time.LocalDate

data class LedgerRowUi(
  val transaction: Transaction,
  val category: Category?,
  val currency: Currency,
  val balanceMinorUnits: Long,
  val tags: List<Tag> = emptyList(),
)

data class LedgerDayUi(val date: LocalDate, val rows: List<LedgerRowUi>)

sealed interface LedgerUiState {
  data object Loading : LedgerUiState

  data class Empty(val account: Account, val balance: AccountBalance) : LedgerUiState

  data class Content(
    val account: Account,
    val balance: AccountBalance,
    val days: List<LedgerDayUi>,
  ) : LedgerUiState

  data object Error : LedgerUiState
}
