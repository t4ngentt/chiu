package com.chiu.finance

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.chiu.finance.core.ui.LocalGrouping
import com.chiu.finance.ui.accounts.AccountsScreen
import com.chiu.finance.ui.accounts.AccountsViewModel
import com.chiu.finance.ui.settings.SettingsScreen
import com.chiu.finance.ui.settings.SettingsUiState
import com.chiu.finance.ui.settings.SettingsViewModel
import com.chiu.finance.ui.transactions.AddTransactionViewModel

@Composable
fun MainNavigation(
  accountsViewModel: AccountsViewModel,
  addTransactionViewModel: AddTransactionViewModel,
  settingsViewModel: SettingsViewModel,
) {
  val backStack = rememberNavBackStack(Accounts)
  val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()
  val groupingOverride =
    (settings as? SettingsUiState.Content)?.preferences?.groupingOverride

  CompositionLocalProvider(LocalGrouping provides groupingOverride) {
    NavDisplay(
      backStack = backStack,
      onBack = { backStack.removeLastOrNull() },
      entryProvider =
        entryProvider {
          entry<Accounts> {
            AccountsScreen(
              viewModel = accountsViewModel,
              addTransactionViewModel = addTransactionViewModel,
              onOpenSettings = { backStack.add(Settings) },
            )
          }
          entry<Settings> {
            SettingsScreen(
              viewModel = settingsViewModel,
              onBack = { backStack.removeLastOrNull() },
            )
          }
        },
    )
  }
}
