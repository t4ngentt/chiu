package com.chiu.finance.ui.budgets

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.budget.BudgetPlan
import com.chiu.finance.domain.budget.CategoryBudget
import com.chiu.finance.domain.budget.SavingsGoal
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
import com.chiu.finance.ui.theme.ChiuTheme
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertTrue
import kotlinx.coroutines.Dispatchers
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BudgetsScreenTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun budgets_screen_renders_safe_to_spend_categories_and_goals() {
    val accounts = FakeAccountRepository()
    accounts.accounts.value =
      listOf(
        Account(
          id = "bank",
          name = "Bank",
          type = AccountType.BANK,
          currency = Currencies.INR,
          openingBalanceMinorUnits = 0,
        )
      )
    val transactions = FakeTransactionRepository()
    transactions.transactions.value =
      listOf(
        Transaction(
          id = "food",
          accountId = "bank",
          categoryId = "food",
          amountMinorUnits = 8_000,
          type = TransactionType.EXPENSE,
          date = LocalDate.of(2026, 12, 3),
        )
      )
    val budgets = FakeBudgetRepository()
    budgets.budgets.value = listOf(CategoryBudget("b", "food", Currencies.INR, 10_000))
    budgets.plans.value = listOf(BudgetPlan(Currencies.INR, 1_00_000, 20_000))
    val goals = FakeGoalRepository()
    goals.goals.value =
      listOf(SavingsGoal("g", "Emergency fund", Currencies.INR, 1_00_000))
    val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
    val viewModel =
      BudgetsViewModel(
        accounts,
        transactions,
        FakeCategoryRepository(),
        budgets,
        goals,
        com.chiu.finance.testing.FakeRecurringBillRepository(),
        FakePreferencesRepository(UserPreferences(defaultCurrency = Currencies.INR)),
        clock,
        Dispatchers.Unconfined,
      )

    compose.setContent { ChiuTheme { BudgetsScreen(viewModel) } }
    compose.waitUntil(timeoutMillis = 5_000) {
      compose.onAllNodesWithText("Safe to spend").fetchSemanticsNodes().isNotEmpty()
    }

    compose.onNodeWithText("Safe to spend").assertExists()
    compose.onNodeWithContentDescription("Show amounts").assertExists()
    compose.onNodeWithTag("budgets-list").performScrollToNode(hasText("Food"))
    compose.onNodeWithText("Food").assertExists()
    compose.onNodeWithTag("budgets-list").performScrollToNode(hasText("Emergency fund"))
    compose.onNodeWithText("Emergency fund").assertExists()
  }

  @Test
  fun budgets_screen_shows_a_setup_state_when_the_cap_is_unset() {
    val accounts = FakeAccountRepository()
    accounts.accounts.value = listOf(bank())
    val transactions = FakeTransactionRepository()
    transactions.transactions.value =
      listOf(
        Transaction(
          id = "food",
          accountId = "bank",
          categoryId = "food",
          amountMinorUnits = 8_000,
          type = TransactionType.EXPENSE,
          date = LocalDate.of(2026, 12, 3),
        )
      )
    val budgets = FakeBudgetRepository()
    val goals = FakeGoalRepository()
    val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
    val viewModel =
      BudgetsViewModel(
        accounts,
        transactions,
        FakeCategoryRepository(),
        budgets,
        goals,
        FakeRecurringBillRepository(),
        FakePreferencesRepository(UserPreferences(defaultCurrency = Currencies.INR)),
        clock,
        Dispatchers.Unconfined,
      )

    compose.setContent { ChiuTheme { BudgetsScreen(viewModel) } }
    compose.waitUntil(5_000) {
      compose
        .onAllNodesWithText("Set a monthly cap to see what's safe to spend")
        .fetchSemanticsNodes()
        .isNotEmpty()
    }

    compose.onNodeWithText("Set a monthly cap to see what's safe to spend").assertExists()
    assertTrue(
      "An unset cap must not show a red negative safe-to-spend amount",
      compose.onAllNodesWithText("-₹", substring = true).fetchSemanticsNodes().isEmpty(),
    )
  }

  @Test
  @Config(sdk = [35], qualifiers = "w411dp-h2000dp")
  fun budgets_screen_reconciles_the_plan_breakdown_without_duplicate_cards() {
    val bank = bank()
    val accounts = FakeAccountRepository()
    accounts.accounts.value = listOf(bank)
    val transactions = FakeTransactionRepository()
    transactions.transactions.value =
      listOf(
        Transaction(
          id = "food",
          accountId = "bank",
          categoryId = "food",
          amountMinorUnits = 8_000,
          type = TransactionType.EXPENSE,
          date = LocalDate.of(2026, 12, 3),
        )
      )
    val budgets = FakeBudgetRepository()
    budgets.budgets.value = listOf(CategoryBudget("b", "food", Currencies.INR, 10_000))
    budgets.plans.value = listOf(BudgetPlan(Currencies.INR, 1_00_000, 20_000))
    val recurring = FakeRecurringBillRepository()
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
    val goals = FakeGoalRepository()
    val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
    val viewModel =
      BudgetsViewModel(
        accounts,
        transactions,
        FakeCategoryRepository(),
        budgets,
        goals,
        recurring,
        FakePreferencesRepository(UserPreferences(defaultCurrency = Currencies.INR)),
        clock,
        Dispatchers.Unconfined,
      )

    compose.setContent { ChiuTheme { BudgetsScreen(viewModel) } }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Safe to spend").fetchSemanticsNodes().isNotEmpty()
    }

    compose.onNodeWithText("Other commitments").assertExists()
    compose.onNodeWithText("Bills this month").assertExists()
    assertTrue(
      "Budget alerts card should be removed",
      compose.onAllNodesWithText("Budget alerts").fetchSemanticsNodes().isEmpty(),
    )
    assertTrue(
      "Separate Monthly plan card should be removed",
      compose.onAllNodesWithText("Monthly plan").fetchSemanticsNodes().isEmpty(),
    )
  }

  @Test
  @Config(sdk = [35], qualifiers = "w411dp-h2000dp")
  fun over_budget_status_names_the_percentage_above_100() {
    val accounts = FakeAccountRepository()
    accounts.accounts.value = listOf(bank())
    val transactions = FakeTransactionRepository()
    transactions.transactions.value =
      listOf(
        Transaction(
          id = "food",
          accountId = "bank",
          categoryId = "food",
          amountMinorUnits = 13_000,
          type = TransactionType.EXPENSE,
          date = LocalDate.of(2026, 12, 3),
        )
      )
    val budgets = FakeBudgetRepository()
    budgets.budgets.value = listOf(CategoryBudget("b", "food", Currencies.INR, 10_000))
    budgets.plans.value = listOf(BudgetPlan(Currencies.INR, 1_00_000, 0))
    val viewModel =
      BudgetsViewModel(
        accounts,
        transactions,
        FakeCategoryRepository(),
        budgets,
        FakeGoalRepository(),
        FakeRecurringBillRepository(),
        FakePreferencesRepository(UserPreferences(defaultCurrency = Currencies.INR)),
        Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC),
        Dispatchers.Unconfined,
      )

    compose.setContent {
      ChiuTheme {
        CompositionLocalProvider(LocalPrivacy provides false) { BudgetsScreen(viewModel) }
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("130% · Over budget").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("130% · Over budget").assertExists()
  }

  @Test
  fun budgets_empty_state_offers_add_account_action() {
    val accounts = FakeAccountRepository()
    val viewModel =
      BudgetsViewModel(
        accounts,
        FakeTransactionRepository(),
        FakeCategoryRepository(),
        FakeBudgetRepository(),
        FakeGoalRepository(),
        FakeRecurringBillRepository(),
        FakePreferencesRepository(UserPreferences(defaultCurrency = Currencies.INR)),
        Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC),
        Dispatchers.Unconfined,
      )
    var added = false

    compose.setContent {
      ChiuTheme { BudgetsScreen(viewModel, onAddAccount = { added = true }) }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("No accounts yet").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Add account").performClick()
    assertTrue(added)
  }

  private val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)

  private fun bank() =
    Account(
      id = "bank",
      name = "Bank",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 0,
    )
}
