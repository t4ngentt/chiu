package com.chiu.finance.ui.bills

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
