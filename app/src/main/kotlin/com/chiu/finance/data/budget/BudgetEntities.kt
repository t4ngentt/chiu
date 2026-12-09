package com.chiu.finance.data.budget

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "category_budgets",
  indices = [Index("categoryId"), Index("currencyCode")],
)
data class CategoryBudgetEntity(
  @PrimaryKey val id: String,
  val categoryId: String,
  val currencyCode: String,
  val monthlyLimitMinorUnits: Long,
)

@Entity(tableName = "budget_plans")
data class BudgetPlanEntity(
  @PrimaryKey val currencyCode: String,
  val monthlyCapMinorUnits: Long,
  val committedRecurringMinorUnits: Long,
)

@Entity(tableName = "savings_goals", indices = [Index("archived")])
data class SavingsGoalEntity(
  @PrimaryKey val id: String,
  val name: String,
  val currencyCode: String,
  val targetMinorUnits: Long,
  val targetEpochDay: Long?,
  val archived: Boolean,
  val sortOrder: Int,
)

@Entity(tableName = "goal_contributions", indices = [Index("goalId")])
data class GoalContributionEntity(
  @PrimaryKey val id: String,
  val goalId: String,
  val amountMinorUnits: Long,
  val dateEpochDay: Long,
  val note: String?,
)
