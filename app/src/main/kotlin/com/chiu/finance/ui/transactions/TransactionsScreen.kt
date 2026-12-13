package com.chiu.finance.ui.transactions

import android.content.res.Configuration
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.core.ui.PrivacyToggleButton
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.ui.components.CategoryMark
import com.chiu.finance.ui.components.TagMark
import com.chiu.finance.ui.components.TagMarksRow
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.ui.icons.ChiuIcons
import com.chiu.finance.ui.theme.LocalChiuColors
import com.chiu.finance.ui.components.ChiuEmptyState
import com.chiu.finance.ui.theme.ChiuTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
  viewModel: TransactionsViewModel,
  addTransactionViewModel: AddTransactionViewModel,
  modifier: Modifier = Modifier,
  onBack: (() -> Unit)? = null,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val query by viewModel.query.collectAsStateWithLifecycle()
  val filter by viewModel.filter.collectAsStateWithLifecycle()
  val selectedIds by viewModel.selectedIds.collectAsStateWithLifecycle()
  val availableTags by viewModel.availableTags.collectAsStateWithLifecycle()
  val tagFilter by viewModel.tagFilter.collectAsStateWithLifecycle()
  val spendingThisMonth by viewModel.spendingThisMonth.collectAsStateWithLifecycle()
  var showCategorizeDialog by remember { mutableStateOf(false) }
  val addCategories by addTransactionViewModel.categories.collectAsStateWithLifecycle()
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
          if (onBack != null) {
            IconButton(onClick = onBack) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back),
              )
            }
          }
        },
        actions = { PrivacyToggleButton() },
      )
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
        shape = CircleShape,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
      )

      SingleChoiceSegmentedButtonRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
      ) {
        TransactionFilter.entries.forEachIndexed { index, option ->
          SegmentedButton(
            selected = filter == option,
            onClick = { viewModel.onFilterChange(option) },
            shape = SegmentedButtonDefaults.itemShape(index, TransactionFilter.entries.size),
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
          items(availableTags, key = { it.id }) { tag ->
            FilterChip(
              selected = tagFilter == tag.id,
              onClick = {
                viewModel.onTagFilterChange(if (tagFilter == tag.id) null else tag.id)
              },
              label = { Text(tag.name) },
              leadingIcon = { TagMark(tag = tag, size = 16.dp, announce = false) },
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
          ChiuEmptyState(
            icon = ChiuIcons.transactions,
            title = stringResource(R.string.no_transactions_title),
            body = stringResource(R.string.no_transactions_body),
            actionLabel = stringResource(R.string.add_transaction),
            onAction = addTransactionViewModel::open,
            modifier = Modifier.fillMaxSize(),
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
private fun TransactionList(
  days: List<TransactionDayUi>,
  modifier: Modifier,
  selectedIds: Set<String>,
  onToggle: (String) -> Unit,
  onEdit: (Transaction) -> Unit,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 128.dp),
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
    CategoryMark(category = row.category)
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
      Row(verticalAlignment = Alignment.CenterVertically) {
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
          modifier = Modifier.weight(1f, fill = false),
        )
        if (!isTransfer && row.tags.isNotEmpty()) {
          Spacer(Modifier.width(4.dp))
          TagMarksRow(tags = row.tags)
        }
      }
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
      row = TransactionRowUi(transaction, account, transaction.categoryId?.let(Categories::byId)),
      onClick = {},
    )
  }
}

@Preview(name = "Marks light", widthDp = 400, showBackground = true)
@Preview(
  name = "Marks dark",
  widthDp = 400,
  showBackground = true,
  uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun TransactionRowMarksPreview() {
  val account =
    Account(
      id = "bank",
      name = "HDFC Savings",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 0,
    )
  val tags =
    listOf(
      Tag("tag-work", "Work", icon = "work", color = "#6471EB"),
      Tag("tag-trip", "Trip", icon = "travel", color = "#61C9EA"),
      Tag("tag-gift", "Gift", icon = null, color = "#DF4E92"),
    )
  val transaction =
    Transaction(
      id = "tx",
      accountId = "bank",
      categoryId = Categories.Food.id,
      amountMinorUnits = 25_000,
      type = TransactionType.EXPENSE,
      date = LocalDate.of(2026, 12, 8),
      merchant = "Cafe Coffee Day",
      tagIds = tags.map { it.id },
    )
  ChiuTheme {
    CompositionLocalProvider(LocalPrivacy provides false) {
      Surface(color = MaterialTheme.colorScheme.background) {
        Column {
          TransactionRow(
            row =
              TransactionRowUi(
                transaction,
                account,
                transaction.categoryId?.let(Categories::byId),
                tags,
              ),
            onClick = {},
          )
          TransactionRow(
            row =
              TransactionRowUi(
                transaction.copy(id = "tx-2", tagIds = emptyList()),
                account,
                transaction.categoryId?.let(Categories::byId),
                emptyList(),
              ),
            onClick = {},
          )
        }
      }
    }
  }
}

@Preview(name = "Marks privacy", widthDp = 400, showBackground = true)
@Composable
private fun TransactionRowMarksPrivacyPreview() {
  val account =
    Account(
      id = "bank",
      name = "HDFC Savings",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 0,
    )
  val tags =
    listOf(
      Tag("tag-work", "Work", icon = "work", color = "#6471EB"),
      Tag("tag-trip", "Trip", icon = "travel", color = "#61C9EA"),
    )
  val transaction =
    Transaction(
      id = "tx",
      accountId = "bank",
      categoryId = Categories.Food.id,
      amountMinorUnits = 25_000,
      type = TransactionType.EXPENSE,
      date = LocalDate.of(2026, 12, 8),
      merchant = "Cafe Coffee Day",
      tagIds = tags.map { it.id },
    )
  ChiuTheme {
    CompositionLocalProvider(LocalPrivacy provides true) {
      Surface(color = MaterialTheme.colorScheme.background) {
        TransactionRow(
          row =
            TransactionRowUi(
              transaction,
              account,
              transaction.categoryId?.let(Categories::byId),
              tags,
            ),
          onClick = {},
        )
      }
    }
  }
}
