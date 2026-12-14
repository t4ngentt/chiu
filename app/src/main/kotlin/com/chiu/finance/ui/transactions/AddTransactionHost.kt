package com.chiu.finance.ui.transactions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Hosts the quick-add sheet once, above navigation, so every screen (including placeholder
 * dock destinations) can open it. Screens only call [AddTransactionViewModel.open].
 *
 * [quickAddOnly] is the widget path: the sheet is the entire surface, there is no navigation
 * underneath it, and the activity closes as soon as the entry is saved or dismissed.
 */
@Composable
fun AddTransactionHost(
  viewModel: AddTransactionViewModel,
  quickAddOnly: Boolean = false,
  onQuickAddFinished: () -> Unit = {},
) {
  val form by viewModel.formState.collectAsStateWithLifecycle()
  val haptics = LocalHapticFeedback.current

  LaunchedEffect(viewModel) {
    viewModel.saved.collect { haptics.performHapticFeedback(HapticFeedbackType.Confirm) }
  }

  if (quickAddOnly) {
    LaunchedEffect(viewModel) {
      viewModel.saved.collect { onQuickAddFinished() }
    }
  }

  form?.let { state ->
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val tags by viewModel.tags.collectAsStateWithLifecycle()
    val merchants by viewModel.recentMerchants.collectAsStateWithLifecycle()
    val saved by viewModel.savedTransactions.collectAsStateWithLifecycle()
    AddTransactionSheet(
      form = state,
      accounts = accounts,
      categories = categories,
      tags = tags,
      merchantSuggestions = merchants,
      savedTransactions = saved,
      onDismiss = {
        if (quickAddOnly) {
          if (!state.isSaving) {
            viewModel.close()
            onQuickAddFinished()
          }
        } else {
          viewModel.close()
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
      onDelete = viewModel::delete,
      onCreateCategory = viewModel::createCategory,
    )
  }
}
