package com.chiu.finance.ui.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiu.finance.core.id.UuidV7
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.MoneyParser
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountRepository
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.BalanceCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AccountsViewModel @Inject constructor(private val repository: AccountRepository) : ViewModel() {

  val uiState: StateFlow<AccountsUiState> =
    repository
      .observeActiveAccounts()
      .map { accounts ->
        if (accounts.isEmpty()) {
          AccountsUiState.Empty
        } else {
          AccountsUiState.Content(
            accounts.map { AccountUi(it, BalanceCalculator.balance(it, emptyList())) }
          )
        }
      }
      .catch { emit(AccountsUiState.Error) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountsUiState.Loading)

  private val _formState = MutableStateFlow<AccountFormState?>(null)
  val formState: StateFlow<AccountFormState?> = _formState.asStateFlow()

  fun startAdd() {
    _formState.value = AccountFormState()
  }

  fun startEdit(account: Account) {
    _formState.value =
      AccountFormState(
        accountId = account.id,
        name = account.name,
        type = account.type,
        currency = account.currency,
        openingBalanceInput = amountToInput(account.openingBalanceMinorUnits, account.currency),
        creditLimitInput =
          account.creditLimitMinorUnits?.let { amountToInput(it, account.currency) }.orEmpty(),
      )
  }

  fun dismissForm() {
    _formState.value = null
  }

  fun onNameChange(value: String) = updateForm { it.copy(name = value, error = null) }

  fun onTypeChange(value: AccountType) = updateForm { it.copy(type = value, error = null) }

  fun onCurrencyChange(value: Currency) = updateForm { it.copy(currency = value, error = null) }

  fun onOpeningBalanceChange(value: String) =
    updateForm { it.copy(openingBalanceInput = value, error = null) }

  fun onCreditLimitChange(value: String) =
    updateForm { it.copy(creditLimitInput = value, error = null) }

  fun save() {
    val form = _formState.value ?: return
    val name = form.name.trim()
    if (name.isEmpty()) return setError(AccountFormError.NameRequired)

    val opening =
      if (form.openingBalanceInput.isBlank()) {
        0L
      } else {
        MoneyParser.parse(form.openingBalanceInput, form.currency)
          ?: return setError(AccountFormError.InvalidOpeningBalance)
      }

    val creditLimit =
      if (form.type == AccountType.CREDIT_CARD) {
        if (form.creditLimitInput.isBlank()) {
          null
        } else {
          MoneyParser.parse(form.creditLimitInput, form.currency)
            ?: return setError(AccountFormError.InvalidCreditLimit)
        }
      } else {
        null
      }

    _formState.update { it?.copy(isSaving = true, error = null) }
    viewModelScope.launch {
      try {
        repository.save(
          Account(
            id = form.accountId ?: UuidV7.generate(),
            name = name,
            type = form.type,
            currency = form.currency,
            openingBalanceMinorUnits = opening,
            creditLimitMinorUnits = creditLimit,
          )
        )
        _formState.value = null
      } catch (_: Exception) {
        _formState.update { it?.copy(isSaving = false, error = AccountFormError.SaveFailed) }
      }
    }
  }

  fun archive() {
    val form = _formState.value ?: return
    val id = form.accountId ?: return
    viewModelScope.launch {
      try {
        repository.archive(id)
        _formState.value = null
      } catch (_: Exception) {
        _formState.update { it?.copy(error = AccountFormError.ArchiveFailed) }
      }
    }
  }

  private fun setError(error: AccountFormError) {
    _formState.update { it?.copy(error = error) }
  }

  private inline fun updateForm(transform: (AccountFormState) -> AccountFormState) {
    _formState.update { state -> state?.let(transform) }
  }

  private fun amountToInput(minorUnits: Long, currency: Currency): String =
    BigDecimal.valueOf(minorUnits, currency.minorUnits).stripTrailingZeros().toPlainString()
}
