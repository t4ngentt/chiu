package com.chiu.finance.core.money

/**
 * Formats money in minor units using a currency's symbol and grouping.
 *
 * Amounts are always integer minor units (paise for INR, cents for USD); this is the only
 * place that turns them into text. Never format money anywhere else.
 */
object MoneyFormatter {

  private const val MINOR_UNITS_PER_MAJOR = 100
  private const val HALF_MAJOR = MINOR_UNITS_PER_MAJOR / 2

  fun format(
    amountMinorUnits: Long,
    currency: Currency,
    showMinorUnits: Boolean = false,
    grouping: Grouping = currency.grouping,
  ): String {
    val negative = amountMinorUnits < 0
    val absolute = if (negative) -amountMinorUnits else amountMinorUnits
    val sign = if (negative) "-" else ""

    val major =
      if (showMinorUnits) {
        absolute / MINOR_UNITS_PER_MAJOR
      } else {
        (absolute + HALF_MAJOR) / MINOR_UNITS_PER_MAJOR
      }
    val grouped = group(major, grouping)

    if (!showMinorUnits) return "$sign${currency.symbol}$grouped"

    val minor = (absolute % MINOR_UNITS_PER_MAJOR).toString().padStart(2, '0')
    return "$sign${currency.symbol}$grouped.$minor"
  }

  private fun group(value: Long, grouping: Grouping): String {
    val digits = value.toString()
    return when (grouping) {
      Grouping.INDIAN -> groupIndian(digits)
      Grouping.WESTERN -> groupWestern(digits)
    }
  }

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
