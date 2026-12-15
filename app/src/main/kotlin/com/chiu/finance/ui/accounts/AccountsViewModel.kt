package com.chiu.finance.ui.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiu.finance.core.id.UuidV7
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.MoneyFormatter
import com.chiu.finance.core.money.MoneyParser
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountRepository
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.BalanceCalculator
import com.chiu.finance.di.ComputationDispatcher
import com.chiu.finance.domain.account.TransactionRepository
import com.chiu.finance.domain.preferences.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AccountsViewModel
@Inject
constructor(
  private val repository: AccountRepository,
  transactionRepository: TransactionRepository,
  preferencesRepository: PreferencesRepository,
  @ComputationDispatcher private val computationDispatcher: CoroutineDispatcher,
) : ViewModel() {

  private var defaultCurrency: Currency = Currencies.INR

  init {
    viewModelScope.launch {
      preferencesRepository.preferences.collect { defaultCurrency = it.defaultCurrency }
    }
  }

  private val retryTrigger = MutableStateFlow(0)

  val uiState: StateFlow<AccountsUiState> =
    retryTrigger
      .flatMapLatest {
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
      }
      .flowOn(computationDispatcher)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountsUiState.Loading)

  fun retry() {
    retryTrigger.value = retryTrigger.value + 1
  }

  private val _formState = MutableStateFlow<AccountFormState?>(null)
  val formState: StateFlow<AccountFormState?> = _formState.asStateFlow()

  fun startAdd() {
    _formState.value = AccountFormState(currency = defaultCurrency)
  }

  fun startEdit(ui: AccountUi) {
    val account = ui.account
    val balance = ui.balance
    _formState.value =
      AccountFormState(
        accountId = account.id,
        name = account.name,
        type = account.type,
        currency = account.currency,
        openingBalanceInput = MoneyFormatter.forInput(account.openingBalanceMinorUnits, account.currency),
        creditLimitInput =
          account.creditLimitMinorUnits
            ?.let { MoneyFormatter.forInput(it, account.currency) }
            .orEmpty(),
        statementDayInput = account.statementDayOfMonth?.toString().orEmpty(),
        dueDayInput = account.paymentDueDayOfMonth?.toString().orEmpty(),
        minimumPercentInput = account.minimumDuePercent?.toString().orEmpty(),
        minimumFloorInput =
          account.minimumDueFloorMinorUnits
            ?.let { MoneyFormatter.forInput(it, account.currency) }
            .orEmpty(),
        originalPrincipalInput =
          account.originalPrincipalMinorUnits
            ?.let { MoneyFormatter.forInput(it, account.currency) }
            .orEmpty(),
        emiAmountInput =
          account.emiAmountMinorUnits
            ?.let { MoneyFormatter.forInput(it, account.currency) }
            .orEmpty(),
        tenureInput = account.tenureMonths?.toString().orEmpty(),
        emiDayInput = account.emiDayOfMonth?.toString().orEmpty(),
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

  fun onStatementDayChange(value: String) =
    updateForm { it.copy(statementDayInput = value, error = null) }

  fun onDueDayChange(value: String) = updateForm { it.copy(dueDayInput = value, error = null) }

  fun onMinimumPercentChange(value: String) =
    updateForm { it.copy(minimumPercentInput = value, error = null) }

  fun onMinimumFloorChange(value: String) =
    updateForm { it.copy(minimumFloorInput = value, error = null) }

  fun onOriginalPrincipalChange(value: String) =
    updateForm { it.copy(originalPrincipalInput = value, error = null) }

  fun onEmiAmountChange(value: String) =
    updateForm { it.copy(emiAmountInput = value, error = null) }

  fun onTenureChange(value: String) = updateForm { it.copy(tenureInput = value, error = null) }

  fun onEmiDayChange(value: String) = updateForm { it.copy(emiDayInput = value, error = null) }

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

    val statementDay =
      if (form.type == AccountType.CREDIT_CARD && form.statementDayInput.isNotBlank()) {
        val day =
          form.statementDayInput.trim().toIntOrNull()
            ?: return setError(AccountFormError.InvalidStatementDay)
        if (day !in 1..31) return setError(AccountFormError.InvalidStatementDay)
        day
      } else {
        null
      }
    val dueDay =
      if (form.type == AccountType.CREDIT_CARD && form.dueDayInput.isNotBlank()) {
        val day =
          form.dueDayInput.trim().toIntOrNull()
            ?: return setError(AccountFormError.InvalidDueDay)
        if (day !in 1..31) return setError(AccountFormError.InvalidDueDay)
        day
      } else {
        null
      }
    val minimumPercent =
      if (form.type == AccountType.CREDIT_CARD && form.minimumPercentInput.isNotBlank()) {
        val percent =
          form.minimumPercentInput.trim().toIntOrNull()
            ?: return setError(AccountFormError.InvalidMinimumPercent)
        if (percent !in 0..100) return setError(AccountFormError.InvalidMinimumPercent)
        percent
      } else {
        null
      }
    val minimumFloor =
      if (form.type == AccountType.CREDIT_CARD && form.minimumFloorInput.isNotBlank()) {
        MoneyParser.parse(form.minimumFloorInput, form.currency)
          ?: return setError(AccountFormError.InvalidMinimumFloor)
      } else {
        null
      }
    val originalPrincipal =
      if (form.type == AccountType.LOAN && form.originalPrincipalInput.isNotBlank()) {
        MoneyParser.parse(form.originalPrincipalInput, form.currency)
          ?: return setError(AccountFormError.InvalidOriginalPrincipal)
      } else {
        null
      }
    val emiAmount =
      if (form.type == AccountType.LOAN && form.emiAmountInput.isNotBlank()) {
        val amount =
          MoneyParser.parse(form.emiAmountInput, form.currency)
            ?: return setError(AccountFormError.InvalidEmiAmount)
        if (amount <= 0) return setError(AccountFormError.InvalidEmiAmount)
        amount
      } else {
        null
      }
    val tenure =
      if (form.type == AccountType.LOAN && form.tenureInput.isNotBlank()) {
        val months =
          form.tenureInput.trim().toIntOrNull()
            ?: return setError(AccountFormError.InvalidTenure)
        if (months !in 1..600) return setError(AccountFormError.InvalidTenure)
        months
      } else {
        null
      }
    val emiDay =
      if (form.type == AccountType.LOAN && form.emiDayInput.isNotBlank()) {
        val day =
          form.emiDayInput.trim().toIntOrNull()
            ?: return setError(AccountFormError.InvalidEmiDay)
        if (day !in 1..31) return setError(AccountFormError.InvalidEmiDay)
        day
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
            adjustmentMinorUnits = form.adjustmentMinorUnits,
            statementDayOfMonth = statementDay,
            paymentDueDayOfMonth = dueDay,
            minimumDuePercent = minimumPercent,
            minimumDueFloorMinorUnits = minimumFloor,
            originalPrincipalMinorUnits = originalPrincipal,
            emiAmountMinorUnits = emiAmount,
            tenureMonths = tenure,
            emiDayOfMonth = emiDay,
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
        val currentNet = form.currentBalanceMinorUnits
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
}
