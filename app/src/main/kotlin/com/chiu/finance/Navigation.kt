package com.chiu.finance

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.chiu.finance.ui.accounts.AccountsScreen
import com.chiu.finance.ui.accounts.AccountsViewModel

@Composable
fun MainNavigation(accountsViewModel: AccountsViewModel) {
  val backStack = rememberNavBackStack(Accounts)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<Accounts> { AccountsScreen(viewModel = accountsViewModel) }
      },
  )
}
