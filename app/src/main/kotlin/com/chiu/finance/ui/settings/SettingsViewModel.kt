package com.chiu.finance.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.Grouping
import com.chiu.finance.domain.export.DataExporter
import com.chiu.finance.domain.preferences.LocalDataRepository
import com.chiu.finance.domain.preferences.LockTimeout
import com.chiu.finance.domain.preferences.PreferencesRepository
import com.chiu.finance.domain.reminders.ReminderScheduler
import com.chiu.finance.domain.preferences.ThemeMode
import com.chiu.finance.domain.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SettingsUiState {
  data object Loading : SettingsUiState

  data class Content(val preferences: UserPreferences) : SettingsUiState

  data object Error : SettingsUiState
}

enum class DataResetState {
  Idle,
  Deleting,
  Done,
  Error,
}

enum class ExportState {
  Idle,
  Exporting,
  Done,
  Error,
}

@HiltViewModel
class SettingsViewModel
@Inject
constructor(
  private val repository: PreferencesRepository,
  private val localDataRepository: LocalDataRepository,
  private val exporter: DataExporter,
  private val reminderScheduler: ReminderScheduler,
) : ViewModel() {

  private val retryTrigger = MutableStateFlow(0)

  @OptIn(ExperimentalCoroutinesApi::class)
  val uiState: StateFlow<SettingsUiState> =
    retryTrigger
      .flatMapLatest {
        repository.preferences
          .map<UserPreferences, SettingsUiState>(SettingsUiState::Content)
          .catch { emit(SettingsUiState.Error) }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState.Loading)

  fun retry() {
    retryTrigger.value = retryTrigger.value + 1
  }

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

  fun setBiometricLock(enabled: Boolean) {
    viewModelScope.launch { repository.setBiometricLock(enabled) }
  }

  fun setScreenProtection(enabled: Boolean) {
    viewModelScope.launch { repository.setScreenProtection(enabled) }
  }

  fun setHideInRecents(enabled: Boolean) {
    viewModelScope.launch { repository.setHideInRecents(enabled) }
  }

  fun setLockTimeout(timeout: LockTimeout) {
    viewModelScope.launch { repository.setLockTimeout(timeout) }
  }

  fun setRequireAuthForSensitiveActions(enabled: Boolean) {
    viewModelScope.launch { repository.setRequireAuthForSensitiveActions(enabled) }
  }

  fun setWidgetUseThemeColors(enabled: Boolean) {
    viewModelScope.launch { repository.setWidgetUseThemeColors(enabled) }
  }

  fun setNotificationsEnabled(enabled: Boolean) {
    viewModelScope.launch {
      repository.setNotificationsEnabled(enabled)
      if (enabled) reminderScheduler.schedule() else reminderScheduler.cancel()
    }
  }

  private val _dataResetState = MutableStateFlow(DataResetState.Idle)
  val dataResetState: StateFlow<DataResetState> = _dataResetState.asStateFlow()

  private val _exportState = MutableStateFlow(ExportState.Idle)
  val exportState: StateFlow<ExportState> = _exportState.asStateFlow()

  fun export(uri: String) {
    if (_exportState.value == ExportState.Exporting) return
    _exportState.value = ExportState.Exporting
    viewModelScope.launch {
      try {
        exporter.exportCsv(uri)
        _exportState.value = ExportState.Done
      } catch (_: Exception) {
        _exportState.value = ExportState.Error
      }
    }
  }

  fun resetExportState() {
    _exportState.value = ExportState.Idle
  }

  fun deleteAllData() {
    if (_dataResetState.value == DataResetState.Deleting) return
    _dataResetState.value = DataResetState.Deleting
    viewModelScope.launch {
      try {
        localDataRepository.deleteAll()
        _dataResetState.value = DataResetState.Done
      } catch (_: Exception) {
        _dataResetState.value = DataResetState.Error
      }
    }
  }
}
