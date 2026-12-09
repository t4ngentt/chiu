package com.chiu.finance.domain.budget

import kotlinx.coroutines.flow.Flow

interface BudgetRepository {

  fun observeCategoryBudgets(): Flow<List<CategoryBudget>>

  fun observePlans(): Flow<List<BudgetPlan>>

  suspend fun saveCategoryBudget(budget: CategoryBudget)

  suspend fun deleteCategoryBudget(id: String)

  suspend fun savePlan(plan: BudgetPlan)
}

interface GoalRepository {

  fun observeGoals(): Flow<List<SavingsGoal>>

  fun observeContributions(): Flow<List<GoalContribution>>

  suspend fun saveGoal(goal: SavingsGoal)

  suspend fun archiveGoal(id: String)

  suspend fun saveContribution(contribution: GoalContribution)
}
