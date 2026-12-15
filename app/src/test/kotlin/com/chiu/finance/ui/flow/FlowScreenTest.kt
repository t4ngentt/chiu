package com.chiu.finance.ui.flow

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountRepository
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Categories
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FlowScreenTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun flow_screen_shows_the_summary_and_data_table() {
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
          id = "income",
          accountId = "bank",
          categoryId = Categories.Salary.id,
          amountMinorUnits = 1_00_000,
          type = TransactionType.INCOME,
          date = LocalDate.of(2026, 12, 1),
        ),
        Transaction(
          id = "food",
          accountId = "bank",
          categoryId = Categories.Food.id,
          amountMinorUnits = 30_000,
          type = TransactionType.EXPENSE,
          date = LocalDate.of(2026, 12, 2),
        ),
      )
    val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
    val viewModel =
      DashboardViewModel(accounts, transactions, FakeCategoryRepository(), clock, Dispatchers.Unconfined)

    compose.setContent { ChiuTheme { FlowScreen(viewModel = viewModel, onBack = {}) } }
    compose.waitUntil(timeoutMillis = 5_000) {
      compose.onAllNodesWithText("Data table").fetchSemanticsNodes().isNotEmpty()
    }

    compose.onNodeWithText("Data table").assertExists()
    compose.onNodeWithContentDescription("Show amounts").assertExists()
    assertTrue(
      "Data table rows should be behind the disclosure",
      compose.onAllNodesWithText("Salary → Food").fetchSemanticsNodes().isEmpty(),
    )
    compose.onNodeWithText("Data table").performScrollTo().performClick()
    compose.onNodeWithText("Salary → Food").assertExists()
  }

  @Test
  fun flow_error_shows_retry_and_recovers() {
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
    val flaky = FlakyAccountRepository(accounts)
    val transactions = FakeTransactionRepository()
    transactions.transactions.value =
      listOf(
        Transaction(
          id = "food",
          accountId = "bank",
          categoryId = Categories.Food.id,
          amountMinorUnits = 30_000,
          type = TransactionType.EXPENSE,
          date = LocalDate.of(2026, 12, 2),
        )
      )
    val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
    val viewModel =
      DashboardViewModel(
        flaky,
        transactions,
        FakeCategoryRepository(),
        clock,
        Dispatchers.Unconfined,
      )

    compose.setContent { ChiuTheme { FlowScreen(viewModel = viewModel, onBack = {}) } }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Retry").fetchSemanticsNodes().isNotEmpty()
    }
    assertTrue(
      "Flow error should not be collapsed into the empty copy",
      compose.onAllNodesWithText("No flow to show for this period").fetchSemanticsNodes().isEmpty(),
    )

    flaky.fail = false
    compose.onNodeWithText("Retry").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Income → spending").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Income → spending").assertExists()
  }

  private class FlakyAccountRepository(private val delegate: FakeAccountRepository) :
    AccountRepository by delegate {
    var fail = true

    override fun observeAllAccounts(): Flow<List<Account>> =
      delegate.observeAllAccounts().map { accounts ->
        if (fail) throw IllegalStateException("Simulated account read failure")
        accounts
      }
  }
}
