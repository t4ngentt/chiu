package com.chiu.finance.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SheetContractTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun dismiss_decisions_guard_saving_closing_and_dirty_drafts() {
    assertEquals(SheetDismissDecision.Ignore, sheetDismissDecision(false, true, false))
    assertEquals(SheetDismissDecision.Ignore, sheetDismissDecision(true, false, true))
    assertEquals(SheetDismissDecision.ConfirmDiscard, sheetDismissDecision(true, false, false))
    assertEquals(SheetDismissDecision.Dismiss, sheetDismissDecision(false, false, false))
  }

  @Test
  fun retained_sheet_holds_its_state_while_closing_until_hidden() {
    var current by mutableStateOf<String?>("Draft")
    lateinit var retained: RetainedSheetState<String>
    compose.setContent {
      ChiuTheme {
        retained = rememberRetainedSheetState(current)
        Text(
          text = retained.state ?: "None",
          modifier = Modifier.testTag("retained-state"),
        )
        Text(
          text = if (retained.closing) "Closing" else "Open",
          modifier = Modifier.testTag("retained-closing"),
        )
      }
    }
    compose.onNodeWithTag("retained-state").assertIsDisplayed()
    compose.onNodeWithText("Draft").assertIsDisplayed()
    assertFalse(retained.closing)

    current = null
    compose.waitForIdle()
    compose.onNodeWithText("Draft").assertIsDisplayed()
    compose.onNodeWithText("Closing").assertIsDisplayed()
    assertTrue(retained.closing)

    retained.clear()
    compose.waitForIdle()
    compose.onNodeWithText("None").assertIsDisplayed()
    assertFalse(retained.closing)
  }

  @Test
  fun save_button_disables_and_shows_a_spinner_while_saving() {
    var clicked = 0
    compose.setContent {
      ChiuTheme {
        ChiuSaveButton(
          isSaving = true,
          onClick = { clicked++ },
          modifier = Modifier.testTag("save"),
        ) {
          Text("Saving")
        }
      }
    }

    compose.onNodeWithTag("save").assertIsNotEnabled()
    compose.onNodeWithTag("chiu-save-spinner", useUnmergedTree = true).assertIsDisplayed()
    assertEquals(0, clicked)
  }
}
