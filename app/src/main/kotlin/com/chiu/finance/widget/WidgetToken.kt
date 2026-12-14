package com.chiu.finance.widget

import android.content.Context
import java.io.File
import java.security.SecureRandom

/**
 * Unpredictable per-install token attached to the widget's quick-add intent. The launcher
 * holds the PendingIntent, so other apps cannot read the token; this prevents an arbitrary
 * app from opening the express lane just by knowing the public extra name.
 */
object WidgetToken {

  private const val FILE_NAME = "widget_quick_add_token"
  private const val TOKEN_BYTES = 32

  @Synchronized
  fun get(context: Context): String {
    val file = File(context.noBackupFilesDir, FILE_NAME)
    if (file.exists()) {
      val stored = file.readText().trim()
      if (stored.length >= TOKEN_BYTES * 2) return stored
    }
    val token =
      ByteArray(TOKEN_BYTES)
        .also { SecureRandom().nextBytes(it) }
        .joinToString("") { byte -> "%02x".format(byte) }
    file.writeText(token)
    return token
  }
}
