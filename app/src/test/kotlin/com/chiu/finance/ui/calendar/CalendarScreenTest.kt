package com.chiu.finance.ui.calendar

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.domain.recurring.RecurringBill
import com.chiu.finance.domain.recurring.RecurringCadence
import com.chiu.finance.domain.recurring.RecurringOccurrence
import com.chiu.finance.testing.FakePreferencesRepository
import com.chiu.finance.testing.FakeRecurringBillRepository
import com.chiu.finance.testing.FakeTagRepository
import com.chiu.finance.testing.FakeTransactionRepository
import com.chiu.finance.ui.theme.ChiuTheme
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h800dp")
class CalendarScreenTest {

  @get:Rule val compose = createComposeRule()

  private val accounts = FakeAccountRepository()
  private val transactions = FakeTransactionRepository()
  private val recurring = FakeRecurringBillRepository()
  private val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
  private lateinit var viewModel: CalendarViewModel

  @Before
  fun setUp() {
    accounts.accounts.value =
      listOf(Account("bank", "HDFC Savings", AccountType.BANK, Currencies.INR, 0))
    transactions.transactions.value =
      listOf(
        tx("food", "Cafe Coffee Day", 30_000, LocalDate.of(2026, 12, 2)),
        tx("p2p", "Asha", 10_000, LocalDate.of(2026, 12, 2), spendClass = SpendClass.P2P),
        tx(
          "salary",
          "Salary",
          1_00_000,
          LocalDate.of(2026, 12, 2),
          type = TransactionType.INCOME,
          categoryId = "salary",
        ),
        tx("usd", "US coffee", 2_000, LocalDate.of(2026, 12, 2), accountId = "usd"),
      )
    viewModel =
      CalendarViewModel(
        accounts,
        transactions,
        FakeCategoryRepository(),
        FakeTagRepository(),
        FakePreferencesRepository(),
        recurring,
        clock,
        Dispatchers.Unconfined,
      )
  }

  @Test
  fun tapping_a_day_opens_that_days_transactions() {
    setScreen()
    compose.onNodeWithContentDescription("Show amounts").assertExists()
    compose.onNodeWithTag("calendar-day-2026-12-02").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Cafe Coffee Day").fetchSemanticsNodes().isNotEmpty()
    }

    compose.onNodeWithText("Cafe Coffee Day").assertExists()
    compose.onNodeWithText("Asha").assertExists()
    compose.onNodeWithText("Spent").assertExists()
    compose.onNodeWithText("Net").assertExists()
  }

  @Test
  fun empty_day_sheet_says_no_transactions() {
    setScreen()
    compose.onNodeWithTag("calendar-day-2026-12-15").performScrollTo().performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("No transactions on this day.").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("No transactions on this day.").assertExists()
  }

  @Test
  fun month_arrows_change_the_visible_month() {
    setScreen()
    compose.onNodeWithContentDescription("Next period").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("January 2027").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("January 2027").assertExists()
  }

  @Test
  fun day_cells_expose_spoken_descriptions() {
    setScreen()
    compose.waitUntil(5_000) {
      compose
        .onAllNodesWithContentDescription("2 December", substring = true)
        .fetchSemanticsNodes()
        .isNotEmpty()
    }
  }

  @Test
  fun grid_survives_200_percent_font_scale() {
    compose.setContent {
      val base = LocalDensity.current
      CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = 2f)) {
        ChiuTheme { CalendarScreen(viewModel, onOpenAccounts = {}) }
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("December 2026").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("calendar-day-2026-12-02").assertIsDisplayed()
  }

  @Test
  fun initial_month_is_honoured() {
    compose.setContent {
      ChiuTheme {
        CalendarScreen(
          viewModel,
          onOpenAccounts = {},
          initialMonth = YearMonth.of(2026, 10),
        )
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("October 2026").fetchSemanticsNodes().isNotEmpty()
    }
  }

  @Test
  fun busy_day_sheet_scrolls_to_the_last_transaction() {
    transactions.transactions.value =
      (1..15).map { index ->
        tx("busy-$index", "Merchant $index", 1_000, LocalDate.of(2026, 12, 2))
      }
    setScreen()
    compose.onNodeWithTag("calendar-day-2026-12-02").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Merchant 1").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Merchant 15").performScrollTo().assertIsDisplayed()
  }

  @Test
  @Config(sdk = [35], qualifiers = "w360dp-h640dp")
  fun day_cells_meet_the_48dp_target_at_360dp() {
    setScreen()
    compose.onNodeWithTag("calendar-day-2026-12-02").assertWidthIsAtLeast(48.dp)
  }

  @Test
  @Config(sdk = [35], qualifiers = "w360dp-h640dp")
  fun six_week_month_scrolls_to_the_last_day() {
    compose.setContent {
      ChiuTheme {
        CalendarScreen(
          viewModel,
          onOpenAccounts = {},
          initialMonth = YearMonth.of(2026, 8),
        )
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("August 2026").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("calendar-day-2026-08-31").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun calendar_day_sheet_add_expense_uses_selected_date() {
    var selectedDate: LocalDate? = null
    compose.setContent {
      ChiuTheme {
        CalendarScreen(
          viewModel,
          onOpenAccounts = {},
          onAddExpense = { selectedDate = it },
        )
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("December 2026").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("calendar-day-2026-12-02").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Add expense on 2 December").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Add expense on 2 December").performClick()

    compose.waitUntil(5_000) { selectedDate != null }
    org.junit.Assert.assertEquals(LocalDate.of(2026, 12, 2), selectedDate)
  }

  @Test
  fun calendar_shows_future_bill_markers_and_due_rows() {
    recurring.bills.value =
      listOf(
        RecurringBill(
          id = "bill-rent",
          name = "Rent",
          accountId = "bank",
          amountMinorUnits = 1_00_000,
          type = TransactionType.EXPENSE,
          cadence = RecurringCadence.MONTHLY,
          dayOfMonth = 20,
          startDate = LocalDate.of(2026, 12, 1),
        )
      )
    recurring.occurrences.value =
      listOf(
        RecurringOccurrence(
          id = "occ-rent",
          billId = "bill-rent",
          dueDate = LocalDate.of(2026, 12, 20),
          amountMinorUnits = 1_00_000,
        )
      )
    var openedBills = false
    setScreen(onOpenBills = { openedBills = true })

    compose.waitUntil(5_000) {
      compose
        .onAllNodesWithContentDescription("Bill due", substring = true)
        .fetchSemanticsNodes()
        .isNotEmpty()
    }
    compose
      .onNodeWithContentDescription("Bill due", substring = true)
      .assertExists()
    compose.onNodeWithTag("calendar-day-2026-12-20").performScrollTo().performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Due").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Rent").assertExists()
    compose.onNodeWithTag("calendar-due-row-occ-rent").performClick()
    compose.waitUntil(5_000) { openedBills }
  }


  @Test
  @Config(sdk = [35], qualifiers = "w320dp-h640dp")
  fun day_cells_keep_48dp_targets_at_320dp() {
    setScreen()
    compose
      .onNodeWithTag("calendar-day-2026-12-02")
      .assertWidthIsAtLeast(48.dp)
      .assertHeightIsAtLeast(48.dp)
  }

  @Test
  @Config(sdk = [35], qualifiers = "w360dp-h640dp")
  fun day_cells_keep_48dp_targets_at_360dp() {
    setScreen()
    compose
      .onNodeWithTag("calendar-day-2026-12-02")
      .assertWidthIsAtLeast(48.dp)
      .assertHeightIsAtLeast(48.dp)
  }

  private fun setScreen(onOpenBills: () -> Unit = {}) {
    compose.setContent {
      ChiuTheme {
        CalendarScreen(viewModel, onOpenAccounts = {}, onOpenBills = onOpenBills)
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("December 2026").fetchSemanticsNodes().isNotEmpty()
    }
  }

  private fun tx(
    id: String,
    merchant: String,
    amount: Long,
    date: LocalDate,
    type: TransactionType = TransactionType.EXPENSE,
    categoryId: String = "food",
    accountId: String = "bank",
    spendClass: SpendClass = SpendClass.SPEND,
  ) =
    Transaction(
      id = id,
      accountId = accountId,
      categoryId = categoryId,
      amountMinorUnits = amount,
      type = type,
      date = date,
      merchant = merchant,
      spendClass = spendClass,
    )
}
