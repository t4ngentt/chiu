package com.chiu.finance.data.budget

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.budget.BudgetPlan
import com.chiu.finance.domain.budget.CategoryBudget
import com.chiu.finance.domain.budget.GoalContribution
import com.chiu.finance.domain.budget.SavingsGoal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetEntityMapperTest {

  @Test
  fun budgets_and_plans_round_trip() {
    val budget = CategoryBudget("b", "food", Currencies.INR, 10_000)
    val plan = BudgetPlan(Currencies.INR, 1_00_000, 20_000)

    assertEquals(budget, budget.toEntity().toDomain())
    assertEquals(plan, plan.toEntity().toDomain())
  }

  @Test
  fun goals_and_contributions_round_trip() {
    val goal =
      SavingsGoal(
        "g",
        "Emergency",
        Currencies.INR,
        1_00_000,
        LocalDate.of(2027, 6, 1),
        sortOrder = 2,
      )
    val contribution =
      GoalContribution("c", "g", 5_000, LocalDate.of(2026, 12, 9), "Bonus")

    assertEquals(goal, goal.toEntity().toDomain())
    assertEquals(contribution, contribution.toEntity().toDomain())
  }
}
