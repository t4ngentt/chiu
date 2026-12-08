package com.chiu.finance

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.chiu.finance.core.ui.LocalGrouping
import com.chiu.finance.ui.accounts.AccountsScreen
import com.chiu.finance.ui.accounts.AccountsViewModel
import com.chiu.finance.ui.categories.CategoryScreen
import com.chiu.finance.ui.categories.CategoryViewModel
import com.chiu.finance.ui.ledger.LedgerScreen
import com.chiu.finance.ui.ledger.LedgerViewModel
import com.chiu.finance.ui.settings.SettingsScreen
import com.chiu.finance.ui.settings.SettingsUiState
import com.chiu.finance.ui.settings.SettingsViewModel
import com.chiu.finance.ui.transactions.AddTransactionViewModel
import com.chiu.finance.ui.transactions.TransactionsScreen
import com.chiu.finance.ui.transactions.TransactionsViewModel

@Composable
fun MainNavigation(
  accountsViewModel: AccountsViewModel,
  addTransactionViewModel: AddTransactionViewModel,
  transactionsViewModel: TransactionsViewModel,
  ledgerViewModel: LedgerViewModel,
  categoryViewModel: CategoryViewModel,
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
              onOpenTransactions = { backStack.add(Transactions) },
              onOpenLedger = { accountId -> backStack.add(Ledger(accountId)) },
              onOpenSettings = { backStack.add(Settings) },
            )
          }
          entry<Ledger> { key ->
            LaunchedEffect(key.accountId) { ledgerViewModel.open(key.accountId) }
            LedgerScreen(
              viewModel = ledgerViewModel,
              addTransactionViewModel = addTransactionViewModel,
              onBack = { backStack.removeLastOrNull() },
            )
          }
          entry<Transactions> {
            TransactionsScreen(
              viewModel = transactionsViewModel,
              addTransactionViewModel = addTransactionViewModel,
              onBack = { backStack.removeLastOrNull() },
            )
          }
          entry<Settings> {
            SettingsScreen(
              viewModel = settingsViewModel,
              onOpenCategories = { backStack.add(CategorySettings) },
              onBack = { backStack.removeLastOrNull() },
            )
          }
          entry<CategorySettings> {
            CategoryScreen(
              viewModel = categoryViewModel,
              onBack = { backStack.removeLastOrNull() },
            )
          }
        },
    )
  }
}
