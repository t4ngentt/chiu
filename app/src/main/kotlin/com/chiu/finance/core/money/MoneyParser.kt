package com.chiu.finance.core.money

import java.math.RoundingMode

/**
 * Parses user input into integer minor units.
 *
 * Accepts an optional currency symbol, grouping separators, spaces, and a decimal point.
 * Returns null for blank, malformed, negative, or overflowing input. Uses BigDecimal only
 * for parsing; storage stays `Long` minor units.
 */
object MoneyParser {

  fun parse(input: String, currency: Currency): Long? {
    val cleaned =
      input
        .trim()
        .replace(currency.symbol, "")
        .replace(",", "")
        .replace(" ", "")
    if (cleaned.isEmpty()) return null

    val decimal = cleaned.toBigDecimalOrNull() ?: return null
    if (decimal.signum() < 0) return null

    return try {
      decimal.movePointRight(currency.minorUnits).setScale(0, RoundingMode.HALF_UP).longValueExact()
    } catch (_: ArithmeticException) {
      null
    }
  }
}
