package com.chiu.finance.ui.bills

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiu.finance.core.id.UuidV7
import com.chiu.finance.core.money.MoneyFormatter
import com.chiu.finance.core.money.MoneyParser
import com.chiu.finance.domain.account.AccountRepository
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.di.ComputationDispatcher
import com.chiu.finance.domain.category.CategoryRepository
import com.chiu.finance.domain.recurring.RecurringBill
import com.chiu.finance.domain.recurring.RecurringBillRepository
import com.chiu.finance.domain.recurring.RecurringCadence
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class BillsViewModel
@Inject
constructor(
  accountRepository: AccountRepository,
  categoryRepository: CategoryRepository,
  private val repository: RecurringBillRepository,
  private val clock: Clock,
  @ComputationDispatcher private val computationDispatcher: CoroutineDispatcher,
) : ViewModel() {

  private val retryTrigger = MutableStateFlow(0)

  val uiState: StateFlow<BillsUiState> =
    retryTrigger
      .flatMapLatest {
    combine(
        accountRepository.observeAllAccounts(),
        categoryRepository.observeAll(),
        repository.observeBills(),
        repository.observeOccurrences(),
      ) { accounts, categories, bills, occurrences ->
        if (accounts.isEmpty()) {
          BillsUiState.Empty
        } else {
          val billsById = bills.associateBy { it.id }
          val accountsById = accounts.associateBy { it.id }
          val rows =
            occurrences
              .mapNotNull { occurrence ->
                val bill = billsById[occurrence.billId] ?: return@mapNotNull null
                val account = accountsById[bill.accountId] ?: return@mapNotNull null
                BillOccurrenceUi(occurrence, bill, account)
              }
              .sortedWith(
                compareBy<BillOccurrenceUi> { it.occurrence.effectiveDueDate }
                  .thenBy { it.bill.name }
              )
          BillsUiState.Content(
            bills = bills.sortedBy { it.name.lowercase() },
            occurrences = rows,
            accounts = accounts.filterNot { it.archived },
            categories = categories.filterNot { it.archived },
          )
        }
      }
          .catch { emit(BillsUiState.Error) }
      }
      .flowOn(computationDispatcher)
      .stateIn(viewModelScope, SharingStarted.Eagerly, BillsUiState.Loading)

  fun retry() {
    retryTrigger.value = retryTrigger.value + 1
  }

  private val _sheet = MutableStateFlow<BillSheetState?>(null)
  val sheet: StateFlow<BillSheetState?> = _sheet.asStateFlow()

  private val _events = MutableSharedFlow<BillsActionEvent>(extraBufferCapacity = 4)
  val events = _events.asSharedFlow()

  fun startAdd() {
    val content = contentOrNull() ?: return
    val account = content.accounts.firstOrNull()
    val today = LocalDate.now(clock)
    _sheet.value =
      BillSheetState.Form(
        accountId = account?.id,
        startDate = today,
        dayOfMonthInput = today.dayOfMonth.toString(),
      )
  }

  fun startEdit(bill: RecurringBill) {
    val account = contentOrNull()?.accounts?.firstOrNull { it.id == bill.accountId }
    _sheet.value =
      BillSheetState.Form(
        billId = bill.id,
        name = bill.name,
        amountInput =
          account?.let { MoneyFormatter.forInput(bill.amountMinorUnits, it.currency) }.orEmpty(),
        accountId = bill.accountId,
        categoryId = bill.categoryId,
        type = bill.type,
        cadence = bill.cadence,
        dayOfMonthInput = bill.dayOfMonth?.toString().orEmpty(),
        dayOfWeek = bill.dayOfWeek,
        monthOfYearInput = bill.monthOfYear?.toString().orEmpty(),
        startDate = bill.startDate,
        endDate = bill.endDate,
        leadDaysInput = bill.leadDays.toString(),
        note = bill.note.orEmpty(),
        active = bill.active,
      )
  }

  fun dismissSheet() {
    _sheet.value = null
  }

  fun onNameChange(value: String) = updateForm { it.copy(name = value, error = null) }

  fun onAmountChange(value: String) = updateForm { it.copy(amountInput = value, error = null) }

  fun onAccountChange(id: String) = updateForm { it.copy(accountId = id, error = null) }

  fun onCategoryChange(id: String?) = updateForm { it.copy(categoryId = id, error = null) }

  fun onTypeChange(type: TransactionType) =
    updateForm {
      it.copy(
        type = type,
        categoryId = if (it.categoryId != null) null else it.categoryId,
        error = null,
      )
    }

  fun onCadenceChange(cadence: RecurringCadence) =
    updateForm { it.copy(cadence = cadence, error = null) }

  fun applyPreset(name: String, cadence: RecurringCadence, dayOfMonth: Int?) =
    updateForm {
      it.copy(
        name = name,
        cadence = cadence,
        dayOfMonthInput = dayOfMonth?.toString().orEmpty(),
        dayOfWeek = null,
        monthOfYearInput = "",
        error = null,
      )
    }

  fun onDayOfMonthChange(value: String) =
    updateForm { it.copy(dayOfMonthInput = value, error = null) }

  fun onDayOfWeekChange(day: DayOfWeek) = updateForm { it.copy(dayOfWeek = day, error = null) }

  fun onMonthOfYearChange(value: String) =
    updateForm { it.copy(monthOfYearInput = value, error = null) }

  fun onStartDateChange(date: LocalDate) = updateForm { it.copy(startDate = date, error = null) }

  fun onEndDateChange(date: LocalDate?) = updateForm { it.copy(endDate = date, error = null) }

  fun onLeadDaysChange(value: String) =
    updateForm { it.copy(leadDaysInput = value, error = null) }

  fun onNoteChange(value: String) = updateForm { it.copy(note = value, error = null) }

  fun save() {
    val form = _sheet.value as? BillSheetState.Form ?: return
    val content = contentOrNull() ?: return
    val name = form.name.trim()
    if (name.isEmpty()) return setError(BillFormError.NameRequired)
    val account = content.accounts.firstOrNull { it.id == form.accountId }
      ?: return setError(BillFormError.AccountRequired)
    val amount = MoneyParser.parse(form.amountInput, account.currency)
      ?: return setError(BillFormError.InvalidAmount)
    if (amount <= 0) return setError(BillFormError.InvalidAmount)

    val dayOfMonth =
      form.dayOfMonthInput.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
        ?: if (form.cadence == RecurringCadence.MONTHLY || form.cadence == RecurringCadence.YEARLY) {
          return setError(BillFormError.InvalidDay)
        } else {
          null
        }
    if (dayOfMonth != null && dayOfMonth !in 1..31) return setError(BillFormError.InvalidDay)
    val monthOfYear =
      form.monthOfYearInput.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
        ?: if (form.cadence == RecurringCadence.YEARLY) {
          return setError(BillFormError.InvalidDay)
        } else {
          null
        }
    if (monthOfYear != null && monthOfYear !in 1..12) return setError(BillFormError.InvalidDay)
    val leadDays = form.leadDaysInput.trim().toIntOrNull() ?: 0
    if (leadDays < 0) return setError(BillFormError.InvalidDay)

    val bill =
      RecurringBill(
        id = form.billId ?: UuidV7.generate(),
        name = name,
        accountId = account.id,
        categoryId = form.categoryId,
        amountMinorUnits = amount,
        type = form.type,
        cadence = form.cadence,
        dayOfMonth = dayOfMonth,
        dayOfWeek = form.dayOfWeek,
        monthOfYear = monthOfYear,
        startDate = form.startDate,
        endDate = form.endDate,
        leadDays = leadDays,
        active = form.active,
        note = form.note.trim().takeIf { it.isNotEmpty() },
      )

    updateForm { it.copy(isSaving = true, error = null) }
    viewModelScope.launch {
      try {
        repository.save(bill)
        _sheet.value = null
      } catch (_: Exception) {
        setError(BillFormError.SaveFailed)
      }
    }
  }

  fun markPaid(row: BillOccurrenceUi) {
    val transaction =
      Transaction(
        id = UuidV7.generate(),
        accountId = row.bill.accountId,
        categoryId = row.bill.categoryId,
        amountMinorUnits = row.occurrence.amountMinorUnits,
        type = row.bill.type,
        date = row.occurrence.effectiveDueDate,
        note = row.bill.note ?: row.bill.name,
        merchant = row.bill.name,
        spendClass = SpendClass.SPEND,
      )
    viewModelScope.launch {
      try {
        repository.markPaid(row.occurrence.id, transaction)
        _events.tryEmit(BillsActionEvent.Paid(row.occurrence.id))
      } catch (_: Exception) {
        // Keep the occurrence open so the user can retry.
        _events.tryEmit(BillsActionEvent.Failed)
      }
    }
  }

  fun unmarkPaid(occurrenceId: String) {
    viewModelScope.launch {
      try {
        repository.unmarkPaid(occurrenceId)
      } catch (_: Exception) {
        _events.tryEmit(BillsActionEvent.Failed)
      }
    }
  }

  fun unmarkPaid(row: BillOccurrenceUi) = unmarkPaid(row.occurrence.id)

  fun skip(row: BillOccurrenceUi) {
    viewModelScope.launch {
      try {
        repository.skip(row.occurrence.id)
        _events.tryEmit(BillsActionEvent.Skipped(row.occurrence.id))
      } catch (_: Exception) {
        _events.tryEmit(BillsActionEvent.Failed)
      }
    }
  }

  fun undoSkip(occurrenceId: String) {
    viewModelScope.launch {
      try {
        repository.undoSkip(occurrenceId)
      } catch (_: Exception) {
        _events.tryEmit(BillsActionEvent.Failed)
      }
    }
  }

  fun snooze(row: BillOccurrenceUi, days: Long = 3) {
    viewModelScope.launch {
      try {
        repository.snooze(row.occurrence.id, LocalDate.now(clock).plusDays(days))
      } catch (_: Exception) {
        _events.tryEmit(BillsActionEvent.Failed)
      }
    }
  }

  fun toggleActive(bill: RecurringBill) {
    viewModelScope.launch {
      try {
        repository.setActive(bill.id, !bill.active)
      } catch (_: Exception) {
        _events.tryEmit(BillsActionEvent.Failed)
      }
    }
  }

  fun delete(bill: RecurringBill) {
    viewModelScope.launch {
      try {
        repository.delete(bill.id)
        _sheet.value = null
      } catch (_: Exception) {
        _events.tryEmit(BillsActionEvent.Failed)
      }
    }
  }

  private fun contentOrNull(): BillsUiState.Content? =
    (uiState.value as? BillsUiState.Content)?.takeIf { it.accounts.isNotEmpty() }

  private fun updateForm(transform: (BillSheetState.Form) -> BillSheetState.Form) {
    _sheet.update { current -> (current as? BillSheetState.Form)?.let(transform) }
  }

  private fun setError(error: BillFormError) {
    _sheet.update { current ->
      (current as? BillSheetState.Form)?.copy(isSaving = false, error = error)
    }
  }
}
