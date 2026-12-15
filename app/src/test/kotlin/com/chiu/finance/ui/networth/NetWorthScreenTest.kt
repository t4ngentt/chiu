package com.chiu.finance.ui.networth

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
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
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakeTransactionRepository
import com.chiu.finance.ui.dashboard.DashboardViewModel
import com.chiu.finance.ui.theme.ChiuTheme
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
@Config(sdk = [35])
class NetWorthScreenTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun net_worth_uses_string_resource_type_labels_and_opens_ledger() {
    val accounts = FakeAccountRepository()
    accounts.accounts.value =
      listOf(
        Account(
          id = "bank",
          name = "HDFC Savings",
          type = AccountType.BANK,
          currency = Currencies.INR,
          openingBalanceMinorUnits = 0,
        )
      )
    val transactions = FakeTransactionRepository()
    transactions.transactions.value =
      listOf(
        Transaction(
          id = "income",
          accountId = "bank",
          categoryId = null,
          amountMinorUnits = 50_000,
          type = TransactionType.INCOME,
          date = LocalDate.of(2026, 12, 1),
        )
      )
    val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
    val viewModel =
      DashboardViewModel(accounts, transactions, FakeCategoryRepository(), clock, Dispatchers.Unconfined)
    var opened: String? = null
    compose.setContent {
      ChiuTheme {
        CompositionLocalProvider(LocalPrivacy provides false) {
          NetWorthScreen(
            viewModel = viewModel,
            onBack = {},
            onOpenLedger = { opened = it },
          )
        }
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Net worth").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("net-worth-list").performScrollToNode(hasText("Up ₹500 since Jan"))
    compose.onNodeWithText("Up ₹500 since Jan").assertExists()
    compose.onNodeWithTag("net-worth-list").performScrollToNode(hasText("HDFC Savings"))

    compose.onNodeWithText("Bank").assertExists()
    assertTrue(compose.onAllNodesWithText("bank").fetchSemanticsNodes().isEmpty())
    compose.onNodeWithText("HDFC Savings").performClick()

    assertEquals("bank", opened)
  }
}
