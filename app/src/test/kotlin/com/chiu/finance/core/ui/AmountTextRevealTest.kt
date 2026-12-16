package com.chiu.finance.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AmountTextRevealTest {

  @get:Rule val compose = createComposeRule()

  private val isBlurred = SemanticsMatcher.expectValue(AmountBlurred, true)
  private val isSharp = SemanticsMatcher.expectValue(AmountBlurred, false)

  @Test
  fun amount_text_does_not_blur_on_first_visible_composition() {
    compose.mainClock.autoAdvance = false
    compose.setContent {
      ChiuTheme {
        MaterialTheme {
          CompositionLocalProvider(LocalPrivacy provides false) {
            AmountText(1_00_00_000, Currencies.INR)
          }
        }
      }
    }

    compose.mainClock.advanceTimeBy(16)

    compose.onNodeWithText("₹1,00,000").assert(isSharp)
  }

  @Test
  fun reveal_animates_only_when_privacy_turns_off() {
    var hidden by mutableStateOf(true)
    compose.mainClock.autoAdvance = false
    compose.setContent {
      ChiuTheme {
        MaterialTheme {
          CompositionLocalProvider(LocalPrivacy provides hidden) {
            AmountText(1_00_00_000, Currencies.INR)
          }
        }
      }
    }

    compose.onNodeWithContentDescription("Amount hidden").assert(isBlurred)

    compose.runOnUiThread { hidden = false }
    compose.waitForIdle()
    compose.mainClock.advanceTimeBy(16)
    compose.onNodeWithText("₹1,00,000").assert(isBlurred)

    compose.mainClock.advanceTimeBy(500)
    compose.waitForIdle()
    compose.onNodeWithText("₹1,00,000").assert(isSharp)
  }

  @Test
  fun hiding_snaps_on_the_same_frame_without_animating() {
    var hidden by mutableStateOf(false)
    compose.mainClock.autoAdvance = false
    compose.setContent {
      ChiuTheme {
        MaterialTheme {
          CompositionLocalProvider(LocalPrivacy provides hidden) {
            AmountText(1_00_00_000, Currencies.INR)
          }
        }
      }
    }

    compose.mainClock.advanceTimeBy(16)
    compose.onNodeWithText("₹1,00,000").assert(isSharp)

    compose.runOnUiThread { hidden = true }
    compose.waitForIdle()
    compose.mainClock.advanceTimeBy(16)
    compose.waitForIdle()
    compose.onNodeWithContentDescription("Amount hidden").assert(isBlurred)
  }

  @Test
  fun reveal_policy_only_animates_a_real_hidden_to_visible_transition() {
    assertFalse(shouldAnimateAmountReveal(wasHidden = false, hidden = false))
    assertFalse(shouldAnimateAmountReveal(wasHidden = true, hidden = true))
    assertFalse(shouldAnimateAmountReveal(wasHidden = false, hidden = true))
    assertTrue(shouldAnimateAmountReveal(wasHidden = true, hidden = false))
  }
}
