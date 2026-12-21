package com.chiu.finance.ui.transactions

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.chiu.finance.R
import com.chiu.finance.domain.attachment.AttachmentError
import com.chiu.finance.domain.attachment.AttachmentLimits
import com.chiu.finance.domain.attachment.StagedAttachment
import com.chiu.finance.domain.attachment.TransactionAttachment
import com.chiu.finance.ui.icons.ChiuIcons
import com.chiu.finance.ui.security.ChiuAlertDialog
import java.io.File

private data class DisplayAttachment(
  val id: String,
  val displayName: String,
  val sizeBytes: Long,
  val mimeType: String,
  val relativePath: String,
  val staged: StagedAttachment?,
)

@Composable
fun TransactionAttachmentsSection(
  attachments: List<TransactionAttachment>,
  staged: List<StagedAttachment>,
  removedIds: Set<String>,
  busy: Boolean,
  error: AttachmentError?,
  onPick: (String) -> Unit,
  onRemoveCommitted: (String) -> Unit,
  onRemoveStaged: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val picker =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) onPick(uri.toString())
    }
  var pendingRemoval by remember { mutableStateOf<DisplayAttachment?>(null) }
  var viewerFailed by remember { mutableStateOf(false) }

  val items =
    remember(attachments, staged, removedIds) {
      attachments
        .filterNot { it.id in removedIds }
        .map { attachment ->
          DisplayAttachment(
            id = attachment.id,
            displayName = attachment.displayName,
            sizeBytes = attachment.sizeBytes,
            mimeType = attachment.mimeType,
            relativePath = attachment.storedFileName,
            staged = null,
          )
        } +
        staged.map { item ->
          DisplayAttachment(
            id = item.id,
            displayName = item.displayName,
            sizeBytes = item.sizeBytes,
            mimeType = item.mimeType,
            relativePath = item.fileName,
            staged = item,
          )
        }
    }
  val atLimit = items.size >= AttachmentLimits.MAX_PER_TRANSACTION

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = stringResource(R.string.attachments_title),
      style = MaterialTheme.typography.labelLarge,
    )
    Text(
      text = stringResource(R.string.attachments_helper),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
      OutlinedButton(
        onClick = { picker.launch(arrayOf("image/*", "application/pdf")) },
        enabled = !busy && !atLimit,
        modifier = Modifier.testTag("add-attachment"),
      ) {
        Icon(imageVector = ChiuIcons.attachment, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.attachments_add))
      }
      if (busy) {
        Spacer(Modifier.width(12.dp))
        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        Spacer(Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.attachments_adding),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    error?.let { attachmentError ->
      Text(
        text = stringResource(attachmentErrorRes(attachmentError)),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
      )
    }
    if (viewerFailed) {
      Text(
        text = stringResource(R.string.attachments_open_failed),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
      )
    }
    if (items.isEmpty() && !busy) {
      Text(
        text = stringResource(R.string.attachments_empty),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    items.forEach { item ->
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clickable(enabled = !busy) {
              viewerFailed = !openAttachment(context, item)
            }
            .heightIn(min = 48.dp)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector =
            if (item.mimeType.startsWith("image/")) ChiuIcons.image else ChiuIcons.document,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = item.displayName,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          val size = Formatter.formatShortFileSize(context, item.sizeBytes)
          val meta =
            if (item.staged != null) {
              "$size · ${stringResource(R.string.attachments_pending_save)}"
            } else {
              size
            }
          Text(
            text = meta,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = {
            if (item.staged != null) onRemoveStaged(item.id) else pendingRemoval = item
          },
          enabled = !busy,
          modifier = Modifier.testTag("remove-attachment-${item.id}"),
        ) {
          Icon(
            imageVector = ChiuIcons.close,
            contentDescription =
              stringResource(R.string.attachments_remove_description, item.displayName),
          )
        }
      }
    }
  }

  pendingRemoval?.let { item ->
    ChiuAlertDialog(
      onDismissRequest = { pendingRemoval = null },
      title = { Text(stringResource(R.string.attachments_remove_title)) },
      text = { Text(stringResource(R.string.attachments_remove_body, item.displayName)) },
      confirmButton = {
        TextButton(
          onClick = {
            pendingRemoval = null
            onRemoveCommitted(item.id)
          }
        ) {
          Text(
            text = stringResource(R.string.attachments_remove),
            color = MaterialTheme.colorScheme.error,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingRemoval = null }) {
          Text(stringResource(R.string.cancel))
        }
      },
    )
  }
}

private fun openAttachment(context: Context, item: DisplayAttachment): Boolean {
  return try {
    val file = File(File(context.filesDir, "attachments"), item.relativePath)
    val uri: Uri =
      FileProvider.getUriForFile(context, "${context.packageName}.attachments", file)
    val intent =
      Intent(Intent.ACTION_VIEW)
        .setDataAndType(uri, item.mimeType)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(intent)
    true
  } catch (_: IllegalArgumentException) {
    false
  } catch (_: ActivityNotFoundException) {
    false
  } catch (_: SecurityException) {
    false
  }
}

fun attachmentErrorRes(error: AttachmentError): Int =
  when (error) {
    AttachmentError.UnsupportedType -> R.string.attachment_error_unsupported
    AttachmentError.TooLarge -> R.string.attachment_error_too_large
    AttachmentError.LimitReached -> R.string.attachment_error_limit
    AttachmentError.Empty -> R.string.attachment_error_empty
    AttachmentError.ReadFailed -> R.string.attachment_error_read
    AttachmentError.SaveFailed -> R.string.attachment_error_save
  }
