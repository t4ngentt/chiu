package com.chiu.finance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.ui.accounts.AccountsViewModel
import com.chiu.finance.ui.budgets.BudgetsViewModel
import com.chiu.finance.ui.calendar.CalendarViewModel
import com.chiu.finance.ui.categories.CategoryViewModel
import com.chiu.finance.ui.dashboard.DashboardViewModel
import com.chiu.finance.ui.ledger.LedgerViewModel
import com.chiu.finance.ui.settings.SettingsUiState
import com.chiu.finance.ui.settings.SettingsViewModel
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.transactions.AddTransactionViewModel
import com.chiu.finance.ui.transactions.TransactionsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

  private val accountsViewModel: AccountsViewModel by viewModels()
  private val addTransactionViewModel: AddTransactionViewModel by viewModels()
  private val transactionsViewModel: TransactionsViewModel by viewModels()
  private val ledgerViewModel: LedgerViewModel by viewModels()
  private val categoryViewModel: CategoryViewModel by viewModels()
  private val dashboardViewModel: DashboardViewModel by viewModels()
  private val budgetsViewModel: BudgetsViewModel by viewModels()
  private val calendarViewModel: CalendarViewModel by viewModels()
  private val settingsViewModel: SettingsViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    enableEdgeToEdge()
    setContent {
      val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()
      val themeMode = (settings as? SettingsUiState.Content)?.preferences?.themeMode
      ChiuTheme(themeMode = themeMode) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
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
          )
        }
      }
    }
  }
}
