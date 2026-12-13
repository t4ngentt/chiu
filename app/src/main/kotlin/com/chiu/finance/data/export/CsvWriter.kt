package com.chiu.finance.data.export

/** Minimal RFC-4180-style CSV writer. Values are UTF-8; rows end with `\n`. */
object CsvWriter {

  fun row(vararg values: String?): String = values.joinToString(",") { escape(it.orEmpty()) } + "\n"

  fun escape(value: String): String {
    val needsQuotes =
      value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
    return if (needsQuotes) "\"${value.replace("\"", "\"\"")}\"" else value
  }
}
