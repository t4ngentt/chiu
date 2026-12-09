package com.chiu.finance.ui.transactions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Hosts the quick-add sheet once, above navigation, so every screen (including placeholder
 * dock destinations) can open it. Screens only call [AddTransactionViewModel.open].
 */
@Composable
fun AddTransactionHost(viewModel: AddTransactionViewModel) {
  val form by viewModel.formState.collectAsStateWithLifecycle()
  val accounts by viewModel.accounts.collectAsStateWithLifecycle()
  val categories by viewModel.categories.collectAsStateWithLifecycle()
  val merchants by viewModel.recentMerchants.collectAsStateWithLifecycle()
  val tags by viewModel.recentTags.collectAsStateWithLifecycle()
  val saved by viewModel.savedTransactions.collectAsStateWithLifecycle()

  form?.let { state ->
    AddTransactionSheet(
      form = state,
      accounts = accounts,
      categories = categories,
      merchantSuggestions = merchants,
      tagSuggestions = tags,
      savedTransactions = saved,
      onDismiss = viewModel::close,
      onAmountChange = viewModel::onAmountChange,
      onTypeChange = viewModel::onTypeChange,
      onTransferChange = viewModel::onTransferChange,
      onSpendClassChange = viewModel::onSpendClassChange,
      onAccountChange = viewModel::onAccountChange,
      onDestinationChange = viewModel::onDestinationChange,
      onCategoryChange = viewModel::onCategoryChange,
      onDateChange = viewModel::onDateChange,
      onMerchantChange = viewModel::onMerchantChange,
      onNoteChange = viewModel::onNoteChange,
      onTagsChange = viewModel::onTagsChange,
      onSaveAsFavouriteChange = viewModel::onSaveAsFavouriteChange,
      onFavouriteLabelChange = viewModel::onFavouriteLabelChange,
      onUseSaved = viewModel::useSaved,
      onSave = viewModel::save,
      onDelete = viewModel::delete,
    )
  }
}
