package com.chiu.finance.ui.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.core.ui.LocalPrivacyToggle
import com.chiu.finance.domain.preferences.ThemeMode
import com.chiu.finance.testing.FakePreferencesRepository
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SettingsScreenTest {

  @get:Rule val compose = createComposeRule()

  private val repository = FakePreferencesRepository()

  @Test
  fun choosing_dark_writes_the_theme_preference() {
    val viewModel = SettingsViewModel(repository)
    compose.setContent {
      ChiuTheme {
        SettingsScreen(
          viewModel = viewModel,
          onOpenCategories = {},
          onBack = {},
        )
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Appearance").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Dark").performClick()
    compose.waitUntil(5_000) { repository.themeChanges.contains(ThemeMode.DARK) }
  }

  @Test
  fun the_top_bar_eye_toggles_privacy() {
    val viewModel = SettingsViewModel(repository)
    var toggled = false
    compose.setContent {
      ChiuTheme {
        CompositionLocalProvider(
          LocalPrivacy provides false,
          LocalPrivacyToggle provides { toggled = true },
        ) {
          SettingsScreen(
            viewModel = viewModel,
            onOpenCategories = {},
            onBack = {},
          )
        }
      }
    }

    compose.onNodeWithContentDescription("Hide amounts").performClick()
    assertTrue(toggled)
  }
}
