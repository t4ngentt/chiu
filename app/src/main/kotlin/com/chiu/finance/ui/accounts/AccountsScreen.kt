package com.chiu.finance.ui.accounts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List as ListIcon
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.BalanceCalculator
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.transactions.AddTransactionSheet
import com.chiu.finance.ui.transactions.AddTransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountsScreen(
  viewModel: AccountsViewModel,
  addTransactionViewModel: AddTransactionViewModel,
  onOpenTransactions: () -> Unit,
  onOpenLedger: (String) -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val formState by viewModel.formState.collectAsStateWithLifecycle()
  val addForm by addTransactionViewModel.formState.collectAsStateWithLifecycle()
  val addAccounts by addTransactionViewModel.accounts.collectAsStateWithLifecycle()
  val addCategories by addTransactionViewModel.categories.collectAsStateWithLifecycle()
  val addMerchants by addTransactionViewModel.recentMerchants.collectAsStateWithLifecycle()
  val addTags by addTransactionViewModel.recentTags.collectAsStateWithLifecycle()
  val addSaved by addTransactionViewModel.savedTransactions.collectAsStateWithLifecycle()
  var menuOpen by remember { mutableStateOf(false) }

  Scaffold(
    modifier = modifier,
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.accounts_title)) },
        actions = {
          IconButton(onClick = onOpenTransactions) {
            Icon(
              imageVector = Icons.Default.ListIcon,
              contentDescription = stringResource(R.string.transactions_title),
            )
          }
          IconButton(onClick = { menuOpen = true }) {
            Icon(
              imageVector = Icons.Default.MoreVert,
              contentDescription = stringResource(R.string.more),
            )
          }
          DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
              text = { Text(stringResource(R.string.add_account)) },
              onClick = {
                menuOpen = false
                viewModel.startAdd()
              },
            )
            DropdownMenuItem(
              text = { Text(stringResource(R.string.settings)) },
              onClick = {
                menuOpen = false
                onOpenSettings()
              },
            )
          }
        },
      )
    },
    floatingActionButton = {
      if (formState == null && addForm == null && uiState is AccountsUiState.Content) {
        ExtendedFloatingActionButton(
          onClick = addTransactionViewModel::open,
          icon = { Icon(Icons.Default.Add, contentDescription = null) },
          text = { Text(stringResource(R.string.add_transaction)) },
        )
      }
    },
  ) { padding ->
    when (val state = uiState) {
      AccountsUiState.Loading -> LoadingState(Modifier.padding(padding))
      AccountsUiState.Empty -> EmptyState(Modifier.padding(padding), viewModel::startAdd)
      AccountsUiState.Error -> ErrorState(Modifier.padding(padding))
      is AccountsUiState.Content ->
        AccountList(
          accounts = state.accounts,
          modifier = Modifier.padding(padding),
          onOpenLedger = onOpenLedger,
          onEdit = viewModel::startEdit,
        )
    }
  }

  formState?.let { form ->
    AccountFormSheet(
      state = form,
      onDismiss = viewModel::dismissForm,
      onNameChange = viewModel::onNameChange,
      onTypeChange = viewModel::onTypeChange,
      onCurrencyChange = viewModel::onCurrencyChange,
      onOpeningBalanceChange = viewModel::onOpeningBalanceChange,
      onCreditLimitChange = viewModel::onCreditLimitChange,
      onSave = viewModel::save,
      onArchive = viewModel::archive,
      onStartReconcile = viewModel::startReconcile,
    )

    if (form.isReconciling) {
      ReconcileDialog(
        state = form,
        onInputChange = viewModel::onReconcileInputChange,
        onCancel = viewModel::cancelReconcile,
        onConfirm = viewModel::confirmReconcile,
      )
    }
  }

  addForm?.let { form ->
    AddTransactionSheet(
      form = form,
      accounts = addAccounts,
      categories = addCategories,
      merchantSuggestions = addMerchants,
      tagSuggestions = addTags,
      savedTransactions = addSaved,
      onDismiss = addTransactionViewModel::close,
      onAmountChange = addTransactionViewModel::onAmountChange,
      onTypeChange = addTransactionViewModel::onTypeChange,
      onTransferChange = addTransactionViewModel::onTransferChange,
      onSpendClassChange = addTransactionViewModel::onSpendClassChange,
      onAccountChange = addTransactionViewModel::onAccountChange,
      onDestinationChange = addTransactionViewModel::onDestinationChange,
      onCategoryChange = addTransactionViewModel::onCategoryChange,
      onDateChange = addTransactionViewModel::onDateChange,
      onMerchantChange = addTransactionViewModel::onMerchantChange,
      onNoteChange = addTransactionViewModel::onNoteChange,
      onTagsChange = addTransactionViewModel::onTagsChange,
      onSaveAsFavouriteChange = addTransactionViewModel::onSaveAsFavouriteChange,
      onFavouriteLabelChange = addTransactionViewModel::onFavouriteLabelChange,
      onUseSaved = addTransactionViewModel::useSaved,
      onSave = addTransactionViewModel::save,
      onDelete = addTransactionViewModel::delete,
    )
  }
}

@Composable
private fun LoadingState(modifier: Modifier) {
  Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
private fun ErrorState(modifier: Modifier) {
  Box(modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
    Text(
      text = stringResource(R.string.error_load_failed),
      style = MaterialTheme.typography.bodyLarge,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun EmptyState(modifier: Modifier, onAdd: () -> Unit) {
  Column(
    modifier = modifier.fillMaxSize().padding(32.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = stringResource(R.string.accounts_empty_title),
      style = MaterialTheme.typography.headlineSmall,
      textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(8.dp))
    Text(
      text = stringResource(R.string.accounts_empty_body),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(24.dp))
    Button(onClick = onAdd) { Text(stringResource(R.string.add_account)) }
  }
}

@Composable
private fun AccountList(
  accounts: List<AccountUi>,
  modifier: Modifier,
  onOpenLedger: (String) -> Unit,
  onEdit: (AccountUi) -> Unit,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    items(accounts, key = { it.account.id }) { ui ->
      AccountCard(
        ui = ui,
        onClick = { onOpenLedger(ui.account.id) },
        onEdit = { onEdit(ui) },
      )
    }
  }
}

@Composable
private fun AccountCard(ui: AccountUi, onClick: () -> Unit, onEdit: () -> Unit) {
  val account = ui.account
  Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      TypeBadge(account.type)
      Spacer(Modifier.width(12.dp))
      Column(Modifier.weight(1f)) {
        Text(
          text = account.name,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = "${typeLabel(account.type)} · ${account.currency.code}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(Modifier.width(8.dp))
      IconButton(onClick = onEdit) {
        Icon(
          imageVector = Icons.Default.Edit,
          contentDescription = stringResource(R.string.edit_account),
        )
      }
      Spacer(Modifier.width(4.dp))
      Column(horizontalAlignment = Alignment.End) {
        if (account.type.isLiability) {
          Text(
            text = stringResource(R.string.owed),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          AmountText(
            amountMinorUnits = ui.balance.owedMinorUnits,
            currency = account.currency,
            style = MaterialTheme.typography.titleMedium,
          )
        } else {
          AmountText(
            amountMinorUnits = ui.balance.netMinorUnits,
            currency = account.currency,
            style = MaterialTheme.typography.titleMedium,
          )
        }
      }
    }
  }
}

@Composable
private fun TypeBadge(type: AccountType) {
  Box(
    modifier =
      Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = shortType(type),
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onPrimaryContainer,
    )
  }
}

private fun shortType(type: AccountType): String =
  when (type) {
    AccountType.BANK -> "BK"
    AccountType.CASH -> "CA"
    AccountType.WALLET -> "WA"
    AccountType.CREDIT_CARD -> "CC"
    AccountType.LOAN -> "LN"
  }

@Composable
private fun typeLabel(type: AccountType): String =
  stringResource(
    when (type) {
      AccountType.BANK -> R.string.type_bank
      AccountType.CASH -> R.string.type_cash
      AccountType.WALLET -> R.string.type_wallet
      AccountType.CREDIT_CARD -> R.string.type_credit_card
      AccountType.LOAN -> R.string.type_loan
    }
  )

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun AccountFormSheet(
  state: AccountFormState,
  onDismiss: () -> Unit,
  onNameChange: (String) -> Unit,
  onTypeChange: (AccountType) -> Unit,
  onCurrencyChange: (Currency) -> Unit,
  onOpeningBalanceChange: (String) -> Unit,
  onCreditLimitChange: (String) -> Unit,
  onSave: () -> Unit,
  onArchive: () -> Unit,
  onStartReconcile: () -> Unit,
) {
  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .imePadding()
          .padding(horizontal = 24.dp)
          .padding(bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        text = stringResource(if (state.isEditing) R.string.edit_account else R.string.add_account),
        style = MaterialTheme.typography.headlineSmall,
      )

      OutlinedTextField(
        value = state.name,
        onValueChange = onNameChange,
        label = { Text(stringResource(R.string.account_name)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      Text(stringResource(R.string.account_type), style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AccountType.entries.forEach { type ->
          FilterChip(
            selected = state.type == type,
            onClick = { onTypeChange(type) },
            label = { Text(typeLabel(type)) },
          )
        }
      }

      Text(stringResource(R.string.account_currency), style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Currencies.all.forEach { currency ->
          FilterChip(
            selected = state.currency == currency,
            onClick = { onCurrencyChange(currency) },
            enabled = !state.isEditing,
            label = { Text("${currency.code} ${currency.symbol}") },
          )
        }
      }

      OutlinedTextField(
        value = state.openingBalanceInput,
        onValueChange = onOpeningBalanceChange,
        label = { Text(stringResource(R.string.opening_balance)) },
        prefix = { Text(state.currency.symbol) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth(),
      )

      if (state.type == AccountType.CREDIT_CARD) {
        OutlinedTextField(
          value = state.creditLimitInput,
          onValueChange = onCreditLimitChange,
          label = { Text(stringResource(R.string.credit_limit)) },
          prefix = { Text(state.currency.symbol) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          modifier = Modifier.fillMaxWidth(),
        )
      }

      state.error?.let { error ->
        Text(
          text = stringResource(errorRes(error)),
          color = MaterialTheme.colorScheme.error,
          style = MaterialTheme.typography.bodySmall,
        )
      }

      Button(
        onClick = onSave,
        enabled = !state.isSaving,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(stringResource(R.string.save))
      }

      if (state.isEditing) {
        OutlinedButton(
          onClick = onStartReconcile,
          enabled = !state.isSaving,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(stringResource(R.string.reconcile))
        }
        TextButton(onClick = onArchive, enabled = !state.isSaving) {
          Text(
            text = stringResource(R.string.archive_account),
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    }
  }
}

@Composable
private fun ReconcileDialog(
  state: AccountFormState,
  onInputChange: (String) -> Unit,
  onCancel: () -> Unit,
  onConfirm: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onCancel,
    title = { Text(stringResource(R.string.reconcile_title)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text =
            stringResource(
              if (state.type.isLiability) R.string.currently_owed else R.string.current_balance
            ),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AmountText(
          amountMinorUnits =
            if (state.type.isLiability) -state.currentBalanceMinorUnits
            else state.currentBalanceMinorUnits,
          currency = state.currency,
          showMinorUnits = true,
          style = MaterialTheme.typography.headlineSmall,
        )
        OutlinedTextField(
          value = state.reconcileInput.orEmpty(),
          onValueChange = onInputChange,
          label = {
            Text(
              stringResource(
                if (state.type.isLiability) R.string.amount_owed else R.string.actual_balance
              )
            )
          },
          prefix = { Text(state.currency.symbol) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          isError = state.error == AccountFormError.InvalidReconcileBalance,
        )
        if (state.error == AccountFormError.InvalidReconcileBalance) {
          Text(
            text = stringResource(R.string.error_invalid_reconcile_balance),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onConfirm, enabled = !state.isSaving) {
        Text(stringResource(R.string.confirm))
      }
    },
    dismissButton = {
      TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) }
    },
  )
}

private fun errorRes(error: AccountFormError): Int =
  when (error) {
    AccountFormError.NameRequired -> R.string.error_name_required
    AccountFormError.InvalidOpeningBalance -> R.string.error_invalid_opening_balance
    AccountFormError.InvalidCreditLimit -> R.string.error_invalid_credit_limit
    AccountFormError.InvalidReconcileBalance -> R.string.error_invalid_reconcile_balance
    AccountFormError.SaveFailed -> R.string.error_save_failed
    AccountFormError.ArchiveFailed -> R.string.error_archive_failed
  }

@Preview(showBackground = true)
@Composable
private fun AccountCardPreview() {
  val account =
    Account(
      id = "bank",
      name = "HDFC Savings",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 12_34_500_00,
    )
  ChiuTheme {
    AccountCard(
      ui = AccountUi(account, BalanceCalculator.balance(account, emptyList())),
      onClick = {},
      onEdit = {},
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun EmptyStatePreview() {
  ChiuTheme { EmptyState(Modifier.fillMaxSize(), onAdd = {}) }
}
