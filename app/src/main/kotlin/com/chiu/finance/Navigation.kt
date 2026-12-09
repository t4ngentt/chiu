package com.chiu.finance

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.chiu.finance.core.ui.LocalGrouping
import com.chiu.finance.ui.accounts.AccountsScreen
import com.chiu.finance.ui.accounts.AccountsViewModel
import com.chiu.finance.ui.categories.CategoryScreen
import com.chiu.finance.ui.categories.CategoryViewModel
import com.chiu.finance.ui.dashboard.DashboardScreen
import com.chiu.finance.ui.dashboard.DashboardViewModel
import com.chiu.finance.ui.flow.FlowScreen
import com.chiu.finance.ui.ledger.LedgerScreen
import com.chiu.finance.ui.ledger.LedgerViewModel
import com.chiu.finance.ui.navigation.DockDestination
import com.chiu.finance.ui.navigation.FloatingDock
import com.chiu.finance.ui.placeholder.PlaceholderScreen
import com.chiu.finance.ui.settings.SettingsScreen
import com.chiu.finance.ui.settings.SettingsUiState
import com.chiu.finance.ui.settings.SettingsViewModel
import com.chiu.finance.ui.transactions.AddTransactionHost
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
  dashboardViewModel: DashboardViewModel,
  settingsViewModel: SettingsViewModel,
) {
  val backStack = rememberNavBackStack(Home)
  val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()
  val groupingOverride =
    (settings as? SettingsUiState.Content)?.preferences?.groupingOverride
  val current = backStack.lastOrNull()

  fun switchTab(destination: NavKey) {
    while (backStack.size > 1) backStack.removeLastOrNull()
    if (backStack.isEmpty()) backStack.add(destination) else backStack[0] = destination
  }

  CompositionLocalProvider(LocalGrouping provides groupingOverride) {
    Box(Modifier.fillMaxSize()) {
      NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = Modifier.fillMaxSize(),
        entryProvider =
          entryProvider {
            entry<Home> {
              DashboardScreen(
                viewModel = dashboardViewModel,
                addTransactionViewModel = addTransactionViewModel,
                onOpenAccounts = { backStack.add(Accounts) },
                onAddAccount = {
                  accountsViewModel.startAdd()
                  backStack.add(Accounts)
                },
                onOpenLedger = { accountId -> backStack.add(Ledger(accountId)) },
                onOpenFlow = { backStack.add(Flow) },
                onOpenSettings = { backStack.add(Settings) },
              )
            }
            entry<Accounts> {
              AccountsScreen(
                viewModel = accountsViewModel,
                addTransactionViewModel = addTransactionViewModel,
                onOpenTransactions = { switchTab(Transactions) },
                onOpenLedger = { accountId -> backStack.add(Ledger(accountId)) },
                onOpenSettings = { backStack.add(Settings) },
                onBack = { backStack.removeLastOrNull() },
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
                onBack = null,
              )
            }
            entry<Flow> {
              FlowScreen(
                viewModel = dashboardViewModel,
                onBack = { backStack.removeLastOrNull() },
              )
            }
            entry<Budgets> {
              PlaceholderScreen(
                title = stringResource(R.string.dock_budgets),
                body = stringResource(R.string.budgets_placeholder),
              )
            }
            entry<Calendar> {
              PlaceholderScreen(
                title = stringResource(R.string.dock_calendar),
                body = stringResource(R.string.calendar_placeholder),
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

      AddTransactionHost(addTransactionViewModel)

      val dockDestination =
        when (current) {
          Home -> DockDestination.HOME
          Transactions -> DockDestination.TRANSACTIONS
          Budgets -> DockDestination.BUDGETS
          Calendar -> DockDestination.CALENDAR
          else -> null
        }
      if (dockDestination != null) {
        FloatingDock(
          selected = dockDestination,
          onSelect = { destination ->
            when (destination) {
              DockDestination.HOME -> switchTab(Home)
              DockDestination.TRANSACTIONS -> switchTab(Transactions)
              DockDestination.BUDGETS -> switchTab(Budgets)
              DockDestination.CALENDAR -> switchTab(Calendar)
            }
          },
          onQuickAdd = { addTransactionViewModel.open() },
          modifier = Modifier.align(Alignment.BottomCenter),
        )
      }
    }
  }
}
