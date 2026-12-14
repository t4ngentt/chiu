package com.chiu.finance

import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.chiu.finance.core.ui.LocalGrouping
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.domain.preferences.LockTimeout
import com.chiu.finance.domain.preferences.LockTimeoutPolicy
import com.chiu.finance.domain.preferences.PreferencesRepository
import com.chiu.finance.domain.preferences.SensitiveActionPolicy
import com.chiu.finance.domain.preferences.UserPreferences
import com.chiu.finance.domain.preferences.bootstrapPrivacyMode
import com.chiu.finance.domain.preferences.isDark
import com.chiu.finance.domain.reminders.ReminderScheduler
import com.chiu.finance.ui.accounts.AccountsViewModel
import com.chiu.finance.ui.bills.BillsViewModel
import com.chiu.finance.ui.budgets.BudgetsViewModel
import com.chiu.finance.ui.calendar.CalendarViewModel
import com.chiu.finance.ui.categories.CategoryViewModel
import com.chiu.finance.ui.dashboard.DashboardViewModel
import com.chiu.finance.ui.ledger.LedgerViewModel
import com.chiu.finance.ui.onboarding.OnboardingScreen
import com.chiu.finance.ui.onboarding.OnboardingUiState
import com.chiu.finance.ui.onboarding.OnboardingViewModel
import com.chiu.finance.ui.security.AppLockState
import com.chiu.finance.ui.security.BiometricGate
import com.chiu.finance.ui.security.LockScreen
import com.chiu.finance.ui.settings.SettingsUiState
import com.chiu.finance.ui.settings.SettingsViewModel
import com.chiu.finance.ui.tags.TagViewModel
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.transactions.AddTransactionHost
import com.chiu.finance.ui.transactions.AddTransactionViewModel
import com.chiu.finance.ui.transactions.TransactionsViewModel
import com.chiu.finance.widget.QuickAdd
import com.chiu.finance.widget.WidgetRefresh
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

  @Inject lateinit var preferencesRepository: PreferencesRepository
  @Inject lateinit var reminderScheduler: ReminderScheduler

  private val lockState = AppLockState(initialLocked = false)
  private lateinit var biometricGate: BiometricGate
  private var biometricEnabled = false
  private var lockTimeout = LockTimeout.IMMEDIATE
  private var requireSensitiveAuth = true
  private var backgroundedAtElapsed: Long? = null
  private var isAuthenticating by mutableStateOf(false)
  private var lockError by mutableStateOf<String?>(null)
  private var quickAddOnly by mutableStateOf(false)

  private val accountsViewModel: AccountsViewModel by viewModels()
  private val addTransactionViewModel: AddTransactionViewModel by viewModels()
  private val transactionsViewModel: TransactionsViewModel by viewModels()
  private val ledgerViewModel: LedgerViewModel by viewModels()
  private val categoryViewModel: CategoryViewModel by viewModels()
  private val dashboardViewModel: DashboardViewModel by viewModels()
  private val budgetsViewModel: BudgetsViewModel by viewModels()
  private val billsViewModel: BillsViewModel by viewModels()
  private val calendarViewModel: CalendarViewModel by viewModels()
  private val settingsViewModel: SettingsViewModel by viewModels()
  private val tagViewModel: TagViewModel by viewModels()
  private val onboardingViewModel: OnboardingViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // The widget path skips the blocking preference read so the quick-add sheet can appear
    // immediately; theme and privacy catch up from the DataStore collector a frame later.
    val widgetQuickAdd = QuickAdd.consume(intent)
    val bootstrap =
      if (widgetQuickAdd) {
        null
      } else {
        runBlocking {
          withTimeoutOrNull(750) { preferencesRepository.preferences.first() }
        }
      }
    val initialTheme = bootstrap?.themeMode
    val initialPrivacy = bootstrapPrivacyMode(bootstrap?.privacyMode)
    val initialBiometric = bootstrap?.biometricLock ?: true
    quickAddOnly =
      widgetQuickAdd || (savedInstanceState?.getBoolean(KEY_QUICK_ADD_ONLY) == true)
    // The widget never unlocks the app. It renders only the quick-add sheet and closes after
    // saving, so a widget tap can never expose balances or navigation without authentication.
    lockState.lock(initialBiometric)
    biometricEnabled = initialBiometric
    lockTimeout = bootstrap?.lockTimeout ?: LockTimeout.IMMEDIATE
    requireSensitiveAuth = bootstrap?.requireAuthForSensitiveActions ?: true
    bootstrap?.let(::applyWindowPrivacy)
    if (bootstrap?.notificationsEnabled == true) reminderScheduler.schedule()
    biometricGate = BiometricGate(this)

    lifecycleScope.launch {
      preferencesRepository.preferences.collect { preferences ->
        biometricEnabled = preferences.biometricLock
        lockTimeout = preferences.lockTimeout
        requireSensitiveAuth = preferences.requireAuthForSensitiveActions
        applyWindowPrivacy(preferences)
        if (!preferences.biometricLock) lockState.onAuthenticationSucceeded()
      }
    }

    enableEdgeToEdge()
    setContent {
      val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()
      val onboarding by onboardingViewModel.uiState.collectAsStateWithLifecycle()
      val locked by lockState.locked.collectAsStateWithLifecycle()
      val storedTheme = (settings as? SettingsUiState.Content)?.preferences?.themeMode
      val themeMode = storedTheme ?: initialTheme
      val storedPrivacy = (settings as? SettingsUiState.Content)?.preferences?.privacyMode
      val privacyMode = storedPrivacy ?: initialPrivacy
      val groupingOverride = (settings as? SettingsUiState.Content)?.preferences?.groupingOverride
      val onboardingContent = (onboarding as? OnboardingUiState.Show)?.content
      val displayTheme = onboardingContent?.themeMode ?: themeMode
      val darkTheme = displayTheme.isDark(isSystemInDarkTheme())
      SideEffect {
        WindowCompat.getInsetsController(window, window.decorView).apply {
          isAppearanceLightStatusBars = !darkTheme
          isAppearanceLightNavigationBars = !darkTheme
        }
      }
      ChiuTheme(themeMode = displayTheme) {
        if (quickAddOnly) {
          CompositionLocalProvider(LocalGrouping provides groupingOverride) {
            Surface(
              modifier = Modifier.fillMaxSize(),
              color = MaterialTheme.colorScheme.background,
            ) {
              AddTransactionHost(
                viewModel = addTransactionViewModel,
                quickAddOnly = true,
                onQuickAddFinished = { finish() },
              )
            }
          }
        } else if (locked) {
          LockScreen(
            isAuthenticating = isAuthenticating,
            error = lockError,
            onUnlock = ::authenticate,
          )
          LaunchedEffect(locked) {
            if (locked) authenticate()
          }
        } else {
          CompositionLocalProvider(LocalPrivacy provides privacyMode) {
            when (onboarding) {
              OnboardingUiState.Loading ->
                Surface(
                  modifier = Modifier.fillMaxSize(),
                  color = MaterialTheme.colorScheme.background,
                ) {}
              is OnboardingUiState.Show ->
                OnboardingScreen(
                  viewModel = onboardingViewModel,
                  onRequestBiometric = ::requestBiometricChange,
                )
              OnboardingUiState.App ->
                Surface(
                  modifier = Modifier.fillMaxSize(),
                  color = MaterialTheme.colorScheme.background,
                ) {
                  MainNavigation(
                    accountsViewModel,
                    addTransactionViewModel,
                    transactionsViewModel,
                    ledgerViewModel,
                    categoryViewModel,
                    dashboardViewModel,
                    budgetsViewModel,
                    calendarViewModel,
                    settingsViewModel,
                    tagViewModel,
                    billsViewModel,
                    onSensitiveAction = ::requestSensitiveAction,
                    onBiometricAuth = { action -> requestBiometricChange(action) },
                  )
                }
            }
          }
        }
      }
    }

    if (quickAddOnly && addTransactionViewModel.formState.value == null) {
      window.decorView.post { addTransactionViewModel.open() }
    } else if (!quickAddOnly) {
      window.decorView.post {
        lifecycleScope.launch { WidgetRefresh.refresh(this@MainActivity) }
      }
    }
  }

  override fun onNewIntent(intent: android.content.Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    if (QuickAdd.consume(intent)) {
      // Keep the lock state untouched: a widget tap gets the one sheet it asked for.
      if (lockState.locked.value) quickAddOnly = true
      addTransactionViewModel.open()
    }
  }

  override fun onSaveInstanceState(outState: Bundle) {
    outState.putBoolean(KEY_QUICK_ADD_ONLY, quickAddOnly)
    super.onSaveInstanceState(outState)
  }

  override fun onStart() {
    super.onStart()
    val backgroundedAt = backgroundedAtElapsed
    if (biometricEnabled && backgroundedAt != null) {
      if (LockTimeoutPolicy.shouldLock(lockTimeout, backgroundedAt, SystemClock.elapsedRealtime())) {
        lockState.lock(enabled = true)
      }
      backgroundedAtElapsed = null
    }
  }

  override fun onStop() {
    super.onStop()
    if (biometricEnabled && !isAuthenticating) {
      backgroundedAtElapsed = SystemClock.elapsedRealtime()
    }
  }

  override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
    if (biometricGate.handleActivityResult(requestCode, resultCode)) return
    super.onActivityResult(requestCode, resultCode, data)
  }

  private fun authenticate() {
    if (isAuthenticating || !lockState.locked.value || !biometricEnabled) return
    isAuthenticating = true
    lockError = null
    biometricGate.authenticate(
      onSuccess = {
        isAuthenticating = false
        lockState.onAuthenticationSucceeded()
      },
      onFailure = {
        isAuthenticating = false
        lockState.onAuthenticationFailed()
        lockError = getString(R.string.lock_failed)
      },
    )
  }

  private fun requestSensitiveAction(onAuthorized: () -> Unit) {
    if (!SensitiveActionPolicy.shouldAuthenticate(biometricEnabled, requireSensitiveAuth)) {
      onAuthorized()
      return
    }
    if (isAuthenticating) return
    isAuthenticating = true
    biometricGate.authenticate(
      onSuccess = {
        isAuthenticating = false
        onAuthorized()
      },
      onFailure = { isAuthenticating = false },
    )
  }

  /** Always confirms the person before enabling or disabling the biometric preference. */
  private fun requestBiometricChange(onAuthorized: () -> Unit, onFailure: () -> Unit = {}) {
    if (isAuthenticating) return
    isAuthenticating = true
    biometricGate.authenticate(
      onSuccess = {
        isAuthenticating = false
        onAuthorized()
      },
      onFailure = {
        isAuthenticating = false
        onFailure()
      },
    )
  }

  private fun applyWindowPrivacy(preferences: UserPreferences) {
    if (preferences.screenProtection) {
      window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
    } else {
      window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      setRecentsScreenshotEnabled(!preferences.hideInRecents)
    }
  }

  private companion object {
    const val KEY_QUICK_ADD_ONLY = "quick_add_only"
  }
}
