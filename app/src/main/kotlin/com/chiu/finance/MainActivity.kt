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
import com.chiu.finance.ui.transactions.AddTransactionViewModel
import com.chiu.finance.ui.transactions.TransactionsViewModel
import com.chiu.finance.widget.QuickAdd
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

    // One tiny blocking read so the first Compose frame already has the chosen theme and
    // privacy state. DataStore is local and the flow emits immediately; the timeout prevents
    // an ANR if the store is unexpectedly slow, falling back to the system theme and
    // fail-closed privacy (amounts masked).
    val bootstrap =
      runBlocking {
        withTimeoutOrNull(750) { preferencesRepository.preferences.first() }
      }
    val initialTheme = bootstrap?.themeMode
    val initialPrivacy = bootstrapPrivacyMode(bootstrap?.privacyMode)
    val initialBiometric = bootstrap?.biometricLock ?: true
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
        if (locked) {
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
              is OnboardingUiState.Show -> OnboardingScreen(onboardingViewModel)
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
                  )
                }
            }
          }
        }
      }
    }

    if (QuickAdd.consume(intent)) {
      window.decorView.post { addTransactionViewModel.open() }
    }
  }

  override fun onNewIntent(intent: android.content.Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    if (QuickAdd.consume(intent)) addTransactionViewModel.open()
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
}
