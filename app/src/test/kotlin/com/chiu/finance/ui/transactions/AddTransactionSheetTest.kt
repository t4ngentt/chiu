package com.chiu.finance.ui.transactions

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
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
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.domain.saved.SavedTransaction
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.ui.theme.ChiuTheme
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h640dp")
class AddTransactionSheetTest {

  @get:Rule val compose = createComposeRule()

  private val category = Category("food", "Food", CategoryKind.EXPENSE)
  private val activeTag = Tag("tag-work", "Work", icon = "work")
  private val archivedTag = Tag("tag-old", "Old", archived = true)

  @Test
  fun optional_fields_are_collapsed_for_a_new_entry() {
    compose.setContent {
      ChiuTheme {
        AddTransactionSheet(
          form = form(categoryId = null),
          accounts = listOf(account()),
          categories = listOf(category),
          tags = listOf(activeTag),
          merchantSuggestions = emptyList(),
          savedTransactions = emptyList(),
          onDismiss = {},
          onAmountChange = {},
          onTypeChange = {},
          onTransferChange = {},
          onSpendClassChange = {},
          onAccountChange = {},
          onDestinationChange = {},
          onCategoryChange = {},
          onTagToggle = {},
          onCreateTag = { _, _, _ -> },
          onDateChange = {},
          onMerchantChange = {},
          onNoteChange = {},
          onSaveAsFavouriteChange = {},
          onFavouriteLabelChange = {},
          onUseSaved = {},
          onSave = {},
          onDelete = {},
        )
      }
    }

    compose.onNodeWithText("Note (optional)").assertDoesNotExist()
    compose.onNodeWithText("More details").performScrollTo().performClick()
    compose.onNodeWithText("Note (optional)").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun add_sheet_places_category_under_amount_and_hides_classification_in_more_details() {
    compose.setContent {
      ChiuTheme {
        AddTransactionSheet(
          form = form(categoryId = "food"),
          accounts = listOf(account()),
          categories = listOf(category),
          tags = listOf(activeTag),
          merchantSuggestions = emptyList(),
          savedTransactions = emptyList(),
          onDismiss = {},
          onAmountChange = {},
          onTypeChange = {},
          onTransferChange = {},
          onSpendClassChange = {},
          onAccountChange = {},
          onDestinationChange = {},
          onCategoryChange = {},
          onTagToggle = {},
          onCreateTag = { _, _, _ -> },
          onDateChange = {},
          onMerchantChange = {},
          onNoteChange = {},
          onSaveAsFavouriteChange = {},
          onFavouriteLabelChange = {},
          onUseSaved = {},
          onSave = {},
          onDelete = {},
        )
      }
    }

    val categoryTop = compose.onNodeWithText("Category").fetchSemanticsNode().boundsInRoot.top
    val accountTop = compose.onNodeWithText("Account").fetchSemanticsNode().boundsInRoot.top
    assertTrue(categoryTop < accountTop)
    compose.onNodeWithText("P2P transfer").assertDoesNotExist()
    compose.onNodeWithText("More details").performScrollTo().performClick()
    compose.onNodeWithText("P2P transfer").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun the_no_category_chip_clears_the_selection() {
    var selected: String? = "food"
    compose.setContent {
      ChiuTheme {
        AddTransactionSheet(
          form = form(categoryId = "food"),
          accounts = listOf(account()),
          categories = listOf(category),
          tags = listOf(activeTag),
          merchantSuggestions = emptyList(),
          savedTransactions = emptyList(),
          onDismiss = {},
          onAmountChange = {},
          onTypeChange = {},
          onTransferChange = {},
          onSpendClassChange = {},
          onAccountChange = {},
          onDestinationChange = {},
          onCategoryChange = { selected = it },
          onTagToggle = {},
          onCreateTag = { _, _, _ -> },
          onDateChange = {},
          onMerchantChange = {},
          onNoteChange = {},
          onSaveAsFavouriteChange = {},
          onFavouriteLabelChange = {},
          onUseSaved = {},
          onSave = {},
          onDelete = {},
        )
      }
    }

    compose.onNodeWithText("No category").performScrollTo().performClick()

    assertNull(selected)
  }

  @Test
  fun an_archived_selected_tag_still_renders() {
    compose.setContent {
      ChiuTheme {
        AddTransactionSheet(
          form = form(categoryId = null).copy(tagIds = listOf("tag-old")),
          accounts = listOf(account()),
          categories = listOf(category),
          tags = listOf(activeTag, archivedTag),
          merchantSuggestions = emptyList(),
          savedTransactions = emptyList(),
          onDismiss = {},
          onAmountChange = {},
          onTypeChange = {},
          onTransferChange = {},
          onSpendClassChange = {},
          onAccountChange = {},
          onDestinationChange = {},
          onCategoryChange = {},
          onTagToggle = {},
          onCreateTag = { _, _, _ -> },
          onDateChange = {},
          onMerchantChange = {},
          onNoteChange = {},
          onSaveAsFavouriteChange = {},
          onFavouriteLabelChange = {},
          onUseSaved = {},
          onSave = {},
          onDelete = {},
        )
      }
    }

    compose.onNodeWithText("Old").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun the_picker_offers_active_tags_and_hides_archived_ones() {
    compose.setContent {
      ChiuTheme {
        AddTransactionSheet(
          form = form(categoryId = null),
          accounts = listOf(account()),
          categories = listOf(category),
          tags = listOf(activeTag, archivedTag),
          merchantSuggestions = emptyList(),
          savedTransactions = emptyList(),
          onDismiss = {},
          onAmountChange = {},
          onTypeChange = {},
          onTransferChange = {},
          onSpendClassChange = {},
          onAccountChange = {},
          onDestinationChange = {},
          onCategoryChange = {},
          onTagToggle = {},
          onCreateTag = { _, _, _ -> },
          onDateChange = {},
          onMerchantChange = {},
          onNoteChange = {},
          onSaveAsFavouriteChange = {},
          onFavouriteLabelChange = {},
          onUseSaved = {},
          onSave = {},
          onDelete = {},
        )
      }
    }

    compose.onNodeWithText("More details").performScrollTo().performClick()
    compose.onNodeWithText("Add tag").performScrollTo().performClick()

    compose.onNodeWithText("Work").assertIsDisplayed()
    compose.onNodeWithText("Old").assertDoesNotExist()
  }

  @Test
  fun save_stays_on_screen_at_200_percent_font_scale() {
    compose.setContent {
      val base = LocalDensity.current
      CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = 2f)) {
        ChiuTheme {
          AddTransactionSheet(
            form = form(categoryId = null),
            accounts = listOf(account()),
            categories = listOf(category),
            tags = listOf(activeTag),
            merchantSuggestions = emptyList(),
            savedTransactions = emptyList(),
            onDismiss = {},
            onAmountChange = {},
            onTypeChange = {},
            onTransferChange = {},
            onSpendClassChange = {},
            onAccountChange = {},
            onDestinationChange = {},
            onCategoryChange = {},
            onTagToggle = {},
            onCreateTag = { _, _, _ -> },
            onDateChange = {},
            onMerchantChange = {},
            onNoteChange = {},
            onSaveAsFavouriteChange = {},
            onFavouriteLabelChange = {},
            onUseSaved = {},
            onSave = {},
            onDelete = {},
          )
        }
      }
    }

    compose.onNodeWithText("Save").assertIsDisplayed()
  }

  @Test
  fun saved_chip_clears_focus_and_date_picker_does_not_leave_keyboard_open() {
    compose.setContent {
      ChiuTheme {
        AddTransactionSheet(
          form = form(categoryId = null).copy(note = "Existing note"),
          accounts = listOf(account()),
          categories = listOf(category),
          tags = listOf(activeTag),
          merchantSuggestions = emptyList(),
          savedTransactions =
            listOf(
              SavedTransaction(
                id = "saved-coffee",
                label = "Morning coffee",
                accountId = "bank",
                categoryId = "food",
                amountMinorUnits = 25_000,
                type = com.chiu.finance.domain.account.TransactionType.EXPENSE,
              )
            ),
          onDismiss = {},
          onAmountChange = {},
          onTypeChange = {},
          onTransferChange = {},
          onSpendClassChange = {},
          onAccountChange = {},
          onDestinationChange = {},
          onCategoryChange = {},
          onTagToggle = {},
          onCreateTag = { _, _, _ -> },
          onDateChange = {},
          onMerchantChange = {},
          onNoteChange = {},
          onSaveAsFavouriteChange = {},
          onFavouriteLabelChange = {},
          onUseSaved = {},
          onSave = {},
          onDelete = {},
        )
      }
    }
    compose.waitForIdle()
    compose.onNodeWithTag("add-amount").performClick()
    compose.onNodeWithTag("add-amount").assertIsFocused()

    compose.onNodeWithText("Morning coffee").performClick()
    compose.onNodeWithTag("add-amount").assertIsNotFocused()

    compose.onNodeWithTag("add-amount").performClick()
    compose.onNodeWithTag("add-amount").assertIsFocused()
    compose.onNodeWithTag("add-date").performScrollTo().performClick()
    compose.onNodeWithText("Cancel").assertIsDisplayed()
    compose.onNodeWithTag("add-amount").assertIsNotFocused()
  }

  @Test
  fun tapping_the_merchant_field_accepts_the_inline_completion() {
    var merchant = "rick"
    compose.setContent {
      ChiuTheme {
        AddTransactionSheet(
          form = form(categoryId = null).copy(merchant = merchant),
          accounts = listOf(account()),
          categories = listOf(category),
          tags = listOf(activeTag),
          merchantSuggestions = listOf("Rickshaw", "Rick's Cafe"),
          savedTransactions = emptyList(),
          onDismiss = {},
          onAmountChange = {},
          onTypeChange = {},
          onTransferChange = {},
          onSpendClassChange = {},
          onAccountChange = {},
          onDestinationChange = {},
          onCategoryChange = {},
          onTagToggle = {},
          onCreateTag = { _, _, _ -> },
          onDateChange = {},
          onMerchantChange = { merchant = it },
          onNoteChange = {},
          onSaveAsFavouriteChange = {},
          onFavouriteLabelChange = {},
          onUseSaved = {},
          onSave = {},
          onDelete = {},
          merchantCandidates =
            listOf(com.chiu.finance.domain.merchant.MerchantCandidate("Rickshaw", 4, 20)),
        )
      }
    }

    compose.onNodeWithTag("add-merchant").performScrollTo().performClick()
    compose.waitForIdle()

    assertEquals("Rickshaw", merchant)
  }

  @Test
  fun active_completion_candidate_is_not_repeated_as_a_chip() {
    compose.setContent {
      ChiuTheme {
        AddTransactionSheet(
          form = form(categoryId = null).copy(merchant = "rick"),
          accounts = listOf(account()),
          categories = listOf(category),
          tags = listOf(activeTag),
          merchantSuggestions = listOf("Rickshaw", "Rick's Cafe"),
          savedTransactions = emptyList(),
          onDismiss = {},
          onAmountChange = {},
          onTypeChange = {},
          onTransferChange = {},
          onSpendClassChange = {},
          onAccountChange = {},
          onDestinationChange = {},
          onCategoryChange = {},
          onTagToggle = {},
          onCreateTag = { _, _, _ -> },
          onDateChange = {},
          onMerchantChange = {},
          onNoteChange = {},
          onSaveAsFavouriteChange = {},
          onFavouriteLabelChange = {},
          onUseSaved = {},
          onSave = {},
          onDelete = {},
          merchantCandidates =
            listOf(com.chiu.finance.domain.merchant.MerchantCandidate("Rickshaw", 4, 20)),
        )
      }
    }

    compose.waitForIdle()
    compose.onNodeWithText("Rick's Cafe").performScrollTo().assertIsDisplayed()
    assertTrue(
      compose.onAllNodesWithText("Rickshaw").fetchSemanticsNodes().isEmpty(),
    )
  }

  private fun account() =
    Account(
      id = "bank",
      name = "Bank",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 0,
    )

  private fun form(categoryId: String?) =
    AddTransactionForm(
      amountInput = "250",
      accountId = "bank",
      categoryId = categoryId,
      date = LocalDate.now(),
    )
}
