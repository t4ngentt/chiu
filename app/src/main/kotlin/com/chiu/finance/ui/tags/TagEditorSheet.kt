package com.chiu.finance.ui.tags

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import com.chiu.finance.ui.security.ChiuModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chiu.finance.R
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.ui.components.ChiuSaveButton
import com.chiu.finance.ui.components.ColorPicker
import com.chiu.finance.ui.components.IconPicker
import com.chiu.finance.ui.components.TagMark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagEditorSheet(
  state: TagFormState,
  onDismiss: () -> Unit,
  onNameChange: (String) -> Unit,
  onIconChange: (String?) -> Unit,
  onColorChange: (String) -> Unit,
  onSave: () -> Unit,
  onArchive: (() -> Unit)? = null,
  closing: Boolean = false,
  onHidden: () -> Unit = {},
) {
  ChiuModalBottomSheet(
    onDismissRequest = onDismiss,
    isSaving = state.isSaving,
    closing = closing,
    onHidden = onHidden,
    dirtyKey = state.tagId,
    dirtySignature = state.dirtySignature(),
  ) {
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
          text = stringResource(if (state.isEditing) R.string.edit_tag else R.string.add_tag),
          style = MaterialTheme.typography.headlineSmall,
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
          TagMark(
            announce = false,
            tag =
              Tag(
                id = state.tagId ?: "preview",
                name = state.name.ifBlank { "Tag" },
                icon = state.icon,
                color = state.color,
              ),
            size = 36.dp,
          )
          Spacer(Modifier.width(12.dp))
          Text(
            text = state.name.ifBlank { stringResource(R.string.preview) },
            style = MaterialTheme.typography.titleMedium,
          )
        }

        OutlinedTextField(
          value = state.name,
          onValueChange = onNameChange,
          label = { Text(stringResource(R.string.tag_name)) },
          isError =
            state.error == TagFormError.NameRequired || state.error == TagFormError.DuplicateName,
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("tag-name"),
        )

        Text(stringResource(R.string.icon), style = MaterialTheme.typography.labelLarge)
        IconPicker(selected = state.icon, onSelect = onIconChange)

        Text(stringResource(R.string.color), style = MaterialTheme.typography.labelLarge)
        ColorPicker(selected = state.color, onSelect = onColorChange)
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Column(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        state.error?.let { error ->
          Text(
            text = stringResource(tagErrorRes(error)),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
          )
        }
        ChiuSaveButton(
          isSaving = state.isSaving,
          onClick = onSave,
          modifier = Modifier.fillMaxWidth().testTag("tag-save"),
        ) {
          Text(stringResource(if (state.isSaving) R.string.saving else R.string.save))
        }

        if (state.isEditing && onArchive != null) {
          TextButton(onClick = onArchive, enabled = !state.isSaving) {
            Text(
              text = stringResource(R.string.archive_tag),
              color = MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    }
  }
}

private fun tagErrorRes(error: TagFormError): Int =
  when (error) {
    TagFormError.NameRequired -> R.string.error_tag_name_required
    TagFormError.DuplicateName -> R.string.error_tag_duplicate
    TagFormError.SaveFailed -> R.string.error_tag_save_failed
  }

private fun TagFormState.dirtySignature(): String =
  listOf(name.trim(), icon.orEmpty(), color).joinToString("|")
