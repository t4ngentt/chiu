package com.chiu.finance.ui.onboarding

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.unit.Density
import com.chiu.finance.domain.account.AccountType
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

  @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun welcome_shows_the_chu_mark() {
    setLayout(OnboardingContent(step = OnboardingStep.WELCOME), onSkip = {})

    compose.onNodeWithText("Chiu").assertIsDisplayed()
  }

  @Test
  fun theme_selection_exposes_radio_semantics() {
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
        onBiometricChange = {},
      )
    }

    compose
      .onNodeWithText("Dark")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, false))
    compose.onNodeWithText("Dark").performScrollTo().performClick()
    compose.waitForIdle()
    compose
      .onNodeWithText("Dark")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))
  }

  @Test
  fun account_step_reveals_credit_card_cycle_fields() {
    setLayout(
      OnboardingContent(step = OnboardingStep.ACCOUNT, type = AccountType.CREDIT_CARD),
      onSkip = {},
    )

    compose.onNodeWithText("Statement day").assertExists()
    compose.onNodeWithText("Due day").assertExists()
    compose.onNodeWithText("Minimum due %").assertExists()
  }

  @Test
  fun account_step_reveals_loan_emi_fields() {
    setLayout(
      OnboardingContent(step = OnboardingStep.ACCOUNT, type = AccountType.LOAN),
      onSkip = {},
    )

    compose.onNodeWithText("EMI amount").assertExists()
    compose.onNodeWithText("Tenure (months)").assertExists()
    compose.onNodeWithText("EMI day").assertExists()
  }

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
          onBiometricChange = {},
        )
      }
    }

    compose.onNodeWithText("Get started").assertIsDisplayed()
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
        onBiometricChange = {},
      )
    }

    compose.onNodeWithText("Dark").performScrollTo().performClick()
    compose.waitForIdle()

    assertEquals(ThemeMode.DARK, content.themeMode)
  }

  @Test
  fun the_progress_dots_announce_the_current_step() {
    setLayout(OnboardingContent(step = OnboardingStep.CURRENCY), onSkip = {})

    compose.onNodeWithContentDescription("Step 2 of 4").assertExists()
  }

  @Test
  fun the_ready_step_exposes_an_optional_biometric_switch() {
    var biometric: Boolean? = null
    setLayout(
      OnboardingContent(step = OnboardingStep.READY),
      onSkip = {},
      onBiometricChange = { biometric = it },
    )

    compose.onNodeWithTag("onboarding-biometric").performScrollTo().performClick()

    assertEquals(true, biometric)
  }

  @Test
  fun onboarding_system_back_steps_back_without_finishing_activity() {
    var content by mutableStateOf(OnboardingContent(step = OnboardingStep.CURRENCY))
    compose.setContent {
      OnboardingLayout(
        content = content,
        onThemeChange = {},
        onCurrencyChange = {},
        onGroupingChange = {},
        onNext = {},
        onBack = { content = content.copy(step = OnboardingStep.WELCOME) },
        onSkip = {},
        onNameChange = {},
        onTypeChange = {},
        onOpeningChange = {},
        onAddAccount = {},
        onSkipAccount = {},
        onFinish = {},
        onBiometricChange = {},
      )
    }
    compose.onNodeWithText("How do you think about money?").assertExists()

    compose.runOnUiThread {
      compose.activity.onBackPressedDispatcher.onBackPressed()
    }
    compose.waitForIdle()

    compose.onNodeWithText("Your money, in focus.").assertExists()
    assertTrue(!compose.activity.isFinishing)
  }

  @Test
  fun onboarding_double_tap_during_transition_does_not_skip_a_step() {
    var content by mutableStateOf(OnboardingContent(step = OnboardingStep.WELCOME))
    var advances = 0
    compose.mainClock.autoAdvance = false
    compose.setContent {
      OnboardingLayout(
        content = content,
        onThemeChange = {},
        onCurrencyChange = {},
        onGroupingChange = {},
        onNext = {
          advances++
          content =
            content.copy(
              step =
                when (content.step) {
                  OnboardingStep.WELCOME -> OnboardingStep.CURRENCY
                  OnboardingStep.CURRENCY -> OnboardingStep.ACCOUNT
                  OnboardingStep.ACCOUNT -> OnboardingStep.READY
                  OnboardingStep.READY -> OnboardingStep.READY
                }
            )
        },
        onBack = {},
        onSkip = {},
        onNameChange = {},
        onTypeChange = {},
        onOpeningChange = {},
        onAddAccount = {},
        onSkipAccount = {},
        onFinish = {},
        onBiometricChange = {},
      )
    }
    compose.mainClock.advanceTimeByFrame()
    compose.onNodeWithText("Get started").performClick()
    compose.mainClock.advanceTimeBy(32)
    compose.onNodeWithText("Continue").assertIsNotEnabled()
    compose.mainClock.advanceTimeBy(1000)
    compose.waitForIdle()
    assertEquals(1, advances)
    assertEquals(OnboardingStep.CURRENCY, content.step)
  }


  @Test
  fun account_name_error_is_announced_as_a_live_region() {
    setLayout(
      OnboardingContent(step = OnboardingStep.ACCOUNT, error = OnboardingError.NameRequired),
      onSkip = {},
    )

    compose
      .onNodeWithText("Enter an account name first.")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
  }


  @Test
  fun credit_card_day_fields_use_a_picker() {
    var content by
      mutableStateOf(OnboardingContent(step = OnboardingStep.ACCOUNT, type = AccountType.CREDIT_CARD))
    compose.setContent {
      OnboardingLayout(
        content = content,
        onThemeChange = {},
        onCurrencyChange = {},
        onGroupingChange = {},
        onNext = {},
        onBack = {},
        onSkip = {},
        onNameChange = {},
        onTypeChange = {},
        onOpeningChange = {},
        onStatementDayChange = { content = content.copy(statementDayInput = it) },
        onDueDayChange = { content = content.copy(dueDayInput = it) },
        onAddAccount = {},
        onSkipAccount = {},
        onFinish = {},
        onBiometricChange = {},
      )
    }

    compose.onNodeWithTag("day-picker-Statement day").performScrollTo().performClick()
    compose.waitForIdle()
    compose.onNodeWithText("2").performClick()
    compose.waitForIdle()

    assertEquals("2", content.statementDayInput)
    compose.onNodeWithText("Statement day · Day 2").assertExists()
  }

  private fun setLayout(
    content: OnboardingContent,
    onSkip: () -> Unit,
    onBiometricChange: (Boolean) -> Unit = {},
  ) {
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
        onBiometricChange = onBiometricChange,
      )
    }
  }
}
