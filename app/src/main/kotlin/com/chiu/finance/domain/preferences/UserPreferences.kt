package com.chiu.finance.domain.preferences

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.Grouping
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth

/**
 * App-wide preferences. [groupingOverride] wins over each currency's default grouping;
 * null means "automatic" (INR → Indian, USD → Western).
 */
data class UserPreferences(
  val defaultCurrency: Currency = Currencies.INR,
  val groupingOverride: Grouping? = null,
  val themeMode: ThemeMode? = null,
  val onboardingCompleted: Boolean? = null,
  val privacyMode: Boolean = false,
  val biometricLock: Boolean = false,
  val screenProtection: Boolean = false,
  val hideInRecents: Boolean = true,
  val lockTimeout: LockTimeout = LockTimeout.IMMEDIATE,
  val requireAuthForSensitiveActions: Boolean = true,
  val notificationsEnabled: Boolean = false,
  val lastDueReminderEpochDay: Long? = null,
  val lastBudgetReminderMonth: String? = null,
  val lastMonthlyReviewMonth: String? = null,
  val lastBackupReminderMonth: String? = null,
  val lastBackupAtEpochMillis: Long? = null,
  val widgetUseThemeColors: Boolean = false,
)

interface PreferencesRepository {
  val preferences: Flow<UserPreferences>

  suspend fun setDefaultCurrency(currency: Currency)

  suspend fun setGroupingOverride(grouping: Grouping?)

  suspend fun setThemeMode(themeMode: ThemeMode)

  suspend fun setPrivacyMode(enabled: Boolean)

  suspend fun setBiometricLock(enabled: Boolean)

  suspend fun setScreenProtection(enabled: Boolean)

  suspend fun setHideInRecents(enabled: Boolean)

  suspend fun setLockTimeout(timeout: LockTimeout)

  suspend fun setRequireAuthForSensitiveActions(enabled: Boolean)

  suspend fun setNotificationsEnabled(enabled: Boolean)

  suspend fun markDueReminder(date: LocalDate)

  suspend fun markBudgetReminder(month: YearMonth)

  suspend fun markMonthlyReview(month: YearMonth)

  suspend fun markBackupReminder(month: YearMonth)

  suspend fun markBackupExported(instant: Instant)

  suspend fun setWidgetUseThemeColors(enabled: Boolean)

  /** Atomically finishes onboarding: theme, currency, grouping, and the one-time flag. */
  suspend fun completeOnboarding(
    themeMode: ThemeMode,
    defaultCurrency: Currency,
    groupingOverride: Grouping?,
  )
}
