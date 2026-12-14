package com.chiu.finance.data.export

/** Minimal RFC-4180-style CSV writer. Values are UTF-8; rows end with `\n`. */
object CsvWriter {

  fun row(vararg values: String?): String = values.joinToString(",") { escape(it.orEmpty()) } + "\n"

  fun escape(value: String): String {
    val safe = neutralizeFormula(value)
    val needsQuotes =
      safe.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
    return if (needsQuotes) "\"${safe.replace("\"", "\"\"")}\"" else safe
  }

  private fun neutralizeFormula(value: String): String {
    if (value.isEmpty()) return value
    return when (value.first()) {
      '=', '+', '@', '\t', '\r' -> "'$value"
      else -> value
    }
  }
}
