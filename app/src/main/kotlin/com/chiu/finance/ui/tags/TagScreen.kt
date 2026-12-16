package com.chiu.finance.ui.tags

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.chiu.finance.ui.components.ChiuTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.ui.components.ChiuErrorState
import com.chiu.finance.ui.components.TagMark
import com.chiu.finance.ui.components.rememberRetainedSheetState

import com.chiu.finance.ui.icons.ChiuIcons
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagScreen(
  viewModel: TagViewModel,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val form by viewModel.formState.collectAsStateWithLifecycle()
  val retainedForm = rememberRetainedSheetState(form)
  var showArchived by rememberSaveable { mutableStateOf(false) }

  Scaffold(
    modifier = modifier,
    topBar = {
      ChiuTopAppBar(
        title = { Text(stringResource(R.string.tags_title)) },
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
      if (retainedForm.state == null) {
        ExtendedFloatingActionButton(
          onClick = viewModel::startAdd,
          icon = { Icon(ChiuIcons.add, contentDescription = null) },
          text = { Text(stringResource(R.string.add_tag)) },
          modifier = Modifier.testTag("add-tag"),
        )
      }
    },
  ) { padding ->
    when (val state = uiState) {
      TagUiState.Loading ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      TagUiState.Error ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          ChiuErrorState(onRetry = viewModel::retry)
        }
      is TagUiState.Content ->
        TagList(
          state = state,
          showArchived = showArchived,
          onToggleArchived = { showArchived = !showArchived },
          onEdit = viewModel::startEdit,
          onRestore = viewModel::restore,
          modifier = Modifier.padding(padding),
        )
    }
  }

  retainedForm.state?.let { state ->
    TagEditorSheet(
      state = if (retainedForm.closing) state.copy(isSaving = false) else state,
      onDismiss = viewModel::dismissForm,
      closing = retainedForm.closing,
      onHidden = retainedForm::clear,
      onNameChange = viewModel::onNameChange,
      onIconChange = viewModel::onIconChange,
      onColorChange = viewModel::onColorChange,
      onSave = viewModel::save,
      onArchive =
        if (state.isEditing) {
          {
            state.tagId?.let(viewModel::archive)
            viewModel.dismissForm()
          }
        } else {
          null
        },
    )
  }
}

@Composable
private fun TagList(
  state: TagUiState.Content,
  showArchived: Boolean,
  onToggleArchived: () -> Unit,
  onEdit: (Tag) -> Unit,
  onRestore: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    if (state.active.isEmpty()) {
      item(key = "empty") {
        Column(Modifier.padding(vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = stringResource(R.string.tags_empty_title),
            style = MaterialTheme.typography.titleMedium,
          )
          Text(
            text = stringResource(R.string.tags_empty_body),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
    items(state.active, key = { it.tag.id }) { row ->
      TagRow(row = row, onClick = { onEdit(row.tag) })
    }

    if (state.archived.isNotEmpty()) {
      item(key = "archived-toggle") {
        TextButton(onClick = onToggleArchived, modifier = Modifier.padding(top = 8.dp)) {
          Text(
            stringResource(
              if (showArchived) R.string.hide_archived else R.string.show_archived
            )
          )
        }
      }
    }
    if (showArchived) {
      items(state.archived, key = { it.tag.id }) { row ->
        TagRow(
          row = row,
          onClick = { onEdit(row.tag) },
          action = {
            TextButton(onClick = { onRestore(row.tag.id) }) {
              Text(stringResource(R.string.restore))
            }
          },
        )
      }
    }
  }
}

@Composable
private fun TagRow(
  row: TagRowUi,
  onClick: () -> Unit,
  action: (@Composable () -> Unit)? = null,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = 4.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    TagMark(tag = row.tag, size = 28.dp, announce = false)
    Spacer(Modifier.width(12.dp))
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(text = row.tag.name, style = MaterialTheme.typography.titleSmall)
      Text(
        text = pluralStringResource(R.plurals.used_on, row.usageCount, row.usageCount),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    action?.invoke()
  }
}
