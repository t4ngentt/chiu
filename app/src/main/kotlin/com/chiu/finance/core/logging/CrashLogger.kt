package com.chiu.finance.core.logging

import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.time.Instant

/**
 * Writes the last uncaught exception to app-private storage. No network, no telemetry, no
 * third-party crash service. The file is readable from Settings so a user can share it
 * deliberately.
 */
object CrashLogger {

  const val FILE_NAME = "last-crash.txt"

  @Volatile private var installed = false

  fun install(context: Context) {
    if (installed) return
    synchronized(this) {
      if (installed) return
      installed = true
      val appContext = context.applicationContext
      val previous = Thread.getDefaultUncaughtExceptionHandler()
      Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
        runCatching { record(appContext, throwable, thread.name) }
        previous?.uncaughtException(thread, throwable)
      }
    }
  }

  fun record(context: Context, throwable: Throwable, threadName: String = Thread.currentThread().name) {
    val stack = StringWriter().also { throwable.printStackTrace(PrintWriter(it)) }.toString()
    val text =
      buildString {
        appendLine("Chiu crash")
        appendLine("time=${Instant.now()}")
        appendLine("thread=$threadName")
        appendLine()
        append(stack)
      }
    file(context).writeText(text)
  }

  fun read(context: Context): String? =
    file(context).takeIf { it.exists() }?.readText()?.takeIf { it.isNotBlank() }

  fun clear(context: Context) {
    file(context).delete()
  }

  private fun file(context: Context): File = File(context.filesDir, FILE_NAME)
}
