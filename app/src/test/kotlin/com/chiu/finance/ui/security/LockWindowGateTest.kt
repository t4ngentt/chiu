package com.chiu.finance.ui.security

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalMaterial3Api::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LockWindowGateTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun lock_shell_provides_the_locked_state_to_content() {
    var observed = false
    compose.setContent {
      ChiuTheme {
        LockShell(
          locked = true,
          lockContent = { Text("Locked overlay") },
          content = { observed = LocalLocked.current },
        )
      }
    }

    assertTrue(observed)
  }

  @Test
  fun locked_state_suppresses_sheet_dialog_and_menu_windows() {
    compose.setContent {
      ChiuTheme {
        CompositionLocalProvider(LocalLocked provides true) {
          Box {
            ChiuModalBottomSheet(onDismissRequest = {}) { Text("Sheet body") }
            ChiuAlertDialog(
              onDismissRequest = {},
              title = { Text("Dialog title") },
              text = { Text("Dialog body") },
              confirmButton = { Text("Dialog confirm") },
            )
            ChiuDropdownMenu(expanded = true, onDismissRequest = {}) {
              Text("Menu item")
            }
          }
        }
      }
    }

    compose.onAllNodesWithText("Sheet body").assertCountEquals(0)
    compose.onAllNodesWithText("Dialog body").assertCountEquals(0)
    compose.onAllNodesWithText("Menu item").assertCountEquals(0)
  }

  @Test
  fun locking_hides_an_open_sheet_and_unlocking_restores_the_host_state() {
    var locked by mutableStateOf(false)
    compose.setContent {
      ChiuTheme {
        LockShell(
          locked = locked,
          lockContent = { Text("Locked overlay") },
          content = { ChiuModalBottomSheet(onDismissRequest = {}) { Text("Open sheet") } },
        )
      }
    }
    compose.onNodeWithText("Open sheet").assertExists()

    locked = true
    compose.waitForIdle()
    compose.onAllNodesWithText("Open sheet").assertCountEquals(0)
    compose.onNodeWithText("Locked overlay").assertExists()

    locked = false
    compose.waitForIdle()
    compose.onNodeWithText("Open sheet").assertExists()
  }
}
