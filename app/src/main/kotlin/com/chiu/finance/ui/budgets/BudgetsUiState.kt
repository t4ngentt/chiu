package com.chiu.finance.ui.budgets

import com.chiu.finance.core.money.Currency
import com.chiu.finance.domain.budget.GoalProgress
import com.chiu.finance.domain.budget.MonthlyBudget
import com.chiu.finance.domain.category.Category
import java.time.LocalDate
import java.time.YearMonth

sealed interface BudgetsUiState {
  data object Loading : BudgetsUiState

  data object Empty : BudgetsUiState

  data class Content(
    val month: YearMonth,
    val currency: Currency,
    val currencies: List<Currency>,
    val monthly: MonthlyBudget,
    val goals: List<GoalProgress>,
    val categories: List<Category>,
  ) : BudgetsUiState

  data object Error : BudgetsUiState
}

enum class BudgetFormError {
  InvalidAmount,
  NameRequired,
  CategoryRequired,
  SaveFailed,
  ArchiveFailed,
}

sealed interface BudgetSheetState {
  data class CategoryBudgetForm(
    val budgetId: String? = null,
    val categoryId: String? = null,
    val limitInput: String = "",
    val isSaving: Boolean = false,
    val error: BudgetFormError? = null,
  ) : BudgetSheetState {
    val isEditing: Boolean
      get() = budgetId != null
  }

  data class PlanForm(
    val capInput: String = "",
    val committedInput: String = "",
    val isSaving: Boolean = false,
    val error: BudgetFormError? = null,
  ) : BudgetSheetState

  data class GoalForm(
    val goalId: String? = null,
    val name: String = "",
    val targetInput: String = "",
    val targetDate: LocalDate? = null,
    val isSaving: Boolean = false,
    val error: BudgetFormError? = null,
  ) : BudgetSheetState {
    val isEditing: Boolean
      get() = goalId != null
  }

  data class ContributionForm(
    val goalId: String,
    val goalName: String,
    val amountInput: String = "",
    val date: LocalDate,
    val isSaving: Boolean = false,
    val error: BudgetFormError? = null,
  ) : BudgetSheetState
}
