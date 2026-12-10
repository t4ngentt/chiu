package com.chiu.finance.testing

import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.Grouping
import com.chiu.finance.domain.preferences.PreferencesRepository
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
}
