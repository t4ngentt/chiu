package com.chiu.finance

import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.chiu.finance.R
import com.chiu.finance.core.ui.LocalGrouping
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.domain.attachment.AttachmentRepository
import com.chiu.finance.domain.preferences.LockTimeout
import com.chiu.finance.domain.preferences.ThemeMode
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
import com.chiu.finance.ui.compare.ComparisonViewModel
import com.chiu.finance.ui.dashboard.DashboardViewModel
import com.chiu.finance.ui.ledger.LedgerViewModel
import com.chiu.finance.ui.components.chiuAdaptiveWidth
import com.chiu.finance.ui.onboarding.OnboardingScreen
import com.chiu.finance.ui.onboarding.OnboardingUiState
import com.chiu.finance.ui.onboarding.OnboardingViewModel
import com.chiu.finance.ui.security.AppLockViewModel
import com.chiu.finance.ui.security.BiometricGate
import com.chiu.finance.ui.security.LockScreen
import com.chiu.finance.ui.security.LockShell
import com.chiu.finance.ui.settings.SettingsUiState
import com.chiu.finance.ui.settings.SettingsViewModel
import com.chiu.finance.ui.tags.TagViewModel
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.transactions.AddTransactionHost
import com.chiu.finance.ui.transactions.AddTransactionViewModel
import com.chiu.finance.ui.transactions.TransactionsViewModel
import com.chiu.finance.widget.QuickAdd
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

  @Inject lateinit var preferencesRepository: PreferencesRepository
  @Inject lateinit var reminderScheduler: ReminderScheduler
  @Inject lateinit var attachmentRepository: AttachmentRepository

  // Activity-scoped so an unlocked session survives rotation/theme/font-size changes.
  // A fresh process gets a new ViewModel, which starts locked.
  private val appLockViewModel: AppLockViewModel by viewModels()
  private val lockState get() = appLockViewModel.lockState
  private lateinit var biometricGate: BiometricGate
  private var biometricEnabled = false
  private var lockTimeout = LockTimeout.IMMEDIATE
  private var requireSensitiveAuth = true
  private var backgroundedAtElapsed: Long? = null
  private var isAuthenticating by mutableStateOf(false)
  private var lockError by mutableStateOf<String?>(null)
  private var quickAddOnly by mutableStateOf(false)
  private var preferencesReady by mutableStateOf(false)
  private var startupTheme by mutableStateOf<ThemeMode?>(null)
  private var startupPrivacy by mutableStateOf(true)

  private val accountsViewModel: AccountsViewModel by viewModels()
  private val addTransactionViewModel: AddTransactionViewModel by viewModels()
  private val transactionsViewModel: TransactionsViewModel by viewModels()
  private val ledgerViewModel: LedgerViewModel by viewModels()
  private val categoryViewModel: CategoryViewModel by viewModels()
  private val dashboardViewModel: DashboardViewModel by viewModels()
  private val comparisonViewModel: ComparisonViewModel by viewModels()
  private val budgetsViewModel: BudgetsViewModel by viewModels()
  private val billsViewModel: BillsViewModel by viewModels()
  private val calendarViewModel: CalendarViewModel by viewModels()
  private val settingsViewModel: SettingsViewModel by viewModels()
  private val tagViewModel: TagViewModel by viewModels()
  private val onboardingViewModel: OnboardingViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
      runCatching { attachmentRepository.cleanupOnStart() }
    }

    // Never block the main thread on DataStore. The first frame is a blank loading surface
    // until the first preference emission (or a short timeout) arrives; the lock is held
    // fail-closed in the meantime. The widget path skips that wait entirely.
    val widgetQuickAdd = QuickAdd.consume(this, intent)
    quickAddOnly =
      widgetQuickAdd || (savedInstanceState?.getBoolean(KEY_QUICK_ADD_ONLY) == true)
    preferencesReady = false
    // The widget never unlocks the app. It renders only the quick-add sheet and closes after
    // saving, so a widget tap can never expose balances or navigation without authentication.
    // AppLockViewModel starts locked for a fresh process; a retained ViewModel stays unlocked
    // across configuration changes.
    biometricGate = BiometricGate(this)

    lifecycleScope.launch {
      val first = withTimeoutOrNull(2_000) { preferencesRepository.preferences.first() }
      if (first != null) {
        startupTheme = first.themeMode
        startupPrivacy = bootstrapPrivacyMode(first.privacyMode)
        biometricEnabled = first.biometricLock
        lockTimeout = first.lockTimeout
        requireSensitiveAuth = first.requireAuthForSensitiveActions
        applyWindowPrivacy(first)
        if (first.notificationsEnabled) reminderScheduler.schedule()
        // Do not re-lock a retained unlock (configuration change). Enabling biometric lock
        // takes effect on the next background/timeout, while disabling it unlocks now.
        if (!first.biometricLock) lockState.onAuthenticationSucceeded()
      } else {
        biometricEnabled = true
      }
      preferencesReady = true

      preferencesRepository.preferences.collect { preferences ->
        startupTheme = preferences.themeMode
        startupPrivacy = bootstrapPrivacyMode(preferences.privacyMode)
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
      val themeMode = storedTheme ?: startupTheme
      val storedPrivacy = (settings as? SettingsUiState.Content)?.preferences?.privacyMode
      val privacyMode = storedPrivacy ?: startupPrivacy
      val groupingOverride = (settings as? SettingsUiState.Content)?.preferences?.groupingOverride
      val onboardingContent = (onboarding as? OnboardingUiState.Show)?.content
      val displayTheme = onboardingContent?.themeMode ?: themeMode ?: ThemeMode.LIGHT
      val darkTheme = displayTheme.isDark(isSystemInDarkTheme())
      SideEffect {
        WindowCompat.getInsetsController(window, window.decorView).apply {
          isAppearanceLightStatusBars = !darkTheme
          isAppearanceLightNavigationBars = !darkTheme
        }
      }
      ChiuTheme(themeMode = displayTheme) {
        if (!preferencesReady) {
          Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
              modifier = Modifier.fillMaxSize().safeDrawingPadding(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            ) {
              Image(
                painter = painterResource(R.drawable.chiu_mark),
                contentDescription = null,
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                modifier = Modifier.size(64.dp),
              )
              Spacer(Modifier.height(16.dp))
              CircularProgressIndicator(strokeWidth = 2.dp)
            }
          }
        } else if (quickAddOnly) {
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
        } else {
          LockShell(
            locked = locked,
            lockContent = {
              LockScreen(
                isAuthenticating = isAuthenticating,
                error = lockError,
                onUnlock = ::authenticate,
              )
            },
          ) {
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
                    modifier = Modifier.chiuAdaptiveWidth(),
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
                      comparisonViewModel,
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
          LaunchedEffect(locked) {
            if (locked) authenticate()
          }
        }
      }
    }

    if (quickAddOnly && addTransactionViewModel.formState.value == null) {
      addTransactionViewModel.openQuickAdd()
    }
  }

  override fun onNewIntent(intent: android.content.Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    if (QuickAdd.consume(this, intent)) {
      // Keep the lock state untouched: a widget tap gets the one sheet it asked for.
      if (lockState.locked.value) quickAddOnly = true
      addTransactionViewModel.openQuickAdd()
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

  override fun onDestroy() {
    if (::biometricGate.isInitialized) biometricGate.cancel()
    super.onDestroy()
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
      onCancel = {
        isAuthenticating = false
        lockError = null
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
      onCancel = { isAuthenticating = false },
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
      onCancel = {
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
