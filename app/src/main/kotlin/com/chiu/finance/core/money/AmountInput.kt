package com.chiu.finance.core.money

/**
 * Sanitizes a money field while it is being typed. The caller keeps this ungrouped value;
 * [GroupedAmountVisualTransformation] adds the display separators without touching the state.
 */
object AmountInput {

  /** Enough for every realistic personal-finance amount; prevents pathological paste input. */
  const val MAX_INTEGER_DIGITS = 15

  fun sanitize(raw: String, minorUnits: Int): String {
    val result = StringBuilder()
    var seenDecimal = false
    var integerDigits = 0
    var fractionDigits = 0

    for (char in raw) {
      when {
        char.isDigit() -> {
          if (seenDecimal) {
            if (fractionDigits < minorUnits) {
              result.append(char)
              fractionDigits++
            }
          } else if (integerDigits < MAX_INTEGER_DIGITS) {
            result.append(char)
            integerDigits++
          }
        }
        char == '.' && !seenDecimal -> {
          // Zero-decimal currencies still treat the dot as a terminator so pasted decimals
          // do not turn into extra integer digits.
          seenDecimal = true
          if (minorUnits > 0) result.append(char)
        }
        // Commas, spaces, currency symbols, letters, and extra dots are dropped.
      }
    }
    val decimalIndex = result.indexOf('.')
    val integerEnd = if (decimalIndex >= 0) decimalIndex else result.length
    if (integerEnd > 1) {
      val integerPart = result.substring(0, integerEnd)
      val trimmed = integerPart.trimStart('0').ifEmpty { "0" }
      if (trimmed.length != integerPart.length) {
        return trimmed + result.substring(integerEnd)
      }
    }
    return result.toString()
  }
}
