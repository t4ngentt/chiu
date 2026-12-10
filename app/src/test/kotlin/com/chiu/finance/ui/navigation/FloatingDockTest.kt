package com.chiu.finance.ui.navigation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FloatingDockTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun dock_has_four_destinations_and_quick_add() {
    compose.setContent {
      ChiuTheme {
        FloatingDock(
          selected = DockDestination.HOME,
          onSelect = {},
          onQuickAdd = {},
        )
      }
    }

    compose.onNodeWithText("Home").assertIsDisplayed()
    compose.onNodeWithContentDescription("Transactions").assertIsDisplayed()
    compose.onNodeWithContentDescription("Budgets").assertIsDisplayed()
    compose.onNodeWithContentDescription("Calendar").assertIsDisplayed()
    compose.onNodeWithContentDescription("Quick add").assertIsDisplayed()
  }

  @Test
  @Config(sdk = [35], qualifiers = "w360dp-h640dp")
  fun dock_survives_200_percent_font_scale() {
    compose.setContent {
      val base = LocalDensity.current
      CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = 2f)) {
        ChiuTheme {
          FloatingDock(
            selected = DockDestination.HOME,
            onSelect = {},
            onQuickAdd = {},
          )
        }
      }
    }

    compose.onNodeWithContentDescription("Calendar").assertIsDisplayed()
    compose.onNodeWithContentDescription("Quick add").assertIsDisplayed()
    compose.onNodeWithContentDescription("Home").assertIsDisplayed()
  }
}
