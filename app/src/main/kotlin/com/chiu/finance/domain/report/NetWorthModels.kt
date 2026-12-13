package com.chiu.finance.domain.report

import com.chiu.finance.core.money.Currency
import java.time.LocalDate

data class NetWorthSnapshot(
  val currency: Currency,
  val assetsMinorUnits: Long,
  val liabilitiesMinorUnits: Long,
) {
  val netMinorUnits: Long
    get() = assetsMinorUnits - liabilitiesMinorUnits
}

data class NetWorthReport(
  val asOf: LocalDate,
  val snapshots: List<NetWorthSnapshot>,
  /** Net worth at the end of each of the previous 11 months plus [asOf]. */
  val history: Map<String, List<TrendPoint>>,
) {
  val isEmpty: Boolean
    get() = snapshots.isEmpty()

  fun snapshot(currency: Currency): NetWorthSnapshot? =
    snapshots.firstOrNull { it.currency == currency }

  fun history(currency: Currency): List<TrendPoint> = history[currency.code].orEmpty()
}
