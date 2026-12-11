package com.chiu.finance.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.Grouping
import com.chiu.finance.domain.preferences.PreferencesRepository
import com.chiu.finance.domain.preferences.ThemeMode
import com.chiu.finance.domain.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SettingsUiState {
  data object Loading : SettingsUiState

  data class Content(val preferences: UserPreferences) : SettingsUiState

  data object Error : SettingsUiState
}

@HiltViewModel
class SettingsViewModel @Inject constructor(private val repository: PreferencesRepository) :
  ViewModel() {

  val uiState: StateFlow<SettingsUiState> =
    repository.preferences
      .map<UserPreferences, SettingsUiState>(SettingsUiState::Content)
      .catch { emit(SettingsUiState.Error) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState.Loading)

  fun setDefaultCurrency(currency: Currency) {
    viewModelScope.launch { repository.setDefaultCurrency(currency) }
  }

  fun setGroupingOverride(grouping: Grouping?) {
    viewModelScope.launch { repository.setGroupingOverride(grouping) }
  }

  fun setThemeMode(themeMode: ThemeMode) {
    viewModelScope.launch { repository.setThemeMode(themeMode) }
  }

  fun setPrivacyMode(enabled: Boolean) {
    viewModelScope.launch { repository.setPrivacyMode(enabled) }
  }
}
