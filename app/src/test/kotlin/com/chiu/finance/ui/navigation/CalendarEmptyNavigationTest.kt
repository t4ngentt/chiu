package com.chiu.finance.ui.navigation

import com.chiu.finance.testing.FakeAttachmentRepository

import androidx.lifecycle.SavedStateHandle
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chiu.finance.MainNavigation
import com.chiu.finance.domain.account.RecordTransfer
import com.chiu.finance.testing.FakeLocalDataRepository
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeBudgetRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakeGoalRepository
import com.chiu.finance.testing.FakePreferencesRepository
import com.chiu.finance.testing.FakeRecurringBillRepository
import com.chiu.finance.testing.FakeTagRepository
import com.chiu.finance.testing.FakeSavedTransactionRepository
import com.chiu.finance.testing.FakeTransactionRepository
import com.chiu.finance.ui.accounts.AccountsViewModel
import com.chiu.finance.ui.budgets.BudgetsViewModel
import com.chiu.finance.ui.bills.BillsViewModel
import com.chiu.finance.ui.calendar.CalendarViewModel
import com.chiu.finance.ui.categories.CategoryViewModel
import com.chiu.finance.ui.dashboard.DashboardViewModel
import com.chiu.finance.ui.ledger.LedgerViewModel
import com.chiu.finance.ui.settings.SettingsViewModel
import com.chiu.finance.ui.tags.TagViewModel
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.transactions.AddTransactionViewModel
import com.chiu.finance.ui.transactions.TransactionsViewModel
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h640dp")
class CalendarEmptyNavigationTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun add_account_from_empty_calendar_returns_to_calendar() {
    val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
    val accounts = FakeAccountRepository()
    val transactions = FakeTransactionRepository()
    val categories = FakeCategoryRepository()
    val tags = FakeTagRepository()
    val preferences = FakePreferencesRepository()
    val accountsViewModel = AccountsViewModel(accounts, transactions, preferences, Dispatchers.Unconfined)
    val addTransactionViewModel =
      AddTransactionViewModel(
        accounts,
        transactions,
        categories,
        tags,
        RecordTransfer(transactions, clock),
        clock,
        FakeSavedTransactionRepository(),
        FakeAttachmentRepository(),
        SavedStateHandle(),
      )
    val transactionsViewModel = TransactionsViewModel(accounts, transactions, categories, tags, clock, Dispatchers.Unconfined, SavedStateHandle())
    val ledgerViewModel = LedgerViewModel(accounts, transactions, categories, tags, Dispatchers.Unconfined)
    val categoryViewModel = CategoryViewModel(categories)
    val dashboardViewModel = DashboardViewModel(accounts, transactions, categories, clock, Dispatchers.Unconfined)
    val comparisonViewModel =
      com.chiu.finance.ui.compare.ComparisonViewModel(
        accounts,
        transactions,
        categories,
        tags,
        clock,
        Dispatchers.Unconfined,
      )
    val budgetsViewModel =
      BudgetsViewModel(
        accounts,
        transactions,
        categories,
        FakeBudgetRepository(),
        FakeGoalRepository(),
        com.chiu.finance.testing.FakeRecurringBillRepository(),
        preferences,
        clock,
        Dispatchers.Unconfined,
      )
    val calendarViewModel =
      CalendarViewModel(accounts, transactions, categories, tags, preferences, FakeRecurringBillRepository(), clock, Dispatchers.Unconfined)
    val settingsViewModel = SettingsViewModel(preferences, FakeLocalDataRepository(), com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())
    val billsViewModel =
      BillsViewModel(
        accounts,
        categories,
        com.chiu.finance.testing.FakeRecurringBillRepository(),
        clock,
        Dispatchers.Unconfined,
      )
    val tagViewModel = TagViewModel(tags)

    compose.setContent {
      ChiuTheme {
        MainNavigation(
          accountsViewModel = accountsViewModel,
          addTransactionViewModel = addTransactionViewModel,
          transactionsViewModel = transactionsViewModel,
          ledgerViewModel = ledgerViewModel,
          categoryViewModel = categoryViewModel,
          dashboardViewModel = dashboardViewModel,
          comparisonViewModel = comparisonViewModel,
          budgetsViewModel = budgetsViewModel,
          calendarViewModel = calendarViewModel,
          settingsViewModel = settingsViewModel,
          tagViewModel = tagViewModel,
          billsViewModel = billsViewModel,
        )
      }
    }

    compose.waitUntil(5_000) {
      compose.onAllNodesWithContentDescription("Calendar").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithContentDescription("Calendar").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("No accounts in INR").fetchSemanticsNodes().isNotEmpty()
    }

    compose.onNodeWithText("Add account").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("No accounts yet").fetchSemanticsNodes().isNotEmpty()
    }

    compose.onNodeWithContentDescription("Back").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("No accounts in INR").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("No accounts in INR").assertIsDisplayed()
  }
}
