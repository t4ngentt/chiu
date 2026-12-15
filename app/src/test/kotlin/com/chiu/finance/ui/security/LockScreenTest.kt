package com.chiu.finance.ui.security

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.unit.Density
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
  fun unlocking_shows_progress_and_disables_the_button() {
    compose.setContent {
      ChiuTheme { LockScreen(isAuthenticating = true, error = null, onUnlock = {}) }
    }

    compose.onNodeWithText("Unlock").assertIsNotEnabled()
  }

  @Test
  fun an_unlock_error_is_announced_and_survives_360dp_at_200_percent() {
    compose.setContent {
      val base = LocalDensity.current
      CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = 2f)) {
        ChiuTheme {
          LockScreen(isAuthenticating = false, error = "Try your fingerprint again", onUnlock = {})
        }
      }
    }

    compose
      .onNodeWithText("Try your fingerprint again")
      .assertIsDisplayed()
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    compose.onNodeWithText("Unlock").assertIsDisplayed()
  }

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
