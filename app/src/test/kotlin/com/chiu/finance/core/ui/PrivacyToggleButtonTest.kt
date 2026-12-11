package com.chiu.finance.core.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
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
class PrivacyToggleButtonTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun hidden_state_offers_to_show_amounts() {
    compose.setContent {
      ChiuTheme {
        CompositionLocalProvider(LocalPrivacy provides true) { PrivacyToggleButton() }
      }
    }

    compose.onNodeWithContentDescription("Show amounts").assertIsDisplayed()
  }

  @Test
  fun visible_state_offers_to_hide_amounts_and_invokes_the_toggle() {
    var toggled = false
    compose.setContent {
      ChiuTheme {
        CompositionLocalProvider(
          LocalPrivacy provides false,
          LocalPrivacyToggle provides { toggled = true },
        ) {
          PrivacyToggleButton()
        }
      }
    }

    compose.onNodeWithContentDescription("Hide amounts").performClick()
    assertTrue(toggled)
  }
}
