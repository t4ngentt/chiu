package com.chiu.finance.core.money

import java.math.BigDecimal

/**
 * Formats money in minor units using a currency's symbol, precision, and grouping.
 *
 * Amounts are always integer minor units (paise for INR, cents for USD, none for JPY);
 * this is the only place that turns them into text. Never format money anywhere else.
 * No currency is hardcoded here.
 */
object MoneyFormatter {

  fun format(
    amountMinorUnits: Long,
    currency: Currency,
    showMinorUnits: Boolean = false,
    grouping: Grouping = currency.defaultGrouping,
  ): String {
    val negative = amountMinorUnits < 0
    val absolute = if (negative) -amountMinorUnits else amountMinorUnits
    val sign = if (negative) "-" else ""

    val unitsPerMajor = unitsPerMajor(currency.minorUnits)
    val major =
      if (showMinorUnits || currency.minorUnits == 0) {
        absolute / unitsPerMajor
      } else {
        (absolute + unitsPerMajor / 2) / unitsPerMajor
      }
    val grouped = group(major, grouping)

    if (currency.minorUnits == 0 || !showMinorUnits) {
      return "$sign${currency.symbol}$grouped"
    }

    val minor = (absolute % unitsPerMajor).toString().padStart(currency.minorUnits, '0')
    return "$sign${currency.symbol}$grouped.$minor"
  }

  /** Plain value for an input field: no symbol, no grouping, no trailing zeroes. */
  fun forInput(amountMinorUnits: Long, currency: Currency): String =
    BigDecimal.valueOf(amountMinorUnits, currency.minorUnits).stripTrailingZeros().toPlainString()

  /** Groups a raw integer digit string without converting it through a numeric type. */
  fun groupInteger(digits: String, grouping: Grouping): String =
    if (digits.isEmpty()) {
      digits
    } else {
      when (grouping) {
        Grouping.INDIAN -> groupIndian(digits)
        Grouping.WESTERN -> groupWestern(digits)
      }
    }

  private fun unitsPerMajor(minorUnits: Int): Long {
    var units = 1L
    repeat(minorUnits) { units *= 10 }
    return units
  }

  private fun group(value: Long, grouping: Grouping): String =
    groupInteger(value.toString(), grouping)

  private fun groupIndian(digits: String): String {
    if (digits.length <= 3) return digits
    val lastThree = digits.takeLast(3)
    val rest = digits.dropLast(3)
    return rest.reversed().chunked(2).joinToString(",").reversed() + "," + lastThree
  }

  private fun groupWestern(digits: String): String {
    if (digits.length <= 3) return digits
    return digits.reversed().chunked(3).joinToString(",").reversed()
  }
}
