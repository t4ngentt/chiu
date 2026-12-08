package com.chiu.finance.core.money

/** Grouping convention for the integer part of an amount. */
enum class Grouping {
  /** Indian: last three digits, then groups of two. `₹1,23,45,678`. */
  INDIAN,

  /** Western: groups of three. `$1,234,567`. */
  WESTERN,
}

/**
 * A supported currency. Amounts are stored in minor units (paise/cents), both of which
 * have two decimal places, so one constant is enough for now.
 */
enum class Currency(
  val code: String,
  val symbol: String,
  val grouping: Grouping,
) {
  INR("INR", "₹", Grouping.INDIAN),
  USD("USD", "\$", Grouping.WESTERN),
}
