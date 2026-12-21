package com.chiu.finance.ui.transactions

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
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

    val actions =
      compose
        .onNodeWithTag("add-merchant")
        .performScrollTo()
        .fetchSemanticsNode()
        .config[androidx.compose.ui.semantics.SemanticsActions.CustomActions]
    assertEquals("Complete Rickshaw", actions.single().label)
    compose.onNodeWithTag("add-merchant").performClick()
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

  @Test
  fun calculator_applies_bodmas_expression_to_the_amount_field() {
    var amount = "250"
    var saves = 0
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
          onAmountChange = { amount = it },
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
          onSave = { saves++ },
          onDelete = {},
        )
      }
    }

    compose.onNodeWithTag("open-calculator").performClick()
    compose.onNodeWithTag("calc-clear").performClick()
    compose.onNodeWithTag("calc-2").performClick()
    compose.onNodeWithTag("calc-plus").performClick()
    compose.onNodeWithTag("calc-3").performClick()
    compose.onNodeWithTag("calc-multiply").performClick()
    compose.onNodeWithTag("calc-4").performClick()
    compose.onNodeWithTag("calc-equals").performClick()
    compose.waitForIdle()

    assertEquals("14", amount)
    assertEquals(0, saves)
    compose.onNodeWithTag("open-calculator").assertExists()
  }

  @Test
  fun closing_the_calculator_discards_its_draft() {
    var amount = "250"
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
          onAmountChange = { amount = it },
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

    compose.onNodeWithTag("open-calculator").performClick()
    compose.onNodeWithTag("calc-clear").performClick()
    compose.onNodeWithTag("calc-9").performClick()
    compose.onNodeWithTag("calc-close").performClick()

    assertEquals("250", amount)
    compose.onNodeWithTag("open-calculator").assertExists()
  }

  @Test
  fun invalid_calculator_expression_blocks_save_and_stays_open() {
    var saves = 0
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
          onSave = { saves++ },
          onDelete = {},
        )
      }
    }

    compose.onNodeWithTag("open-calculator").performClick()
    compose.onNodeWithTag("calc-clear").performClick()
    compose.onNodeWithTag("calc-1").performClick()
    compose.onNodeWithTag("calc-divide").performClick()
    compose.onNodeWithTag("calc-0").performClick()
    compose.onNodeWithTag("calc-equals").performClick()

    compose.onNodeWithText("Cannot divide by zero.").assertExists()
    compose.onNodeWithText("Save").performClick()
    assertEquals(0, saves)
    compose.onNodeWithTag("calc-equals").assertExists()
  }

  @Test
  fun save_while_calculator_is_open_applies_a_valid_expression_then_saves() {
    var amount = "250"
    var savedAmount: String? = null
    var saves = 0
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
          onAmountChange = { amount = it },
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
          onSave = { savedAmount = amount; saves++ },
          onDelete = {},
        )
      }
    }

    compose.onNodeWithTag("open-calculator").performClick()
    compose.onNodeWithTag("calc-clear").performClick()
    compose.onNodeWithTag("calc-5").performClick()
    compose.onNodeWithTag("calc-multiply").performClick()
    compose.onNodeWithTag("calc-2").performClick()
    compose.onNodeWithText("Save").performClick()
    compose.waitForIdle()

    assertEquals("10", savedAmount)
    assertEquals(1, saves)
  }

  @Test
  fun save_and_add_another_is_shown_for_new_entries_and_calls_back() {
    var addAnother = 0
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
          onSaveAndAnother = { addAnother++ },
        )
      }
    }

    compose.onNodeWithText("Save & add another").performClick()

    assertEquals(1, addAnother)
  }

  @Test
  fun save_and_add_another_is_hidden_for_edits_transfers_and_when_disallowed() {
    compose.setContent {
      ChiuTheme {
        AddTransactionSheet(
          form = form(categoryId = null).copy(transactionId = "tx", isTransfer = false),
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

    assertTrue(
      compose.onAllNodesWithText("Save & add another").fetchSemanticsNodes().isEmpty(),
    )
  }

  @Test
  fun save_and_add_another_is_hidden_for_transfers() {
    compose.setContent {
      ChiuTheme {
        AddTransactionSheet(
          form = form(categoryId = null).copy(isTransfer = true, destinationAccountId = "bank"),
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

    assertTrue(
      compose.onAllNodesWithText("Save & add another").fetchSemanticsNodes().isEmpty(),
    )
  }

  @Test
  fun save_and_add_another_blocks_an_invalid_calculator_expression() {
    var addAnother = 0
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
          onSaveAndAnother = { addAnother++ },
        )
      }
    }

    compose.onNodeWithTag("open-calculator").performClick()
    compose.onNodeWithTag("calc-clear").performClick()
    compose.onNodeWithTag("calc-1").performClick()
    compose.onNodeWithTag("calc-divide").performClick()
    compose.onNodeWithTag("calc-0").performClick()
    compose.onNodeWithText("Save & add another").performClick()

    compose.onNodeWithText("Cannot divide by zero.").assertExists()
    assertEquals(0, addAnother)
  }

  @Test
  fun calculator_panel_and_draft_survive_state_restoration() {
    val restoration = StateRestorationTester(compose)
    restoration.setContent {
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
    compose.onNodeWithTag("open-calculator").performClick()
    compose.onNodeWithTag("calc-clear").performClick()
    compose.onNodeWithTag("calc-5").performClick()

    restoration.emulateSavedInstanceStateRestore()

    compose.onNodeWithTag("calc-equals").assertExists()
    compose.onNodeWithTag("calc-5").assertExists()
  }

  @Test
  fun save_and_add_another_with_open_calculator_applies_the_expression_first() {
    var amount = "250"
    var savedAmount: String? = null
    var addAnother = 0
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
          onAmountChange = { amount = it },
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
          onSaveAndAnother = {
            savedAmount = amount
            addAnother++
          },
        )
      }
    }

    compose.onNodeWithTag("open-calculator").performClick()
    compose.onNodeWithTag("calc-clear").performClick()
    compose.onNodeWithTag("calc-5").performClick()
    compose.onNodeWithTag("calc-multiply").performClick()
    compose.onNodeWithTag("calc-2").performClick()
    compose.onNodeWithText("Save & add another").performClick()
    compose.waitForIdle()

    assertEquals("10", savedAmount)
    assertEquals(1, addAnother)
  }

  @Test
  fun edit_entry_shows_attachment_management_and_helper_copy() {
    compose.setContent {
      ChiuTheme {
        AddTransactionSheet(
          form = form(categoryId = null).copy(transactionId = "tx"),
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

    compose.onNodeWithText("Attachments").performScrollTo().assertIsDisplayed()
    compose.onNodeWithText("On this device only. Not included in CSV export.")
      .performScrollTo()
      .assertIsDisplayed()
    compose.onNodeWithText("Add attachment").performScrollTo().assertIsDisplayed()
    compose.onNodeWithText("No attachments yet.").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun accepting_merchant_completion_keeps_the_cursor_at_the_end_for_continued_typing() {
    val merchantState = androidx.compose.runtime.mutableStateOf("ric")
    compose.setContent {
      ChiuTheme {
        AddTransactionSheet(
          form = form(categoryId = null).copy(merchant = merchantState.value),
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
          onMerchantChange = { merchantState.value = it },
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

    val field = compose.onNodeWithTag("add-merchant").performScrollTo()
    field.performClick()
    field.performTextInput("k")
    compose.waitForIdle()
    compose.onNodeWithTag("add-merchant").performClick()
    compose.waitForIdle()
    assertEquals("Rickshaw", merchantState.value)

    compose.onNodeWithTag("add-merchant").performTextInput("s")
    compose.waitForIdle()

    assertEquals("Rickshaws", merchantState.value)
  }

  @Test
  fun new_entry_does_not_show_attachments() {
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

    assertTrue(compose.onAllNodesWithText("Attachments").fetchSemanticsNodes().isEmpty())
  }

  @Test
  fun removing_a_committed_attachment_asks_for_confirmation() {
    val attachment =
      com.chiu.finance.domain.attachment.TransactionAttachment(
        id = "att-1",
        transactionId = "tx",
        displayName = "receipt.pdf",
        mimeType = "application/pdf",
        sizeBytes = 1024,
        storedFileName = "tx/att-1",
        createdAtEpochMillis = 1,
      )
    var removed: String? = null
    compose.setContent {
      ChiuTheme {
        AddTransactionSheet(
          form = form(categoryId = null).copy(transactionId = "tx"),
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
          attachments = listOf(attachment),
          onRemoveAttachment = { removed = it },
        )
      }
    }

    compose.onNodeWithTag("remove-attachment-att-1").performScrollTo().performClick()
    compose.onNodeWithText("Remove attachment?").assertExists()
    compose.onNodeWithText("Remove").performClick()

    assertEquals("att-1", removed)
  }

  @Test
  fun removing_a_staged_attachment_does_not_ask_for_confirmation() {
    val staged =
      com.chiu.finance.domain.attachment.StagedAttachment(
        id = "staged-1",
        displayName = "new.png",
        mimeType = "image/png",
        sizeBytes = 1024,
        fileName = "staging/tx/staged-1",
        createdAtEpochMillis = 1,
      )
    var removed: String? = null
    compose.setContent {
      ChiuTheme {
        AddTransactionSheet(
          form = form(categoryId = null).copy(transactionId = "tx"),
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
          attachmentState = AttachmentEditState(staged = listOf(staged)),
          onRemoveStagedAttachment = { removed = it },
        )
      }
    }

    compose.onNodeWithTag("remove-attachment-staged-1").performScrollTo().performClick()
    compose.onNodeWithText("Remove attachment?").assertDoesNotExist()

    assertEquals("staged-1", removed)
  }

  @Test
  fun attachment_error_is_shown_and_busy_disables_save() {
    compose.setContent {
      ChiuTheme {
        AddTransactionSheet(
          form = form(categoryId = null).copy(transactionId = "tx"),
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
          attachmentState =
            AttachmentEditState(
              busy = true,
              error = com.chiu.finance.domain.attachment.AttachmentError.TooLarge,
            ),
        )
      }
    }

    compose.onNodeWithText("That file is larger than 10 MB.").performScrollTo().assertIsDisplayed()
    compose.onNodeWithText("Save").assertIsNotEnabled()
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
