package com.chiu.finance.ui.settings

import android.app.KeyguardManager
import android.Manifest
import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.core.ui.LocalPrivacyToggle
import com.chiu.finance.domain.preferences.LockTimeout
import com.chiu.finance.domain.preferences.ThemeMode
import com.chiu.finance.testing.FakeLocalDataRepository
import com.chiu.finance.testing.FakePreferencesRepository
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Assert.assertEquals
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
    val viewModel = SettingsViewModel(repository, resetter, com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())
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
    compose.onNodeWithText("Dark").performScrollTo().performClick()
    compose.waitUntil(5_000) { repository.themeChanges.contains(ThemeMode.DARK) }
  }

  @Test
  fun the_top_bar_eye_toggles_privacy() {
    val viewModel = SettingsViewModel(repository, resetter, com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())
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
  fun the_bills_card_opens_recurring_bills() {
    val viewModel = SettingsViewModel(repository, resetter, com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())
    var opened = false
    compose.setContent {
      ChiuTheme {
        SettingsScreen(
          viewModel = viewModel,
          onOpenCategories = {},
          onOpenTags = {},
          onOpenBills = { opened = true },
          onBack = {},
        )
      }
    }

    compose.waitUntil(5_000) {
      compose.onAllNodesWithTag("bills-card").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("bills-card").performScrollTo().performClick()

    compose.waitUntil(5_000) { opened }
  }

  @Test
  fun the_biometric_switch_writes_the_preference() {
    val viewModel = SettingsViewModel(repository, resetter, com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())
    org.robolectric.Shadows.shadowOf(
      ApplicationProvider.getApplicationContext<Context>()
        .getSystemService(KeyguardManager::class.java)
    ).setIsDeviceSecure(true)
    compose.setContent {
      ChiuTheme { SettingsScreen(viewModel = viewModel, onOpenCategories = {}, onOpenTags = {}, onBack = {}) }
    }

    compose.waitUntil(5_000) {
      compose.onAllNodesWithTag("biometric-lock").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("biometric-lock").performScrollTo().performClick()

    compose.waitUntil(5_000) { repository.biometricChanges.contains(true) }
  }

  @Test
  fun disabling_biometrics_also_waits_for_confirmation() {
    repository.preferences.value =
      repository.preferences.value.copy(biometricLock = true)
    val viewModel = SettingsViewModel(repository, resetter, com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())
    org.robolectric.Shadows.shadowOf(
      ApplicationProvider.getApplicationContext<Context>()
        .getSystemService(KeyguardManager::class.java)
    ).setIsDeviceSecure(true)
    var requests = 0
    var pending: (() -> Unit)? = null
    compose.setContent {
      ChiuTheme {
        SettingsScreen(
          viewModel = viewModel,
          onOpenCategories = {},
          onOpenTags = {},
          onBack = {},
          onBiometricAuth = {
            requests += 1
            pending = it
          },
        )
      }
    }

    compose.waitUntil(5_000) {
      compose.onAllNodesWithTag("biometric-lock").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("biometric-lock").performScrollTo().performClick()
    assertEquals(1, requests)
    assertTrue(repository.biometricChanges.isEmpty())

    pending!!.invoke()
    compose.waitUntil(5_000) { repository.biometricChanges.contains(false) }
  }

  @Test
  fun biometric_changes_wait_for_confirmation() {
    val viewModel = SettingsViewModel(repository, resetter, com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())
    org.robolectric.Shadows.shadowOf(
      ApplicationProvider.getApplicationContext<Context>()
        .getSystemService(KeyguardManager::class.java)
    ).setIsDeviceSecure(true)
    var requests = 0
    var pending: (() -> Unit)? = null
    compose.setContent {
      ChiuTheme {
        SettingsScreen(
          viewModel = viewModel,
          onOpenCategories = {},
          onOpenTags = {},
          onBack = {},
          onBiometricAuth = {
            requests += 1
            pending = it
          },
        )
      }
    }

    compose.waitUntil(5_000) {
      compose.onAllNodesWithTag("biometric-lock").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("biometric-lock").performScrollTo().performClick()
    assertEquals(1, requests)
    assertTrue(repository.biometricChanges.isEmpty())

    pending!!.invoke()
    compose.waitUntil(5_000) { repository.biometricChanges.contains(true) }
  }

  @Test
  fun deleting_all_data_requires_confirmation_and_calls_the_resetter() {
    val viewModel = SettingsViewModel(repository, resetter, com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())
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
  fun security_toggles_write_their_preferences() {
    repository.preferences.value =
      repository.preferences.value.copy(biometricLock = true)
    val viewModel = SettingsViewModel(repository, resetter, com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())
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

    compose.onNodeWithTag("screen-protection").performScrollTo().performClick()
    compose.onNodeWithTag("hide-in-recents").performScrollTo().performClick()
    compose.onNodeWithText("1 minute").performScrollTo().performClick()

    compose.waitUntil(5_000) { repository.screenProtectionChanges.contains(true) }
    compose.waitUntil(5_000) { repository.hideInRecentsChanges.contains(false) }
    compose.waitUntil(5_000) { repository.lockTimeoutChanges.contains(LockTimeout.ONE_MINUTE) }
  }

  @Test
  fun the_reminders_switch_writes_the_preference_when_permission_is_granted() {
    org.robolectric.Shadows.shadowOf(
      ApplicationProvider.getApplicationContext<android.app.Application>()
    ).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    val viewModel = SettingsViewModel(repository, resetter, com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())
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

    compose.onNodeWithTag("notifications").performScrollTo().performClick()

    compose.waitUntil(5_000) { repository.notificationChanges.contains(true) }
  }

  @Test
  fun settings_preview_is_next_to_number_grouping_and_manage_group_is_first() {
    val viewModel = SettingsViewModel(repository, resetter, com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())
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
      compose.onAllNodesWithText("Manage").fetchSemanticsNodes().isNotEmpty()
    }
    val manageTop = compose.onNodeWithText("Manage").fetchSemanticsNode().positionInRoot.y
    val appearanceTop = compose.onNodeWithText("Appearance").fetchSemanticsNode().positionInRoot.y
    val groupingTop = compose.onNodeWithText("Number grouping").fetchSemanticsNode().positionInRoot.y
    val previewTop = compose.onNodeWithText("Preview").fetchSemanticsNode().positionInRoot.y
    val widgetTop = compose.onNodeWithText("Quick-add widget").fetchSemanticsNode().positionInRoot.y
    assertTrue("manage=$manageTop appearance=$appearanceTop", manageTop < appearanceTop)
    assertTrue(groupingTop < previewTop)
    assertTrue(previewTop < widgetTop)
  }

  @Test
  fun local_only_contract_and_last_export_time_are_visible() {
    repository.preferences.value =
      repository.preferences.value.copy(
        lastBackupAtEpochMillis = java.time.Instant.parse("2026-12-14T10:00:00Z").toEpochMilli()
      )
    val viewModel = SettingsViewModel(repository, resetter, com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())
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
      compose.onAllNodesWithTag("local-only-card").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("local-only-card").performScrollTo().assertExists()
    compose.onNodeWithText("On this device").assertExists()
    compose.onNodeWithText("Last export:", substring = true).assertExists()
    compose
      .onNodeWithText("no cloud account, bank connection, or SMS reading", substring = true)
      .assertExists()
  }

  @Test
  fun lock_after_collapses_until_biometric_lock_is_enabled() {
    val viewModel = SettingsViewModel(repository, resetter, com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())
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
      compose.onAllNodesWithText("Manage").fetchSemanticsNodes().isNotEmpty()
    }
    assertTrue(compose.onAllNodesWithText("Lock after").fetchSemanticsNodes().isEmpty())
    assertTrue(compose.onAllNodesWithTag("sensitive-auth").fetchSemanticsNodes().isEmpty())

    repository.preferences.value = repository.preferences.value.copy(biometricLock = true)
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Lock after").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Lock after").assertExists()
    compose.onNodeWithTag("sensitive-auth").assertExists()
  }

  @Test
  fun settings_opens_tags() {
    val viewModel = SettingsViewModel(repository, resetter, com.chiu.finance.testing.FakeDataExporter(), com.chiu.finance.testing.FakeReminderScheduler())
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
