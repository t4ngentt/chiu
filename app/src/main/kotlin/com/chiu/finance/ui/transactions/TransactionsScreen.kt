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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import com.chiu.finance.core.money.AmountInput
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.GroupedAmountVisualTransformation
import com.chiu.finance.core.ui.LocalGrouping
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
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.ui.icons.ChiuIcons
import com.chiu.finance.ui.theme.LocalChiuColors
import com.chiu.finance.ui.components.ChiuEmptyState
import com.chiu.finance.ui.components.ChiuErrorState
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.theme.moneyRow
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.math.BigDecimal
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
  viewModel: TransactionsViewModel,
  addTransactionViewModel: AddTransactionViewModel,
  modifier: Modifier = Modifier,
  onBack: (() -> Unit)? = null,
  scrollToTopSignal: Int = 0,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val query by viewModel.query.collectAsStateWithLifecycle()
  val filter by viewModel.filter.collectAsStateWithLifecycle()
  val selectedIds by viewModel.selectedIds.collectAsStateWithLifecycle()
  val availableTags by viewModel.availableTags.collectAsStateWithLifecycle()
  val tagFilter by viewModel.tagFilter.collectAsStateWithLifecycle()
  val filters by viewModel.filters.collectAsStateWithLifecycle()
  val availableAccounts by viewModel.availableAccounts.collectAsStateWithLifecycle()
  val availableCategories by viewModel.availableCategories.collectAsStateWithLifecycle()
  val spendingThisMonth by viewModel.spendingThisMonth.collectAsStateWithLifecycle()
  var showCategorizeDialog by rememberSaveable { mutableStateOf(false) }
  var showFilters by rememberSaveable { mutableStateOf(false) }
  var selectionMode by rememberSaveable { mutableStateOf(false) }
  val listState = rememberLazyListState()
  LaunchedEffect(query, filter, filters, scrollToTopSignal) { listState.scrollToItem(0) }
  val addCategories by addTransactionViewModel.categories.collectAsStateWithLifecycle()
  val selectedRows =
    (uiState as? TransactionsUiState.Content)
      ?.days
      ?.flatMap { it.rows }
      ?.filter { it.transaction.id in selectedIds }
      .orEmpty()
  val selectedKind =
    selectedRows
      .map {
        if (it.transaction.type == TransactionType.INCOME) CategoryKind.INCOME
        else CategoryKind.EXPENSE
      }
      .toSet()
      .singleOrNull()
  val selecting = selectionMode || selectedIds.isNotEmpty()

  Scaffold(
    modifier = modifier,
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
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = query,
          onValueChange = viewModel::onQueryChange,
          placeholder = { Text(stringResource(R.string.search_transactions)) },
          leadingIcon = {
            Icon(imageVector = Icons.Default.Search, contentDescription = null)
          },
          singleLine = true,
          shape = CircleShape,
          modifier = Modifier.weight(1f),
        )
        BadgedBox(
          badge = {
            if (filters.activeCount > 0) {
              Badge { Text(filters.activeCount.toString()) }
            }
          }
        ) {
          IconButton(onClick = { showFilters = true }) {
            Icon(
              imageVector = Icons.Default.FilterList,
              contentDescription = stringResource(R.string.filters),
            )
          }
        }
        IconButton(
          onClick = {
            if (selecting) {
              selectionMode = false
              viewModel.clearSelection()
            } else {
              selectionMode = true
            }
          }
        ) {
          Icon(
            imageVector = if (selecting) Icons.Default.Check else Icons.Default.Checklist,
            contentDescription =
              stringResource(
                if (selecting) R.string.done else R.string.select_transactions
              ),
            tint =
              if (selecting) MaterialTheme.colorScheme.primary
              else LocalContentColor.current,
          )
        }
      }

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

      if (filters.activeCount > 0) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          AssistChip(
            onClick = { viewModel.clearFilters() },
            label = {
              Text(
                pluralStringResource(
                  R.plurals.active_filters,
                  filters.activeCount,
                  filters.activeCount,
                )
              )
            },
            trailingIcon = { Icon(Icons.Default.Close, contentDescription = null) },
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
          Column {
            Text(
              text =
                pluralStringResource(
                  R.plurals.selected_transactions,
                  selectedIds.size,
                  selectedIds.size,
                ),
              style = MaterialTheme.typography.labelLarge,
            )
            if (selectedKind == null) {
              Text(
                text = stringResource(R.string.mixed_selection_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(
              onClick = {
                viewModel.clearSelection()
                selectionMode = false
              }
            ) {
              Text(stringResource(R.string.clear_selection))
            }
            Button(
              onClick = { showCategorizeDialog = true },
              enabled = selectedKind != null,
            ) {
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
        TransactionsUiState.NoMatches ->
          ChiuEmptyState(
            icon = ChiuIcons.transactions,
            title = stringResource(R.string.no_matches_title),
            body = stringResource(R.string.no_matches_body),
            actionLabel = stringResource(R.string.clear_search_filters),
            onAction = {
              viewModel.onQueryChange("")
              viewModel.clearFilters()
            },
            modifier = Modifier.fillMaxSize(),
          )
        TransactionsUiState.Error ->
          Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            ChiuErrorState(onRetry = viewModel::retry)
          }
        is TransactionsUiState.Content ->
          TransactionList(
            days = state.days,
            listState = listState,
            modifier = Modifier.weight(1f),
            selectedIds = selectedIds,
            selectionMode = selecting,
            onToggle = viewModel::toggleSelection,
            onEdit = addTransactionViewModel::openEdit,
          )
      }
    }
  }

  if (showCategorizeDialog) {
    AlertDialog(
      onDismissRequest = { showCategorizeDialog = false },
      title = {
        Text(
          pluralStringResource(
            R.plurals.categorize_selected,
            selectedIds.size,
            selectedIds.size,
          )
        )
      },
      text = {
        Column(
          modifier = Modifier.verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          addCategories
            .filter { category -> category.kind == selectedKind }
            .forEach { category ->
            TextButton(
              onClick = {
                viewModel.bulkCategorize(category.id)
                showCategorizeDialog = false
                selectionMode = false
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

  if (showFilters) {
    TransactionFilterSheet(
      initial = filters,
      accounts = availableAccounts,
      categories = availableCategories,
      tags = availableTags,
      onDismiss = { showFilters = false },
      onApply = {
        viewModel.onFiltersChange(it)
        showFilters = false
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionFilterSheet(
  initial: TransactionFilters,
  accounts: List<Account>,
  categories: List<Category>,
  tags: List<Tag>,
  onDismiss: () -> Unit,
  onApply: (TransactionFilters) -> Unit,
) {
  var draft by rememberSaveable(stateSaver = TransactionFiltersSaver) {
    mutableStateOf(initial)
  }
  var minInput by rememberSaveable { mutableStateOf(majorString(initial.minAmountMinorUnits)) }
  var maxInput by rememberSaveable { mutableStateOf(majorString(initial.maxAmountMinorUnits)) }
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val scope = rememberCoroutineScope()
  val filterGrouping =
    LocalGrouping.current
      ?: accounts.firstOrNull()?.currency?.defaultGrouping
      ?: Currencies.INR.defaultGrouping
  val amountVisual =
    remember(filterGrouping) { GroupedAmountVisualTransformation(filterGrouping) }

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(modifier = Modifier.fillMaxWidth().imePadding()) {
      Column(
        modifier =
          Modifier.weight(1f, fill = false)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
      Text(stringResource(R.string.filters), style = MaterialTheme.typography.titleLarge)
      FilterDropdown(
        label = stringResource(R.string.filter_account),
        allLabel = stringResource(R.string.filter_all_accounts),
        selectedId = draft.accountId,
        options = accounts.map { it.name to it.id },
        onSelect = { draft = draft.copy(accountId = it) },
      )
      FilterDropdown(
        label = stringResource(R.string.filter_category),
        allLabel = stringResource(R.string.filter_all_categories),
        selectedId = draft.categoryId,
        options = categories.map { it.name to it.id },
        onSelect = { draft = draft.copy(categoryId = it) },
      )
      FilterDropdown(
        label = stringResource(R.string.filter_tag),
        allLabel = stringResource(R.string.filter_all_tags),
        selectedId = draft.tagId,
        options = tags.map { it.name to it.id },
        onSelect = { draft = draft.copy(tagId = it) },
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DateFilterField(
          label = stringResource(R.string.filter_from),
          date = draft.startDate,
          onDate = { draft = draft.copy(startDate = it) },
          modifier = Modifier.weight(1f),
        )
        DateFilterField(
          label = stringResource(R.string.filter_to),
          date = draft.endDate,
          onDate = { draft = draft.copy(endDate = it) },
          modifier = Modifier.weight(1f),
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = minInput,
          onValueChange = { minInput = AmountInput.sanitize(it, Currencies.INR.minorUnits) },
          label = { Text(stringResource(R.string.filter_min)) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          visualTransformation = amountVisual,
          singleLine = true,
          modifier = Modifier.weight(1f).testTag("filter-min"),
        )
        OutlinedTextField(
          value = maxInput,
          onValueChange = { maxInput = AmountInput.sanitize(it, Currencies.INR.minorUnits) },
          label = { Text(stringResource(R.string.filter_max)) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          visualTransformation = amountVisual,
          singleLine = true,
          modifier = Modifier.weight(1f).testTag("filter-max"),
        )
      }
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TextButton(
          onClick = {
            draft = TransactionFilters()
            minInput = ""
            maxInput = ""
          }
        ) {
          Text(stringResource(R.string.filter_clear_all))
        }
        Spacer(Modifier.weight(1f))
        Button(
          onClick = {
            val applied =
              draft.copy(
                minAmountMinorUnits = parseMinor(minInput),
                maxAmountMinorUnits = parseMinor(maxInput),
              )
            scope.launch {
              runCatching { sheetState.hide() }
              onApply(applied)
            }
          }
        ) {
          Text(stringResource(R.string.filter_apply))
        }
      }
    }
  }
}

@Composable
private fun FilterDropdown(
  label: String,
  allLabel: String,
  selectedId: String?,
  options: List<Pair<String, String>>,
  onSelect: (String?) -> Unit,
) {
  var expanded by rememberSaveable { mutableStateOf(false) }
  val selectedLabel = options.firstOrNull { it.second == selectedId }?.first ?: allLabel
  Box(Modifier.fillMaxWidth()) {
    OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
      Text("$label: $selectedLabel", maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      DropdownMenuItem(
        text = { Text(allLabel) },
        onClick = {
          onSelect(null)
          expanded = false
        },
      )
      options.forEach { (name, id) ->
        DropdownMenuItem(
          text = { Text(name) },
          onClick = {
            onSelect(id)
            expanded = false
          },
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateFilterField(
  label: String,
  date: LocalDate?,
  onDate: (LocalDate?) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showPicker by rememberSaveable { mutableStateOf(false) }
  OutlinedButton(onClick = { showPicker = true }, modifier = modifier) {
    Text(
      text =
        if (date == null) label
        else "$label · ${date.format(DateTimeFormatter.ofPattern("d MMM"))}",
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
  if (showPicker) {
    val state =
      rememberDatePickerState(
        initialSelectedDateMillis =
          date?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
      )
    DatePickerDialog(
      onDismissRequest = { showPicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            state.selectedDateMillis?.let {
              onDate(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
            }
            showPicker = false
          }
        ) {
          Text(stringResource(R.string.confirm))
        }
      },
      dismissButton = {
        TextButton(onClick = { showPicker = false }) {
          Text(stringResource(R.string.cancel))
        }
      },
    ) {
      DatePicker(state = state)
    }
  }
}

private val TransactionFiltersSaver =
  mapSaver(
    save = { filters ->
      mapOf(
        "account" to filters.accountId.orEmpty(),
        "category" to filters.categoryId.orEmpty(),
        "tag" to filters.tagId.orEmpty(),
        "start" to (filters.startDate?.toEpochDay()?.toString() ?: ""),
        "end" to (filters.endDate?.toEpochDay()?.toString() ?: ""),
        "min" to (filters.minAmountMinorUnits?.toString() ?: ""),
        "max" to (filters.maxAmountMinorUnits?.toString() ?: ""),
      )
    },
    restore = { saved ->
      fun text(key: String) = (saved[key] as? String).orEmpty().ifEmpty { null }
      TransactionFilters(
        accountId = text("account"),
        categoryId = text("category"),
        tagId = text("tag"),
        startDate = text("start")?.toLongOrNull()?.let(LocalDate::ofEpochDay),
        endDate = text("end")?.toLongOrNull()?.let(LocalDate::ofEpochDay),
        minAmountMinorUnits = text("min")?.toLongOrNull(),
        maxAmountMinorUnits = text("max")?.toLongOrNull(),
      )
    },
  )

private fun parseMinor(value: String): Long? =
  value.trim().takeIf { it.isNotEmpty() }?.toBigDecimalOrNull()?.movePointRight(2)?.toLong()

private fun majorString(minorUnits: Long?): String =
  minorUnits
    ?.let { BigDecimal.valueOf(it).movePointLeft(2).stripTrailingZeros().toPlainString() }
    .orEmpty()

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
  listState: LazyListState,
  modifier: Modifier,
  selectedIds: Set<String>,
  selectionMode: Boolean,
  onToggle: (String) -> Unit,
  onEdit: (Transaction) -> Unit,
) {
  LazyColumn(
    state = listState,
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
          selectionMode = selectionMode,
          onClick = {
            if (selectionMode) onToggle(row.transaction.id)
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
  val title =
    row.transaction.merchant
      ?: if (isTransfer) stringResource(R.string.transfer) else categoryName
  val selectLabel =
    stringResource(
      if (selected) R.string.deselect_transaction else R.string.select_transaction
    )
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .combinedClickable(
          enabled = !isTransfer,
          onClickLabel = if (selectionMode) selectLabel else stringResource(R.string.edit_transaction),
          onLongClickLabel = selectLabel,
          onClick = onClick,
          onLongClick = onLongClick,
        )
        .padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (selectionMode && !isTransfer) {
      Checkbox(
        checked = selected,
        onCheckedChange = { onClick() },
        modifier = Modifier.semantics { contentDescription = title },
      )
      Spacer(Modifier.width(4.dp))
    }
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
                if (categoryName != title) {
                  append(" · ")
                  append(categoryName)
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
      style = MaterialTheme.typography.moneyRow,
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
