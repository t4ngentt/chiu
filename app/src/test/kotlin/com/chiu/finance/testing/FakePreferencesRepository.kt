package com.chiu.finance.testing

import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.Grouping
import com.chiu.finance.domain.preferences.PreferencesRepository
import com.chiu.finance.domain.preferences.LockTimeout
import com.chiu.finance.domain.preferences.ThemeMode
import com.chiu.finance.domain.preferences.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow

/** Shared in-memory preferences fake for ViewModel and integration tests. */
class FakePreferencesRepository(initial: UserPreferences = UserPreferences()) :
  PreferencesRepository {

  override val preferences = MutableStateFlow(initial)

  val currencyChanges = mutableListOf<Currency>()
  val groupingChanges = mutableListOf<Grouping?>()
  val themeChanges = mutableListOf<ThemeMode>()
  val privacyChanges = mutableListOf<Boolean>()
  val biometricChanges = mutableListOf<Boolean>()
  val screenProtectionChanges = mutableListOf<Boolean>()
  val hideInRecentsChanges = mutableListOf<Boolean>()
  val lockTimeoutChanges = mutableListOf<LockTimeout>()
  val requireAuthChanges = mutableListOf<Boolean>()

  override suspend fun setDefaultCurrency(currency: Currency) {
    currencyChanges += currency
    preferences.value = preferences.value.copy(defaultCurrency = currency)
  }

  override suspend fun setGroupingOverride(grouping: Grouping?) {
    groupingChanges += grouping
    preferences.value = preferences.value.copy(groupingOverride = grouping)
  }

  override suspend fun setThemeMode(themeMode: ThemeMode) {
    themeChanges += themeMode
    preferences.value = preferences.value.copy(themeMode = themeMode)
  }

  override suspend fun setPrivacyMode(enabled: Boolean) {
    privacyChanges += enabled
    preferences.value = preferences.value.copy(privacyMode = enabled)
  }

  override suspend fun setBiometricLock(enabled: Boolean) {
    biometricChanges += enabled
    preferences.value = preferences.value.copy(biometricLock = enabled)
  }

  override suspend fun setScreenProtection(enabled: Boolean) {
    screenProtectionChanges += enabled
    preferences.value = preferences.value.copy(screenProtection = enabled)
  }

  override suspend fun setHideInRecents(enabled: Boolean) {
    hideInRecentsChanges += enabled
    preferences.value = preferences.value.copy(hideInRecents = enabled)
  }

  override suspend fun setLockTimeout(timeout: LockTimeout) {
    lockTimeoutChanges += timeout
    preferences.value = preferences.value.copy(lockTimeout = timeout)
  }

  override suspend fun setRequireAuthForSensitiveActions(enabled: Boolean) {
    requireAuthChanges += enabled
    preferences.value = preferences.value.copy(requireAuthForSensitiveActions = enabled)
  }

  var failComplete = false
  val completions = mutableListOf<Triple<ThemeMode, Currency, Grouping?>>()

  override suspend fun completeOnboarding(
    themeMode: ThemeMode,
    defaultCurrency: Currency,
    groupingOverride: Grouping?,
  ) {
    if (failComplete) error("preference write failed")
    completions += Triple(themeMode, defaultCurrency, groupingOverride)
    preferences.value =
      preferences.value.copy(
        themeMode = themeMode,
        defaultCurrency = defaultCurrency,
        groupingOverride = groupingOverride,
        onboardingCompleted = true,
      )
  }
}
