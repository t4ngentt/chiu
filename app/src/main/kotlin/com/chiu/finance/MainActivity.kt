package com.chiu.finance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.domain.preferences.PreferencesRepository
import com.chiu.finance.domain.preferences.bootstrapPrivacyMode
import com.chiu.finance.domain.preferences.isDark
import com.chiu.finance.ui.accounts.AccountsViewModel
import com.chiu.finance.ui.budgets.BudgetsViewModel
import com.chiu.finance.ui.calendar.CalendarViewModel
import com.chiu.finance.ui.categories.CategoryViewModel
import com.chiu.finance.ui.dashboard.DashboardViewModel
import com.chiu.finance.ui.ledger.LedgerViewModel
import com.chiu.finance.ui.onboarding.OnboardingScreen
import com.chiu.finance.ui.onboarding.OnboardingUiState
import com.chiu.finance.ui.onboarding.OnboardingViewModel
import com.chiu.finance.ui.settings.SettingsUiState
import com.chiu.finance.ui.settings.SettingsViewModel
import com.chiu.finance.ui.tags.TagViewModel
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.transactions.AddTransactionViewModel
import com.chiu.finance.ui.transactions.TransactionsViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

  @Inject lateinit var preferencesRepository: PreferencesRepository

  private val accountsViewModel: AccountsViewModel by viewModels()
  private val addTransactionViewModel: AddTransactionViewModel by viewModels()
  private val transactionsViewModel: TransactionsViewModel by viewModels()
  private val ledgerViewModel: LedgerViewModel by viewModels()
  private val categoryViewModel: CategoryViewModel by viewModels()
  private val dashboardViewModel: DashboardViewModel by viewModels()
  private val budgetsViewModel: BudgetsViewModel by viewModels()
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

    enableEdgeToEdge()
    setContent {
      val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()
      val onboarding by onboardingViewModel.uiState.collectAsStateWithLifecycle()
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
                )
              }
          }
        }
      }
    }
  }
}
