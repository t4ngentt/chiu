package com.chiu.finance.ui.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import kotlinx.coroutines.launch

/**
 * Hosts the quick-add sheet once, above navigation, so every screen (including placeholder
 * dock destinations) can open it. Screens only call [AddTransactionViewModel.open].
 *
 * [quickAddOnly] is the widget path: the sheet is the entire surface, there is no navigation
 * underneath it, and the activity closes after the user accepts the saved confirmation or
 * chooses Undo.
 */
@Composable
fun AddTransactionHost(
  viewModel: AddTransactionViewModel,
  quickAddOnly: Boolean = false,
  autoFinishDelayMillis: Long = 1_500,
  onQuickAddFinished: () -> Unit = {},
) {
  val form by viewModel.formState.collectAsStateWithLifecycle()
  val noAccounts by viewModel.quickAddNoAccounts.collectAsStateWithLifecycle()
  var retainedForm by remember { mutableStateOf<AddTransactionForm?>(null) }
  LaunchedEffect(form) {
    if (form != null) retainedForm = form
  }
  val displayedForm = form ?: retainedForm
  val closing = form == null && retainedForm != null
  val haptics = LocalHapticFeedback.current
  val scope = rememberCoroutineScope()
  var showSavedConfirmation by remember { mutableStateOf(false) }
  var undoFailed by remember { mutableStateOf(false) }

  LaunchedEffect(viewModel, quickAddOnly) {
    viewModel.saved.collect {
      haptics.performHapticFeedback(HapticFeedbackType.Confirm)
      if (quickAddOnly) {
        undoFailed = false
        showSavedConfirmation = true
      }
    }
  }

  if (quickAddOnly && showSavedConfirmation) {
    Surface(
      modifier = Modifier.fillMaxSize(),
      color = MaterialTheme.colorScheme.background,
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = stringResource(R.string.transaction_saved),
          style = MaterialTheme.typography.headlineSmall,
          textAlign = TextAlign.Center,
          modifier =
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        if (undoFailed) {
          Text(
            text = stringResource(R.string.transaction_restore_failed),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp),
          )
        }
        Row(
          modifier = Modifier.padding(top = 24.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          TextButton(
            onClick = {
              showSavedConfirmation = false
              scope.launch {
                if (viewModel.undoLastSaved()) {
                  onQuickAddFinished()
                } else {
                  undoFailed = true
                  showSavedConfirmation = true
                }
              }
            }
          ) {
            Text(stringResource(R.string.undo))
          }
          Button(
            onClick = {
              showSavedConfirmation = false
              onQuickAddFinished()
            }
          ) {
            Text(stringResource(R.string.done))
          }
        }
      }
    }
  } else if (quickAddOnly && form == null) {
    if (noAccounts) {
      Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
      ) {
        Column(
          modifier = Modifier.fillMaxSize().padding(32.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text = stringResource(R.string.quick_add_no_accounts_title),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
          )
          Button(
            onClick = onQuickAddFinished,
            modifier = Modifier.padding(top = 24.dp),
          ) {
            Text(stringResource(R.string.done))
          }
        }
      }
    } else {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
    }
  }

  displayedForm?.let { state ->
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val tags by viewModel.tags.collectAsStateWithLifecycle()
    val merchants by viewModel.recentMerchants.collectAsStateWithLifecycle()
    val merchantCandidates by viewModel.merchantCandidates.collectAsStateWithLifecycle()
    val saved by viewModel.savedTransactions.collectAsStateWithLifecycle()
    val attachments by viewModel.attachments.collectAsStateWithLifecycle()
    val attachmentState by viewModel.attachmentState.collectAsStateWithLifecycle()
    AddTransactionSheet(
      form = if (closing) state.copy(isSaving = false, isCreatingCategory = false) else state,
      accounts = accounts,
      categories = categories,
      tags = tags,
      merchantSuggestions = merchants,
      savedTransactions = saved,
      onDismiss = {
        if (viewModel.formState.value?.isSaving != true) {
          viewModel.close()
          if (quickAddOnly) onQuickAddFinished()
        }
      },
      onAmountChange = viewModel::onAmountChange,
      onTypeChange = viewModel::onTypeChange,
      onTransferChange = viewModel::onTransferChange,
      onSpendClassChange = viewModel::onSpendClassChange,
      onAccountChange = viewModel::onAccountChange,
      onDestinationChange = viewModel::onDestinationChange,
      onCategoryChange = viewModel::onCategoryChange,
      onTagToggle = viewModel::onTagToggle,
      onCreateTag = viewModel::createTag,
      onDateChange = viewModel::onDateChange,
      onMerchantChange = viewModel::onMerchantChange,
      onNoteChange = viewModel::onNoteChange,
      onSaveAsFavouriteChange = viewModel::onSaveAsFavouriteChange,
      onFavouriteLabelChange = viewModel::onFavouriteLabelChange,
      onUseSaved = viewModel::useSaved,
      onSave = viewModel::save,
      onSaveAndAnother = viewModel::saveAndAnother,
      showSaveAndAnother = !quickAddOnly,
      onDelete = viewModel::delete,
      onCreateCategory = viewModel::createCategory,
      closing = closing,
      onHidden = { retainedForm = null },
      merchantCandidates = merchantCandidates,
      attachments = attachments,
      attachmentState = attachmentState,
      onAttachmentPicked = viewModel::stageAttachment,
      onRemoveAttachment = viewModel::removeAttachment,
      onRemoveStagedAttachment = viewModel::removeStagedAttachment,
    )
  }
}
