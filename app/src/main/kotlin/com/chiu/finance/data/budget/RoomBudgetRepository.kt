package com.chiu.finance.data.budget

import com.chiu.finance.domain.budget.BudgetPlan
import com.chiu.finance.domain.budget.BudgetRepository
import com.chiu.finance.domain.budget.CategoryBudget
import com.chiu.finance.domain.budget.GoalContribution
import com.chiu.finance.domain.budget.GoalRepository
import com.chiu.finance.domain.budget.SavingsGoal
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomBudgetRepository @Inject constructor(private val dao: BudgetDao) :
  BudgetRepository {

  override fun observeCategoryBudgets(): Flow<List<CategoryBudget>> =
    dao.observeBudgets().map { entities -> entities.map(CategoryBudgetEntity::toDomain) }

  override fun observePlans(): Flow<List<BudgetPlan>> =
    dao.observePlans().map { entities -> entities.map(BudgetPlanEntity::toDomain) }

  override suspend fun saveCategoryBudget(budget: CategoryBudget) {
    dao.upsertBudget(budget.toEntity())
  }

  override suspend fun deleteCategoryBudget(id: String) {
    dao.deleteBudget(id)
  }

  override suspend fun savePlan(plan: BudgetPlan) {
    dao.upsertPlan(plan.toEntity())
  }
}

@Singleton
class RoomGoalRepository @Inject constructor(private val dao: GoalDao) : GoalRepository {

  override fun observeGoals(): Flow<List<SavingsGoal>> =
    dao.observeGoals().map { entities -> entities.map(SavingsGoalEntity::toDomain) }

  override fun observeContributions(): Flow<List<GoalContribution>> =
    dao.observeContributions().map { entities -> entities.map(GoalContributionEntity::toDomain) }

  override suspend fun saveGoal(goal: SavingsGoal) {
    dao.upsertGoal(goal.toEntity())
  }

  override suspend fun archiveGoal(id: String) {
    dao.archiveGoal(id)
  }

  override suspend fun saveContribution(contribution: GoalContribution) {
    dao.upsertContribution(contribution.toEntity())
  }
}
