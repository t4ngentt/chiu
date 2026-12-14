package com.chiu.finance.ui.budgets

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.budget.BudgetPlan
import com.chiu.finance.domain.budget.CategoryBudget
import com.chiu.finance.domain.budget.SavingsGoal
import com.chiu.finance.domain.preferences.UserPreferences
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeBudgetRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakeGoalRepository
import com.chiu.finance.testing.FakePreferencesRepository
import com.chiu.finance.testing.FakeTransactionRepository
import com.chiu.finance.ui.theme.ChiuTheme
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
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
    compose.onNodeWithTag("budgets-list").performScrollToNode(hasText("Food"))
    compose.onNodeWithText("Food").assertExists()
    compose.onNodeWithTag("budgets-list").performScrollToNode(hasText("Emergency fund"))
    compose.onNodeWithText("Emergency fund").assertExists()
  }
}
