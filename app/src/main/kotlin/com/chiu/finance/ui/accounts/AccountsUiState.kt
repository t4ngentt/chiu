package com.chiu.finance.ui.accounts

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountBalance
import com.chiu.finance.domain.account.AccountType

/** One row in the accounts list: the account plus its computed balance. */
data class AccountUi(val account: Account, val balance: AccountBalance)

sealed interface AccountsUiState {
  data object Loading : AccountsUiState

  data object Empty : AccountsUiState

  data class Content(val accounts: List<AccountUi>) : AccountsUiState

  data object Error : AccountsUiState
}

/** Form errors as values so the ViewModel stays free of Android string resources. */
enum class AccountFormError {
  NameRequired,
  InvalidOpeningBalance,
  InvalidCreditLimit,
  InvalidReconcileBalance,
  SaveFailed,
  ArchiveFailed,
}

data class AccountFormState(
  val accountId: String? = null,
  val name: String = "",
  val type: AccountType = AccountType.BANK,
  val currency: Currency = Currencies.INR,
  val openingBalanceInput: String = "",
  val creditLimitInput: String = "",
  val isSaving: Boolean = false,
  val error: AccountFormError? = null,
  val currentBalanceMinorUnits: Long = 0,
  val adjustmentMinorUnits: Long = 0,
  val reconcileInput: String? = null,
) {
  val isEditing: Boolean
    get() = accountId != null

  val isReconciling: Boolean
    get() = reconcileInput != null
}
