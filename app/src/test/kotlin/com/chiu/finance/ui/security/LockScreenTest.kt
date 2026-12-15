package com.chiu.finance.ui.security

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LockScreenTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun the_lock_screen_blocks_the_app_with_one_unlock_action() {
    compose.setContent {
      ChiuTheme { LockScreen(isAuthenticating = false, error = null, onUnlock = {}) }
    }

    compose.onNodeWithText("Chiu is locked").assertIsDisplayed()
    compose.onNodeWithContentDescription("Chiu").assertIsDisplayed()
    compose.onNodeWithText("Unlock").assertIsDisplayed()
  }
}
