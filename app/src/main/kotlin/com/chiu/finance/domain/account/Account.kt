package com.chiu.finance.domain.account

import com.chiu.finance.core.money.Currency

/** What kind of financial account this is. Liabilities carry money owed, not money held. */
enum class AccountType(val isLiability: Boolean) {
  BANK(isLiability = false),
  CASH(isLiability = false),
  WALLET(isLiability = false),
  CREDIT_CARD(isLiability = true),
  LOAN(isLiability = true),
}

/**
 * A place money lives or is owed.
 *
 * [openingBalanceMinorUnits] is always a non-negative magnitude. For a liability it means
 * the amount owed at opening, never a negative balance.
 */
data class Account(
  val id: String,
  val name: String,
  val type: AccountType,
  val currency: Currency,
  val openingBalanceMinorUnits: Long,
  val creditLimitMinorUnits: Long? = null,
  val archived: Boolean = false,
  val adjustmentMinorUnits: Long = 0,
) {
  init {
    require(id.isNotBlank()) { "Account id must not be blank" }
    require(name.isNotBlank()) { "Account name must not be blank" }
    require(openingBalanceMinorUnits >= 0) { "Opening balance must not be negative" }
    require(creditLimitMinorUnits == null || creditLimitMinorUnits >= 0) {
      "Credit limit must not be negative"
    }
  }
}
