package com.chiu.finance.domain.account

/** How an expense behaves for spending reports. Income and transfers are not classified. */
enum class SpendClass {
  /** Real spending: counts in spending totals. */
  SPEND,

  /** Person-to-person transfer: reduces the balance but is not spending. */
  P2P,
}
