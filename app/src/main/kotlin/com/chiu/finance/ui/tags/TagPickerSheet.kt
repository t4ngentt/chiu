package com.chiu.finance.ui.tags

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import com.chiu.finance.ui.security.ChiuModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chiu.finance.R
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.domain.tag.TagPalette
import com.chiu.finance.ui.components.TagMark

/**
 * Multi-select tag picker used by the transaction sheet. Creating a tag opens the shared
 * [TagEditorSheet]; a duplicate name selects the existing tag instead of creating another.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagPickerSheet(
  tags: List<Tag>,
  selectedIds: List<String>,
  onToggle: (String) -> Unit,
  onCreate: (name: String, icon: String?, color: String) -> Unit,
  onDismiss: () -> Unit,
) {
  var query by rememberSaveable { mutableStateOf("") }
  var showEditor by rememberSaveable { mutableStateOf(false) }
  var editorState by rememberSaveable(stateSaver = TagFormStateSaver) {
    mutableStateOf(TagFormState())
  }

  val visible =
    tags
      .filterNot { it.archived }
      .filter { it.name.contains(query.trim(), ignoreCase = true) }

  ChiuModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = stringResource(R.string.tags_title),
          style = MaterialTheme.typography.headlineSmall,
          modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onDismiss) { Text(stringResource(R.string.done)) }
      }

      if (tags.size > 8) {
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          label = { Text(stringResource(R.string.search_tags)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }

      if (visible.isEmpty()) {
        Text(
          text = stringResource(R.string.tags_empty_body),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        LazyColumn(Modifier.heightIn(max = 360.dp)) {
          items(visible, key = { it.id }) { tag ->
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clickable { onToggle(tag.id) }
                  .testTag("tag-pick-${tag.id}")
                  .padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              TagMark(tag = tag, size = 24.dp, announce = false)
              Spacer(Modifier.width(12.dp))
              Text(
                text = tag.name,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
              )
              Checkbox(checked = tag.id in selectedIds, onCheckedChange = null)
            }
          }
        }
      }

      TextButton(onClick = { showEditor = true }, modifier = Modifier.testTag("new-tag")) {
        Text(stringResource(R.string.new_tag))
      }
    }
  }

  if (showEditor) {
    TagEditorSheet(
      state = editorState,
      onDismiss = { showEditor = false },
      onNameChange = { editorState = editorState.copy(name = it, error = null) },
      onIconChange = { editorState = editorState.copy(icon = it, error = null) },
      onColorChange = { editorState = editorState.copy(color = it, error = null) },
      onSave = {
        val name = editorState.name.trim()
        val existing = tags.firstOrNull { it.name.equals(name, ignoreCase = true) }
        when {
          name.isEmpty() ->
            editorState = editorState.copy(error = TagFormError.NameRequired)
          existing != null -> {
            if (existing.id !in selectedIds) onToggle(existing.id)
            showEditor = false
          }
          else -> {
            onCreate(name, editorState.icon, editorState.color)
            showEditor = false
            editorState = TagFormState(color = TagPalette.colors.first())
          }
        }
      },
    )
  }
}

private val TagFormStateSaver =
  listSaver<TagFormState, String>(
    save = { state ->
      listOf(
        state.tagId.orEmpty(),
        state.name,
        state.icon.orEmpty(),
        state.color,
        state.archived.toString(),
        state.isSaving.toString(),
        state.error?.name.orEmpty(),
      )
    },
    restore = { saved ->
      TagFormState(
        tagId = saved[0].ifEmpty { null },
        name = saved[1],
        icon = saved[2].ifEmpty { null },
        color = saved[3],
        archived = saved[4].toBoolean(),
        isSaving = saved[5].toBoolean(),
        error = saved[6].takeIf { it.isNotEmpty() }?.let(TagFormError::valueOf),
      )
    },
  )
