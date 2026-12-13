package com.chiu.finance.domain.budget

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Categories
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetCalculatorTest {

  private val december = YearMonth.of(2026, 12)
  private val bank = account("bank", "Bank", Currencies.INR)
  private val usd = account("usd", "US", Currencies.USD)
  private val foodBudget = budget("food", "food", 10_000)
  private val rentBudget = budget("rent", "rent", 50_000)
  private val healthBudget = budget("health", "health", 10_000)
  private val plan = BudgetPlan(Currencies.INR, monthlyCapMinorUnits = 1_00_000, committedRecurringMinorUnits = 20_000)

  @Test
  fun budget_progress_equals_spend_over_limit() {
    val month = month(listOf(tx("food", 8_000, "food")))

    val food = month.categories.first { it.budget.categoryId == "food" }

    assertEquals(0.8f, food.fraction, 0.0001f)
    assertEquals(2_000L, food.remainingMinorUnits)
    assertFalse(food.isOver)
  }

  @Test
  fun over_budget_state_is_set_when_spend_exceeds_the_cap() {
    val month = month(listOf(tx("rent", 60_000, "rent")))

    val rent = month.categories.first { it.budget.categoryId == "rent" }

    assertTrue(rent.isOver)
    assertEquals(-10_000L, rent.remainingMinorUnits)
  }

  @Test
  fun safe_to_spend_subtracts_committed_recurring_amounts() {
    val month = month(listOf(tx("food", 8_000, "food"), tx("rent", 60_000, "rent")))

    assertEquals(68_000L, month.spendingMinorUnits)
    assertEquals(1_00_000L, month.capMinorUnits)
    assertEquals(20_000L, month.committedRecurringMinorUnits)
    assertEquals(12_000L, month.safeToSpendMinorUnits)
  }

  @Test
  fun budget_alert_fires_at_its_threshold() {
    val month = month(listOf(tx("food", 8_000, "food")))

    val food = month.categories.first { it.budget.categoryId == "food" }

    assertNotNull(food.alert)
    assertEquals(BudgetAlertKind.CATEGORY, food.alert?.kind)
  }

  @Test
  fun budget_with_no_spend_shows_zero_progress() {
    val month = month(emptyList())

    val health = month.categories.first { it.budget.categoryId == "health" }

    assertEquals(0f, health.fraction)
    assertEquals(0L, health.spentMinorUnits)
    assertNull(health.alert)
    assertFalse(health.isOver)
  }

  @Test
  fun spending_in_another_currency_is_ignored() {
    val month = month(listOf(tx("usd-food", 9_999, "food", accountId = "usd")))

    assertEquals(0L, month.spendingMinorUnits)
  }

  @Test
  fun p2p_is_excluded_from_budget_progress() {
    val month = month(listOf(tx("p2p", 9_000, "food", spendClass = SpendClass.P2P)))

    assertEquals(0L, month.spendingMinorUnits)
    assertEquals(0f, month.categories.first { it.budget.categoryId == "food" }.fraction)
  }

  @Test
  fun an_overall_budget_can_alert_and_go_over() {
    val tightPlan = plan.copy(monthlyCapMinorUnits = 50_000)
    val month =
      BudgetCalculator.month(
        december,
        Currencies.INR,
        listOf(bank, usd),
        listOf(tx("food", 8_000, "food"), tx("rent", 60_000, "rent")),
        listOf(foodBudget, rentBudget, healthBudget),
        tightPlan,
        Categories.all,
      )

    assertTrue(month.isOver)
    assertEquals(
      BudgetAlertKind.OVERALL,
      month.alerts.first { it.kind == BudgetAlertKind.OVERALL }.kind,
    )
  }

  @Test
  fun goal_progress_sums_contributions() {
    val goal = goal(target = 20_000)
    val contributions =
      listOf(
        contribution("a", 5_000),
        contribution("b", 10_000),
        contribution("other", 9_999, goalId = "other"),
      )

    val progress = BudgetCalculator.goalProgress(goal, contributions, LocalDate.of(2026, 12, 9))

    assertEquals(15_000L, progress.contributedMinorUnits)
    assertEquals(5_000L, progress.remainingMinorUnits)
    assertEquals(0.75f, progress.fraction, 0.0001f)
    assertFalse(progress.isComplete)
  }

  @Test
  fun goal_is_complete_at_its_target() {
    val goal = goal(target = 20_000)
    val contributions = listOf(contribution("a", 20_000))

    val progress = BudgetCalculator.goalProgress(goal, contributions, LocalDate.of(2026, 12, 9))

    assertTrue(progress.isComplete)
    assertEquals(1f, progress.fraction)
    assertEquals(0L, progress.remainingMinorUnits)
  }

  @Test
  fun safe_to_spend_subtracts_the_loan_reserve() {
    val month = month(emptyList(), upcomingDues = 25_000)

    assertEquals(25_000L, month.upcomingDuesMinorUnits)
    assertEquals(55_000L, month.safeToSpendMinorUnits)
  }

  @Test
  fun safe_to_spend_subtracts_upcoming_recurring_bills() {
    val month = month(emptyList(), upcomingBills = 15_000)

    assertEquals(15_000L, month.upcomingBillsMinorUnits)
    assertEquals(65_000L, month.safeToSpendMinorUnits)
  }

  private fun month(
    transactions: List<Transaction>,
    upcomingDues: Long = 0,
    upcomingBills: Long = 0,
  ) =
    BudgetCalculator.month(
      december,
      Currencies.INR,
      listOf(bank, usd),
      transactions,
      listOf(foodBudget, rentBudget, healthBudget),
      plan,
      Categories.all,
      upcomingDuesMinorUnits = upcomingDues,
      upcomingBillsMinorUnits = upcomingBills,
    )

  private fun account(id: String, name: String, currency: com.chiu.finance.core.money.Currency) =
    Account(
      id = id,
      name = name,
      type = AccountType.BANK,
      currency = currency,
      openingBalanceMinorUnits = 0,
    )

  private fun budget(id: String, categoryId: String, limit: Long) =
    CategoryBudget(id, categoryId, Currencies.INR, limit)

  private fun tx(
    id: String,
    amount: Long,
    categoryId: String,
    accountId: String = "bank",
    spendClass: SpendClass = SpendClass.SPEND,
  ) =
    Transaction(
      id = id,
      accountId = accountId,
      categoryId = categoryId,
      amountMinorUnits = amount,
      type = TransactionType.EXPENSE,
      date = LocalDate.of(2026, 12, 5),
      spendClass = spendClass,
    )

  private fun goal(target: Long) =
    SavingsGoal("goal", "Emergency fund", Currencies.INR, target, LocalDate.of(2027, 6, 1))

  private fun contribution(id: String, amount: Long, goalId: String = "goal") =
    GoalContribution(id, goalId, amount, LocalDate.of(2026, 12, 5))
}
