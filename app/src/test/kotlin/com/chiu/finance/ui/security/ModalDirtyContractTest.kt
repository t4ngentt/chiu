package com.chiu.finance.ui.security

import androidx.activity.ComponentActivity
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalMaterial3Api::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ModalDirtyContractTest {

  @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun changed_sheet_asks_before_discarding_and_keep_editing_preserves_it() {
    var signature by mutableStateOf("original")
    var dismissed = 0
    compose.setContent {
      ChiuTheme {
        ChiuModalBottomSheet(
          onDismissRequest = { dismissed++ },
          dirtyKey = "account-new",
          dirtySignature = signature,
        ) {
          Text("Editor body")
        }
      }
    }
    compose.waitForIdle()
    compose.onNodeWithText("Editor body").assertExists()

    signature = "changed"
    compose.waitForIdle()
    compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
    compose.waitForIdle()

    compose.onNodeWithText("Discard changes?").assertExists()
    assertEquals(0, dismissed)

    compose.onNodeWithText("Keep editing").performClick()
    compose.waitForIdle()
    compose.onNodeWithText("Discard changes?").assertDoesNotExist()
    assertEquals(0, dismissed)
    compose.onNodeWithText("Editor body").assertExists()
  }

  @Test
  fun unchanged_sheet_dismisses_without_a_warning_and_discard_confirms() {
    var signature by mutableStateOf("original")
    var dismissed = 0
    compose.setContent {
      ChiuTheme {
        ChiuModalBottomSheet(
          onDismissRequest = { dismissed++ },
          dirtyKey = "account-new",
          dirtySignature = signature,
        ) {
          Text("Editor body")
        }
      }
    }
    compose.waitForIdle()

    signature = "changed"
    compose.waitForIdle()
    compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
    compose.waitForIdle()
    compose.onNodeWithText("Discard changes?").assertExists()
    assertEquals(0, dismissed)

    compose.onNodeWithText("Discard").performClick()
    compose.waitForIdle()
    assertEquals(1, dismissed)
    compose.onNodeWithText("Discard changes?").assertDoesNotExist()
  }
}
