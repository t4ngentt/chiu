package com.chiu.finance.ui.ledger

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import com.chiu.finance.ui.components.ChiuTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.PrivacyToggleButton
import com.chiu.finance.ui.components.ChiuErrorState
import com.chiu.finance.ui.components.CategoryMark
import com.chiu.finance.ui.components.TagMarksRow
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountBalance
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.account.isTransferLeg
import com.chiu.finance.ui.theme.moneyRow
import com.chiu.finance.ui.transactions.AddTransactionViewModel
import com.chiu.finance.ui.transactions.TransferDetailSheet
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

import com.chiu.finance.ui.icons.ChiuIcons
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedgerScreen(
  viewModel: LedgerViewModel,
  addTransactionViewModel: AddTransactionViewModel,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val allTransactions by addTransactionViewModel.allTransactions.collectAsStateWithLifecycle()
  val accounts by addTransactionViewModel.accounts.collectAsStateWithLifecycle()
  var selectedTransferGroupId by rememberSaveable { mutableStateOf<String?>(null) }

  val account = when (val state = uiState) {
    is LedgerUiState.Content -> state.account
    is LedgerUiState.Empty -> state.account
    else -> null
  }

  Scaffold(
    modifier = modifier,
    topBar = {
      ChiuTopAppBar(
        title = { Text(account?.name ?: stringResource(R.string.ledger_title)) },
        actions = { PrivacyToggleButton() },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = ChiuIcons.back,
              contentDescription = stringResource(R.string.back),
            )
          }
        },
      )
    },
    floatingActionButton = {
      val target = account
      if (target != null && !target.archived) {
        ExtendedFloatingActionButton(
          onClick = { addTransactionViewModel.openForAccount(target.id) },
          icon = { Icon(ChiuIcons.add, contentDescription = null) },
          text = { Text(stringResource(R.string.add_transaction)) },
        )
      }
    },
  ) { padding ->
    when (val state = uiState) {
      LedgerUiState.Loading ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      LedgerUiState.Error ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          ChiuErrorState(onRetry = viewModel::retry)
        }
      is LedgerUiState.Empty ->
        EmptyLedger(
          account = state.account,
          balance = state.balance,
          modifier = Modifier.padding(padding),
          onAdd = { addTransactionViewModel.openForAccount(state.account.id) },
        )
      is LedgerUiState.Content ->
        LedgerContent(
          state = state,
          modifier = Modifier.padding(padding),
          onEdit = { transaction ->
            if (transaction.isTransferLeg) {
              selectedTransferGroupId = transaction.transferGroupId
            } else {
              addTransactionViewModel.openEdit(transaction)
            }
          },
        )
    }
  }

  selectedTransferGroupId?.let { groupId ->
    val legs = allTransactions.filter { it.transferGroupId == groupId && it.isTransferLeg }
    val hasBothLegs =
      legs.any { it.type == TransactionType.TRANSFER_OUT } &&
        legs.any { it.type == TransactionType.TRANSFER_IN }
    if (hasBothLegs) {
      TransferDetailSheet(
        legs = legs,
        accounts = accounts,
        onDismiss = { selectedTransferGroupId = null },
        onDelete = addTransactionViewModel::deleteTransfer,
      )
    } else {
      androidx.compose.runtime.LaunchedEffect(groupId) { selectedTransferGroupId = null }
    }
  }
}

@Composable
private fun EmptyLedger(
  account: Account,
  balance: AccountBalance,
  modifier: Modifier,
  onAdd: () -> Unit,
) {
  Column(
    modifier = modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    LedgerHeader(account, balance)
    Column(
      modifier = Modifier.fillMaxSize().padding(16.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = stringResource(R.string.ledger_empty_title),
        style = MaterialTheme.typography.headlineSmall,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(8.dp))
      Text(
        text = stringResource(R.string.ledger_empty_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (!account.archived) {
        Spacer(Modifier.height(24.dp))
        Button(onClick = onAdd) { Text(stringResource(R.string.add_transaction)) }
      }
    }
  }
}

@Composable
private fun LedgerContent(
  state: LedgerUiState.Content,
  modifier: Modifier,
  onEdit: (Transaction) -> Unit,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    item(key = "header") { LedgerHeader(state.account, state.balance) }
    state.days.forEach { day ->
      item(key = "day-${day.date}") { LedgerDayHeader(day) }
      items(day.rows, key = { it.transaction.id }) { row ->
        LedgerRow(row, onClick = { onEdit(row.transaction) })
      }
    }
  }
}

@Composable
private fun LedgerHeader(account: Account, balance: AccountBalance) {
  Card(modifier = Modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = "${typeLabel(account.type)} · ${account.currency.code}" +
          if (account.archived) " · ${stringResource(R.string.archived)}" else "",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text =
          stringResource(
            if (account.type.isLiability) R.string.currently_owed else R.string.current_balance
          ),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      AmountText(
        amountMinorUnits =
          if (account.type.isLiability) balance.owedMinorUnits else balance.netMinorUnits,
        currency = account.currency,
        showMinorUnits = false,
        style = MaterialTheme.typography.headlineMedium,
      )
    }
  }
}

@Composable
private fun LedgerDayHeader(day: LedgerDayUi) {
  Text(
    text = day.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)),
    style = MaterialTheme.typography.titleSmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 4.dp),
  )
}

@Composable
private fun LedgerRow(row: LedgerRowUi, onClick: () -> Unit) {
  val transaction = row.transaction
  val title =
    transaction.merchant
      ?: row.category?.name
      ?: stringResource(
        if (transaction.isTransferLeg) R.string.transfer else R.string.uncategorized
      )
  val subtitle =
    when {
      transaction.isTransferLeg ->
        if (transaction.type == TransactionType.TRANSFER_OUT) {
          stringResource(R.string.transfer_out)
        } else {
          stringResource(R.string.transfer_in)
        }
      row.category?.name == title -> ""
      else -> row.category?.name ?: stringResource(R.string.uncategorized)
    }

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    CategoryMark(category = row.category)
    Spacer(Modifier.width(12.dp))
    Column(Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        if (subtitle.isNotBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
        }
        if (!transaction.isTransferLeg && row.tags.isNotEmpty()) {
          Spacer(Modifier.width(4.dp))
          TagMarksRow(tags = row.tags)
        }
      }
    }
    Spacer(Modifier.width(12.dp))
    Column(horizontalAlignment = Alignment.End) {
      AmountText(
        amountMinorUnits = signedAmount(transaction),
        currency = row.currency,
        style = MaterialTheme.typography.moneyRow,
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = stringResource(R.string.balance_short),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(3.dp))
        AmountText(
          amountMinorUnits = row.balanceMinorUnits,
          currency = row.currency,
          style = MaterialTheme.typography.labelSmall,
        )
      }
    }
  }
}

private fun signedAmount(transaction: Transaction): Long =
  when (transaction.type) {
    TransactionType.INCOME, TransactionType.TRANSFER_IN -> transaction.amountMinorUnits
    TransactionType.EXPENSE, TransactionType.TRANSFER_OUT -> -transaction.amountMinorUnits
    TransactionType.TRANSFER -> 0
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
