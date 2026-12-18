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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import com.chiu.finance.ui.security.ChiuAlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import com.chiu.finance.ui.security.ChiuDropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import com.chiu.finance.ui.components.ChiuFilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.chiu.finance.ui.security.ChiuModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.chiu.finance.ui.components.ChiuTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import com.chiu.finance.core.money.AmountInput
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.GroupedAmountVisualTransformation
import com.chiu.finance.core.ui.LocalGrouping
import com.chiu.finance.core.ui.PrivacyToggleButton
import com.chiu.finance.core.ui.effectiveGrouping
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.BalanceCalculator
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.theme.LocalChiuColors
import com.chiu.finance.ui.theme.moneyRow
import com.chiu.finance.ui.icons.ChiuIcons
import com.chiu.finance.ui.components.ChiuEmptyState
import com.chiu.finance.ui.components.ChiuErrorState
import com.chiu.finance.ui.components.ChiuSaveButton
import com.chiu.finance.ui.components.rememberRetainedSheetState
import com.chiu.finance.ui.transactions.AddTransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountsScreen(
  viewModel: AccountsViewModel,
  addTransactionViewModel: AddTransactionViewModel,
  onOpenTransactions: () -> Unit,
  onOpenLedger: (String) -> Unit,
  onOpenSettings: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  onOpenNetWorth: () -> Unit = {},
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val formState by viewModel.formState.collectAsStateWithLifecycle()
  val retainedForm = rememberRetainedSheetState(formState)
  var menuOpen by rememberSaveable { mutableStateOf(false) }

  Scaffold(
    modifier = modifier,
    topBar = {
      ChiuTopAppBar(
        title = { Text(stringResource(R.string.accounts_title)) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = ChiuIcons.back,
              contentDescription = stringResource(R.string.back),
            )
          }
        },
        actions = {
          PrivacyToggleButton()
          IconButton(onClick = onOpenTransactions) {
            Icon(
              imageVector = ChiuIcons.transactions,
              contentDescription = stringResource(R.string.transactions_title),
            )
          }
          IconButton(onClick = { menuOpen = true }) {
            Icon(
              imageVector = ChiuIcons.more,
              contentDescription = stringResource(R.string.more),
            )
          }
          ChiuDropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
              text = { Text(stringResource(R.string.add_account)) },
              onClick = {
                menuOpen = false
                viewModel.startAdd()
              },
            )
            DropdownMenuItem(
              text = { Text(stringResource(R.string.net_worth)) },
              onClick = {
                menuOpen = false
                onOpenNetWorth()
              },
              modifier = Modifier.testTag("accounts-net-worth"),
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
      if (retainedForm.state == null && uiState is AccountsUiState.Content) {
        ExtendedFloatingActionButton(
          onClick = addTransactionViewModel::open,
          icon = { Icon(ChiuIcons.add, contentDescription = null) },
          text = { Text(stringResource(R.string.add_transaction)) },
        )
      }
    },
  ) { padding ->
    when (val state = uiState) {
      AccountsUiState.Loading -> LoadingState(Modifier.padding(padding))
      AccountsUiState.Empty ->
        ChiuEmptyState(
          icon = ChiuIcons.accounts,
          title = stringResource(R.string.accounts_empty_title),
          body = stringResource(R.string.accounts_empty_body),
          actionLabel = stringResource(R.string.add_account),
          onAction = viewModel::startAdd,
          modifier = Modifier.padding(padding),
        )
      AccountsUiState.Error ->
        ChiuErrorState(
          modifier = Modifier.padding(padding).fillMaxSize(),
          onRetry = viewModel::retry,
        )
      is AccountsUiState.Content ->
        AccountList(
          accounts = state.accounts,
          modifier = Modifier.padding(padding),
          onOpenLedger = onOpenLedger,
          onEdit = viewModel::startEdit,
        )
    }
  }

  retainedForm.state?.let { form ->
    AccountFormSheet(
      state = if (retainedForm.closing) form.copy(isSaving = false) else form,
      onDismiss = viewModel::dismissForm,
      closing = retainedForm.closing,
      onHidden = retainedForm::clear,
      onNameChange = viewModel::onNameChange,
      onTypeChange = viewModel::onTypeChange,
      onCurrencyChange = viewModel::onCurrencyChange,
      onOpeningBalanceChange = viewModel::onOpeningBalanceChange,
      onCreditLimitChange = viewModel::onCreditLimitChange,
      onStatementDayChange = viewModel::onStatementDayChange,
      onDueDayChange = viewModel::onDueDayChange,
      onMinimumPercentChange = viewModel::onMinimumPercentChange,
      onMinimumFloorChange = viewModel::onMinimumFloorChange,
      onOriginalPrincipalChange = viewModel::onOriginalPrincipalChange,
      onEmiAmountChange = viewModel::onEmiAmountChange,
      onTenureChange = viewModel::onTenureChange,
      onEmiDayChange = viewModel::onEmiDayChange,
      onSave = viewModel::save,
      onArchive = viewModel::archive,
      onStartReconcile = viewModel::startReconcile,
    )

    if (!retainedForm.closing && form.isReconciling) {
      ReconcileDialog(
        state = form,
        onInputChange = viewModel::onReconcileInputChange,
        onCancel = viewModel::cancelReconcile,
        onConfirm = viewModel::confirmReconcile,
      )
    }
  }

}

@Composable
private fun LoadingState(modifier: Modifier) {
  Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
private fun AccountList(
  accounts: List<AccountUi>,
  modifier: Modifier,
  onOpenLedger: (String) -> Unit,
  onEdit: (AccountUi) -> Unit,
) {
  val totalsByCurrency = accounts.groupBy { it.account.currency }
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "accounts-summary") {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = pluralStringResource(R.plurals.accounts_count, accounts.size, accounts.size),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        totalsByCurrency.forEach { (currency, rows) ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = currency.code,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AmountText(
              amountMinorUnits = rows.sumOf { it.balance.netMinorUnits },
              currency = currency,
              style = MaterialTheme.typography.moneyRow,
            )
          }
        }
      }
    }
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
      modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      TypeBadge(account.type)
      Spacer(Modifier.width(12.dp))
      Column(Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = account.name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          IconButton(onClick = onEdit) {
            Icon(
              imageVector = ChiuIcons.edit,
              contentDescription = stringResource(R.string.edit_account),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Text(
          text = "${typeLabel(account.type)} · ${account.currency.code}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(Modifier.width(8.dp))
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
            style = MaterialTheme.typography.moneyRow,
          )
        } else {
          AmountText(
            amountMinorUnits = ui.balance.netMinorUnits,
            currency = account.currency,
            style = MaterialTheme.typography.moneyRow,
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
      Modifier.size(40.dp).clip(CircleShape).background(LocalChiuColors.current.infoDisc),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = ChiuIcons.account(type),
      contentDescription = null,
      modifier = Modifier.size(20.dp),
      tint = LocalChiuColors.current.onInfoDisc,
    )
  }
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
  onStatementDayChange: (String) -> Unit,
  onDueDayChange: (String) -> Unit,
  onMinimumPercentChange: (String) -> Unit,
  onMinimumFloorChange: (String) -> Unit,
  onOriginalPrincipalChange: (String) -> Unit,
  onEmiAmountChange: (String) -> Unit,
  onTenureChange: (String) -> Unit,
  onEmiDayChange: (String) -> Unit,
  onSave: () -> Unit,
  onArchive: () -> Unit,
  onStartReconcile: () -> Unit,
  closing: Boolean = false,
  onHidden: () -> Unit = {},
) {
  val grouping = effectiveGrouping(state.currency, LocalGrouping.current)
  val amountVisual = remember(grouping) { GroupedAmountVisualTransformation(grouping) }
  ChiuModalBottomSheet(
    onDismissRequest = onDismiss,
    isSaving = state.isSaving,
    closing = closing,
    onHidden = onHidden,
    dirtyKey = state.accountId,
    dirtySignature = state.dirtySignature(),
  ) {
    Column(modifier = Modifier.fillMaxWidth().imePadding()) {
      Column(
        modifier =
          Modifier.weight(1f, fill = false)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 4.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Text(
          text =
            stringResource(if (state.isEditing) R.string.edit_account else R.string.add_account),
          style = MaterialTheme.typography.headlineSmall,
        )

        OutlinedTextField(
          value = state.name,
          onValueChange = onNameChange,
          label = { Text(stringResource(R.string.account_name)) },
          isError = state.error == AccountFormError.NameRequired,
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

      Text(stringResource(R.string.account_type), style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AccountType.entries.forEach { type ->
          ChiuFilterChip(
            selected = state.type == type,
            onClick = { onTypeChange(type) },
            label = { Text(typeLabel(type)) },
          )
        }
      }

      Text(stringResource(R.string.account_currency), style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Currencies.all.forEach { currency ->
          ChiuFilterChip(
            selected = state.currency == currency,
            onClick = { onCurrencyChange(currency) },
            enabled = !state.isEditing,
            label = { Text("${currency.code} ${currency.symbol}") },
          )
        }
      }

      OutlinedTextField(
        value = state.openingBalanceInput,
        onValueChange = { onOpeningBalanceChange(AmountInput.sanitize(it, state.currency.minorUnits)) },
        label = { Text(stringResource(R.string.opening_balance)) },
        prefix = { Text(state.currency.symbol) },
        isError = state.error == AccountFormError.InvalidOpeningBalance,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        visualTransformation = amountVisual,
        modifier = Modifier.fillMaxWidth(),
      )

      if (state.type == AccountType.CREDIT_CARD) {
        OutlinedTextField(
          value = state.creditLimitInput,
          onValueChange = { onCreditLimitChange(AmountInput.sanitize(it, state.currency.minorUnits)) },
          label = { Text(stringResource(R.string.credit_limit)) },
          prefix = { Text(state.currency.symbol) },
          isError = state.error == AccountFormError.InvalidCreditLimit,
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          visualTransformation = amountVisual,
          modifier = Modifier.fillMaxWidth(),
        )

        Text(stringResource(R.string.billing_cycle), style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          OutlinedTextField(
            value = state.statementDayInput,
            onValueChange = onStatementDayChange,
            label = { Text(stringResource(R.string.statement_day)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = state.dueDayInput,
            onValueChange = onDueDayChange,
            label = { Text(stringResource(R.string.payment_due_day)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          OutlinedTextField(
            value = state.minimumPercentInput,
            onValueChange = onMinimumPercentChange,
            label = { Text(stringResource(R.string.minimum_due_percent)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = state.minimumFloorInput,
            onValueChange = { onMinimumFloorChange(AmountInput.sanitize(it, state.currency.minorUnits)) },
            label = { Text(stringResource(R.string.minimum_due_floor)) },
            prefix = { Text(state.currency.symbol) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            visualTransformation = amountVisual,
            modifier = Modifier.weight(1f),
          )
        }
        Text(
          text = stringResource(R.string.billing_cycle_hint),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (state.type == AccountType.LOAN) {
        Text(stringResource(R.string.loan_terms), style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          OutlinedTextField(
            value = state.originalPrincipalInput,
            onValueChange = { onOriginalPrincipalChange(AmountInput.sanitize(it, state.currency.minorUnits)) },
            label = { Text(stringResource(R.string.original_principal)) },
            prefix = { Text(state.currency.symbol) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            visualTransformation = amountVisual,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = state.emiAmountInput,
            onValueChange = { onEmiAmountChange(AmountInput.sanitize(it, state.currency.minorUnits)) },
            label = { Text(stringResource(R.string.emi_amount)) },
            prefix = { Text(state.currency.symbol) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            visualTransformation = amountVisual,
            modifier = Modifier.weight(1f),
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          OutlinedTextField(
            value = state.tenureInput,
            onValueChange = onTenureChange,
            label = { Text(stringResource(R.string.tenure_months)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = state.emiDayInput,
            onValueChange = onEmiDayChange,
            label = { Text(stringResource(R.string.emi_day)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
          )
        }
        Text(
          text = stringResource(R.string.loan_terms_hint),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Column(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        state.error?.let { error ->
          Text(
            text = stringResource(errorRes(error)),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
          )
        }
        ChiuSaveButton(
          isSaving = state.isSaving,
          onClick = onSave,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(stringResource(if (state.isSaving) R.string.saving else R.string.save))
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
}

@Composable
private fun ReconcileDialog(
  state: AccountFormState,
  onInputChange: (String) -> Unit,
  onCancel: () -> Unit,
  onConfirm: () -> Unit,
) {
  val grouping = effectiveGrouping(state.currency, LocalGrouping.current)
  val amountVisual = remember(grouping) { GroupedAmountVisualTransformation(grouping) }
  ChiuAlertDialog(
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
          onValueChange = {
            onInputChange(AmountInput.sanitize(it, state.currency.minorUnits))
          },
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
          visualTransformation = amountVisual,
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
    AccountFormError.InvalidStatementDay -> R.string.error_invalid_statement_day
    AccountFormError.InvalidDueDay -> R.string.error_invalid_due_day
    AccountFormError.InvalidMinimumPercent -> R.string.error_invalid_minimum_percent
    AccountFormError.InvalidMinimumFloor -> R.string.error_invalid_minimum_floor
    AccountFormError.InvalidOriginalPrincipal -> R.string.error_invalid_original_principal
    AccountFormError.InvalidEmiAmount -> R.string.error_invalid_emi_amount
    AccountFormError.InvalidTenure -> R.string.error_invalid_tenure
    AccountFormError.InvalidEmiDay -> R.string.error_invalid_emi_day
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
  ChiuTheme {
    ChiuEmptyState(
      icon = ChiuIcons.accounts,
      title = "No accounts yet",
      body = "Add your first account to start tracking.",
      actionLabel = "Add account",
      onAction = {},
      modifier = Modifier.fillMaxSize(),
    )
  }
}

private fun AccountFormState.dirtySignature(): String =
  listOf(
    name.trim(),
    type.name,
    currency.code,
    openingBalanceInput.trim(),
    creditLimitInput.trim(),
    statementDayInput.trim(),
    dueDayInput.trim(),
    minimumPercentInput.trim(),
    minimumFloorInput.trim(),
    originalPrincipalInput.trim(),
    emiAmountInput.trim(),
    tenureInput.trim(),
    emiDayInput.trim(),
  ).joinToString("|")
