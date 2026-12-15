package com.chiu.finance.ui.budgets

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.budget.BudgetPlan
import com.chiu.finance.domain.budget.CategoryBudget
import com.chiu.finance.domain.budget.GoalContribution
import com.chiu.finance.domain.budget.SavingsGoal
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.domain.preferences.UserPreferences
import com.chiu.finance.domain.recurring.RecurringBill
import com.chiu.finance.domain.recurring.RecurringCadence
import com.chiu.finance.domain.recurring.RecurringOccurrence
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeBudgetRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakeGoalRepository
import com.chiu.finance.testing.FakePreferencesRepository
import com.chiu.finance.testing.FakeRecurringBillRepository
import com.chiu.finance.testing.FakeTransactionRepository
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetsViewModelTest {

  private val dispatcher = StandardTestDispatcher()
  private val accounts = FakeAccountRepository()
  private val transactions = FakeTransactionRepository()
  private val categories = FakeCategoryRepository()
  private val budgets = FakeBudgetRepository()
  private val goals = FakeGoalRepository()
  private val preferences = FakePreferencesRepository(UserPreferences(defaultCurrency = Currencies.INR))
  private val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
  private lateinit var viewModel: BudgetsViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    accounts.accounts.value = listOf(bank(), usd())
    transactions.transactions.value =
      listOf(
        tx("food", 8_000, "food", LocalDate.of(2026, 12, 3)),
        tx("nov-food", 5_000, "food", LocalDate.of(2026, 11, 3)),
        tx("usd-food", 2_000, "food", LocalDate.of(2026, 12, 4), accountId = "usd"),
      )
    budgets.budgets.value =
      listOf(CategoryBudget("budget-food", "food", Currencies.INR, 10_000))
    budgets.plans.value =
      listOf(BudgetPlan(Currencies.INR, monthlyCapMinorUnits = 1_00_000, committedRecurringMinorUnits = 20_000))
    goals.goals.value = listOf(goal(target = 10_000))
    viewModel = BudgetsViewModel(accounts, transactions, categories, budgets, goals, com.chiu.finance.testing.FakeRecurringBillRepository(), preferences, clock, dispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun defaults_to_the_current_month_and_default_currency() = runTest(dispatcher) {
    advanceUntilIdle()
    val content = content()

    assertEquals(YearMonth.of(2026, 12), content.month)
    assertEquals(Currencies.INR, content.currency)
    assertEquals(8_000L, content.monthly.spendingMinorUnits)
    assertEquals(72_000L, content.monthly.safeToSpendMinorUnits)
    assertEquals(0.8f, content.monthly.categories.single().fraction, 0.0001f)
  }

  @Test
  fun adding_a_category_budget_saves_and_updates_progress() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.startCategoryBudget(categoryId = "rent")
    viewModel.onCategoryChange("rent")
    viewModel.onLimitChange("500")
    viewModel.saveSheet()
    advanceUntilIdle()

    assertEquals("rent", budgets.savedBudgets.single().categoryId)
    assertEquals(50_000L, budgets.savedBudgets.single().monthlyLimitMinorUnits)
    assertNull(viewModel.sheet.value)
  }

  @Test
  fun saving_the_plan_updates_safe_to_spend() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.startPlan()
    viewModel.onCapChange("1000")
    viewModel.onCommittedChange("300")
    viewModel.saveSheet()
    advanceUntilIdle()

    val plan = budgets.savedPlans.single()
    assertEquals(1_00_000L, plan.monthlyCapMinorUnits)
    assertEquals(30_000L, plan.committedRecurringMinorUnits)
    assertEquals(62_000L, content().monthly.safeToSpendMinorUnits)
  }

  @Test
  fun adding_a_contribution_updates_goal_progress() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.startContribution(goal(target = 10_000))
    viewModel.onContributionAmountChange("50")
    viewModel.saveSheet()
    advanceUntilIdle()

    assertEquals(5_000L, goals.savedContributions.single().amountMinorUnits)
    assertEquals(5_000L, content().goals.single().contributedMinorUnits)
  }

  @Test
  fun a_goal_is_complete_at_its_target() = runTest(dispatcher) {
    advanceUntilIdle()
    goals.contributions.value =
      listOf(GoalContribution("c1", "goal", 10_000, LocalDate.of(2026, 12, 1)))
    advanceUntilIdle()

    assertTrue(content().goals.single().isComplete)
  }

  @Test
  fun a_category_budget_needs_a_real_category() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.startCategoryBudget(categoryId = null)
    viewModel.onLimitChange("100")

    viewModel.saveSheet()

    val sheet = viewModel.sheet.value as BudgetSheetState.CategoryBudgetForm
    assertEquals(BudgetFormError.CategoryRequired, sheet.error)
    assertTrue(budgets.savedBudgets.isEmpty())
  }

  @Test
  fun an_invalid_limit_is_rejected() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.startCategoryBudget(categoryId = "food")
    viewModel.onLimitChange("0")

    viewModel.saveSheet()

    assertEquals(BudgetFormError.InvalidAmount, (viewModel.sheet.value as BudgetSheetState.CategoryBudgetForm).error)
    assertTrue(budgets.savedBudgets.isEmpty())
  }

  @Test
  fun previous_month_changes_the_period() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.previousMonth()
    advanceUntilIdle()

    assertEquals(YearMonth.of(2026, 11), content().month)
    assertEquals(5_000L, content().monthly.spendingMinorUnits)
  }

  @Test
  fun selecting_a_currency_switches_the_budget() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.selectCurrency(Currencies.USD.code)
    advanceUntilIdle()

    assertEquals(Currencies.USD, content().currency)
    assertEquals(2_000L, content().monthly.spendingMinorUnits)
  }

  @Test
  fun archiving_a_goal_removes_it_from_the_list() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.startGoal(goal(target = 10_000))
    viewModel.archiveGoal()
    advanceUntilIdle()

    assertEquals(listOf("goal"), goals.archived)
    assertTrue(content().goals.isEmpty())
  }

  private suspend fun content(): BudgetsUiState.Content =
    viewModel.uiState.first { it is BudgetsUiState.Content } as BudgetsUiState.Content

  @Test
  fun loan_emi_reserves_safe_to_spend() = runTest(dispatcher) {
    accounts.accounts.value = listOf(bank(), loan())
    viewModel = BudgetsViewModel(accounts, transactions, categories, budgets, goals, com.chiu.finance.testing.FakeRecurringBillRepository(), preferences, clock, dispatcher)

    advanceUntilIdle()
    val state = content()
    assertEquals(25_000L, state.monthly.upcomingDuesMinorUnits)
    assertEquals(47_000L, state.monthly.safeToSpendMinorUnits)
  }

  @Test
  fun upcoming_bills_are_exposed_and_subtracted_once_from_safe_to_spend() = runTest(dispatcher) {
    val recurring = FakeRecurringBillRepository()
    val bank = bank()
    val bill =
      RecurringBill(
        id = "rent",
        name = "Rent",
        accountId = bank.id,
        amountMinorUnits = 15_000,
        type = TransactionType.EXPENSE,
        cadence = RecurringCadence.MONTHLY,
        dayOfMonth = 15,
        startDate = LocalDate.of(2026, 12, 1),
      )
    recurring.bills.value = listOf(bill)
    recurring.occurrences.value =
      listOf(
        RecurringOccurrence(
          id = "rent-dec",
          billId = bill.id,
          dueDate = LocalDate.of(2026, 12, 15),
          amountMinorUnits = 15_000,
        )
      )
    viewModel =
      BudgetsViewModel(
        accounts,
        transactions,
        categories,
        budgets,
        goals,
        recurring,
        preferences,
        clock,
        dispatcher,
      )
    advanceUntilIdle()

    val monthly = content().monthly
    assertEquals(15_000L, monthly.upcomingBillsMinorUnits)
    assertEquals(20_000L, monthly.committedRecurringMinorUnits)
    assertEquals(57_000L, monthly.safeToSpendMinorUnits)
  }

  @Test
  fun card_purchases_are_not_reserved_again() = runTest(dispatcher) {
    accounts.accounts.value = listOf(bank(), card())
    transactions.transactions.value =
      listOf(tx("card-spend", 10_000, "food", LocalDate.of(2026, 12, 3), accountId = "card"))
    viewModel = BudgetsViewModel(accounts, transactions, categories, budgets, goals, com.chiu.finance.testing.FakeRecurringBillRepository(), preferences, clock, dispatcher)

    advanceUntilIdle()
    val state = content()
    assertEquals(0L, state.monthly.upcomingDuesMinorUnits)
    assertEquals(10_000L, state.monthly.spendingMinorUnits)
  }

  private fun bank() =
    Account(
      id = "bank",
      name = "Bank",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 0,
    )

  private fun usd() =
    Account(
      id = "usd",
      name = "US",
      type = AccountType.BANK,
      currency = Currencies.USD,
      openingBalanceMinorUnits = 0,
    )

  private fun loan() =
    Account(
      id = "loan",
      name = "Car loan",
      type = AccountType.LOAN,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 10_00_000,
      emiAmountMinorUnits = 25_000,
      tenureMonths = 60,
      emiDayOfMonth = 15,
    )

  private fun card() =
    Account(
      id = "card",
      name = "Card",
      type = AccountType.CREDIT_CARD,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 0,
      statementDayOfMonth = 5,
      paymentDueDayOfMonth = 20,
      minimumDuePercent = 5,
    )

  private fun tx(
    id: String,
    amount: Long,
    categoryId: String,
    date: LocalDate,
    accountId: String = "bank",
  ) =
    Transaction(
      id = id,
      accountId = accountId,
      categoryId = categoryId,
      amountMinorUnits = amount,
      type = TransactionType.EXPENSE,
      date = date,
    )

  private fun goal(target: Long) =
    SavingsGoal("goal", "Emergency fund", Currencies.INR, target, LocalDate.of(2027, 6, 1))
}
