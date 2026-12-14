package com.chiu.finance.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiu.finance.core.id.UuidV7
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.Grouping
import com.chiu.finance.core.money.MoneyParser
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountRepository
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.preferences.PreferencesRepository
import com.chiu.finance.domain.preferences.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class OnboardingStep { WELCOME, CURRENCY, ACCOUNT, READY }

enum class OnboardingError { NameRequired, InvalidOpening, SaveFailed, PreferencesFailed }

data class OnboardingContent(
  val step: OnboardingStep = OnboardingStep.WELCOME,
  val themeMode: ThemeMode = ThemeMode.LIGHT,
  val currency: Currency = Currencies.INR,
  val grouping: Grouping? = null,
  val name: String = "",
  val type: AccountType = AccountType.BANK,
  val openingInput: String = "",
  val isSaving: Boolean = false,
  val error: OnboardingError? = null,
  val createdAccountName: String? = null,
  val biometricEnabled: Boolean = false,
  val biometricError: Boolean = false,
)

sealed interface OnboardingUiState {
  data object Loading : OnboardingUiState

  data class Show(val content: OnboardingContent) : OnboardingUiState

  data object App : OnboardingUiState
}

@HiltViewModel
class OnboardingViewModel
@Inject
constructor(
  private val accountRepository: AccountRepository,
  private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

  private val content = MutableStateFlow(OnboardingContent())
  private val mode = MutableStateFlow<OnboardingUiState>(OnboardingUiState.Loading)
  private var initialized = false

  val uiState: StateFlow<OnboardingUiState> =
    combine(mode, content) { current, staged ->
        when (current) {
          OnboardingUiState.App -> OnboardingUiState.App
          OnboardingUiState.Loading -> OnboardingUiState.Loading
          is OnboardingUiState.Show -> OnboardingUiState.Show(staged)
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OnboardingUiState.Loading)

  init {
    viewModelScope.launch {
      combine(accountRepository.observeAllAccounts(), preferencesRepository.preferences) {
          accounts,
          preferences ->
          accounts to preferences
        }
        .collect { (accounts, preferences) ->
          if (!initialized) {
            initialized = true
            when {
              preferences.onboardingCompleted == true -> mode.value = OnboardingUiState.App
              accounts.isNotEmpty() -> {
                // Existing install: never show onboarding, keep following the phone.
                runCatching {
                  preferencesRepository.completeOnboarding(
                    themeMode = preferences.themeMode ?: ThemeMode.SYSTEM,
                    defaultCurrency = preferences.defaultCurrency,
                    groupingOverride = preferences.groupingOverride,
                  )
                }
                mode.value = OnboardingUiState.App
              }
              else -> {
                content.value =
                  content.value.copy(
                    themeMode = ThemeMode.LIGHT,
                    currency = preferences.defaultCurrency,
                    grouping = preferences.groupingOverride,
                  )
                mode.value = OnboardingUiState.Show(content.value)
              }
            }
          } else if (preferences.onboardingCompleted == true) {
            mode.value = OnboardingUiState.App
          } else if (preferences.onboardingCompleted == null && accounts.isEmpty()) {
            content.value =
              OnboardingContent(
                themeMode = ThemeMode.LIGHT,
                currency = preferences.defaultCurrency,
                grouping = preferences.groupingOverride,
              )
            mode.value = OnboardingUiState.Show(content.value)
          }
        }
    }
  }

  fun selectTheme(themeMode: ThemeMode) = update { it.copy(themeMode = themeMode) }

  fun selectCurrency(currency: Currency) = update { it.copy(currency = currency) }

  fun selectGrouping(grouping: Grouping?) = update { it.copy(grouping = grouping) }

  fun onNameChange(value: String) = update { it.copy(name = value, error = null) }

  fun onTypeChange(value: AccountType) = update { it.copy(type = value) }

  fun onOpeningChange(value: String) = update { it.copy(openingInput = value, error = null) }

  fun setBiometricEnabled(enabled: Boolean) =
    update { it.copy(biometricEnabled = enabled, biometricError = false) }

  fun onBiometricFailed() = update { it.copy(biometricEnabled = false, biometricError = true) }

  fun next() =
    update {
      val nextStep =
        when (it.step) {
          OnboardingStep.WELCOME -> OnboardingStep.CURRENCY
          OnboardingStep.CURRENCY -> OnboardingStep.ACCOUNT
          OnboardingStep.ACCOUNT -> OnboardingStep.READY
          OnboardingStep.READY -> OnboardingStep.READY
        }
      it.copy(step = nextStep)
    }

  fun back() =
    update {
      val previous =
        when (it.step) {
          OnboardingStep.WELCOME -> OnboardingStep.WELCOME
          OnboardingStep.CURRENCY -> OnboardingStep.WELCOME
          OnboardingStep.ACCOUNT -> OnboardingStep.CURRENCY
          OnboardingStep.READY -> OnboardingStep.ACCOUNT
        }
      it.copy(step = previous)
    }

  fun skipAccount() = update { it.copy(step = OnboardingStep.READY) }

  fun skip() = complete()

  fun finish() = complete()

  fun addAccount() {
    val state = content.value
    val name = state.name.trim()
    if (name.isEmpty()) {
      update { it.copy(error = OnboardingError.NameRequired) }
      return
    }
    val opening =
      if (state.openingInput.isBlank()) {
        0L
      } else {
        MoneyParser.parse(state.openingInput, state.currency)
          ?: return update { it.copy(error = OnboardingError.InvalidOpening) }
      }
    update { it.copy(isSaving = true, error = null) }
    viewModelScope.launch {
      try {
        Account(
            id = UuidV7.generate(),
            name = name,
            type = state.type,
            currency = state.currency,
            openingBalanceMinorUnits = opening,
          )
          .also { accountRepository.save(it) }
        update {
          it.copy(
            step = OnboardingStep.READY,
            isSaving = false,
            createdAccountName = name,
            error = null,
          )
        }
      } catch (_: Exception) {
        update { it.copy(isSaving = false, error = OnboardingError.SaveFailed) }
      }
    }
  }

  private fun complete() {
    val state = content.value
    update { it.copy(isSaving = true, error = null) }
    viewModelScope.launch {
      try {
        preferencesRepository.completeOnboarding(
          themeMode = state.themeMode,
          defaultCurrency = state.currency,
          groupingOverride = state.grouping,
        )
        if (state.biometricEnabled) {
          preferencesRepository.setBiometricLock(true)
        }
        mode.value = OnboardingUiState.App
      } catch (_: Exception) {
        update { it.copy(isSaving = false, error = OnboardingError.PreferencesFailed) }
      }
    }
  }

  private inline fun update(transform: (OnboardingContent) -> OnboardingContent) {
    content.update(transform)
  }
}
