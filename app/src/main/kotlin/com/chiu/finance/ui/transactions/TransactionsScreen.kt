package com.chiu.finance.ui.transactions

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.ui.theme.ChiuTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
  viewModel: TransactionsViewModel,
  addTransactionViewModel: AddTransactionViewModel,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val query by viewModel.query.collectAsStateWithLifecycle()
  val filter by viewModel.filter.collectAsStateWithLifecycle()
  val selectedIds by viewModel.selectedIds.collectAsStateWithLifecycle()
  val availableTags by viewModel.availableTags.collectAsStateWithLifecycle()
  val tagFilter by viewModel.tagFilter.collectAsStateWithLifecycle()
  val spendingThisMonth by viewModel.spendingThisMonth.collectAsStateWithLifecycle()
  var showCategorizeDialog by remember { mutableStateOf(false) }
  val addForm by addTransactionViewModel.formState.collectAsStateWithLifecycle()
  val addAccounts by addTransactionViewModel.accounts.collectAsStateWithLifecycle()
  val addCategories by addTransactionViewModel.categories.collectAsStateWithLifecycle()
  val addMerchants by addTransactionViewModel.recentMerchants.collectAsStateWithLifecycle()
  val addTags by addTransactionViewModel.recentTags.collectAsStateWithLifecycle()
  val addSaved by addTransactionViewModel.savedTransactions.collectAsStateWithLifecycle()
  val lastDeleted by addTransactionViewModel.lastDeleted.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val deletedMessage = stringResource(R.string.transaction_deleted)
  val undoLabel = stringResource(R.string.undo)

  LaunchedEffect(lastDeleted) {
    val deleted = lastDeleted
    if (deleted != null) {
      val result =
        snackbarHostState.showSnackbar(
          message = deletedMessage,
          actionLabel = undoLabel,
          duration = SnackbarDuration.Long,
        )
      if (result == SnackbarResult.ActionPerformed) {
        addTransactionViewModel.undoDelete()
      }
      addTransactionViewModel.clearLastDeleted()
    }
  }

  Scaffold(
    modifier = modifier,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.transactions_title)) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = Icons.Default.ArrowBack,
              contentDescription = stringResource(R.string.back),
            )
          }
        },
      )
    },
    floatingActionButton = {
      if (addForm == null) {
        ExtendedFloatingActionButton(
          onClick = addTransactionViewModel::open,
          icon = { Icon(Icons.Default.Add, contentDescription = null) },
          text = { Text(stringResource(R.string.add_transaction)) },
        )
      }
    },
  ) { padding ->
    Column(Modifier.padding(padding).fillMaxSize()) {
      OutlinedTextField(
        value = query,
        onValueChange = viewModel::onQueryChange,
        placeholder = { Text(stringResource(R.string.search_transactions)) },
        leadingIcon = {
          Icon(imageVector = Icons.Default.Search, contentDescription = null)
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
      )

      Row(
        modifier = Modifier.padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        TransactionFilter.entries.forEach { option ->
          FilterChip(
            selected = filter == option,
            onClick = { viewModel.onFilterChange(option) },
            label = { Text(filterLabel(option)) },
          )
        }
      }

      if (spendingThisMonth.isNotEmpty()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.spent_this_month),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          spendingThisMonth.forEach { total ->
            AmountText(
              amountMinorUnits = total.totalMinorUnits,
              currency = total.currency,
              style = MaterialTheme.typography.titleSmall,
            )
          }
        }
      }

      if (availableTags.isNotEmpty()) {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item(key = "all-tags") {
            FilterChip(
              selected = tagFilter == null,
              onClick = { viewModel.onTagFilterChange(null) },
              label = { Text(stringResource(R.string.all_tags)) },
            )
          }
          items(availableTags, key = { it }) { tag ->
            FilterChip(
              selected = tagFilter == tag,
              onClick = {
                viewModel.onTagFilterChange(if (tagFilter == tag) null else tag)
              },
              label = { Text("#$tag") },
            )
          }
        }
      }

      if (selectedIds.isNotEmpty()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text =
              pluralStringResource(
                R.plurals.selected_transactions,
                selectedIds.size,
                selectedIds.size,
              ),
            style = MaterialTheme.typography.labelLarge,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = viewModel::clearSelection) {
              Text(stringResource(R.string.clear_selection))
            }
            Button(onClick = { showCategorizeDialog = true }) {
              Text(stringResource(R.string.categorize))
            }
          }
        }
      }

      when (val state = uiState) {
        TransactionsUiState.Loading ->
          Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        TransactionsUiState.Empty ->
          EmptyTransactions(
            modifier = Modifier.fillMaxSize(),
            onAdd = addTransactionViewModel::open,
          )
        TransactionsUiState.Error ->
          Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.error_load_failed), textAlign = TextAlign.Center)
          }
        is TransactionsUiState.Content ->
          TransactionList(
            days = state.days,
            modifier = Modifier.weight(1f),
            selectedIds = selectedIds,
            onToggle = viewModel::toggleSelection,
            onEdit = addTransactionViewModel::openEdit,
          )
      }
    }
  }

  if (showCategorizeDialog) {
    AlertDialog(
      onDismissRequest = { showCategorizeDialog = false },
      title = { Text(stringResource(R.string.categorize)) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          addCategories.forEach { category ->
            TextButton(
              onClick = {
                viewModel.bulkCategorize(category.id)
                showCategorizeDialog = false
              },
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(category.name, modifier = Modifier.fillMaxWidth())
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showCategorizeDialog = false }) {
          Text(stringResource(R.string.cancel))
        }
      },
    )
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
private fun filterLabel(filter: TransactionFilter): String =
  stringResource(
    when (filter) {
      TransactionFilter.ALL -> R.string.filter_all
      TransactionFilter.EXPENSE -> R.string.filter_expense
      TransactionFilter.INCOME -> R.string.filter_income
    }
  )

@Composable
private fun EmptyTransactions(modifier: Modifier, onAdd: () -> Unit) {
  Column(
    modifier = modifier.padding(32.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = stringResource(R.string.no_transactions_title),
      style = MaterialTheme.typography.headlineSmall,
      textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(8.dp))
    Text(
      text = stringResource(R.string.no_transactions_body),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(24.dp))
    Button(onClick = onAdd) { Text(stringResource(R.string.add_transaction)) }
  }
}

@Composable
private fun TransactionList(
  days: List<TransactionDayUi>,
  modifier: Modifier,
  selectedIds: Set<String>,
  onToggle: (String) -> Unit,
  onEdit: (Transaction) -> Unit,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    days.forEach { day ->
      item(key = "day-${day.date}") { DayHeader(day) }
      items(day.rows, key = { it.transaction.id }) { row ->
        TransactionRow(
          row = row,
          selected = row.transaction.id in selectedIds,
          selectionMode = selectedIds.isNotEmpty(),
          onClick = {
            if (selectedIds.isNotEmpty()) onToggle(row.transaction.id)
            else onEdit(row.transaction)
          },
          onLongClick = { onToggle(row.transaction.id) },
        )
      }
    }
  }
}

@Composable
private fun DayHeader(day: TransactionDayUi) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = day.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)),
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    val currencies = day.rows.map { it.currency }.distinct()
    if (currencies.size == 1) {
      AmountText(
        amountMinorUnits = day.netMinorUnits,
        currency = currencies.single(),
        style = MaterialTheme.typography.labelLarge,
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TransactionRow(
  row: TransactionRowUi,
  selected: Boolean = false,
  selectionMode: Boolean = false,
  onClick: () -> Unit,
  onLongClick: () -> Unit = {},
) {
  val isTransfer = row.transaction.isTransferLeg
  val categoryName = row.category?.name ?: stringResource(R.string.uncategorized)
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .combinedClickable(
          enabled = !isTransfer,
          onClick = onClick,
          onLongClick = onLongClick,
        )
        .padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (selectionMode && !isTransfer) {
      Checkbox(checked = selected, onCheckedChange = { onClick() })
      Spacer(Modifier.width(4.dp))
    }
    Box(
      modifier =
        Modifier.size(36.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = categoryName.take(1).uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
      )
    }
    Spacer(Modifier.width(12.dp))
    Column(Modifier.weight(1f)) {
      Text(
        text =
          row.transaction.merchant
            ?: if (isTransfer) stringResource(R.string.transfer) else categoryName,
        style = MaterialTheme.typography.titleMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text =
          if (isTransfer) {
            "${row.account.name} · " +
              stringResource(
                if (row.transaction.type == TransactionType.TRANSFER_OUT) R.string.transfer_out
                else R.string.transfer_in
              )
          } else {
            buildString {
              append(row.account.name)
              append(" · ")
              append(categoryName)
              if (row.transaction.tags.isNotEmpty()) {
                append(" · ")
                append(row.transaction.tags.joinToString(" ") { "#$it" })
              }
              if (row.transaction.spendClass == SpendClass.P2P) {
                append(" · ")
                append(stringResource(R.string.p2p_short))
              }
            }
          },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Spacer(Modifier.width(8.dp))
    AmountText(
      amountMinorUnits =
        when (row.transaction.type) {
          TransactionType.EXPENSE, TransactionType.TRANSFER_OUT -> -row.transaction.amountMinorUnits
          TransactionType.INCOME, TransactionType.TRANSFER_IN -> row.transaction.amountMinorUnits
          TransactionType.TRANSFER -> 0
        },
      currency = row.currency,
      style = MaterialTheme.typography.titleMedium,
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun TransactionRowPreview() {
  val account =
    Account(
      id = "bank",
      name = "HDFC Savings",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 0,
    )
  val transaction =
    Transaction(
      id = "tx",
      accountId = account.id,
      categoryId = Categories.Food.id,
      amountMinorUnits = 25_000,
      type = TransactionType.EXPENSE,
      date = LocalDate.of(2026, 12, 8),
      merchant = "Cafe Coffee Day",
    )
  ChiuTheme {
    TransactionRow(
      row = TransactionRowUi(transaction, account, Categories.byId(transaction.categoryId)),
      onClick = {},
    )
  }
}
