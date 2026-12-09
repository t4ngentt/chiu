package com.chiu.finance.data.budget

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

  @Query("SELECT * FROM category_budgets ORDER BY currencyCode ASC, categoryId ASC")
  fun observeBudgets(): Flow<List<CategoryBudgetEntity>>

  @Query("SELECT * FROM budget_plans ORDER BY currencyCode ASC")
  fun observePlans(): Flow<List<BudgetPlanEntity>>

  @Upsert suspend fun upsertBudget(entity: CategoryBudgetEntity)

  @Upsert suspend fun upsertPlan(entity: BudgetPlanEntity)

  @Query("DELETE FROM category_budgets WHERE id = :id")
  suspend fun deleteBudget(id: String)
}
