package com.chiu.finance.ui.transactions

import com.chiu.finance.testing.FakeAttachmentRepository

import androidx.lifecycle.SavedStateHandle
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.RecordTransfer
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakeSavedTransactionRepository
import com.chiu.finance.testing.FakeTagRepository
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
@Config(sdk = [35], qualifiers = "w360dp-h640dp")
class TransactionsScreenTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun filter_sheet_draft_survives_rotation() {
    val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
    val accounts = FakeAccountRepository()
    accounts.accounts.value =
      listOf(Account("bank", "HDFC Savings", AccountType.BANK, Currencies.INR, 0))
    val transactions = FakeTransactionRepository()
    transactions.transactions.value =
      listOf(
        Transaction(
          id = "tx-1",
          accountId = "bank",
          categoryId = null,
          amountMinorUnits = 25_000,
          type = TransactionType.EXPENSE,
          date = LocalDate.of(2026, 12, 8),
          merchant = "Cafe",
        )
      )
    val categories = FakeCategoryRepository()
    val tags = FakeTagRepository()
    val viewModel =
      TransactionsViewModel(accounts, transactions, categories, tags, clock, Dispatchers.Unconfined, SavedStateHandle())
    val addViewModel =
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

    val restoration = StateRestorationTester(compose)
    restoration.setContent {
      ChiuTheme {
        TransactionsScreen(
          viewModel = viewModel,
          addTransactionViewModel = addViewModel,
        )
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Cafe").fetchSemanticsNodes().isNotEmpty()
    }

    compose.onNodeWithContentDescription("Filters").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Clear all").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("filter-min").performTextInput("250")
    compose.onNodeWithTag("filter-min").assertTextContains("250")

    restoration.emulateSavedInstanceStateRestore()

    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Clear all").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("filter-min").assertTextContains("250")
  }
  private data class ScreenHarness(
    val accounts: FakeAccountRepository,
    val transactions: FakeTransactionRepository,
    val categories: FakeCategoryRepository,
    val viewModel: TransactionsViewModel,
    val addViewModel: AddTransactionViewModel,
  )

  private fun setTransactionsScreen(
    rows: List<Transaction>,
    accountRows: List<Account> =
      listOf(Account("bank", "HDFC Savings", AccountType.BANK, Currencies.INR, 0)),
    waitText: String,
  ): ScreenHarness {
    val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
    val accounts = FakeAccountRepository()
    accounts.accounts.value = accountRows
    val transactions = FakeTransactionRepository()
    transactions.transactions.value = rows
    val categories = FakeCategoryRepository()
    val tags = FakeTagRepository()
    val viewModel =
      TransactionsViewModel(
        accounts,
        transactions,
        categories,
        tags,
        clock,
        Dispatchers.Unconfined,
        SavedStateHandle(),
      )
    val addViewModel =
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
    compose.setContent {
      ChiuTheme {
        TransactionsScreen(
          viewModel = viewModel,
          addTransactionViewModel = addViewModel,
        )
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText(waitText).fetchSemanticsNodes().isNotEmpty()
    }
    return ScreenHarness(accounts, transactions, categories, viewModel, addViewModel)
  }

  @Test
  fun filtered_transaction_header_reports_criteria_count_and_filtered_total() {
    val harness =
      setTransactionsScreen(
        rows =
          listOf(
            Transaction(
              id = "tx-food",
              accountId = "bank",
              categoryId = Categories.Food.id,
              amountMinorUnits = 25_000,
              type = TransactionType.EXPENSE,
              date = LocalDate.of(2026, 12, 8),
              merchant = "Cafe",
            )
          ),
        waitText = "Cafe",
      )

    harness.viewModel.onFiltersChange(
      TransactionFilters(
        categoryId = Categories.Food.id,
        startDate = LocalDate.of(2026, 12, 1),
        endDate = LocalDate.of(2026, 12, 31),
      )
    )

    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Food · Dec 2026").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Food · Dec 2026").assertExists()
    compose.onNodeWithText("across 1 transaction").assertExists()
    compose.onNodeWithText("Spent this month").assertDoesNotExist()

    compose.onNodeWithText("Clear").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Spent this month").fetchSemanticsNodes().isNotEmpty()
    }
  }

  @Test
  fun filtered_header_names_merchant_spend_class_and_currency() {
    val harness =
      setTransactionsScreen(
        rows =
          listOf(
            Transaction(
              id = "tx-cafe",
              accountId = "bank",
              categoryId = Categories.Food.id,
              amountMinorUnits = 25_000,
              type = TransactionType.EXPENSE,
              date = LocalDate.of(2026, 12, 8),
              merchant = "Cafe",
            )
          ),
        waitText = "Cafe",
      )

    harness.viewModel.onFiltersChange(
      TransactionFilters(
        merchant = "Cafe",
        spendClass = com.chiu.finance.domain.account.SpendClass.SPEND,
        currencyCode = "INR",
      )
    )

    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Cafe · Spending · INR").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Cafe · Spending · INR").assertExists()
  }

  @Test
  fun selected_transaction_row_exposes_selected_semantics_and_wash() {
    setTransactionsScreen(
      rows =
        listOf(
          Transaction(
            id = "tx-food",
            accountId = "bank",
            categoryId = Categories.Food.id,
            amountMinorUnits = 25_000,
            type = TransactionType.EXPENSE,
            date = LocalDate.of(2026, 12, 8),
            merchant = "Cafe",
          )
        ),
      waitText = "Cafe",
    )

    compose.onNodeWithContentDescription("Select transactions").performClick()
    compose.onNodeWithText("Cafe").performClick()
    compose.waitForIdle()

    compose
      .onNodeWithText("Cafe")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))
  }

  @Test
  fun transfer_row_opens_read_only_sheet_and_deletes_both_legs_with_undo() {
    val accounts =
      listOf(
        Account("bank", "HDFC Savings", AccountType.BANK, Currencies.INR, 0),
        Account("cash", "Cash", AccountType.CASH, Currencies.INR, 0),
      )
    val outLeg =
      Transaction(
        id = "out",
        accountId = "bank",
        amountMinorUnits = 10_000,
        type = TransactionType.TRANSFER_OUT,
        date = LocalDate.of(2026, 12, 8),
        note = "Moved to cash",
        transferGroupId = "group-1",
      )
    val inLeg =
      Transaction(
        id = "in",
        accountId = "cash",
        amountMinorUnits = 10_000,
        type = TransactionType.TRANSFER_IN,
        date = LocalDate.of(2026, 12, 8),
        note = "Moved to cash",
        transferGroupId = "group-1",
      )
    val harness = setTransactionsScreen(listOf(outLeg, inLeg), accounts, waitText = "Transfer")

    compose.onNodeWithText("Transfer out", substring = true).performClick()
    compose.waitUntil(5_000) {
      compose
        .onAllNodesWithText("Transfers can't be edited", substring = true)
        .fetchSemanticsNodes()
        .isNotEmpty()
    }
    compose.onNodeWithText("Delete transfer").performClick()
    compose.waitUntil(5_000) { harness.transactions.transactions.value.isEmpty() }

    harness.addViewModel.undoDelete("out")
    compose.waitUntil(5_000) { harness.transactions.transactions.value.size == 2 }
  }

  @Test
  fun bulk_categorize_shows_confirmation_and_undo() {
    val harness =
      setTransactionsScreen(
        rows =
          listOf(
            Transaction(
              id = "tx-food",
              accountId = "bank",
              categoryId = Categories.Food.id,
              amountMinorUnits = 25_000,
              type = TransactionType.EXPENSE,
              date = LocalDate.of(2026, 12, 8),
              merchant = "Cafe",
            )
          ),
        waitText = "Cafe",
      )

    compose.onNodeWithContentDescription("Select transactions").performClick()
    compose.onNodeWithText("Cafe").performClick()
    compose.waitForIdle()
    compose.onNodeWithText("Categorize").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Rent").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Rent").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Apply category").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Apply category").performClick()

    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("1 transaction categorized as Rent").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Undo").performClick()
    compose.waitUntil(5_000) {
      harness.transactions.transactions.value.first { it.id == "tx-food" }.categoryId ==
        Categories.Food.id
    }
  }

}
