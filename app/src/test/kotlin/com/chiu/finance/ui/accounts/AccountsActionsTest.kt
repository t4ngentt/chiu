package com.chiu.finance.ui.accounts

import com.chiu.finance.testing.FakeAttachmentRepository

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.lifecycle.SavedStateHandle
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.RecordTransfer
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakePreferencesRepository
import com.chiu.finance.testing.FakeSavedTransactionRepository
import com.chiu.finance.testing.FakeTagRepository
import com.chiu.finance.testing.FakeTransactionRepository
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.transactions.AddTransactionViewModel
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h640dp")
class AccountsActionsTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun accounts_overflow_offers_net_worth() {
    val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
    val accounts = FakeAccountRepository()
    accounts.accounts.value =
      listOf(
        Account(
          id = "bank",
          name = "HDFC Savings",
          type = AccountType.BANK,
          currency = Currencies.INR,
          openingBalanceMinorUnits = 1_00_000,
        )
      )
    val transactions = FakeTransactionRepository()
    val viewModel =
      AccountsViewModel(
        accounts,
        transactions,
        FakePreferencesRepository(),
        Dispatchers.Unconfined,
      )
    val addTransaction =
      AddTransactionViewModel(
        accounts,
        transactions,
        FakeCategoryRepository(),
        FakeTagRepository(),
        RecordTransfer(transactions, clock),
        clock,
        FakeSavedTransactionRepository(),
        FakeAttachmentRepository(),
        SavedStateHandle(),
      )
    var opened = false
    compose.setContent {
      ChiuTheme {
        AccountsScreen(
          viewModel = viewModel,
          addTransactionViewModel = addTransaction,
          onOpenTransactions = {},
          onOpenLedger = {},
          onOpenSettings = {},
          onBack = {},
          onOpenNetWorth = { opened = true },
        )
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("HDFC Savings").fetchSemanticsNodes().isNotEmpty()
    }

    compose.onNodeWithContentDescription("More").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithTag("accounts-net-worth").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("accounts-net-worth").performClick()
    assertTrue(opened)
  }
}
