package com.chiu.finance.data.attachment

import android.content.Context
import androidx.core.net.toUri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

/** Metadata + stream factory for a picked local file. */
data class AttachmentSource(
  val displayName: String?,
  val mimeType: String?,
  val open: () -> InputStream?,
)

interface AttachmentSourceReader {
  fun open(uri: String): AttachmentSource?
}

@Singleton
class AndroidAttachmentSourceReader
@Inject
constructor(@ApplicationContext private val context: Context) : AttachmentSourceReader {
  override fun open(uri: String): AttachmentSource? {
    val parsed = uri.toUri()
    val resolver = context.contentResolver
    val mime = runCatching { resolver.getType(parsed) }.getOrNull()
    val displayName =
      runCatching {
        resolver
          .query(parsed, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
          ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
      }
        .getOrNull()
    return AttachmentSource(
      displayName = displayName,
      mimeType = mime,
      open = { resolver.openInputStream(parsed) },
    )
  }
}
