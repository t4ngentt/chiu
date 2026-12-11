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
  val statementDayOfMonth: Int? = null,
  val paymentDueDayOfMonth: Int? = null,
  val minimumDuePercent: Int? = null,
  val minimumDueFloorMinorUnits: Long? = null,
  val originalPrincipalMinorUnits: Long? = null,
  val emiAmountMinorUnits: Long? = null,
  val tenureMonths: Int? = null,
  val emiDayOfMonth: Int? = null,
) {
  init {
    require(id.isNotBlank()) { "Account id must not be blank" }
    require(name.isNotBlank()) { "Account name must not be blank" }
    require(openingBalanceMinorUnits >= 0) { "Opening balance must not be negative" }
    require(creditLimitMinorUnits == null || creditLimitMinorUnits >= 0) {
      "Credit limit must not be negative"
    }
    require(statementDayOfMonth == null || statementDayOfMonth in 1..31) {
      "Statement day must be 1..31"
    }
    require(paymentDueDayOfMonth == null || paymentDueDayOfMonth in 1..31) {
      "Payment due day must be 1..31"
    }
    require(minimumDuePercent == null || minimumDuePercent in 0..100) {
      "Minimum due percent must be 0..100"
    }
    require(minimumDueFloorMinorUnits == null || minimumDueFloorMinorUnits >= 0) {
      "Minimum due floor must not be negative"
    }
    require(originalPrincipalMinorUnits == null || originalPrincipalMinorUnits >= 0) {
      "Original principal must not be negative"
    }
    require(emiAmountMinorUnits == null || emiAmountMinorUnits > 0) {
      "EMI amount must be positive"
    }
    require(tenureMonths == null || tenureMonths in 1..600) { "Tenure must be 1..600 months" }
    require(emiDayOfMonth == null || emiDayOfMonth in 1..31) { "EMI day must be 1..31" }
  }
}
