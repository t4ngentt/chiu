package com.chiu.finance.ui.transactions

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AssistChip
import com.chiu.finance.ui.security.ChiuAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import com.chiu.finance.ui.security.ChiuDatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import com.chiu.finance.ui.components.ChiuFilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.chiu.finance.ui.security.ChiuModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.first
import com.chiu.finance.R
import com.chiu.finance.core.money.AmountExpression
import com.chiu.finance.core.money.AmountExpressionError
import com.chiu.finance.core.money.AmountExpressionResult
import com.chiu.finance.core.money.AmountInput
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.MoneyFormatter
import com.chiu.finance.core.ui.GroupedAmountVisualTransformation
import com.chiu.finance.core.ui.LocalGrouping
import com.chiu.finance.core.ui.effectiveGrouping
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.attachment.TransactionAttachment
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.domain.merchant.MerchantCandidate
import com.chiu.finance.domain.merchant.MerchantCompletionResolver
import com.chiu.finance.domain.saved.SavedTransaction
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.ui.components.CalculatorKey
import com.chiu.finance.ui.components.CalculatorKeypad
import com.chiu.finance.ui.components.ChiuSaveButton
import com.chiu.finance.ui.components.SheetDismissDecision
import com.chiu.finance.ui.components.TagMark
import com.chiu.finance.ui.components.amountExpressionErrorRes
import com.chiu.finance.ui.components.applyCalculatorKey
import com.chiu.finance.ui.components.sheetDismissDecision
import com.chiu.finance.ui.motion.ChiuMotion
import com.chiu.finance.ui.tags.TagPickerSheet
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

import com.chiu.finance.ui.icons.ChiuIcons
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddTransactionSheet(
  form: AddTransactionForm,
  accounts: List<Account>,
  categories: List<Category>,
  tags: List<Tag>,
  merchantSuggestions: List<String>,
  savedTransactions: List<SavedTransaction>,
  onDismiss: () -> Unit,
  onAmountChange: (String) -> Unit,
  onTypeChange: (TransactionType) -> Unit,
  onTransferChange: () -> Unit,
  onSpendClassChange: (SpendClass) -> Unit,
  onAccountChange: (String) -> Unit,
  onDestinationChange: (String) -> Unit,
  onCategoryChange: (String?) -> Unit,
  onTagToggle: (String) -> Unit,
  onCreateTag: (name: String, icon: String?, color: String) -> Unit,
  onDateChange: (LocalDate) -> Unit,
  onMerchantChange: (String) -> Unit,
  onNoteChange: (String) -> Unit,
  onSaveAsFavouriteChange: (Boolean) -> Unit,
  onFavouriteLabelChange: (String) -> Unit,
  onUseSaved: (SavedTransaction) -> Unit,
  onSave: () -> Unit,
  onSaveAndAnother: () -> Unit = {},
  showSaveAndAnother: Boolean = true,
  onDelete: () -> Unit,
  onCreateCategory: (String) -> Unit = {},
  closing: Boolean = false,
  onHidden: () -> Unit = {},
  merchantCandidates: List<MerchantCandidate> = emptyList(),
  attachments: List<TransactionAttachment> = emptyList(),
  attachmentState: AttachmentEditState = AttachmentEditState(),
  onAttachmentPicked: (String) -> Unit = {},
  onRemoveAttachment: (String) -> Unit = {},
  onRemoveStagedAttachment: (String) -> Unit = {},
) {
  var showDatePicker by rememberSaveable { mutableStateOf(false) }
  var showTagPicker by rememberSaveable { mutableStateOf(false) }
  var showNewCategory by rememberSaveable { mutableStateOf(false) }
  var newCategoryName by rememberSaveable { mutableStateOf("") }
  var showDiscard by rememberSaveable { mutableStateOf(false) }
  var showCalculator by rememberSaveable(form.transactionId, form.entryGeneration) {
    mutableStateOf(false)
  }
  var calculatorExpression by rememberSaveable(form.transactionId, form.entryGeneration) {
    mutableStateOf("")
  }
  var calculatorError by rememberSaveable(form.transactionId, form.entryGeneration) {
    mutableStateOf<AmountExpressionError?>(null)
  }
  val initialSignature =
    rememberSaveable(form.transactionId, form.entryGeneration) {
      mutableStateOf(form.dirtySignature())
    }
  val attachmentDirty =
    attachmentState.staged.isNotEmpty() || attachmentState.removedIds.isNotEmpty()
  val isDirty =
    !form.isSaving &&
      !closing &&
      (form.dirtySignature() != initialSignature.value || attachmentDirty)
  val requestDismiss = {
    when (sheetDismissDecision(isDirty, form.isSaving, closing)) {
      SheetDismissDecision.Ignore -> Unit
      SheetDismissDecision.ConfirmDiscard -> showDiscard = true
      SheetDismissDecision.Dismiss -> onDismiss()
    }
  }
  var showDetails by
    rememberSaveable(form.transactionId, form.entryGeneration) {
      mutableStateOf(
        form.isEditing ||
          form.isTransfer ||
          form.merchant.isNotBlank() ||
          form.note.isNotBlank() ||
          form.tagIds.isNotEmpty() ||
          form.saveAsFavourite ||
          form.date != LocalDate.now()
      )
    }
  LaunchedEffect(form.merchant, form.note, form.favouriteLabel, form.tagIds, form.saveAsFavourite) {
    if (
      form.merchant.isNotBlank() ||
        form.note.isNotBlank() ||
        form.favouriteLabel.isNotBlank() ||
        form.tagIds.isNotEmpty() ||
        form.saveAsFavourite
    ) {
      showDetails = true
    }
  }
  val amountFocus = remember { FocusRequester() }
  val newCategoryFocus = remember { FocusRequester() }
  val selectedAccount = accounts.firstOrNull { it.id == form.accountId }
  val amountCurrency = selectedAccount?.currency ?: Currencies.INR
  val grouping = effectiveGrouping(amountCurrency, LocalGrouping.current)
  val amountVisual = remember(grouping) { GroupedAmountVisualTransformation(grouping) }
  val keyboardController = LocalSoftwareKeyboardController.current
  val applyCalculator: () -> Boolean = {
    if (!showCalculator) {
      true
    } else {
      when (val result = AmountExpression.evaluate(calculatorExpression, amountCurrency)) {
        is AmountExpressionResult.Success -> {
          onAmountChange(MoneyFormatter.forInput(result.minorUnits, amountCurrency))
          calculatorError = null
          showCalculator = false
          true
        }
        is AmountExpressionResult.Failure -> {
          calculatorError = result.error
          false
        }
      }
    }
  }
  val kind = if (form.type == TransactionType.INCOME) CategoryKind.INCOME else CategoryKind.EXPENSE
  val visibleCategories = categories.filter { it.kind == kind }
  val context = LocalContext.current
  val touchExploration =
    remember(context) {
      (context.getSystemService(android.content.Context.ACCESSIBILITY_SERVICE)
          as? android.view.accessibility.AccessibilityManager)
        ?.isTouchExplorationEnabled == true
    }

  val savingState = rememberUpdatedState(form.isSaving)
  val sheetState =
    rememberModalBottomSheetState(
      skipPartiallyExpanded = true,
      confirmValueChange = remember {
        { value -> !(savingState.value && value == SheetValue.Hidden) }
      },
    )
  var amountFocusRequested by rememberSaveable(form.transactionId, form.entryGeneration) {
    mutableStateOf(false)
  }
  LaunchedEffect(form.transactionId, form.entryGeneration, touchExploration) {
    if (!form.isEditing && !touchExploration && !amountFocusRequested) {
      snapshotFlow { sheetState.isVisible }.first { it }
      if (!amountFocusRequested) {
        amountFocusRequested = true
        withFrameNanos {}
        runCatching { amountFocus.requestFocus() }
      }
    }
  }
  LaunchedEffect(showNewCategory, touchExploration) {
    if (showNewCategory && !touchExploration) {
      withFrameNanos {}
      runCatching { newCategoryFocus.requestFocus() }
    }
  }
  BackHandler(enabled = isDirty && !form.isSaving && !closing) {
    showDiscard = true
  }

  ChiuModalBottomSheet(
    onDismissRequest = requestDismiss,
    sheetState = sheetState,
    isSaving = form.isSaving,
    closing = closing,
    onHidden = onHidden,
  ) {
    val focusManager = LocalFocusManager.current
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
            stringResource(
              if (form.isEditing) R.string.edit_transaction else R.string.add_transaction
            ),
          style = MaterialTheme.typography.headlineSmall,
        )

        if (!form.isEditing && !form.isTransfer && savedTransactions.isNotEmpty()) {
          Text(stringResource(R.string.saved_entries), style = MaterialTheme.typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            savedTransactions.forEach { saved ->
              AssistChip(
                onClick = {
                  focusManager.clearFocus(force = true)
                  onUseSaved(saved)
                },
                label = { Text(saved.label) },
              )
            }
          }
        }

        if (showCalculator) {
          OutlinedTextField(
            value = calculatorExpression,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.amount)) },
            prefix = { Text(amountCurrency.symbol) },
            textStyle = MaterialTheme.typography.headlineMedium,
            singleLine = true,
            trailingIcon = {
              IconButton(
                onClick = {
                  showCalculator = false
                  calculatorError = null
                  calculatorExpression = ""
                },
                modifier = Modifier.testTag("calc-close"),
              ) {
                Icon(
                  imageVector = ChiuIcons.close,
                  contentDescription = stringResource(R.string.calc_close),
                )
              }
            },
            modifier = Modifier.fillMaxWidth().testTag("add-amount"),
          )
          calculatorError?.let { error ->
            Text(
              text = stringResource(amountExpressionErrorRes(error)),
              color = MaterialTheme.colorScheme.error,
              style = MaterialTheme.typography.bodySmall,
              modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
          }
          CalculatorKeypad(
            onKey = { key ->
              if (key == CalculatorKey.EQUALS) {
                applyCalculator()
              } else {
                calculatorExpression = applyCalculatorKey(calculatorExpression, key)
                calculatorError = null
              }
            }
          )
        } else {
          OutlinedTextField(
            value = form.amountInput,
            onValueChange = {
              onAmountChange(AmountInput.sanitize(it, amountCurrency.minorUnits))
            },
            label = { Text(stringResource(R.string.amount)) },
            prefix = { Text(selectedAccount?.currency?.symbol ?: "₹") },
            isError = form.error == AddTransactionError.InvalidAmount,
            textStyle = MaterialTheme.typography.headlineMedium,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            visualTransformation = amountVisual,
            trailingIcon = {
              IconButton(
                onClick = {
                  focusManager.clearFocus(force = true)
                  keyboardController?.hide()
                  calculatorExpression = form.amountInput
                  calculatorError = null
                  showCalculator = true
                },
                modifier = Modifier.testTag("open-calculator"),
              ) {
                Icon(
                  imageVector = ChiuIcons.calculator,
                  contentDescription = stringResource(R.string.calc_open_calculator),
                )
              }
            },
            modifier =
              Modifier.fillMaxWidth().focusRequester(amountFocus).testTag("add-amount"),
          )
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ChiuFilterChip(
            selected = !form.isTransfer && form.type == TransactionType.EXPENSE,
            onClick = { onTypeChange(TransactionType.EXPENSE) },
            label = { Text(stringResource(R.string.expense)) },
          )
          ChiuFilterChip(
            selected = !form.isTransfer && form.type == TransactionType.INCOME,
            onClick = { onTypeChange(TransactionType.INCOME) },
            label = { Text(stringResource(R.string.income)) },
          )
          ChiuFilterChip(
            selected = form.isTransfer,
            onClick = onTransferChange,
            label = { Text(stringResource(R.string.transfer)) },
          )
        }

        if (!form.isTransfer) {
          Text(stringResource(R.string.category), style = MaterialTheme.typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(
              onClick = { showNewCategory = true },
              label = { Text(stringResource(R.string.new_category)) },
              leadingIcon = { Icon(ChiuIcons.add, contentDescription = null) },
            )
            ChiuFilterChip(
              selected = form.categoryId == null,
              onClick = { onCategoryChange(null) },
              label = { Text(stringResource(R.string.no_category)) },
            )
            visibleCategories.forEach { category ->
              ChiuFilterChip(
                selected = form.categoryId == category.id,
                onClick = { onCategoryChange(category.id) },
                label = { Text(categoryLabel(category, categories)) },
              )
            }
          }
        }

        Text(
          stringResource(if (form.isTransfer) R.string.from_account else R.string.account),
          style = MaterialTheme.typography.labelLarge,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          accounts
            .filter { !it.archived || it.id == form.accountId }
            .forEach { account ->
              ChiuFilterChip(
                selected = form.accountId == account.id,
                onClick = { onAccountChange(account.id) },
                label = { Text(account.name) },
              )
            }
        }
        if (selectedAccount != null) {
          Text(
            text = selectedAccount.name,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        AnimatedVisibility(
          visible = form.isTransfer,
          enter = expandVertically(ChiuMotion.inlineIn()) + fadeIn(ChiuMotion.micro()),
          exit = shrinkVertically(ChiuMotion.inlineOut()) + fadeOut(ChiuMotion.micro()),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.to_account), style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              accounts.filter { it.id != form.accountId && !it.archived }.forEach { account ->
                ChiuFilterChip(
                  selected = form.destinationAccountId == account.id,
                  onClick = { onDestinationChange(account.id) },
                  label = { Text(account.name) },
                )
              }
            }
          }
        }

        OutlinedButton(
          onClick = {
            focusManager.clearFocus(force = true)
            showDatePicker = true
          },
          modifier = Modifier.fillMaxWidth().testTag("add-date"),
        ) {
          Text(
            text =
              "${stringResource(R.string.transaction_date)} · " +
                form.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
          )
        }

        if (!form.isTransfer) {
          val hasOptionalData =
            form.merchant.isNotBlank() ||
              form.note.isNotBlank() ||
              form.favouriteLabel.isNotBlank() ||
              form.tagIds.isNotEmpty() ||
              form.saveAsFavourite ||
              form.date != LocalDate.now()
          val detailsState =
            stringResource(if (showDetails) R.string.expanded else R.string.collapsed)
          TextButton(
            onClick = { showDetails = !showDetails },
            modifier =
              Modifier.fillMaxWidth().semantics {
                stateDescription = detailsState
              },
          ) {
            Text(
              stringResource(
                when {
                  showDetails -> R.string.fewer_details
                  hasOptionalData -> R.string.more_details_added
                  else -> R.string.more_details
                }
              )
            )
          }
        }

        AnimatedVisibility(
          visible = !form.isTransfer && showDetails,
          enter = expandVertically(ChiuMotion.inlineIn()) + fadeIn(ChiuMotion.micro()),
          exit = shrinkVertically(ChiuMotion.inlineOut()) + fadeOut(ChiuMotion.micro()),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (form.type == TransactionType.EXPENSE) {
              Text(
                stringResource(R.string.classification),
                style = MaterialTheme.typography.labelLarge,
              )
              FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChiuFilterChip(
                  selected = form.spendClass == SpendClass.SPEND,
                  onClick = { onSpendClassChange(SpendClass.SPEND) },
                  label = { Text(stringResource(R.string.spending)) },
                )
                ChiuFilterChip(
                  selected = form.spendClass == SpendClass.P2P,
                  onClick = { onSpendClassChange(SpendClass.P2P) },
                  label = { Text(stringResource(R.string.p2p_transfer)) },
                )
              }
              AnimatedVisibility(
                visible = form.spendClass == SpendClass.P2P,
                enter = expandVertically(ChiuMotion.inlineIn()) + fadeIn(ChiuMotion.micro()),
                exit = shrinkVertically(ChiuMotion.inlineOut()) + fadeOut(ChiuMotion.micro()),
              ) {
                Text(
                  text = stringResource(R.string.p2p_hint),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Text(stringResource(R.string.tags_optional), style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              val selectedTags = form.tagIds.mapNotNull { id -> tags.firstOrNull { it.id == id } }
              selectedTags.forEach { tag ->
                AssistChip(
                  onClick = { onTagToggle(tag.id) },
                  label = { Text(tag.name) },
                  leadingIcon = { TagMark(tag = tag, size = 18.dp, announce = false) },
                )
              }
              AssistChip(
                onClick = {
                  focusManager.clearFocus(force = true)
                  showTagPicker = true
                },
                label = { Text(stringResource(R.string.add_tag)) },
                leadingIcon = { Icon(ChiuIcons.add, contentDescription = null) },
                modifier = Modifier.testTag("add-tag"),
              )
            }

            MerchantCompletionField(
              value = form.merchant,
              onValueChange = onMerchantChange,
              candidates = merchantCandidates,
              modifier = Modifier.fillMaxWidth(),
            )
            val activeCompletion =
              remember(form.merchant, merchantCandidates) {
                MerchantCompletionResolver.resolve(form.merchant, merchantCandidates)
              }
            val suggestions =
              merchantSuggestions
                .filter {
                  form.merchant.isNotBlank() &&
                    it.contains(form.merchant.trim(), ignoreCase = true) &&
                    !it.equals(form.merchant.trim(), ignoreCase = true) &&
                    !it.equals(activeCompletion?.completedName, ignoreCase = true)
                }
                .take(6)
            if (suggestions.isNotEmpty()) {
              FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                suggestions.forEach { suggestion ->
                  SuggestionChip(
                    onClick = { onMerchantChange(suggestion) },
                    label = { Text(suggestion) },
                  )
                }
              }
            }

            OutlinedTextField(
              value = form.note,
              onValueChange = onNoteChange,
              label = { Text(stringResource(R.string.note_optional)) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )

            if (!form.isEditing) {
              ChiuFilterChip(
                selected = form.saveAsFavourite,
                onClick = { onSaveAsFavouriteChange(!form.saveAsFavourite) },
                label = { Text(stringResource(R.string.save_as_favourite)) },
              )
              AnimatedVisibility(
                visible = form.saveAsFavourite,
                enter = expandVertically(ChiuMotion.inlineIn()) + fadeIn(ChiuMotion.micro()),
                exit = shrinkVertically(ChiuMotion.inlineOut()) + fadeOut(ChiuMotion.micro()),
              ) {
                OutlinedTextField(
                  value = form.favouriteLabel,
                  onValueChange = onFavouriteLabelChange,
                  label = { Text(stringResource(R.string.favourite_name_optional)) },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }

            if (form.isEditing) {
              TransactionAttachmentsSection(
                attachments = attachments,
                staged = attachmentState.staged,
                removedIds = attachmentState.removedIds,
                busy = attachmentState.busy,
                error = attachmentState.error,
                onPick = onAttachmentPicked,
                onRemoveCommitted = onRemoveAttachment,
                onRemoveStaged = onRemoveStagedAttachment,
              )
            }
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Column(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        form.error?.let { error ->
          Text(
            text = stringResource(transactionErrorRes(error)),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
          )
        }
        if (form.isEditing) {
          TextButton(onClick = onDelete, enabled = !form.isSaving) {
            Text(
              text = stringResource(R.string.delete_transaction),
              color = MaterialTheme.colorScheme.error,
            )
          }
        }
        ChiuSaveButton(
          isSaving = form.isSaving,
          enabled = !form.isCreatingCategory && !attachmentState.busy,
          onClick = { if (applyCalculator()) onSave() },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(stringResource(if (form.isSaving) R.string.saving else R.string.save))
        }
        if (showSaveAndAnother && !form.isEditing && !form.isTransfer) {
          OutlinedButton(
            onClick = { if (applyCalculator()) onSaveAndAnother() },
            enabled = !form.isSaving && !form.isCreatingCategory && !attachmentState.busy,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(stringResource(R.string.save_and_add_another))
          }
        }
      }
    }
  }

  if (showDiscard) {
    ChiuAlertDialog(
      onDismissRequest = { showDiscard = false },
      title = { Text(stringResource(R.string.add_transaction_discard_title)) },
      text = { Text(stringResource(R.string.add_transaction_discard_body)) },
      confirmButton = {
        TextButton(
          onClick = {
            showDiscard = false
            onDismiss()
          },
        ) {
          Text(
            text = stringResource(R.string.discard),
            color = MaterialTheme.colorScheme.error,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { showDiscard = false }) {
          Text(stringResource(R.string.keep_editing))
        }
      },
    )
  }

  if (showTagPicker) {
    TagPickerSheet(
      tags = tags,
      selectedIds = form.tagIds,
      onToggle = onTagToggle,
      onCreate = onCreateTag,
      onDismiss = { showTagPicker = false },
    )
  }

  if (showDatePicker) {
    val pickerState =
      rememberDatePickerState(
        initialSelectedDateMillis =
          form.date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
      )
    ChiuDatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            pickerState.selectedDateMillis?.let { millis ->
              onDateChange(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
            }
            showDatePicker = false
          },
          enabled = pickerState.selectedDateMillis != null,
        ) {
          Text(stringResource(R.string.confirm))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text(stringResource(R.string.cancel))
        }
      },
    ) {
      DatePicker(state = pickerState)
    }
  }

  if (showNewCategory) {
    ChiuAlertDialog(
      onDismissRequest = { showNewCategory = false },
      title = { Text(stringResource(R.string.new_category)) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = stringResource(
              if (form.type == TransactionType.INCOME) R.string.income else R.string.expense
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedTextField(
            value = newCategoryName,
            onValueChange = { newCategoryName = it.take(40) },
            label = { Text(stringResource(R.string.category_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().focusRequester(newCategoryFocus),
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            onCreateCategory(newCategoryName.trim())
            newCategoryName = ""
            showNewCategory = false
          },
          enabled = newCategoryName.isNotBlank() && !form.isCreatingCategory,
        ) {
          Text(stringResource(R.string.create))
        }
      },
      dismissButton = {
        TextButton(onClick = { showNewCategory = false }) {
          Text(stringResource(R.string.cancel))
        }
      },
    )
  }
}

private fun categoryLabel(category: Category, all: List<Category>): String {
  val parent = category.parentId?.let { id -> all.firstOrNull { it.id == id } }
  return if (parent == null) category.name else "${parent.name} · ${category.name}"
}

private fun transactionErrorRes(error: AddTransactionError): Int =
  when (error) {
    AddTransactionError.InvalidAmount -> R.string.error_invalid_amount
    AddTransactionError.AccountRequired -> R.string.error_account_required
    AddTransactionError.DestinationRequired -> R.string.error_destination_required
    AddTransactionError.SameAccount -> R.string.error_same_account
    AddTransactionError.CurrencyMismatch -> R.string.error_transfer_currency
    AddTransactionError.SaveFailed -> R.string.error_transaction_save_failed
  }

private fun AddTransactionForm.dirtySignature(): String =
  listOf(
    amountInput.trim(),
    type,
    spendClass,
    accountId.orEmpty(),
    categoryId.orEmpty(),
    date.toString(),
    merchant.trim(),
    note.trim(),
    tagIds.sorted().joinToString(","),
    isTransfer,
    destinationAccountId.orEmpty(),
    saveAsFavourite,
    favouriteLabel.trim(),
  ).joinToString("|")
