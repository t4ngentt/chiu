package com.chiu.finance

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.chiu.finance.core.ui.LocalGrouping
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.core.ui.LocalPrivacyToggle
import com.chiu.finance.ui.accounts.AccountsScreen
import com.chiu.finance.ui.accounts.AccountsViewModel
import com.chiu.finance.ui.bills.BillsScreen
import com.chiu.finance.ui.bills.BillsViewModel
import com.chiu.finance.ui.budgets.BudgetsScreen
import com.chiu.finance.ui.budgets.BudgetsViewModel
import com.chiu.finance.ui.calendar.CalendarScreen
import com.chiu.finance.ui.calendar.CalendarViewModel
import com.chiu.finance.ui.categories.CategoryScreen
import com.chiu.finance.ui.categories.CategoryViewModel
import com.chiu.finance.ui.dashboard.DashboardScreen
import com.chiu.finance.ui.dashboard.DashboardUiState
import com.chiu.finance.ui.dashboard.DashboardViewModel
import com.chiu.finance.ui.flow.FlowScreen
import com.chiu.finance.ui.ledger.LedgerScreen
import com.chiu.finance.ui.ledger.LedgerViewModel
import com.chiu.finance.ui.networth.NetWorthScreen
import com.chiu.finance.ui.navigation.DockDestination
import com.chiu.finance.ui.navigation.DockMetrics
import com.chiu.finance.ui.navigation.FloatingDock
import com.chiu.finance.ui.settings.SettingsScreen
import com.chiu.finance.ui.settings.SettingsUiState
import com.chiu.finance.ui.settings.SettingsViewModel
import com.chiu.finance.ui.tags.TagScreen
import com.chiu.finance.ui.tags.TagViewModel
import com.chiu.finance.ui.transactions.AddTransactionHost
import com.chiu.finance.ui.transactions.AddTransactionViewModel
import com.chiu.finance.ui.transactions.TransactionFilter
import com.chiu.finance.ui.transactions.TransactionFilters
import com.chiu.finance.ui.transactions.TransactionsScreen
import com.chiu.finance.ui.transactions.TransactionsViewModel
import java.time.YearMonth

@Composable
fun MainNavigation(
  accountsViewModel: AccountsViewModel,
  addTransactionViewModel: AddTransactionViewModel,
  transactionsViewModel: TransactionsViewModel,
  ledgerViewModel: LedgerViewModel,
  categoryViewModel: CategoryViewModel,
  dashboardViewModel: DashboardViewModel,
  budgetsViewModel: BudgetsViewModel,
  calendarViewModel: CalendarViewModel,
  settingsViewModel: SettingsViewModel,
  tagViewModel: TagViewModel,
  billsViewModel: BillsViewModel,
  onSensitiveAction: (() -> Unit) -> Unit = { action -> action() },
  onBiometricAuth: (() -> Unit) -> Unit = { action -> action() },
) {
  val backStack = rememberNavBackStack(Home)
  val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()
  val groupingOverride =
    (settings as? SettingsUiState.Content)?.preferences?.groupingOverride
  val current = backStack.lastOrNull()
  val privacy = LocalPrivacy.current
  val snackbarHostState = remember { SnackbarHostState() }
  val savedMessage = stringResource(R.string.transaction_saved)
  val deletedMessage = stringResource(R.string.transaction_deleted)
  val restoreFailedMessage = stringResource(R.string.transaction_restore_failed)
  val undoLabel = stringResource(R.string.undo)

  LaunchedEffect(addTransactionViewModel, savedMessage) {
    addTransactionViewModel.saved.collect { snackbarHostState.showSnackbar(savedMessage) }
  }
  LaunchedEffect(addTransactionViewModel, deletedMessage, undoLabel) {
    addTransactionViewModel.deletedEvents.collect { deleted ->
      val result =
        snackbarHostState.showSnackbar(
          message = deletedMessage,
          actionLabel = undoLabel,
          duration = SnackbarDuration.Long,
        )
      if (result == SnackbarResult.ActionPerformed) {
        addTransactionViewModel.undoDelete(deleted.id)
      } else {
        addTransactionViewModel.clearLastDeleted(deleted.id)
      }
    }
  }
  LaunchedEffect(addTransactionViewModel, restoreFailedMessage) {
    addTransactionViewModel.undoFailure.collect {
      snackbarHostState.showSnackbar(restoreFailedMessage)
    }
  }

  fun switchTab(destination: NavKey) {
    while (backStack.size > 1) backStack.removeLastOrNull()
    if (backStack.isEmpty()) backStack.add(destination) else backStack[0] = destination
  }

  CompositionLocalProvider(
    LocalGrouping provides groupingOverride,
    LocalPrivacyToggle provides { settingsViewModel.setPrivacyMode(!privacy) },
  ) {
    Box(Modifier.fillMaxSize()) {
      NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = Modifier.fillMaxSize(),
        entryProvider =
          entryProvider {
            entry<Home> {
              val billsState by billsViewModel.uiState.collectAsStateWithLifecycle()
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
                onOpenNetWorth = { backStack.add(NetWorth) },
                onOpenBills = { backStack.add(Bills) },
                onAddBill = {
                  billsViewModel.startAdd()
                  backStack.add(Bills)
                },
                billsState = billsState,
                onOpenCalendar = { yearMonth ->
                  calendarViewModel.openMonth(yearMonth)
                  backStack.add(Calendar(yearMonth.year, yearMonth.monthValue))
                },
                onOpenSettings = { backStack.add(Settings) },
                onOpenCategory = { category, start, end ->
                  transactionsViewModel.onQueryChange("")
                  transactionsViewModel.onFilterChange(TransactionFilter.ALL)
                  transactionsViewModel.onFiltersChange(
                    TransactionFilters(
                      categoryId = category.categoryId,
                      startDate = start,
                      endDate = end,
                    )
                  )
                  switchTab(Transactions)
                },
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
                onOpenRow = { row ->
                  val categoryId =
                    row.toId
                      ?.removePrefix("expense-")
                      ?.takeIf { it != "__uncategorized__" && it != "other" && it != "saved" }
                  val period =
                    (dashboardViewModel.uiState.value as? DashboardUiState.Content)
                      ?.report
                      ?.period
                  transactionsViewModel.onQueryChange("")
                  transactionsViewModel.onFilterChange(TransactionFilter.ALL)
                  transactionsViewModel.onFiltersChange(
                    TransactionFilters(
                      categoryId = categoryId,
                      startDate = period?.start,
                      endDate = period?.endInclusive,
                    )
                  )
                  switchTab(Transactions)
                },
              )
            }
            entry<NetWorth> {
              NetWorthScreen(
                viewModel = dashboardViewModel,
                onBack = { backStack.removeLastOrNull() },
              )
            }
            entry<Bills> {
              BillsScreen(
                viewModel = billsViewModel,
                onBack = { backStack.removeLastOrNull() },
              )
            }
            entry<Budgets> {
              BudgetsScreen(
                viewModel = budgetsViewModel,
                onAddAccount = {
                  accountsViewModel.startAdd()
                  backStack.add(Accounts)
                },
              )
            }
            entry<Calendar> { key ->
              CalendarScreen(
                viewModel = calendarViewModel,
                initialMonth =
                  if (key.year != null && key.month != null) {
                    YearMonth.of(key.year, key.month)
                  } else {
                    null
                  },
                onOpenAccounts = { backStack.add(Accounts) },
                onEditTransaction = { transaction ->
                  addTransactionViewModel.openEdit(transaction)
                },
              )
            }
            entry<Settings> {
              SettingsScreen(
                viewModel = settingsViewModel,
                onOpenCategories = { backStack.add(CategorySettings) },
                onOpenTags = { backStack.add(TagSettings) },
                onOpenBills = { backStack.add(Bills) },
                onBack = { backStack.removeLastOrNull() },
                onSensitiveAction = onSensitiveAction,
                onBiometricAuth = onBiometricAuth,
              )
            }
            entry<CategorySettings> {
              CategoryScreen(
                viewModel = categoryViewModel,
                onBack = { backStack.removeLastOrNull() },
              )
            }
            entry<TagSettings> {
              TagScreen(
                viewModel = tagViewModel,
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
          is Calendar -> DockDestination.CALENDAR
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
              DockDestination.CALENDAR -> {
                calendarViewModel.today()
                switchTab(Calendar())
              }
            }
          },
          onQuickAdd = { addTransactionViewModel.open() },
          modifier = Modifier.align(Alignment.BottomCenter),
        )
      }
      SnackbarHost(
        hostState = snackbarHostState,
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .padding(
              bottom = if (dockDestination != null) DockMetrics.clearance else 16.dp
            ),
      )
    }
  }
}
