package com.chiu.finance.ui.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ChiuErrorStateTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun error_state_explains_recovery_and_runs_retry() {
    var retried = false
    compose.setContent {
      ChiuTheme { ChiuErrorState(onRetry = { retried = true }) }
    }

    compose.onNodeWithText("Couldn’t load this right now").assertExists()
    compose.onNodeWithText("Retry").performClick()
    assertTrue(retried)
  }
}
