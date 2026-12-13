package com.chiu.finance.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.Grouping
import com.chiu.finance.domain.preferences.PreferencesRepository
import com.chiu.finance.domain.preferences.LockTimeout
import com.chiu.finance.domain.preferences.ThemeMode
import com.chiu.finance.domain.preferences.UserPreferences
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val KEY_CURRENCY = stringPreferencesKey("default_currency_code")
private val KEY_GROUPING = stringPreferencesKey("grouping_override")
private val KEY_THEME = stringPreferencesKey("theme_mode")
private val KEY_ONBOARDING = booleanPreferencesKey("onboarding_completed")
private val KEY_PRIVACY = booleanPreferencesKey("privacy_mode")
private val KEY_BIOMETRIC = booleanPreferencesKey("biometric_lock")
private val KEY_SCREEN_PROTECTION = booleanPreferencesKey("screen_protection")
private val KEY_HIDE_IN_RECENTS = booleanPreferencesKey("hide_in_recents")
private val KEY_LOCK_TIMEOUT = stringPreferencesKey("lock_timeout")
private val KEY_REQUIRE_AUTH_SENSITIVE = booleanPreferencesKey("require_auth_sensitive")

@Singleton
class DataStorePreferencesRepository @Inject constructor(
  private val dataStore: DataStore<Preferences>
) : PreferencesRepository {

  override val preferences: Flow<UserPreferences> =
    dataStore.data
      .catch { emit(emptyPreferences()) }
      .map(Preferences::toUserPreferences)

  override suspend fun setDefaultCurrency(currency: Currency) {
    dataStore.edit { it[KEY_CURRENCY] = currency.code }
  }

  override suspend fun setGroupingOverride(grouping: Grouping?) {
    dataStore.edit { prefs ->
      if (grouping == null) prefs.remove(KEY_GROUPING) else prefs[KEY_GROUPING] = grouping.name
    }
  }

  override suspend fun setThemeMode(themeMode: ThemeMode) {
    dataStore.edit { it[KEY_THEME] = themeMode.name }
  }

  override suspend fun setPrivacyMode(enabled: Boolean) {
    dataStore.edit { it[KEY_PRIVACY] = enabled }
  }

  override suspend fun setBiometricLock(enabled: Boolean) {
    dataStore.edit { it[KEY_BIOMETRIC] = enabled }
  }

  override suspend fun setScreenProtection(enabled: Boolean) {
    dataStore.edit { it[KEY_SCREEN_PROTECTION] = enabled }
  }

  override suspend fun setHideInRecents(enabled: Boolean) {
    dataStore.edit { it[KEY_HIDE_IN_RECENTS] = enabled }
  }

  override suspend fun setLockTimeout(timeout: LockTimeout) {
    dataStore.edit { it[KEY_LOCK_TIMEOUT] = timeout.name }
  }

  override suspend fun setRequireAuthForSensitiveActions(enabled: Boolean) {
    dataStore.edit { it[KEY_REQUIRE_AUTH_SENSITIVE] = enabled }
  }

  override suspend fun completeOnboarding(
    themeMode: ThemeMode,
    defaultCurrency: Currency,
    groupingOverride: Grouping?,
  ) {
    dataStore.edit { prefs ->
      prefs[KEY_THEME] = themeMode.name
      prefs[KEY_CURRENCY] = defaultCurrency.code
      if (groupingOverride == null) {
        prefs.remove(KEY_GROUPING)
      } else {
        prefs[KEY_GROUPING] = groupingOverride.name
      }
      prefs[KEY_ONBOARDING] = true
    }
  }
}

private fun Preferences.toUserPreferences(): UserPreferences =
  UserPreferences(
    defaultCurrency = this[KEY_CURRENCY]?.let(Currencies::byCode) ?: Currencies.INR,
    groupingOverride =
      this[KEY_GROUPING]?.let { stored ->
        Grouping.entries.firstOrNull { it.name == stored }
      },
    themeMode =
      this[KEY_THEME]?.let { stored ->
        ThemeMode.entries.firstOrNull { it.name == stored }
      },
    onboardingCompleted = this[KEY_ONBOARDING],
    privacyMode = this[KEY_PRIVACY] ?: false,
    biometricLock = this[KEY_BIOMETRIC] ?: false,
    screenProtection = this[KEY_SCREEN_PROTECTION] ?: false,
    hideInRecents = this[KEY_HIDE_IN_RECENTS] ?: true,
    lockTimeout =
      this[KEY_LOCK_TIMEOUT]?.let { stored ->
        LockTimeout.entries.firstOrNull { it.name == stored }
      } ?: LockTimeout.IMMEDIATE,
    requireAuthForSensitiveActions = this[KEY_REQUIRE_AUTH_SENSITIVE] ?: true,
  )
