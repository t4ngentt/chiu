package com.chiu.finance.ui.transactions

import com.chiu.finance.testing.FakeAttachmentRepository

import androidx.activity.ComponentActivity
import androidx.lifecycle.SavedStateHandle
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsFocused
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
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h640dp")
class AddTransactionHostTest {

  @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun the_host_saves_a_transaction_without_a_category() {
    val clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC)
    val accounts = FakeAccountRepository()
    accounts.accounts.value =
      listOf(
        Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0),
      )
    val transactions = FakeTransactionRepository()
    val viewModel =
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
    viewModel.openForAccount("bank")
    viewModel.onAmountChange("250")

    compose.setContent { ChiuTheme { AddTransactionHost(viewModel) } }
    compose.onNodeWithText("Save").performClick()

    compose.waitUntil(5_000) { transactions.saved.isNotEmpty() }
    assertNull(transactions.saved.single().categoryId)
  }

  @Test
  fun save_and_add_another_keeps_the_sheet_open_with_a_fresh_amount_focus() {
    val clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC)
    val accounts = FakeAccountRepository()
    accounts.accounts.value =
      listOf(
        Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0),
      )
    val transactions = FakeTransactionRepository()
    val viewModel =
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
    viewModel.openForAccount("bank")
    viewModel.onAmountChange("250")
    viewModel.onMerchantChange("Cafe")

    compose.setContent { ChiuTheme { AddTransactionHost(viewModel) } }
    compose.onNodeWithText("Save & add another").performClick()

    compose.waitUntil(5_000) { transactions.saved.isNotEmpty() }
    compose.waitUntil(5_000) { viewModel.formState.value?.amountInput == "" }
    assertEquals(1, viewModel.formState.value?.entryGeneration)
    assertNull(viewModel.formState.value?.transactionId)
    compose.onNodeWithTag("add-amount").assertIsFocused()
  }

  @Test
  fun save_and_add_another_does_not_prompt_discard_after_the_reset() {
    val clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC)
    val accounts = FakeAccountRepository()
    accounts.accounts.value =
      listOf(Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0))
    val transactions = FakeTransactionRepository()
    val viewModel =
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
    viewModel.openForAccount("bank")
    viewModel.onAmountChange("250")

    compose.setContent { ChiuTheme { AddTransactionHost(viewModel) } }
    compose.onNodeWithText("Save & add another").performClick()
    compose.waitUntil(5_000) { transactions.saved.isNotEmpty() }
    compose.waitUntil(5_000) { viewModel.formState.value?.entryGeneration == 1 }

    compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
    compose.waitForIdle()

    assertTrue(
      compose.onAllNodesWithText("Discard this entry?").fetchSemanticsNodes().isEmpty()
    )
  }

  @Test
  fun saving_with_a_merchant_completion_showing_saves_only_typed_text() {
    val clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC)
    val accounts = FakeAccountRepository()
    accounts.accounts.value =
      listOf(Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0))
    val transactions = FakeTransactionRepository()
    transactions.transactions.value =
      listOf(
        Transaction(
          id = "old",
          accountId = "bank",
          categoryId = null,
          amountMinorUnits = 100,
          type = TransactionType.EXPENSE,
          date = java.time.LocalDate.of(2026, 12, 1),
          merchant = "Rickshaw",
        )
      )
    val viewModel =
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
    viewModel.openForAccount("bank")
    viewModel.onAmountChange("250")
    viewModel.onMerchantChange("rick")

    compose.setContent { ChiuTheme { AddTransactionHost(viewModel) } }
    compose.waitUntil(5_000) { viewModel.merchantCandidates.value.isNotEmpty() }
    compose.onNodeWithText("Save").performClick()
    compose.waitUntil(5_000) { transactions.saved.isNotEmpty() }

    assertEquals("rick", transactions.saved.single().merchant)
  }

  @Test
  fun widget_quick_add_hides_save_and_add_another() {
    val clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC)
    val accounts = FakeAccountRepository()
    accounts.accounts.value =
      listOf(Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0))
    val transactions = FakeTransactionRepository()
    val viewModel =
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
    viewModel.openForAccount("bank")

    compose.setContent {
      ChiuTheme {
        AddTransactionHost(
          viewModel = viewModel,
          quickAddOnly = true,
          onQuickAddFinished = {},
        )
      }
    }

    assertTrue(
      compose.onAllNodesWithText("Save & add another").fetchSemanticsNodes().isEmpty()
    )
  }

  @Test
  fun widget_quick_add_shows_saved_confirmation_before_finishing() {
    val clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC)
    val accounts = FakeAccountRepository()
    accounts.accounts.value =
      listOf(
        Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0),
      )
    val transactions = FakeTransactionRepository()
    val viewModel =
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
    viewModel.openForAccount("bank")
    viewModel.onAmountChange("250")
    var finished = false

    compose.setContent {
      ChiuTheme {
        AddTransactionHost(
          viewModel = viewModel,
          quickAddOnly = true,
          autoFinishDelayMillis = 16,
          onQuickAddFinished = { finished = true },
        )
      }
    }
    compose.onNodeWithText("Save").performClick()

    compose.waitUntil(5_000) { transactions.saved.isNotEmpty() }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Transaction saved").fetchSemanticsNodes().isNotEmpty()
    }
    assertFalse(finished)
    compose.mainClock.advanceTimeBy(200)
    assertFalse(finished)
    compose.onNodeWithText("Undo").assertExists()
    compose.onNodeWithText("Done").performClick()
    compose.waitUntil(5_000) { finished }
  }

  @Test
  fun widget_quick_add_undo_removes_the_saved_transaction_before_finishing() {
    val clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC)
    val accounts = FakeAccountRepository()
    accounts.accounts.value =
      listOf(
        Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0),
      )
    val transactions = FakeTransactionRepository()
    val viewModel =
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
    viewModel.openForAccount("bank")
    viewModel.onAmountChange("250")
    var finished = false

    compose.setContent {
      ChiuTheme {
        AddTransactionHost(
          viewModel = viewModel,
          quickAddOnly = true,
          autoFinishDelayMillis = 60_000,
          onQuickAddFinished = { finished = true },
        )
      }
    }
    compose.onNodeWithText("Save").performClick()

    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Undo").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Undo").performClick()
    compose.waitUntil(5_000) { finished }

    assertTrue(transactions.deleted.isNotEmpty())
    assertTrue(transactions.transactions.value.isEmpty())
  }

  @Test
  fun widget_quick_add_shows_a_no_account_state_instead_of_a_dead_end() {
    val clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC)
    val accounts = FakeAccountRepository()
    val transactions = FakeTransactionRepository()
    val viewModel =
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
    viewModel.openQuickAdd()
    var finished = false

    compose.setContent {
      ChiuTheme {
        AddTransactionHost(
          viewModel = viewModel,
          quickAddOnly = true,
          onQuickAddFinished = { finished = true },
        )
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Add an account in Chiu first").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Add an account in Chiu first").assertExists()
    compose.onNodeWithText("Done").performClick()
    compose.waitUntil(5_000) { finished }
  }
}
