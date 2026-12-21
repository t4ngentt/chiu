package com.chiu.finance.ui.dashboard

import com.chiu.finance.testing.FakeAttachmentRepository

import androidx.lifecycle.SavedStateHandle
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.RecordTransfer
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.domain.recurring.RecurringBill
import com.chiu.finance.domain.recurring.RecurringCadence
import com.chiu.finance.domain.recurring.RecurringOccurrence
import com.chiu.finance.domain.recurring.RecurringOccurrenceStatus
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakeSavedTransactionRepository
import com.chiu.finance.testing.FakeTagRepository
import com.chiu.finance.testing.FakeTransactionRepository
import com.chiu.finance.ui.bills.BillOccurrenceUi
import com.chiu.finance.ui.bills.BillsUiState
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.transactions.AddTransactionViewModel
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h900dp")
class DashboardHierarchyTest {

  @get:Rule val compose = createComposeRule()

  private val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
  private val accounts = FakeAccountRepository()
  private val transactions = FakeTransactionRepository()
  private val categories = FakeCategoryRepository()
  private val tags = FakeTagRepository()
  private val saved = FakeSavedTransactionRepository()

  @Test
  fun home_leads_with_spent_hero_and_category_bars_in_first_viewport() {
    val bank = bank("bank", "Bank")
    accounts.accounts.value = listOf(bank)
    transactions.transactions.value =
      listOf(
        tx("salary", 1_00_000, TransactionType.INCOME, Categories.Salary.id, LocalDate.of(2026, 12, 1)),
        tx("food", 30_000, TransactionType.EXPENSE, Categories.Food.id, LocalDate.of(2026, 12, 2)),
      )
    val dashboard =
      DashboardViewModel(accounts, transactions, categories, clock, Dispatchers.Unconfined)

    setDashboard(dashboard)

    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Spent · Dec 2026").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Spent · Dec 2026").assertIsDisplayed()
    compose.onNodeWithText("Where it went").assertIsDisplayed()
    assertTrue(
      "Home should not label the hero Net cash flow",
      compose.onAllNodesWithText("Net cash flow", substring = true).fetchSemanticsNodes().isEmpty(),
    )
    compose.onNodeWithText("A clear view of Dec 2026.").assertIsDisplayed()
  }

  @Test
  fun home_hides_net_worth_for_a_single_account_without_liabilities() {
    accounts.accounts.value = listOf(bank("bank", "Bank"))
    val dashboard =
      DashboardViewModel(accounts, transactions, categories, clock, Dispatchers.Unconfined)

    setDashboard(dashboard)

    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Where it went").fetchSemanticsNodes().isNotEmpty()
    }
    compose
      .onNodeWithTag("dashboard-list")
      .performScrollToNode(hasText("View flow"))
    assertTrue(
      "Single bank account with no liabilities should not show a Net worth card",
      compose.onAllNodesWithText("Net worth", substring = false).fetchSemanticsNodes().isEmpty(),
    )
  }

  @Test
  fun home_merges_bills_into_coming_up_and_shows_caught_up_when_all_are_paid() {
    val bank = bank("bank", "Bank")
    accounts.accounts.value = listOf(bank)
    val bill =
      RecurringBill(
        id = "rent",
        name = "Rent",
        accountId = bank.id,
        amountMinorUnits = 1_20_000,
        type = TransactionType.EXPENSE,
        cadence = RecurringCadence.MONTHLY,
        dayOfMonth = 5,
        startDate = LocalDate.of(2026, 12, 1),
      )
    val paidOccurrence =
      RecurringOccurrence(
        id = "rent-paid",
        billId = bill.id,
        dueDate = LocalDate.of(2026, 12, 5),
        amountMinorUnits = bill.amountMinorUnits,
        status = RecurringOccurrenceStatus.PAID,
        paidTransactionId = "tx-paid",
      )
    val upcoming =
      BillsUiState.Content(
        bills = listOf(bill),
        occurrences = listOf(BillOccurrenceUi(paidOccurrence, bill, bank)),
        accounts = listOf(bank),
        categories = emptyList(),
      )
    val dashboard =
      DashboardViewModel(accounts, transactions, categories, clock, Dispatchers.Unconfined)

    setDashboard(dashboard, upcoming)

    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Spent · Dec 2026").fetchSemanticsNodes().isNotEmpty()
    }
    compose
      .onNodeWithTag("dashboard-list")
      .performScrollToNode(hasText("Coming up"))
    compose.onNodeWithText("Coming up").assertExists()
    compose.onNodeWithText("All caught up this month").assertExists()
    compose.onNodeWithTag("coming-up-all-bills").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun home_subtitle_follows_the_selected_period() {
    accounts.accounts.value = listOf(bank("bank", "Bank"))
    val dashboard =
      DashboardViewModel(accounts, transactions, categories, clock, Dispatchers.Unconfined)
    dashboard.selectRange(DashboardRange.YEAR)

    setDashboard(dashboard)

    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("A clear view of 2026.").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("A clear view of 2026.").assertIsDisplayed()
  }

  @Test
  fun home_offers_the_compare_entry() {
    accounts.accounts.value = listOf(bank("bank", "Bank"))
    val dashboard =
      DashboardViewModel(accounts, transactions, categories, clock, Dispatchers.Unconfined)
    var opened = 0

    setDashboard(dashboard, onOpenCompare = { opened++ })

    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Where it went").fetchSemanticsNodes().isNotEmpty()
    }
    compose
      .onNodeWithTag("dashboard-list")
      .performScrollToNode(hasText("Compare periods"))
    compose.onNodeWithText("Compare periods").performScrollTo().performClick()

    assertEquals(1, opened)
  }

  @Test
  fun home_shows_net_worth_when_there_is_a_liability() {
    val card =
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
    accounts.accounts.value = listOf(bank("bank", "Bank"), card)
    val dashboard =
      DashboardViewModel(accounts, transactions, categories, clock, Dispatchers.Unconfined)

    setDashboard(dashboard)

    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Where it went").fetchSemanticsNodes().isNotEmpty()
    }
    compose
      .onNodeWithTag("dashboard-list")
      .performScrollToNode(hasText("Net worth"))
    compose.onNodeWithText("Net worth").assertExists()
  }

  private fun setDashboard(
    dashboard: DashboardViewModel,
    billsState: BillsUiState = BillsUiState.Empty,
    onOpenCompare: () -> Unit = {},
  ) {
    val addTransaction =
      AddTransactionViewModel(
        accounts,
        transactions,
        categories,
        tags,
        RecordTransfer(transactions, clock),
        clock,
        saved,
        FakeAttachmentRepository(),
        SavedStateHandle(),
      )
    compose.setContent {
      ChiuTheme {
        DashboardScreen(
          viewModel = dashboard,
          addTransactionViewModel = addTransaction,
          onOpenAccounts = {},
          onAddAccount = {},
          onOpenLedger = {},
          onOpenFlow = {},
          onOpenNetWorth = {},
          onOpenCalendar = {},
          onOpenSettings = {},
          onOpenCompare = onOpenCompare,
          billsState = billsState,
        )
      }
    }
  }

  private fun bank(id: String, name: String) =
    Account(
      id = id,
      name = name,
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 1_00_000,
    )

  private fun tx(
    id: String,
    amount: Long,
    type: TransactionType,
    categoryId: String,
    date: LocalDate,
  ) =
    Transaction(
      id = id,
      accountId = "bank",
      categoryId = categoryId,
      amountMinorUnits = amount,
      type = type,
      date = date,
    )
}
