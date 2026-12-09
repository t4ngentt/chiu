package com.chiu.finance.data.budget

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.budget.BudgetPlan
import com.chiu.finance.domain.budget.CategoryBudget
import com.chiu.finance.domain.budget.GoalContribution
import com.chiu.finance.domain.budget.SavingsGoal
import java.time.LocalDate

fun CategoryBudgetEntity.toDomain(): CategoryBudget =
  CategoryBudget(
    id = id,
    categoryId = categoryId,
    currency = requireNotNull(Currencies.byCode(currencyCode)) {
      "Unknown currency '$currencyCode' for budget '$id'"
    },
    monthlyLimitMinorUnits = monthlyLimitMinorUnits,
  )

fun CategoryBudget.toEntity(): CategoryBudgetEntity =
  CategoryBudgetEntity(
    id = id,
    categoryId = categoryId,
    currencyCode = currency.code,
    monthlyLimitMinorUnits = monthlyLimitMinorUnits,
  )

fun BudgetPlanEntity.toDomain(): BudgetPlan =
  BudgetPlan(
    currency = requireNotNull(Currencies.byCode(currencyCode)) {
      "Unknown currency '$currencyCode' for budget plan"
    },
    monthlyCapMinorUnits = monthlyCapMinorUnits,
    committedRecurringMinorUnits = committedRecurringMinorUnits,
  )

fun BudgetPlan.toEntity(): BudgetPlanEntity =
  BudgetPlanEntity(
    currencyCode = currency.code,
    monthlyCapMinorUnits = monthlyCapMinorUnits,
    committedRecurringMinorUnits = committedRecurringMinorUnits,
  )

fun SavingsGoalEntity.toDomain(): SavingsGoal =
  SavingsGoal(
    id = id,
    name = name,
    currency = requireNotNull(Currencies.byCode(currencyCode)) {
      "Unknown currency '$currencyCode' for goal '$id'"
    },
    targetMinorUnits = targetMinorUnits,
    targetDate = targetEpochDay?.let(LocalDate::ofEpochDay),
    archived = archived,
    sortOrder = sortOrder,
  )

fun SavingsGoal.toEntity(): SavingsGoalEntity =
  SavingsGoalEntity(
    id = id,
    name = name,
    currencyCode = currency.code,
    targetMinorUnits = targetMinorUnits,
    targetEpochDay = targetDate?.toEpochDay(),
    archived = archived,
    sortOrder = sortOrder,
  )

fun GoalContributionEntity.toDomain(): GoalContribution =
  GoalContribution(
    id = id,
    goalId = goalId,
    amountMinorUnits = amountMinorUnits,
    date = LocalDate.ofEpochDay(dateEpochDay),
    note = note,
  )

fun GoalContribution.toEntity(): GoalContributionEntity =
  GoalContributionEntity(
    id = id,
    goalId = goalId,
    amountMinorUnits = amountMinorUnits,
    dateEpochDay = date.toEpochDay(),
    note = note,
  )
