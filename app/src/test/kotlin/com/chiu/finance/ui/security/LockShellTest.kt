package com.chiu.finance.ui.security

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LockShellTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun lock_unlock_keeps_filter_state_without_refocusing_the_keyboard() {
    var locked by mutableStateOf(false)
    var focused = false
    compose.setContent {
      ChiuTheme {
        LockShell(
          locked = locked,
          lockContent = { Text("Locked") },
          content = {
            Column {
              var query by remember { mutableStateOf("Food") }
              OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier =
                  Modifier.testTag("filter-field").onFocusChanged { focused = it.isFocused },
              )
            }
          },
        )
      }
    }
    compose.onNodeWithTag("filter-field").performClick()
    compose.waitForIdle()
    compose.onNodeWithTag("filter-field").assertIsFocused()

    locked = true
    compose.waitForIdle()
    locked = false
    compose.waitForIdle()

    compose.onNodeWithTag("filter-field").assertIsNotFocused()
    compose.onNodeWithText("Food").assertExists()
    org.junit.Assert.assertFalse(focused)
  }

  @Test
  fun locking_and_unlocking_keeps_the_shell_state() {
    var locked by mutableStateOf(false)
    compose.setContent {
      ChiuTheme {
        LockShell(
          locked = locked,
          lockContent = { Text("Locked") },
          content = {
            var count by androidx.compose.runtime.remember { mutableStateOf(0) }
            Button(onClick = { count += 1 }) { Text("Increment") }
            Text("Count $count")
          },
        )
      }
    }

    compose.onNodeWithText("Increment").performClick()
    compose.onNodeWithText("Count 1").assertExists()
    locked = true
    compose.waitForIdle()
    compose.onNodeWithText("Locked").assertExists()
    compose.onNodeWithText("Increment").assertDoesNotExist()
    locked = false
    compose.waitForIdle()
    compose.onNodeWithText("Count 1").assertExists()
  }
}
