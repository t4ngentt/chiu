package com.chiu.finance.testing

import com.chiu.finance.domain.budget.BudgetPlan
import com.chiu.finance.domain.budget.BudgetRepository
import com.chiu.finance.domain.budget.CategoryBudget
import com.chiu.finance.domain.budget.GoalContribution
import com.chiu.finance.domain.budget.GoalRepository
import com.chiu.finance.domain.budget.SavingsGoal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeBudgetRepository : BudgetRepository {

  val budgets = MutableStateFlow<List<CategoryBudget>>(emptyList())
  val plans = MutableStateFlow<List<BudgetPlan>>(emptyList())
  val savedBudgets = mutableListOf<CategoryBudget>()
  val savedPlans = mutableListOf<BudgetPlan>()
  val deleted = mutableListOf<String>()

  override fun observeCategoryBudgets(): Flow<List<CategoryBudget>> = budgets

  override fun observePlans(): Flow<List<BudgetPlan>> = plans

  override suspend fun saveCategoryBudget(budget: CategoryBudget) {
    savedBudgets += budget
    budgets.value = budgets.value.filterNot { it.id == budget.id } + budget
  }

  override suspend fun deleteCategoryBudget(id: String) {
    deleted += id
    budgets.value = budgets.value.filterNot { it.id == id }
  }

  override suspend fun savePlan(plan: BudgetPlan) {
    savedPlans += plan
    plans.value = plans.value.filterNot { it.currency == plan.currency } + plan
  }
}

class FakeGoalRepository : GoalRepository {

  val goals = MutableStateFlow<List<SavingsGoal>>(emptyList())
  val contributions = MutableStateFlow<List<GoalContribution>>(emptyList())
  val savedGoals = mutableListOf<SavingsGoal>()
  val savedContributions = mutableListOf<GoalContribution>()
  val archived = mutableListOf<String>()

  override fun observeGoals(): Flow<List<SavingsGoal>> = goals

  override fun observeContributions(): Flow<List<GoalContribution>> = contributions

  override suspend fun saveGoal(goal: SavingsGoal) {
    savedGoals += goal
    goals.value = goals.value.filterNot { it.id == goal.id } + goal
  }

  override suspend fun archiveGoal(id: String) {
    archived += id
    goals.value = goals.value.map { if (it.id == id) it.copy(archived = true) else it }
  }

  override suspend fun saveContribution(contribution: GoalContribution) {
    savedContributions += contribution
    contributions.value = contributions.value.filterNot { it.id == contribution.id } + contribution
  }
}
