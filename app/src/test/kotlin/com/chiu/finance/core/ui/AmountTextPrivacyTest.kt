package com.chiu.finance.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AmountTextPrivacyTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun amounts_fail_closed_before_the_privacy_preference_loads() {
    compose.setContent {
      ChiuTheme { MaterialTheme { AmountText(1_00_00_000, Currencies.INR) } }
    }

    compose.onNodeWithContentDescription("Amount hidden").assertIsDisplayed()
  }

  @Test
  fun amounts_are_readable_when_privacy_is_off() {
    compose.setContent {
      ChiuTheme {
        CompositionLocalProvider(LocalPrivacy provides false) {
          AmountText(1_00_00_000, Currencies.INR)
        }
      }
    }

    compose.onNodeWithText("₹1,00,000").assertIsDisplayed()
  }

  @Test
  fun every_amount_blurs_when_privacy_is_on() {
    compose.setContent {
      ChiuTheme {
        CompositionLocalProvider(LocalPrivacy provides true) {
          androidx.compose.foundation.layout.Column {
            AmountText(1_00_00_000, Currencies.INR)
            AmountText(2_50_000, Currencies.INR)
          }
        }
      }
    }

    assertEquals(
      2,
      compose.onAllNodesWithContentDescription("Amount hidden").fetchSemanticsNodes().size,
    )
  }
}
