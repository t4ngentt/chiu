package com.chiu.finance.domain.account

/**
 * A computed snapshot for one account.
 *
 * [netMinorUnits] is signed (assets positive, liabilities negative). [owedMinorUnits] is
 * always the non-negative amount owed; it is zero for assets.
 */
data class AccountBalance(
  val netMinorUnits: Long,
  val owedMinorUnits: Long,
) {
  fun availableCredit(limitMinorUnits: Long): Long {
    require(limitMinorUnits >= 0) { "Credit limit must not be negative" }
    return limitMinorUnits - owedMinorUnits
  }
}
