package com.chiu.finance.ui.dashboard

import com.chiu.finance.testing.FakeAttachmentRepository

import androidx.lifecycle.SavedStateHandle
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.RecordTransfer
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakeSavedTransactionRepository
import com.chiu.finance.testing.FakeTagRepository
import com.chiu.finance.testing.FakeTransactionRepository
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.transactions.AddTransactionViewModel
import java.time.Clock
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DashboardCalendarEntryTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun tapping_the_month_pill_opens_that_month() {
    val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
    val accounts = FakeAccountRepository()
    accounts.accounts.value =
      listOf(Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0))
    val transactions = FakeTransactionRepository()
    val categories = FakeCategoryRepository()
    val tags = FakeTagRepository()
    val dashboard = DashboardViewModel(accounts, transactions, categories, clock, Dispatchers.Unconfined)
    val addTransaction =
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
    var opened: YearMonth? = null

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
          onOpenCalendar = { opened = it },
          onOpenSettings = {},
        )
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Dec 2026").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("dashboard-month-pill").performClick()

    assertEquals(YearMonth.of(2026, 12), opened)
  }

  @Test
  @Config(sdk = [35], qualifiers = "w360dp-h640dp")
  fun quick_actions_survive_200_percent_font_scale() {
    val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
    val accounts = FakeAccountRepository()
    accounts.accounts.value =
      listOf(Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0))
    val transactions = FakeTransactionRepository()
    val categories = FakeCategoryRepository()
    val tags = FakeTagRepository()
    val dashboard = DashboardViewModel(accounts, transactions, categories, clock, Dispatchers.Unconfined)
    val addTransaction =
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
      val base = LocalDensity.current
      CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = 2f)) {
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
          )
        }
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Add expense").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Add expense").assertIsDisplayed()
    compose.onNodeWithText("Add income").assertIsDisplayed()
    compose.onNodeWithText("Transfer").performScrollTo().assertIsDisplayed()
  }
}
