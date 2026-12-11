package com.chiu.finance.ui.onboarding

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import com.chiu.finance.domain.preferences.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class OnboardingScreenTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun skip_from_welcome_completes_the_flow() {
    var skipped = false
    setLayout(OnboardingContent(step = OnboardingStep.WELCOME), onSkip = { skipped = true })

    compose.onNodeWithText("Skip").performClick()

    assertTrue(skipped)
  }

  @Test
  @Config(sdk = [35], qualifiers = "w360dp-h640dp")
  fun welcome_actions_survive_200_percent_font_scale() {
    compose.setContent {
      val base = LocalDensity.current
      CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = 2f)) {
        OnboardingLayout(
          content = OnboardingContent(step = OnboardingStep.WELCOME),
          onThemeChange = {},
          onCurrencyChange = {},
          onGroupingChange = {},
          onNext = {},
          onBack = {},
          onSkip = {},
          onNameChange = {},
          onTypeChange = {},
          onOpeningChange = {},
          onAddAccount = {},
          onSkipAccount = {},
          onFinish = {},
        )
      }
    }

    compose.onNodeWithText("Get started").performScrollTo().assertIsDisplayed()
    compose.onNodeWithText("Your money, in focus.").assertIsDisplayed()
  }

  @Test
  fun appearance_choice_updates_staged_theme() {
    var content by mutableStateOf(OnboardingContent(step = OnboardingStep.WELCOME))
    compose.setContent {
      OnboardingLayout(
        content = content,
        onThemeChange = { content = content.copy(themeMode = it) },
        onCurrencyChange = {},
        onGroupingChange = {},
        onNext = {},
        onBack = {},
        onSkip = {},
        onNameChange = {},
        onTypeChange = {},
        onOpeningChange = {},
        onAddAccount = {},
        onSkipAccount = {},
        onFinish = {},
      )
    }

    compose.onNodeWithText("Dark").performClick()

    assertEquals(ThemeMode.DARK, content.themeMode)
  }

  private fun setLayout(content: OnboardingContent, onSkip: () -> Unit) {
    compose.setContent {
      OnboardingLayout(
        content = content,
        onThemeChange = {},
        onCurrencyChange = {},
        onGroupingChange = {},
        onNext = {},
        onBack = {},
        onSkip = onSkip,
        onNameChange = {},
        onTypeChange = {},
        onOpeningChange = {},
        onAddAccount = {},
        onSkipAccount = {},
        onFinish = {},
      )
    }
  }
}
