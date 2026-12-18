package com.chiu.finance.ui.bills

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import com.chiu.finance.ui.security.ChiuAlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import com.chiu.finance.ui.security.ChiuDatePickerDialog
import com.chiu.finance.ui.security.ChiuDropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import com.chiu.finance.ui.components.ChiuFilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.chiu.finance.ui.security.ChiuModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.chiu.finance.ui.components.ChiuTopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import com.chiu.finance.core.money.AmountInput
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.GroupedAmountVisualTransformation
import com.chiu.finance.core.ui.LocalGrouping
import com.chiu.finance.core.ui.PrivacyToggleButton
import com.chiu.finance.core.ui.effectiveGrouping
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.domain.recurring.RecurringBill
import com.chiu.finance.domain.recurring.RecurringCadence
import com.chiu.finance.domain.recurring.RecurringOccurrenceStatus
import com.chiu.finance.ui.components.ChiuEmptyState
import com.chiu.finance.ui.components.ChiuErrorState
import com.chiu.finance.ui.components.ChiuSaveButton
import com.chiu.finance.ui.components.SectionHeading
import com.chiu.finance.ui.components.rememberRetainedSheetState
import com.chiu.finance.ui.icons.ChiuIcons
import com.chiu.finance.ui.theme.moneyRow
import com.chiu.finance.ui.theme.moneySmall
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.Month
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillsScreen(
  viewModel: BillsViewModel,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val sheet by viewModel.sheet.collectAsStateWithLifecycle()
  val retainedSheet = rememberRetainedSheetState(sheet)
  var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
  val snackbarHostState = remember { SnackbarHostState() }
  val paidMessage = stringResource(R.string.bills_mark_paid_confirmation)
  val skippedMessage = stringResource(R.string.bills_skip_confirmation)
  val failedMessage = stringResource(R.string.bills_mark_paid_failed)
  val undoLabel = stringResource(R.string.undo)

  LaunchedEffect(viewModel, paidMessage, skippedMessage, failedMessage, undoLabel) {
    viewModel.events.collect { event ->
      when (event) {
        is BillsActionEvent.Paid -> {
          val result =
            snackbarHostState.showSnackbar(
              message = paidMessage,
              actionLabel = undoLabel,
              duration = SnackbarDuration.Long,
            )
          if (result == SnackbarResult.ActionPerformed) viewModel.unmarkPaid(event.occurrenceId)
        }
        is BillsActionEvent.Skipped -> {
          val result =
            snackbarHostState.showSnackbar(
              message = skippedMessage,
              actionLabel = undoLabel,
              duration = SnackbarDuration.Long,
            )
          if (result == SnackbarResult.ActionPerformed) viewModel.undoSkip(event.occurrenceId)
        }
        BillsActionEvent.Failed -> snackbarHostState.showSnackbar(failedMessage)
      }
    }
  }

  Scaffold(
    modifier = modifier,
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.navigationBarsPadding().imePadding(),
      )
    },
    topBar = {
      ChiuTopAppBar(
        title = { Text(stringResource(R.string.bills_title)) },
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
          IconButton(onClick = viewModel::startAdd) {
            Icon(
              imageVector = ChiuIcons.add,
              contentDescription = stringResource(R.string.bills_add),
            )
          }
        },
      )
    },
  ) { padding ->
    when (val current = state) {
      BillsUiState.Loading ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      BillsUiState.Error ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          ChiuErrorState(onRetry = viewModel::retry)
        }
      BillsUiState.Empty ->
        ChiuEmptyState(
          icon = ChiuIcons.bills,
          title = stringResource(R.string.bills_empty_title),
          body = stringResource(R.string.bills_empty_body),
          actionLabel = stringResource(R.string.bills_add),
          onAction = viewModel::startAdd,
          modifier = Modifier.padding(padding).fillMaxSize(),
        )
      is BillsUiState.Content ->
        BillsContent(
          content = current,
          onMarkPaid = viewModel::markPaid,
          onUndoPaid = viewModel::unmarkPaid,
          onSkip = viewModel::skip,
          onSnooze = viewModel::snooze,
          onEdit = viewModel::startEdit,
          onToggleActive = viewModel::toggleActive,
          onDelete = { pendingDeleteId = it.id },
          onAdd = viewModel::startAdd,
          modifier = Modifier.padding(padding),
        )
    }
  }

  (retainedSheet.state as? BillSheetState.Form)?.let { form ->
    val content = state as? BillsUiState.Content
    if (content != null) {
      BillEditorSheet(
        form = if (retainedSheet.closing) form.copy(isSaving = false) else form,
        closing = retainedSheet.closing,
        onHidden = retainedSheet::clear,
        accounts = content.accounts,
        categories = content.categories,
        onDismiss = viewModel::dismissSheet,
        onNameChange = viewModel::onNameChange,
        onAmountChange = viewModel::onAmountChange,
        onTypeChange = viewModel::onTypeChange,
        onAccountChange = viewModel::onAccountChange,
        onCategoryChange = viewModel::onCategoryChange,
        onCadenceChange = viewModel::onCadenceChange,
        onApplyPreset = viewModel::applyPreset,
        onDayOfMonthChange = viewModel::onDayOfMonthChange,
        onDayOfWeekChange = viewModel::onDayOfWeekChange,
        onMonthOfYearChange = viewModel::onMonthOfYearChange,
        onStartDateChange = viewModel::onStartDateChange,
        onEndDateChange = viewModel::onEndDateChange,
        onLeadDaysChange = viewModel::onLeadDaysChange,
        onNoteChange = viewModel::onNoteChange,
        onSave = viewModel::save,
        onDelete = {
          content.bills.firstOrNull { it.id == form.billId }?.let { pendingDeleteId = it.id }
          viewModel.dismissSheet()
        },
      )
    }
  }

  (state as? BillsUiState.Content)?.bills?.firstOrNull { it.id == pendingDeleteId }?.let { bill ->
    ChiuAlertDialog(
      onDismissRequest = { pendingDeleteId = null },
      title = { Text(stringResource(R.string.bills_delete)) },
      text = { Text(stringResource(R.string.bills_delete_confirm)) },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.delete(bill)
            pendingDeleteId = null
          }
        ) {
          Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDeleteId = null }) {
          Text(stringResource(R.string.cancel))
        }
      },
    )
  }
}

@Composable
fun BillsSummaryCard(
  rows: List<BillOccurrenceUi>,
  onOpen: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val formatter = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
  Card(onClick = onOpen, modifier = modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = stringResource(R.string.bills_upcoming),
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.weight(1f),
        )
      }
      rows.forEach { row ->
        Row(verticalAlignment = Alignment.CenterVertically) {
          Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(row.bill.name, style = MaterialTheme.typography.bodyMedium)
            Text(
              text = row.occurrence.effectiveDueDate.format(formatter),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          AmountText(
            amountMinorUnits = row.occurrence.amountMinorUnits,
            currency = row.account.currency,
            style = MaterialTheme.typography.moneySmall,
          )
        }
      }
    }
  }
}

@Composable
private fun BillsContent(
  content: BillsUiState.Content,
  onMarkPaid: (BillOccurrenceUi) -> Unit,
  onUndoPaid: (BillOccurrenceUi) -> Unit,
  onSkip: (BillOccurrenceUi) -> Unit,
  onSnooze: (BillOccurrenceUi) -> Unit,
  onEdit: (RecurringBill) -> Unit,
  onToggleActive: (RecurringBill) -> Unit,
  onDelete: (RecurringBill) -> Unit,
  onAdd: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val today = LocalDate.now()
  val open = content.occurrences.filter { it.occurrence.isOpen && it.bill.active }
  val overdue = open.filter { it.occurrence.effectiveDueDate.isBefore(today) }
  val dueSoon =
    open.filter {
      !it.occurrence.effectiveDueDate.isBefore(today) &&
        !it.occurrence.effectiveDueDate.isAfter(today.plusDays(7))
    }
  val later = open.filter { it.occurrence.effectiveDueDate.isAfter(today.plusDays(7)) }
  val paid =
    content.occurrences
      .filter { it.occurrence.status == RecurringOccurrenceStatus.PAID }
      .sortedByDescending { it.occurrence.effectiveDueDate }
      .take(10)
  val paused = content.bills.filterNot { it.active }

  if (content.bills.isEmpty()) {
    ChiuEmptyState(
      icon = ChiuIcons.bills,
      title = stringResource(R.string.bills_empty_title),
      body = stringResource(R.string.bills_empty_body),
      actionLabel = stringResource(R.string.bills_add),
      onAction = onAdd,
      modifier = modifier.fillMaxSize(),
    )
    return
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    if (overdue.isNotEmpty()) {
      item(key = "overdue-header") {
        SectionHeading(stringResource(R.string.bills_overdue))
      }
      items(overdue, key = { it.occurrence.id }) { row ->
        BillOccurrenceRow(
          row = row,
          onMarkPaid = { onMarkPaid(row) },
          onSkip = { onSkip(row) },
          onSnooze = { onSnooze(row) },
          onEdit = { onEdit(row.bill) },
          onToggleActive = { onToggleActive(row.bill) },
          onDelete = { onDelete(row.bill) },
        )
      }
    }

    if (dueSoon.isNotEmpty()) {
      item(key = "due-header") { SectionHeading(stringResource(R.string.bills_due_soon)) }
      items(dueSoon, key = { it.occurrence.id }) { row ->
        BillOccurrenceRow(
          row = row,
          onMarkPaid = { onMarkPaid(row) },
          onSkip = { onSkip(row) },
          onSnooze = { onSnooze(row) },
          onEdit = { onEdit(row.bill) },
          onToggleActive = { onToggleActive(row.bill) },
          onDelete = { onDelete(row.bill) },
        )
      }
    }

    if (later.isNotEmpty()) {
      item(key = "later-header") { SectionHeading(stringResource(R.string.bills_later)) }
      items(later, key = { it.occurrence.id }) { row ->
        BillOccurrenceRow(
          row = row,
          onMarkPaid = { onMarkPaid(row) },
          onSkip = { onSkip(row) },
          onSnooze = { onSnooze(row) },
          onEdit = { onEdit(row.bill) },
          onToggleActive = { onToggleActive(row.bill) },
          onDelete = { onDelete(row.bill) },
        )
      }
    }

    if (paid.isNotEmpty()) {
      item(key = "paid-header") { SectionHeading(stringResource(R.string.bills_paid)) }
      items(paid, key = { it.occurrence.id }) { row ->
        BillOccurrenceRow(
          row = row,
          onMarkPaid = {},
          onUndoPaid = { onUndoPaid(row) },
          onSkip = {},
          onSnooze = {},
          onEdit = { onEdit(row.bill) },
          onToggleActive = { onToggleActive(row.bill) },
          onDelete = { onDelete(row.bill) },
        )
      }
    }

    if (paused.isNotEmpty()) {
      item(key = "paused-header") { SectionHeading(stringResource(R.string.bills_paused)) }
      items(paused, key = { it.id }) { bill ->
        PausedBillRow(
          bill = bill,
          onResume = { onToggleActive(bill) },
          onEdit = { onEdit(bill) },
          onDelete = { onDelete(bill) },
        )
      }
    }
  }
}

@Composable
private fun BillOccurrenceRow(
  row: BillOccurrenceUi,
  onMarkPaid: () -> Unit,
  onUndoPaid: (() -> Unit)? = null,
  onSkip: () -> Unit,
  onSnooze: () -> Unit,
  onEdit: () -> Unit,
  onToggleActive: () -> Unit,
  onDelete: () -> Unit,
) {
  var menu by remember { mutableStateOf(false) }
  val formatter = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
  Column(Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = row.bill.name,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            if (row.occurrence.status == RecurringOccurrenceStatus.PAID) {
              stringResource(R.string.bills_paid_label)
            } else {
              stringResource(
                R.string.bills_due_on,
                row.occurrence.effectiveDueDate.format(formatter),
              )
            },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = row.account.name,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        AmountText(
          amountMinorUnits = row.occurrence.amountMinorUnits,
          currency = row.account.currency,
          style = MaterialTheme.typography.moneyRow,
        )
        if (row.occurrence.isOpen) {
          TextButton(onClick = onMarkPaid) {
            Text(stringResource(R.string.bills_mark_paid))
          }
        } else if (row.occurrence.status == RecurringOccurrenceStatus.PAID && onUndoPaid != null) {
          TextButton(onClick = onUndoPaid) {
            Text(stringResource(R.string.bills_undo_paid))
          }
        }
      }
      Box {
        IconButton(onClick = { menu = true }) {
          Icon(
            ChiuIcons.more,
            contentDescription = stringResource(R.string.bills_more_options, row.bill.name),
          )
        }
        ChiuDropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
          if (row.occurrence.isOpen) {
            DropdownMenuItem(
              text = { Text(stringResource(R.string.bills_skip)) },
              onClick = {
                menu = false
                onSkip()
              },
            )
            DropdownMenuItem(
              text = { Text(stringResource(R.string.bills_snooze)) },
              onClick = {
                menu = false
                onSnooze()
              },
            )
          }
          DropdownMenuItem(
            text = { Text(stringResource(R.string.bills_edit)) },
            onClick = {
              menu = false
              onEdit()
            },
          )
          DropdownMenuItem(
            text = {
              Text(
                stringResource(
                  if (row.bill.active) R.string.bills_pause else R.string.bills_resume
                )
              )
            },
            onClick = {
              menu = false
              onToggleActive()
            },
          )
          DropdownMenuItem(
            text = { Text(stringResource(R.string.bills_delete)) },
            onClick = {
              menu = false
              onDelete()
            },
          )
        }
      }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
  }
}

@Composable
private fun PausedBillRow(
  bill: RecurringBill,
  onResume: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  Column(Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(bill.name, style = MaterialTheme.typography.titleMedium)
        Text(
          text = stringResource(R.string.bills_series),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      TextButton(onClick = onResume) { Text(stringResource(R.string.bills_resume)) }
      TextButton(onClick = onEdit) { Text(stringResource(R.string.bills_edit)) }
      TextButton(onClick = onDelete) {
        Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
      }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun BillEditorSheet(
  form: BillSheetState.Form,
  accounts: List<Account>,
  categories: List<Category>,
  onDismiss: () -> Unit,
  onNameChange: (String) -> Unit,
  onAmountChange: (String) -> Unit,
  onTypeChange: (TransactionType) -> Unit,
  onAccountChange: (String) -> Unit,
  onCategoryChange: (String?) -> Unit,
  onCadenceChange: (RecurringCadence) -> Unit,
  onApplyPreset: (String, RecurringCadence, Int?) -> Unit,
  onDayOfMonthChange: (String) -> Unit,
  onDayOfWeekChange: (DayOfWeek) -> Unit,
  onMonthOfYearChange: (String) -> Unit,
  onStartDateChange: (LocalDate) -> Unit,
  onEndDateChange: (LocalDate?) -> Unit,
  onLeadDaysChange: (String) -> Unit,
  onNoteChange: (String) -> Unit,
  onSave: () -> Unit,
  onDelete: () -> Unit,
  closing: Boolean = false,
  onHidden: () -> Unit = {},
) {
  val selectedAccount = accounts.firstOrNull { it.id == form.accountId }
  val amountCurrency = selectedAccount?.currency ?: Currencies.INR
  val amountGrouping = effectiveGrouping(amountCurrency, LocalGrouping.current)
  val amountVisual =
    remember(amountGrouping) { GroupedAmountVisualTransformation(amountGrouping) }
  val kind = if (form.type == TransactionType.INCOME) CategoryKind.INCOME else CategoryKind.EXPENSE
  val visibleCategories = categories.filter { it.kind == kind }

  ChiuModalBottomSheet(
    onDismissRequest = onDismiss,
    isSaving = form.isSaving,
    closing = closing,
    onHidden = onHidden,
    dirtyKey = form.billId,
    dirtySignature = form.dirtySignature(),
  ) {
    Column(modifier = Modifier.fillMaxWidth().imePadding()) {
      Column(
        modifier =
          Modifier.weight(1f, fill = false)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 4.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = stringResource(if (form.isEditing) R.string.bills_edit else R.string.bills_add),
          style = MaterialTheme.typography.headlineSmall,
        )
        if (!form.isEditing) {
          Text(
            text = stringResource(R.string.bills_presets_label),
            style = MaterialTheme.typography.labelLarge,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            starterPresets.forEach { preset ->
              val label = stringResource(preset.labelRes)
              AssistChip(
                onClick = { onApplyPreset(label, preset.cadence, preset.dayOfMonth) },
                label = { Text(label) },
                modifier = Modifier.testTag("bill-preset-${preset.key}"),
              )
            }
          }
        }
        OutlinedTextField(
          value = form.name,
          onValueChange = onNameChange,
          label = { Text(stringResource(R.string.bills_name)) },
          isError = form.error == BillFormError.NameRequired,
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("bill-name"),
        )
        OutlinedTextField(
          value = form.amountInput,
          onValueChange = {
            onAmountChange(AmountInput.sanitize(it, amountCurrency.minorUnits))
          },
          label = { Text(stringResource(R.string.bills_amount)) },
          prefix = { Text(selectedAccount?.currency?.symbol ?: "₹") },
          isError = form.error == BillFormError.InvalidAmount,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          visualTransformation = amountVisual,
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      Text(stringResource(R.string.bills_type), style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ChiuFilterChip(
          selected = form.type == TransactionType.EXPENSE,
          onClick = { onTypeChange(TransactionType.EXPENSE) },
          label = { Text(stringResource(R.string.expense)) },
        )
        ChiuFilterChip(
          selected = form.type == TransactionType.INCOME,
          onClick = { onTypeChange(TransactionType.INCOME) },
          label = { Text(stringResource(R.string.income)) },
        )
      }
      Text(stringResource(R.string.account), style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        accounts.forEach { account ->
          ChiuFilterChip(
            selected = form.accountId == account.id,
            onClick = { onAccountChange(account.id) },
            label = { Text(account.name) },
          )
        }
      }
      Text(stringResource(R.string.category), style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ChiuFilterChip(
          selected = form.categoryId == null,
          onClick = { onCategoryChange(null) },
          label = { Text(stringResource(R.string.no_category)) },
        )
        visibleCategories.forEach { category ->
          ChiuFilterChip(
            selected = form.categoryId == category.id,
            onClick = { onCategoryChange(category.id) },
            label = { Text(category.name) },
          )
        }
      }
      Text(stringResource(R.string.bills_cadence), style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        RecurringCadence.entries.forEach { cadence ->
          ChiuFilterChip(
            selected = form.cadence == cadence,
            onClick = { onCadenceChange(cadence) },
            label = { Text(cadenceLabel(cadence)) },
          )
        }
      }
      when (form.cadence) {
        RecurringCadence.MONTHLY ->
          DayOfMonthPicker(
            value = form.dayOfMonthInput,
            isError = form.error == BillFormError.InvalidDay,
            onChange = onDayOfMonthChange,
            modifier = Modifier.fillMaxWidth().testTag("bill-day"),
          )
        RecurringCadence.WEEKLY -> {
          Text(stringResource(R.string.bills_day_of_week), style = MaterialTheme.typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DayOfWeek.entries.forEach { day ->
              ChiuFilterChip(
                selected = form.dayOfWeek == day,
                onClick = { onDayOfWeekChange(day) },
                label = { Text(day.getDisplayName(TextStyle.SHORT, Locale.getDefault())) },
              )
            }
          }
        }
        RecurringCadence.YEARLY -> {
          MonthOfYearPicker(
            value = form.monthOfYearInput,
            isError = form.error == BillFormError.InvalidDay,
            onChange = onMonthOfYearChange,
            modifier = Modifier.fillMaxWidth().testTag("bill-month"),
          )
          DayOfMonthPicker(
            value = form.dayOfMonthInput,
            isError = form.error == BillFormError.InvalidDay,
            onChange = onDayOfMonthChange,
            modifier = Modifier.fillMaxWidth().testTag("bill-day"),
          )
        }
      }
      if (form.error == BillFormError.InvalidDay) {
        Text(
          text = billErrorText(BillFormError.InvalidDay),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
          modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        BillDateField(
          label = stringResource(R.string.bills_start_date),
          date = form.startDate,
          onDate = { date -> date?.let(onStartDateChange) },
          modifier = Modifier.weight(1f),
        )
        BillDateField(
          label = stringResource(R.string.bills_end_date),
          date = form.endDate,
          onDate = onEndDateChange,
          modifier = Modifier.weight(1f),
        )
      }
      if (form.endDate != null) {
        TextButton(onClick = { onEndDateChange(null) }) {
          Text(stringResource(R.string.bills_clear_end_date))
        }
      }
      OutlinedTextField(
        value = form.leadDaysInput,
        onValueChange = onLeadDaysChange,
        label = { Text(stringResource(R.string.bills_lead_days)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = form.note,
        onValueChange = onNoteChange,
        label = { Text(stringResource(R.string.bills_note)) },
        modifier = Modifier.fillMaxWidth(),
      )
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Column(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        form.error?.takeIf { it != BillFormError.InvalidDay }?.let { error ->
          Text(
            text = billErrorText(error),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
          )
        }
        if (form.isEditing) {
          TextButton(onClick = onDelete, enabled = !form.isSaving) {
            Text(stringResource(R.string.bills_delete), color = MaterialTheme.colorScheme.error)
          }
        }
        ChiuSaveButton(
          isSaving = form.isSaving,
          onClick = onSave,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(stringResource(if (form.isSaving) R.string.saving else R.string.bills_save))
        }
      }
    }
  }
}

private data class StarterBillPreset(
  val key: String,
  val labelRes: Int,
  val cadence: RecurringCadence = RecurringCadence.MONTHLY,
  val dayOfMonth: Int,
)

private val starterPresets =
  listOf(
    StarterBillPreset("rent", R.string.bill_preset_rent, dayOfMonth = 1),
    StarterBillPreset("savings", R.string.bill_preset_savings, dayOfMonth = 5),
    StarterBillPreset("credit-card", R.string.bill_preset_credit_card, dayOfMonth = 15),
    StarterBillPreset("broadband", R.string.bill_preset_broadband, dayOfMonth = 10),
    StarterBillPreset("mobile", R.string.bill_preset_mobile, dayOfMonth = 15),
    StarterBillPreset("tv", R.string.bill_preset_tv, dayOfMonth = 20),
    StarterBillPreset("electricity", R.string.bill_preset_electricity, dayOfMonth = 5),
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DayOfMonthPicker(
  value: String,
  isError: Boolean,
  onChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by rememberSaveable { mutableStateOf(false) }
  val label =
    when {
      value.isBlank() -> stringResource(R.string.bills_choose_day)
      value == "31" -> stringResource(R.string.bills_last_day)
      else -> stringResource(R.string.bills_day_selected, value)
    }
  Box(Modifier.fillMaxWidth()) {
    OutlinedButton(
      onClick = { expanded = true },
      modifier = modifier.fillMaxWidth(),
      colors =
        if (isError) {
          androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.error
          )
        } else {
          androidx.compose.material3.ButtonDefaults.outlinedButtonColors()
        },
    ) {
      Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    ChiuDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      (1..30).forEach { day ->
        DropdownMenuItem(
          text = { Text(day.toString()) },
          onClick = {
            onChange(day.toString())
            expanded = false
          },
        )
      }
      DropdownMenuItem(
        text = { Text(stringResource(R.string.bills_last_day)) },
        onClick = {
          onChange("31")
          expanded = false
        },
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonthOfYearPicker(
  value: String,
  isError: Boolean,
  onChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by rememberSaveable { mutableStateOf(false) }
  val selectedMonth = value.toIntOrNull()?.takeIf { it in 1..12 }
  val display =
    selectedMonth?.let {
      Month.of(it).getDisplayName(TextStyle.FULL, Locale.getDefault())
    } ?: stringResource(R.string.bills_choose_month)
  Box(Modifier.fillMaxWidth()) {
    OutlinedButton(
      onClick = { expanded = true },
      modifier = modifier.fillMaxWidth(),
      colors =
        if (isError) {
          androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.error
          )
        } else {
          androidx.compose.material3.ButtonDefaults.outlinedButtonColors()
        },
    ) {
      Text(display, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    ChiuDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      (1..12).forEach { month ->
        DropdownMenuItem(
          text = {
            Text(Month.of(month).getDisplayName(TextStyle.FULL, Locale.getDefault()))
          },
          onClick = {
            onChange(month.toString())
            expanded = false
          },
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BillDateField(
  label: String,
  date: LocalDate?,
  onDate: (LocalDate?) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showPicker by rememberSaveable { mutableStateOf(false) }
  OutlinedButton(onClick = { showPicker = true }, modifier = modifier) {
    Text(
      text = if (date == null) label else date.format(DateTimeFormatter.ofPattern("d MMM yy")),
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

@Composable
private fun cadenceLabel(cadence: RecurringCadence): String =
  stringResource(
    when (cadence) {
      RecurringCadence.MONTHLY -> R.string.bills_monthly
      RecurringCadence.WEEKLY -> R.string.bills_weekly
      RecurringCadence.YEARLY -> R.string.bills_yearly
    }
  )

@Composable
private fun billErrorText(error: BillFormError): String =
  stringResource(
    when (error) {
      BillFormError.NameRequired -> R.string.bills_error_name
      BillFormError.InvalidAmount -> R.string.bills_error_amount
      BillFormError.AccountRequired -> R.string.bills_error_account
      BillFormError.InvalidDay -> R.string.bills_error_day
      BillFormError.SaveFailed -> R.string.bills_error_save
    }
  )

private fun BillSheetState.Form.dirtySignature(): String =
  listOf(
    name.trim(),
    amountInput.trim(),
    accountId.orEmpty(),
    categoryId.orEmpty(),
    type.name,
    cadence.name,
    dayOfMonthInput.trim(),
    dayOfWeek?.name.orEmpty(),
    monthOfYearInput.trim(),
    startDate.toString(),
    endDate?.toString().orEmpty(),
    leadDaysInput.trim(),
    note.trim(),
    active.toString(),
  ).joinToString("|")
