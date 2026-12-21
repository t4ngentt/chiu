package com.chiu.finance.ui.compare

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.domain.report.ComparisonRow
import com.chiu.finance.domain.report.ComparisonTarget
import com.chiu.finance.domain.report.ReportPeriod
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakeTagRepository
import com.chiu.finance.testing.FakeTransactionRepository
import com.chiu.finance.ui.theme.ChiuTheme
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h900dp")
class CompareScreenTest {

  @get:Rule val compose = createComposeRule()

  private val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
  private val accounts = FakeAccountRepository()
  private val transactions = FakeTransactionRepository()
  private val categories = FakeCategoryRepository()
  private val tags = FakeTagRepository()

  private fun viewModel() =
    ComparisonViewModel(accounts, transactions, categories, tags, clock, Dispatchers.Unconfined)

  private fun seed() {
    accounts.accounts.value =
      listOf(Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0))
    transactions.transactions.value =
      listOf(
        tx("salary-c", 100_000, TransactionType.INCOME, Categories.Salary.id, LocalDate.of(2026, 12, 1)),
        tx("food-c", 30_000, TransactionType.EXPENSE, Categories.Food.id, LocalDate.of(2026, 12, 2), "Cafe"),
        tx("salary-p", 90_000, TransactionType.INCOME, Categories.Salary.id, LocalDate.of(2026, 11, 1)),
        tx("food-p", 20_000, TransactionType.EXPENSE, Categories.Food.id, LocalDate.of(2026, 11, 2), "Cafe"),
        tx("transport-p", 5_000, TransactionType.EXPENSE, Categories.Transport.id, LocalDate.of(2026, 11, 3), "Uber"),
      )
  }

  private fun tx(
    id: String,
    amount: Long,
    type: TransactionType,
    categoryId: String,
    date: LocalDate,
    merchant: String? = null,
  ) =
    Transaction(
      id = id,
      accountId = "bank",
      categoryId = categoryId,
      amountMinorUnits = amount,
      type = type,
      date = date,
      merchant = merchant,
    )

  @Test
  fun compare_shows_period_summary_and_category_merchant_tag_sections() {
    seed()
    val vm = viewModel()
    var opened: Pair<ComparisonRow, ReportPeriod>? = null
    compose.setContent {
      CompositionLocalProvider(LocalPrivacy provides false) {
        ChiuTheme {
          CompareScreen(
            viewModel = vm,
            onBack = {},
            onOpenRow = { row, period -> opened = row to period },
          )
        }
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Dec 2026").fetchSemanticsNodes().isNotEmpty()
    }

    compose.onNodeWithText("Dec 2026").assertExists()
    compose.onNodeWithText("vs Nov 2026").assertExists()
    compose.onNodeWithText("Summary").assertExists()
    compose.onNodeWithText("Income").assertExists()
    compose.onNodeWithText("Spending").assertExists()
    compose.onNodeWithText("Net").assertExists()
    compose.onNodeWithText("+20%").assertExists()
    assertTrue(
      compose.onAllNodesWithText("+50%").fetchSemanticsNodes().isNotEmpty(),
    )
    val netTexts =
      compose
        .onNodeWithTag("compare-metric-net")
        .fetchSemanticsNode()
        .config[androidx.compose.ui.semantics.SemanticsProperties.Text]
        .joinToString(" ") { it.text }
    assertTrue("Net must not show a percentage: $netTexts", !netTexts.contains("%"))
    compose.onNodeWithText("Food").performScrollTo().assertIsDisplayed()
    compose.onNodeWithText("Cafe").performScrollTo().assertIsDisplayed()

    compose.onNodeWithText("Food").performClick()
    compose.waitUntil(5_000) { opened != null }
    assertEquals(ComparisonTarget.Category(Categories.Food.id), opened?.first?.target)
    assertEquals(ReportPeriod.Month(java.time.YearMonth.of(2026, 12)), opened?.second)
  }

  @Test
  fun comparison_only_rows_are_not_clickable() {
    seed()
    val vm = viewModel()
    var opened: ComparisonRow? = null
    compose.setContent {
      CompositionLocalProvider(LocalPrivacy provides false) {
        ChiuTheme {
          CompareScreen(viewModel = vm, onBack = {}, onOpenRow = { row, _ -> opened = row })
        }
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Transport").fetchSemanticsNodes().isNotEmpty()
    }

    compose.onNodeWithText("Transport").performScrollTo().performClick()
    compose.waitForIdle()

    assertNull(opened)
  }

  @Test
  fun privacy_mode_masks_amounts_and_derived_percentages() {
    seed()
    val vm = viewModel()
    compose.setContent {
      CompositionLocalProvider(LocalPrivacy provides true) {
        ChiuTheme { CompareScreen(viewModel = vm, onBack = {}) }
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Spending").fetchSemanticsNodes().isNotEmpty()
    }

    assertTrue(
      compose.onAllNodesWithContentDescription("Amount hidden").fetchSemanticsNodes().isNotEmpty()
    )
    assertTrue(compose.onAllNodesWithText("%", substring = true).fetchSemanticsNodes().isEmpty())
  }

  @Test
  fun back_and_mode_controls_work() {
    seed()
    val vm = viewModel()
    var back = 0
    compose.setContent {
      CompositionLocalProvider(LocalPrivacy provides false) {
        ChiuTheme { CompareScreen(viewModel = vm, onBack = { back++ }) }
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Dec 2026").fetchSemanticsNodes().isNotEmpty()
    }

    compose.onNodeWithText("Same month last year").performScrollTo().performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("vs Dec 2025").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("vs Dec 2025").assertExists()

    compose.onNodeWithContentDescription("Back").performClick()
    assertEquals(1, back)
  }

  @Test
  @Config(qualifiers = "w320dp-h640dp")
  fun compare_is_readable_at_320dp() {
    seed()
    val vm = viewModel()
    compose.setContent {
      CompositionLocalProvider(LocalPrivacy provides false) {
        ChiuTheme { CompareScreen(viewModel = vm, onBack = {}) }
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Spending").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Spending").assertIsDisplayed()
    compose.onNodeWithText("Categories").performScrollTo().assertIsDisplayed()
  }
}
