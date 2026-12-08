package com.chiu.finance.core.money

/** Grouping convention for the integer part of an amount. */
enum class Grouping {
  /** Indian: last three digits, then groups of two. `₹1,23,45,678`. */
  INDIAN,

  /** Western: groups of three. `$1,234,567`. */
  WESTERN,
}

/**
 * A currency definition. Adding a currency is **data, not code**: construct one and add it
 * to [Currencies]. Nothing in the formatter or UI needs to change.
 *
 * Persist a currency by [code], never by ordinal or display name.
 */
data class Currency(
  val code: String,
  val symbol: String,
  val minorUnits: Int = 2,
  val defaultGrouping: Grouping = Grouping.WESTERN,
) {
  init {
    require(code.isNotBlank()) { "Currency code must not be blank" }
    require(minorUnits in 0..4) { "minorUnits must be between 0 and 4, was $minorUnits" }
  }
}

/**
 * The currencies this build knows about. This is the only place a currency is registered.
 * INR and USD are enabled today; add more here when needed.
 */
object Currencies {

  val INR = Currency("INR", "₹", minorUnits = 2, defaultGrouping = Grouping.INDIAN)
  val USD = Currency("USD", "\$", minorUnits = 2, defaultGrouping = Grouping.WESTERN)

  val all: List<Currency> = listOf(INR, USD)

  fun byCode(code: String): Currency? =
    all.firstOrNull { it.code.equals(code, ignoreCase = true) }
}
