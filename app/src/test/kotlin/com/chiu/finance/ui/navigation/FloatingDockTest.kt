package com.chiu.finance.ui.navigation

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
}
