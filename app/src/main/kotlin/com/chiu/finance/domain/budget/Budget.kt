package com.chiu.finance.domain.budget

import com.chiu.finance.core.money.Currency
import java.time.LocalDate

/** A recurring monthly limit for one category in one currency. */
data class CategoryBudget(
  val id: String,
  val categoryId: String,
  val currency: Currency,
  val monthlyLimitMinorUnits: Long,
) {
  init {
    require(id.isNotBlank()) { "Budget id must not be blank" }
    require(categoryId.isNotBlank()) { "Budget categoryId must not be blank" }
    require(monthlyLimitMinorUnits > 0) { "A category budget must be positive" }
  }
}

/** The overall monthly plan for one currency. */
data class BudgetPlan(
  val currency: Currency,
  val monthlyCapMinorUnits: Long,
  val committedRecurringMinorUnits: Long,
) {
  init {
    require(monthlyCapMinorUnits >= 0) { "The monthly cap must not be negative" }
    require(committedRecurringMinorUnits >= 0) {
      "Committed recurring spending must not be negative"
    }
  }

  companion object {
    fun empty(currency: Currency): BudgetPlan = BudgetPlan(currency, 0, 0)
  }
}

enum class BudgetAlertKind {
  CATEGORY,
  OVERALL,
}

data class BudgetAlert(
  val kind: BudgetAlertKind,
  val label: String,
  val fraction: Float,
  val isOver: Boolean,
)

data class CategoryBudgetProgress(
  val budget: CategoryBudget,
  val categoryName: String,
  val spentMinorUnits: Long,
  val remainingMinorUnits: Long,
  val fraction: Float,
  val isOver: Boolean,
  val alert: BudgetAlert?,
)

data class MonthlyBudget(
  val currency: Currency,
  val spendingMinorUnits: Long,
  val capMinorUnits: Long,
  val committedRecurringMinorUnits: Long,
  val safeToSpendMinorUnits: Long,
  val overallFraction: Float,
  val isOver: Boolean,
  val alerts: List<BudgetAlert>,
  val categories: List<CategoryBudgetProgress>,
  val upcomingDuesMinorUnits: Long = 0,
  val upcomingBillsMinorUnits: Long = 0,
)

data class SavingsGoal(
  val id: String,
  val name: String,
  val currency: Currency,
  val targetMinorUnits: Long,
  val targetDate: LocalDate? = null,
  val archived: Boolean = false,
  val sortOrder: Int = 0,
) {
  init {
    require(id.isNotBlank()) { "Goal id must not be blank" }
    require(name.isNotBlank()) { "Goal name must not be blank" }
    require(targetMinorUnits > 0) { "A goal target must be positive" }
  }
}

data class GoalContribution(
  val id: String,
  val goalId: String,
  val amountMinorUnits: Long,
  val date: LocalDate,
  val note: String? = null,
) {
  init {
    require(id.isNotBlank()) { "Contribution id must not be blank" }
    require(goalId.isNotBlank()) { "Contribution goalId must not be blank" }
    require(amountMinorUnits > 0) { "A contribution must be positive" }
  }
}

data class GoalProgress(
  val goal: SavingsGoal,
  val contributedMinorUnits: Long,
  val remainingMinorUnits: Long,
  val fraction: Float,
  val isComplete: Boolean,
  val daysLeft: Long?,
)
