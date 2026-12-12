package com.chiu.finance.ui.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.core.ui.LocalPrivacyToggle
import com.chiu.finance.domain.preferences.ThemeMode
import com.chiu.finance.testing.FakeLocalDataRepository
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
  private val resetter = FakeLocalDataRepository()

  @Test
  fun choosing_dark_writes_the_theme_preference() {
    val viewModel = SettingsViewModel(repository, resetter)
    compose.setContent {
      ChiuTheme {
        SettingsScreen(
          viewModel = viewModel,
          onOpenCategories = {},
          onOpenTags = {},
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
    val viewModel = SettingsViewModel(repository, resetter)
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
            onOpenTags = {},
            onBack = {},
          )
        }
      }
    }

    compose.onNodeWithContentDescription("Hide amounts").performClick()
    assertTrue(toggled)
  }

  @Test
  fun deleting_all_data_requires_confirmation_and_calls_the_resetter() {
    val viewModel = SettingsViewModel(repository, resetter)
    compose.setContent {
      ChiuTheme {
        SettingsScreen(
          viewModel = viewModel,
          onOpenCategories = {},
          onOpenTags = {},
          onBack = {},
        )
      }
    }

    compose.onNodeWithTag("delete-all-data").performScrollTo().performClick()
    compose.onNodeWithTag("confirm-delete-all").performClick()

    compose.waitUntil(5_000) { resetter.deleteCalls == 1 }
  }

  @Test
  fun settings_opens_tags() {
    val viewModel = SettingsViewModel(repository, resetter)
    var opened = false
    compose.setContent {
      ChiuTheme {
        SettingsScreen(
          viewModel = viewModel,
          onOpenCategories = {},
          onOpenTags = { opened = true },
          onBack = {},
        )
      }
    }

    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Tags").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("tags-card").performScrollTo().performClick()
    assertTrue(opened)
  }
}
