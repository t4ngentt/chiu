package com.chiu.finance.ui.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiu.finance.core.id.UuidV7
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.MoneyParser
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountRepository
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.BalanceCalculator
import com.chiu.finance.domain.account.TransactionRepository
import com.chiu.finance.domain.preferences.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AccountsViewModel
@Inject
constructor(
  private val repository: AccountRepository,
  transactionRepository: TransactionRepository,
  preferencesRepository: PreferencesRepository,
) : ViewModel() {

  private var defaultCurrency: Currency = Currencies.INR

  init {
    viewModelScope.launch {
      preferencesRepository.preferences.collect { defaultCurrency = it.defaultCurrency }
    }
  }

  val uiState: StateFlow<AccountsUiState> =
    combine(
        repository.observeActiveAccounts(),
        transactionRepository.observeAll(),
      ) { accounts, transactions ->
        if (accounts.isEmpty()) {
          AccountsUiState.Empty
        } else {
          val byAccount = transactions.groupBy { it.accountId }
          AccountsUiState.Content(
            accounts.map {
              AccountUi(it, BalanceCalculator.balance(it, byAccount[it.id].orEmpty()))
            }
          )
        }
      }
      .catch { emit(AccountsUiState.Error) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountsUiState.Loading)

  private val _formState = MutableStateFlow<AccountFormState?>(null)
  val formState: StateFlow<AccountFormState?> = _formState.asStateFlow()

  fun startAdd() {
    _formState.value = AccountFormState(currency = defaultCurrency)
  }

  fun startEdit(account: Account) {
    val balance = BalanceCalculator.balance(account, emptyList())
    _formState.value =
      AccountFormState(
        accountId = account.id,
        name = account.name,
        type = account.type,
        currency = account.currency,
        openingBalanceInput = amountToInput(account.openingBalanceMinorUnits, account.currency),
        creditLimitInput =
          account.creditLimitMinorUnits?.let { amountToInput(it, account.currency) }.orEmpty(),
        currentBalanceMinorUnits = balance.netMinorUnits,
        adjustmentMinorUnits = account.adjustmentMinorUnits,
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

  fun startReconcile() = updateForm { it.copy(reconcileInput = "", error = null) }

  fun onReconcileInputChange(value: String) =
    updateForm { it.copy(reconcileInput = value, error = null) }

  fun cancelReconcile() = updateForm { it.copy(reconcileInput = null, error = null) }

  fun confirmReconcile() {
    val form = _formState.value ?: return
    val accountId = form.accountId ?: return
    val input = form.reconcileInput ?: return
    val actual =
      MoneyParser.parse(input, form.currency)
        ?: return setError(AccountFormError.InvalidReconcileBalance)

    _formState.update { it?.copy(isSaving = true, error = null) }
    viewModelScope.launch {
      try {
        val account = repository.getAccount(accountId)
        if (account == null) {
          _formState.update { it?.copy(isSaving = false, error = AccountFormError.SaveFailed) }
          return@launch
        }
        val currentNet = BalanceCalculator.balance(account, emptyList()).netMinorUnits
        val targetNet = if (account.type.isLiability) -actual else actual
        val delta = targetNet - currentNet
        if (delta != 0L) {
          repository.save(account.copy(adjustmentMinorUnits = account.adjustmentMinorUnits + delta))
        }
        _formState.update {
          it?.copy(
            isSaving = false,
            currentBalanceMinorUnits = targetNet,
            adjustmentMinorUnits = account.adjustmentMinorUnits + delta,
            reconcileInput = null,
            error = null,
          )
        }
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
