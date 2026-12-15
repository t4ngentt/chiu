package com.chiu.finance.ui.bills

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakeRecurringBillRepository
import com.chiu.finance.ui.theme.ChiuTheme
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
@Config(sdk = [35])
class BillsScreenTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun bill_editor_presets_and_pickers_validate_inline() {
    val accounts = FakeAccountRepository()
    accounts.accounts.value =
      listOf(
        Account(
          id = "bank",
          name = "Bank",
          type = AccountType.BANK,
          currency = Currencies.INR,
          openingBalanceMinorUnits = 1_00_000,
        )
      )
    val recurring = FakeRecurringBillRepository()
    val viewModel =
      BillsViewModel(
        accounts,
        FakeCategoryRepository(),
        recurring,
        Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC),
        Dispatchers.Unconfined,
      )

    compose.setContent { ChiuTheme { BillsScreen(viewModel = viewModel, onBack = {}) } }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("No recurring bills yet").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Add bill").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Start from").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("bill-preset-rent").performClick()
    compose.onNodeWithTag("bill-name").assertTextContains("Rent")
    compose.onNodeWithTag("bill-day").performScrollTo().performClick()
    compose.onNodeWithText("2").performClick()
    compose.onNodeWithText("Day 2").assertExists()

    compose.onNodeWithText("Yearly").performScrollTo().performClick()
    compose.runOnIdle { viewModel.onAmountChange("100") }
    compose.onNodeWithText("Save bill").performClick()
    compose.onNodeWithText("Check the day and month values.").assertExists()
  }

  @Test
  fun the_empty_screen_opens_the_editor() {
    val accounts = FakeAccountRepository()
    accounts.accounts.value =
      listOf(
        Account(
          id = "bank",
          name = "Bank",
          type = AccountType.BANK,
          currency = Currencies.INR,
          openingBalanceMinorUnits = 1_00_000,
        )
      )
    val viewModel =
      BillsViewModel(
        accounts,
        FakeCategoryRepository(),
        FakeRecurringBillRepository(),
        Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC),
        Dispatchers.Unconfined,
      )

    compose.setContent { ChiuTheme { BillsScreen(viewModel = viewModel, onBack = {}) } }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("No recurring bills yet").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Add bill").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Save bill").fetchSemanticsNodes().isNotEmpty()
    }
  }
}
