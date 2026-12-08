package com.chiu.finance.core.money

/**
 * Formats paise (integer minor units) using Indian lakh/crore grouping.
 *
 * Amounts are always integer paise; this is the single place that turns them into text.
 * Never format money anywhere else.
 */
object MoneyFormatter {

  private const val RUPEE = "₹"

  fun format(amountPaise: Long, showPaise: Boolean = false): String {
    val negative = amountPaise < 0
    val absolute = if (negative) -amountPaise else amountPaise

    val sign = if (negative) "-" else ""
    val rupees = if (showPaise) absolute / 100 else (absolute + 50) / 100
    val grouped = groupIndian(rupees)

    if (!showPaise) return "$sign$RUPEE$grouped"

    val fraction = (absolute % 100).toString().padStart(2, '0')
    return "$sign$RUPEE$grouped.$fraction"
  }

  private fun groupIndian(value: Long): String {
    val digits = value.toString()
    if (digits.length <= 3) return digits

    val lastThree = digits.takeLast(3)
    val rest = digits.dropLast(3)
    val groupedRest = rest.reversed().chunked(2).joinToString(",").reversed()
    return "$groupedRest,$lastThree"
  }
}
