package com.chiu.finance.ui.navigation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.unit.Density
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Assert.assertEquals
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
    compose.onNodeWithContentDescription("Plan").assertIsDisplayed()
    compose.onNodeWithContentDescription("Calendar").assertIsDisplayed()
    compose.onNodeWithContentDescription("Quick add").assertIsDisplayed()
  }

  @Test
  fun the_selected_destination_exposes_tab_selected_semantics() {
    compose.setContent {
      ChiuTheme {
        FloatingDock(
          selected = DockDestination.HOME,
          onSelect = {},
          onQuickAdd = {},
        )
      }
    }

    compose
      .onNodeWithContentDescription("Home")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))
    compose
      .onNodeWithContentDescription("Plan")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, false))
  }

  @Test
  @Config(sdk = [35], qualifiers = "w360dp-h640dp")
  fun transactions_active_label_is_present_at_360dp() {
    compose.setContent {
      ChiuTheme {
        FloatingDock(
          selected = DockDestination.TRANSACTIONS,
          onSelect = {},
          onQuickAdd = {},
        )
      }
    }

    compose.onNodeWithText("Transactions").assertIsDisplayed()
    compose.onNodeWithContentDescription("Quick add").assertIsDisplayed()
  }

  @Test
  fun dock_selected_tab_semantics_and_moving_indicator_are_present() {
    var selected by mutableStateOf(DockDestination.HOME)
    compose.setContent {
      ChiuTheme {
        FloatingDock(
          selected = selected,
          onSelect = { selected = it },
          onQuickAdd = {},
        )
      }
    }
    compose.waitForIdle()
    compose.onNodeWithTag("dock-indicator").assertExists()
    compose
      .onNodeWithContentDescription("Home")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))

    compose.onNodeWithContentDescription("Transactions").performClick()
    compose.waitForIdle()

    assertEquals(DockDestination.TRANSACTIONS, selected)
    compose
      .onNodeWithContentDescription("Transactions")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))
    compose.onNodeWithTag("dock-indicator").assertExists()
  }

  @Test
  fun tapping_the_active_tab_remains_clickable() {
    var selected: DockDestination? = null
    compose.setContent {
      ChiuTheme {
        FloatingDock(
          selected = DockDestination.HOME,
          onSelect = { selected = it },
          onQuickAdd = {},
        )
      }
    }

    compose.onNodeWithContentDescription("Home").performClick()

    assertEquals(DockDestination.HOME, selected)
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
