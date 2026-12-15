package com.chiu.finance.ui.transactions

import androidx.lifecycle.SavedStateHandle
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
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
}
