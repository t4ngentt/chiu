package com.chiu.finance.domain.budget

import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.MoneyFormatter
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.SpendingCalculator
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.category.Category
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * Budget and goal arithmetic. Spending always comes from [SpendingCalculator], so P2P,
 * income, and transfers never consume a budget.
 */
object BudgetCalculator {

  const val ALERT_THRESHOLD = 0.8f

  fun month(
    month: YearMonth,
    currency: Currency,
    accounts: List<Account>,
    transactions: List<Transaction>,
    budgets: List<CategoryBudget>,
    plan: BudgetPlan,
    categories: List<Category>,
    upcomingDuesMinorUnits: Long = 0,
    upcomingBillsMinorUnits: Long = 0,
  ): MonthlyBudget {
    val accountIds = accounts.filter { it.currency == currency }.map { it.id }.toSet()
    val inMonth =
      transactions.filter { it.accountId in accountIds && YearMonth.from(it.date) == month }
    val categoriesById = categories.associateBy { it.id }
    val spendingByCategory =
      inMonth
        .filter(SpendingCalculator::isSpending)
        .groupBy { it.categoryId }
        .mapValues { (_, rows) -> rows.sumOf { it.amountMinorUnits } }
    val spending = SpendingCalculator.total(inMonth, currency)

    val categoryProgress =
      budgets
        .filter { it.currency == currency }
        .map { budget ->
          val spent = spendingByCategory[budget.categoryId] ?: 0L
          val fraction = (spent.toFloat() / budget.monthlyLimitMinorUnits).coerceAtLeast(0f)
          val isOver = spent > budget.monthlyLimitMinorUnits
          val alert =
            if (fraction >= ALERT_THRESHOLD) {
              BudgetAlert(
                kind = BudgetAlertKind.CATEGORY,
                label = categoriesById[budget.categoryId]?.name ?: "Uncategorized",
                fraction = fraction,
                isOver = isOver,
              )
            } else {
              null
            }
          CategoryBudgetProgress(
            budget = budget,
            categoryName = categoriesById[budget.categoryId]?.name ?: "Uncategorized",
            spentMinorUnits = spent,
            remainingMinorUnits = budget.monthlyLimitMinorUnits - spent,
            fraction = fraction,
            isOver = isOver,
            alert = alert,
          )
        }
        .sortedBy { it.categoryName }

    val overallFraction =
      if (plan.monthlyCapMinorUnits == 0L) 0f
      else (spending.toFloat() / plan.monthlyCapMinorUnits).coerceAtLeast(0f)
    val isOver = plan.monthlyCapMinorUnits > 0 && spending > plan.monthlyCapMinorUnits
    val overallAlert =
      if (plan.monthlyCapMinorUnits > 0 && overallFraction >= ALERT_THRESHOLD) {
        BudgetAlert(
          kind = BudgetAlertKind.OVERALL,
          label = "Overall budget",
          fraction = overallFraction,
          isOver = isOver,
        )
      } else {
        null
      }

    return MonthlyBudget(
      currency = currency,
      spendingMinorUnits = spending,
      capMinorUnits = plan.monthlyCapMinorUnits,
      committedRecurringMinorUnits = plan.committedRecurringMinorUnits,
      safeToSpendMinorUnits =
        plan.monthlyCapMinorUnits - spending - plan.committedRecurringMinorUnits -
          upcomingDuesMinorUnits - upcomingBillsMinorUnits,
      overallFraction = overallFraction,
      isOver = isOver,
      alerts = listOfNotNull(overallAlert) + categoryProgress.mapNotNull { it.alert },
      categories = categoryProgress,
      upcomingDuesMinorUnits = upcomingDuesMinorUnits,
      upcomingBillsMinorUnits = upcomingBillsMinorUnits,
    )
  }

  fun goalProgress(
    goal: SavingsGoal,
    contributions: List<GoalContribution>,
    today: LocalDate,
  ): GoalProgress {
    val contributed = contributions.filter { it.goalId == goal.id }.sumOf { it.amountMinorUnits }
    val fraction = (contributed.toFloat() / goal.targetMinorUnits).coerceIn(0f, 1f)
    return GoalProgress(
      goal = goal,
      contributedMinorUnits = contributed,
      remainingMinorUnits = (goal.targetMinorUnits - contributed).coerceAtLeast(0),
      fraction = fraction,
      isComplete = contributed >= goal.targetMinorUnits,
      daysLeft = goal.targetDate?.let { ChronoUnit.DAYS.between(today, it) },
    )
  }

  fun summary(budget: MonthlyBudget): String =
    "Spent ${MoneyFormatter.format(budget.spendingMinorUnits, budget.currency)} of " +
      "${MoneyFormatter.format(budget.capMinorUnits, budget.currency)}; " +
      "${MoneyFormatter.format(budget.safeToSpendMinorUnits, budget.currency)} safe to spend."
}
