package com.chiu.finance.ui.bills

import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.recurring.RecurringBill
import com.chiu.finance.domain.recurring.RecurringCadence
import com.chiu.finance.domain.recurring.RecurringOccurrence
import java.time.DayOfWeek
import java.time.LocalDate

data class BillOccurrenceUi(
  val occurrence: RecurringOccurrence,
  val bill: RecurringBill,
  val account: Account,
) {
  val isOverdue: Boolean
    get() = occurrence.isOpen && occurrence.effectiveDueDate.isBefore(LocalDate.now())
}

sealed interface BillsUiState {
  data object Loading : BillsUiState

  data object Empty : BillsUiState

  data class Content(
    val bills: List<RecurringBill>,
    val occurrences: List<BillOccurrenceUi>,
    val accounts: List<Account>,
    val categories: List<Category>,
  ) : BillsUiState

  data object Error : BillsUiState
}

sealed interface BillsActionEvent {
  data class Paid(val occurrenceId: String) : BillsActionEvent

  data class Skipped(val occurrenceId: String) : BillsActionEvent

  data object Failed : BillsActionEvent
}

enum class BillFormError {
  NameRequired,
  InvalidAmount,
  AccountRequired,
  InvalidDay,
  SaveFailed,
}

sealed interface BillSheetState {
  data class Form(
    val billId: String? = null,
    val name: String = "",
    val amountInput: String = "",
    val accountId: String? = null,
    val categoryId: String? = null,
    val type: TransactionType = TransactionType.EXPENSE,
    val cadence: RecurringCadence = RecurringCadence.MONTHLY,
    val dayOfMonthInput: String = "",
    val dayOfWeek: DayOfWeek? = null,
    val monthOfYearInput: String = "",
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val leadDaysInput: String = "3",
    val note: String = "",
    val active: Boolean = true,
    val isSaving: Boolean = false,
    val error: BillFormError? = null,
  ) : BillSheetState {
    val isEditing: Boolean
      get() = billId != null
  }
}
