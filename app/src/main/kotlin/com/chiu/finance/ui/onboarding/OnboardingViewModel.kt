package com.chiu.finance.ui.onboarding

import androidx.lifecycle.SavedStateHandle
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

enum class OnboardingError {
  NameRequired,
  InvalidOpening,
  InvalidDetails,
  SaveFailed,
  PreferencesFailed,
}

data class OnboardingContent(
  val step: OnboardingStep = OnboardingStep.WELCOME,
  val themeMode: ThemeMode = ThemeMode.LIGHT,
  val currency: Currency = Currencies.INR,
  val grouping: Grouping? = null,
  val name: String = "",
  val type: AccountType = AccountType.BANK,
  val openingInput: String = "",
  val creditLimitInput: String = "",
  val statementDayInput: String = "",
  val dueDayInput: String = "",
  val minimumPercentInput: String = "",
  val emiAmountInput: String = "",
  val tenureInput: String = "",
  val emiDayInput: String = "",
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
  private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

  private val restoredDraft = restoreContent(savedStateHandle)
  private val content = MutableStateFlow(restoredDraft ?: OnboardingContent())
  private val mode = MutableStateFlow<OnboardingUiState>(OnboardingUiState.Loading)
  private var initialized = false
  private var hasRestoredDraft = restoredDraft != null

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
                if (!hasRestoredDraft) {
                  content.value =
                    OnboardingContent(
                      themeMode = ThemeMode.LIGHT,
                      currency = preferences.defaultCurrency,
                      grouping = preferences.groupingOverride,
                    )
                }
                mode.value = OnboardingUiState.Show(content.value)
              }
            }
          } else if (preferences.onboardingCompleted == true) {
            mode.value = OnboardingUiState.App
          } else if (preferences.onboardingCompleted == null && accounts.isEmpty()) {
            if (!hasRestoredDraft) {
              content.value =
                OnboardingContent(
                  themeMode = ThemeMode.LIGHT,
                  currency = preferences.defaultCurrency,
                  grouping = preferences.groupingOverride,
                )
            }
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

  fun onCreditLimitChange(value: String) =
    update { it.copy(creditLimitInput = value, error = null) }

  fun onStatementDayChange(value: String) =
    update { it.copy(statementDayInput = value, error = null) }

  fun onDueDayChange(value: String) = update { it.copy(dueDayInput = value, error = null) }

  fun onMinimumPercentChange(value: String) =
    update { it.copy(minimumPercentInput = value, error = null) }

  fun onEmiAmountChange(value: String) =
    update { it.copy(emiAmountInput = value, error = null) }

  fun onTenureChange(value: String) = update { it.copy(tenureInput = value, error = null) }

  fun onEmiDayChange(value: String) = update { it.copy(emiDayInput = value, error = null) }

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
    val creditLimit: Long?
    val statementDay: Int?
    val dueDay: Int?
    val minimumPercent: Int?
    val emiAmount: Long?
    val tenure: Int?
    val emiDay: Int?
    if (state.type == AccountType.CREDIT_CARD) {
      creditLimit =
        if (state.creditLimitInput.isBlank()) {
          null
        } else {
          MoneyParser.parse(state.creditLimitInput, state.currency)
            ?: return invalidDetails(state)
        }
      statementDay =
        if (state.statementDayInput.isBlank()) {
          null
        } else {
          parseOptionalInt(state.statementDayInput, 1..31) ?: return invalidDetails(state)
        }
      dueDay =
        if (state.dueDayInput.isBlank()) {
          null
        } else {
          parseOptionalInt(state.dueDayInput, 1..31) ?: return invalidDetails(state)
        }
      minimumPercent =
        if (state.minimumPercentInput.isBlank()) {
          null
        } else {
          parseOptionalInt(state.minimumPercentInput, 0..100) ?: return invalidDetails(state)
        }
      emiAmount = null
      tenure = null
      emiDay = null
    } else if (state.type == AccountType.LOAN) {
      creditLimit = null
      statementDay = null
      dueDay = null
      minimumPercent = null
      emiAmount =
        if (state.emiAmountInput.isBlank()) {
          null
        } else {
          MoneyParser.parse(state.emiAmountInput, state.currency)?.takeIf { it > 0 }
            ?: return invalidDetails(state)
        }
      tenure =
        if (state.tenureInput.isBlank()) {
          null
        } else {
          parseOptionalInt(state.tenureInput, 1..600) ?: return invalidDetails(state)
        }
      emiDay =
        if (state.emiDayInput.isBlank()) {
          null
        } else {
          parseOptionalInt(state.emiDayInput, 1..31) ?: return invalidDetails(state)
        }
    } else {
      creditLimit = null
      statementDay = null
      dueDay = null
      minimumPercent = null
      emiAmount = null
      tenure = null
      emiDay = null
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
            creditLimitMinorUnits = creditLimit,
            statementDayOfMonth = statementDay,
            paymentDueDayOfMonth = dueDay,
            minimumDuePercent = minimumPercent,
            emiAmountMinorUnits = emiAmount,
            tenureMonths = tenure,
            emiDayOfMonth = emiDay,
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
        clearSavedContent()
        hasRestoredDraft = false
        mode.value = OnboardingUiState.App
      } catch (_: Exception) {
        update { it.copy(isSaving = false, error = OnboardingError.PreferencesFailed) }
      }
    }
  }

  private fun parseOptionalInt(input: String, range: IntRange): Int? =
    input.trim().toIntOrNull()?.takeIf { it in range }

  private fun invalidDetails(state: OnboardingContent): Unit =
    update { it.copy(error = OnboardingError.InvalidDetails) }

  private inline fun update(transform: (OnboardingContent) -> OnboardingContent) {
    content.update(transform)
    saveContent(content.value)
    hasRestoredDraft = true
  }

  private fun saveContent(state: OnboardingContent) {
    savedStateHandle[KEY_STEP] = state.step.name
    savedStateHandle[KEY_THEME] = state.themeMode.name
    savedStateHandle[KEY_CURRENCY] = state.currency.code
    savedStateHandle[KEY_GROUPING] = state.grouping?.name
    savedStateHandle[KEY_NAME] = state.name
    savedStateHandle[KEY_TYPE] = state.type.name
    savedStateHandle[KEY_OPENING] = state.openingInput
    savedStateHandle[KEY_CREDIT_LIMIT] = state.creditLimitInput
    savedStateHandle[KEY_STATEMENT_DAY] = state.statementDayInput
    savedStateHandle[KEY_DUE_DAY] = state.dueDayInput
    savedStateHandle[KEY_MINIMUM_PERCENT] = state.minimumPercentInput
    savedStateHandle[KEY_EMI_AMOUNT] = state.emiAmountInput
    savedStateHandle[KEY_TENURE] = state.tenureInput
    savedStateHandle[KEY_EMI_DAY] = state.emiDayInput
    savedStateHandle[KEY_CREATED_ACCOUNT] = state.createdAccountName
    savedStateHandle[KEY_BIOMETRIC] = state.biometricEnabled
  }

  private fun clearSavedContent() {
    listOf(
        KEY_STEP,
        KEY_THEME,
        KEY_CURRENCY,
        KEY_GROUPING,
        KEY_NAME,
        KEY_TYPE,
        KEY_OPENING,
        KEY_CREDIT_LIMIT,
        KEY_STATEMENT_DAY,
        KEY_DUE_DAY,
        KEY_MINIMUM_PERCENT,
        KEY_EMI_AMOUNT,
        KEY_TENURE,
        KEY_EMI_DAY,
        KEY_CREATED_ACCOUNT,
        KEY_BIOMETRIC,
      )
      .forEach { key -> savedStateHandle.remove<Any?>(key) }
  }

  private companion object {
    const val KEY_STEP = "onboarding_step"
    const val KEY_THEME = "onboarding_theme"
    const val KEY_CURRENCY = "onboarding_currency"
    const val KEY_GROUPING = "onboarding_grouping"
    const val KEY_NAME = "onboarding_name"
    const val KEY_TYPE = "onboarding_type"
    const val KEY_OPENING = "onboarding_opening"
    const val KEY_CREDIT_LIMIT = "onboarding_credit_limit"
    const val KEY_STATEMENT_DAY = "onboarding_statement_day"
    const val KEY_DUE_DAY = "onboarding_due_day"
    const val KEY_MINIMUM_PERCENT = "onboarding_minimum_percent"
    const val KEY_EMI_AMOUNT = "onboarding_emi_amount"
    const val KEY_TENURE = "onboarding_tenure"
    const val KEY_EMI_DAY = "onboarding_emi_day"
    const val KEY_CREATED_ACCOUNT = "onboarding_created_account"
    const val KEY_BIOMETRIC = "onboarding_biometric"

    fun restoreContent(handle: SavedStateHandle): OnboardingContent? {
      val step = handle.get<String>(KEY_STEP) ?: return null
      val theme = handle.get<String>(KEY_THEME) ?: ThemeMode.LIGHT.name
      val currencyCode = handle.get<String>(KEY_CURRENCY) ?: Currencies.INR.code
      val type = handle.get<String>(KEY_TYPE) ?: AccountType.BANK.name
      return OnboardingContent(
        step = OnboardingStep.entries.firstOrNull { it.name == step } ?: OnboardingStep.WELCOME,
        themeMode = ThemeMode.entries.firstOrNull { it.name == theme } ?: ThemeMode.LIGHT,
        currency = Currencies.all.firstOrNull { it.code == currencyCode } ?: Currencies.INR,
        grouping = handle.get<String>(KEY_GROUPING)?.let { name ->
          Grouping.entries.firstOrNull { it.name == name }
        },
        name = handle.get<String>(KEY_NAME).orEmpty(),
        type = AccountType.entries.firstOrNull { it.name == type } ?: AccountType.BANK,
        openingInput = handle.get<String>(KEY_OPENING).orEmpty(),
        creditLimitInput = handle.get<String>(KEY_CREDIT_LIMIT).orEmpty(),
        statementDayInput = handle.get<String>(KEY_STATEMENT_DAY).orEmpty(),
        dueDayInput = handle.get<String>(KEY_DUE_DAY).orEmpty(),
        minimumPercentInput = handle.get<String>(KEY_MINIMUM_PERCENT).orEmpty(),
        emiAmountInput = handle.get<String>(KEY_EMI_AMOUNT).orEmpty(),
        tenureInput = handle.get<String>(KEY_TENURE).orEmpty(),
        emiDayInput = handle.get<String>(KEY_EMI_DAY).orEmpty(),
        createdAccountName = handle.get<String>(KEY_CREATED_ACCOUNT),
        biometricEnabled = handle.get<Boolean>(KEY_BIOMETRIC) ?: false,
      )
    }
  }
}
