package com.chiu.finance.ui.transactions

import android.content.res.Configuration
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import com.chiu.finance.ui.security.ChiuAlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import com.chiu.finance.ui.security.ChiuDatePickerDialog
import com.chiu.finance.ui.security.ChiuDropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.chiu.finance.ui.security.ChiuModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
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
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.GroupedAmountVisualTransformation
import com.chiu.finance.core.ui.LocalGrouping
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.core.ui.PrivacyToggleButton
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.ui.components.CategoryMark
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
import com.chiu.finance.ui.navigation.DockMetrics
import com.chiu.finance.ui.theme.LocalChiuColors
import com.chiu.finance.ui.components.ChiuEmptyState
import com.chiu.finance.ui.components.ChiuErrorState
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.theme.moneyRow
import com.chiu.finance.ui.theme.moneySmall
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.math.BigDecimal
import java.util.Locale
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
  val filters by viewModel.filters.collectAsStateWithLifecycle()
  val availableAccounts by viewModel.availableAccounts.collectAsStateWithLifecycle()
  val availableCategories by viewModel.availableCategories.collectAsStateWithLifecycle()
  val spendingThisMonth by viewModel.spendingThisMonth.collectAsStateWithLifecycle()
  val allTransactions by addTransactionViewModel.allTransactions.collectAsStateWithLifecycle()
  var showCategorizeDialog by rememberSaveable { mutableStateOf(false) }
  var pendingCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
  var selectedTransferGroupId by rememberSaveable { mutableStateOf<String?>(null) }
  var showFilters by rememberSaveable { mutableStateOf(false) }
  var selectionMode by rememberSaveable { mutableStateOf(false) }
  val listState = rememberLazyListState()
  val resources = LocalResources.current
  val undoLabel = stringResource(R.string.undo)
  val snackbarHostState = remember { SnackbarHostState() }
  val screenScope = rememberCoroutineScope()
  LaunchedEffect(query, filter, filters, scrollToTopSignal) { listState.scrollToItem(0) }
  LaunchedEffect(viewModel, resources, undoLabel) {
    viewModel.bulkEvents.collect { event ->
      when (event) {
        is BulkCategorizeEvent.Success -> {
          selectionMode = false
          val message =
            resources.getQuantityString(
              R.plurals.bulk_categorized,
              event.count,
              event.count,
              event.categoryName,
            )
          snackbarHostState.currentSnackbarData?.dismiss()
          val result =
            snackbarHostState.showSnackbar(
              message = message,
              actionLabel = undoLabel,
              duration = SnackbarDuration.Long,
            )
          if (result == SnackbarResult.ActionPerformed) viewModel.undoBulkCategorize(event.items)
        }
        is BulkCategorizeEvent.Undone -> {
          snackbarHostState.showSnackbar(
            resources.getQuantityString(
              R.plurals.bulk_categories_restored,
              event.count,
              event.count,
            )
          )
        }
        is BulkCategorizeEvent.Failed -> {
          snackbarHostState.currentSnackbarData?.dismiss()
          snackbarHostState.showSnackbar(
            resources.getString(
              if (event.undoing) R.string.bulk_categorize_undo_failed
              else R.string.bulk_categorize_failed
            )
          )
        }
      }
    }
  }
  val addCategories by addTransactionViewModel.categories.collectAsStateWithLifecycle()
  val contentRows =
    (uiState as? TransactionsUiState.Content)?.days?.flatMap { it.rows }.orEmpty()
  val hasCriteria =
    query.isNotBlank() || filter != TransactionFilter.ALL || filters.activeCount > 0
  val criteriaLabel =
    filteredCriteriaLabel(
      query = query,
      filter = filter,
      filters = filters,
      accounts = availableAccounts,
      categories = availableCategories,
      tags = availableTags,
    )
  val filteredTotals = filteredTotalsFor(contentRows)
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
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier =
          Modifier.navigationBarsPadding().imePadding().padding(bottom = DockMetrics.clearance),
      )
    },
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

      if (hasCriteria) {
        FlowRow(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
          verticalArrangement = Arrangement.Center,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          itemVerticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = criteriaLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "·",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          filteredTotals.forEach { total ->
            AmountText(
              amountMinorUnits = total.totalMinorUnits,
              currency = total.currency,
              style = MaterialTheme.typography.moneySmall,
            )
          }
          Text(
            text =
              pluralStringResource(
                R.plurals.filtered_across_transactions,
                contentRows.size,
                contentRows.size,
              ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          TextButton(
            onClick = {
              viewModel.onQueryChange("")
              viewModel.onFilterChange(TransactionFilter.ALL)
              viewModel.onFiltersChange(TransactionFilters())
            }
          ) {
            Text(stringResource(R.string.clear_filters))
          }
        }
      } else if (spendingThisMonth.isNotEmpty()) {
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
              style = MaterialTheme.typography.moneySmall,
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
            onOpenTransfer = { groupId -> selectedTransferGroupId = groupId },
          )
      }
    }
  }

  if (showCategorizeDialog) {
    ChiuAlertDialog(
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
                pendingCategoryId = category.id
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

  val pendingCategory = pendingCategoryId?.let { id -> addCategories.firstOrNull { it.id == id } }
  if (pendingCategory != null) {
    ChiuAlertDialog(
      onDismissRequest = { pendingCategoryId = null },
      title = {
        Text(
          pluralStringResource(
            R.plurals.categorize_confirm_title,
            selectedIds.size,
            selectedIds.size,
            pendingCategory.name,
          )
        )
      },
      text = { Text(stringResource(R.string.categorize_confirm_body)) },
      confirmButton = {
        TextButton(
          onClick = {
            pendingCategoryId = null
            viewModel.bulkCategorize(pendingCategory.id)
          }
        ) {
          Text(stringResource(R.string.categorize_confirm_action))
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingCategoryId = null }) {
          Text(stringResource(R.string.cancel))
        }
      },
    )
  }

  selectedTransferGroupId?.let { groupId ->
    val legs =
      allTransactions.filter { it.transferGroupId == groupId && it.isTransferLeg }
    val outLeg = legs.firstOrNull { it.type == TransactionType.TRANSFER_OUT }
    val inLeg = legs.firstOrNull { it.type == TransactionType.TRANSFER_IN }
    val from = outLeg?.let { leg -> availableAccounts.firstOrNull { it.id == leg.accountId } }
    val to = inLeg?.let { leg -> availableAccounts.firstOrNull { it.id == leg.accountId } }
    if (outLeg != null && inLeg != null && from != null && to != null) {
      val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
      ChiuModalBottomSheet(
        onDismissRequest = { selectedTransferGroupId = null },
        sheetState = sheetState,
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 24.dp)
              .padding(bottom = 32.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text(
            text = stringResource(R.string.transfer_details_title),
            style = MaterialTheme.typography.headlineSmall,
          )
          AmountText(
            amountMinorUnits = outLeg.amountMinorUnits,
            currency = from.currency,
            style = MaterialTheme.typography.headlineMedium,
          )
          TransferDetailRow(stringResource(R.string.transfer_from), from.name)
          TransferDetailRow(stringResource(R.string.transfer_to), to.name)
          TransferDetailRow(
            stringResource(R.string.transaction_date),
            outLeg.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)),
          )
          if (!outLeg.note.isNullOrBlank()) {
            TransferDetailRow(stringResource(R.string.note_optional), outLeg.note)
          }
          Text(
            text = stringResource(R.string.transfer_read_only_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Button(
            onClick = {
              screenScope.launch {
                runCatching { sheetState.hide() }
                selectedTransferGroupId = null
                addTransactionViewModel.deleteTransfer(groupId)
              }
            },
            modifier = Modifier.fillMaxWidth(),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
              ),
          ) {
            Text(stringResource(R.string.delete_transfer))
          }
        }
      }
    } else {
      LaunchedEffect(groupId) { selectedTransferGroupId = null }
    }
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

  ChiuModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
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
    ChiuDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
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
    ChiuDatePickerDialog(
      onDismissRequest = { showPicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            state.selectedDateMillis?.let {
              onDate(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
            }
            showPicker = false
          },
          enabled = state.selectedDateMillis != null,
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

private data class FilteredTotal(val currency: Currency, val totalMinorUnits: Long)

private fun filteredTotalsFor(rows: List<TransactionRowUi>): List<FilteredTotal> =
  rows
    .groupBy { it.currency }
    .map { (currency, group) ->
      val expenses =
        group
          .filter {
            it.transaction.type == TransactionType.EXPENSE ||
              it.transaction.type == TransactionType.TRANSFER_OUT
          }
          .sumOf { it.transaction.amountMinorUnits }
      val income =
        group
          .filter {
            it.transaction.type == TransactionType.INCOME ||
              it.transaction.type == TransactionType.TRANSFER_IN
          }
          .sumOf { it.transaction.amountMinorUnits }
      val total =
        when {
          expenses > 0L && income == 0L -> expenses
          income > 0L && expenses == 0L -> income
          else -> income - expenses
        }
      FilteredTotal(currency, total)
    }
    .sortedBy { it.currency.code }

@Composable
private fun filteredCriteriaLabel(
  query: String,
  filter: TransactionFilter,
  filters: TransactionFilters,
  accounts: List<Account>,
  categories: List<Category>,
  tags: List<Tag>,
): String {
  val parts = buildList {
    filters.categoryId?.let { id -> categories.firstOrNull { it.id == id }?.name?.let(::add) }
    filters.accountId?.let { id -> accounts.firstOrNull { it.id == id }?.name?.let(::add) }
    filters.tagId?.let { id -> tags.firstOrNull { it.id == id }?.name?.let(::add) }
    if (filter != TransactionFilter.ALL) add(filterLabel(filter))
    datePeriodLabel(filters.startDate, filters.endDate)?.let(::add)
    if (query.isNotBlank()) add("\"${query.trim()}\"")
  }
  return if (parts.isEmpty()) stringResource(R.string.filters) else parts.joinToString(" · ")
}

private fun datePeriodLabel(start: LocalDate?, end: LocalDate?): String? {
  if (start == null && end == null) return null
  val monthFormat = DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault())
  val dayFormat = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
  return when {
    start != null && end != null && start.yearMonth() == end.yearMonth() -> start.format(monthFormat)
    start != null && end != null -> "${start.format(dayFormat)} – ${end.format(dayFormat)}"
    start != null -> "From ${start.format(dayFormat)}"
    else -> "Until ${end!!.format(dayFormat)}"
  }
}

private fun LocalDate.yearMonth(): java.time.YearMonth = java.time.YearMonth.from(this)

@Composable
private fun TransferDetailRow(label: String, value: String) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(text = value, style = MaterialTheme.typography.bodyMedium)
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
  onOpenTransfer: (String) -> Unit,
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
            val transaction = row.transaction
            when {
              selectionMode && !transaction.isTransferLeg -> onToggle(transaction.id)
              !selectionMode && transaction.isTransferLeg ->
                transaction.transferGroupId?.let(onOpenTransfer)
              !selectionMode -> onEdit(transaction)
            }
          },
          onLongClick = {
            if (!row.transaction.isTransferLeg) onToggle(row.transaction.id)
          },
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
        style = MaterialTheme.typography.moneySmall,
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
  val rowColor = if (selected) LocalChiuColors.current.sage else Color.Transparent
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(8.dp))
        .background(rowColor)
        .semantics(mergeDescendants = true) { this.selected = selected }
        .combinedClickable(
          enabled = true,
          onClickLabel =
            when {
              selectionMode && !isTransfer -> selectLabel
              isTransfer -> stringResource(R.string.view_transfer)
              else -> stringResource(R.string.edit_transaction)
            },
          onLongClickLabel = selectLabel,
          onClick = onClick,
          onLongClick = onLongClick,
        )
        .padding(horizontal = 4.dp, vertical = 8.dp),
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
