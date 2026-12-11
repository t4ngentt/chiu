package com.chiu.finance.domain.dues

import com.chiu.finance.core.money.Currency
import java.time.LocalDate

/** Derived state for one credit card's latest statement. */
data class CardDue(
  val accountId: String,
  val accountName: String,
  val currency: Currency,
  val statementDate: LocalDate,
  val dueDate: LocalDate,
  val statementAmountMinorUnits: Long,
  val paidAfterStatementMinorUnits: Long,
  val amountDueMinorUnits: Long,
  val minimumDueMinorUnits: Long,
  val unbilledMinorUnits: Long,
  val outstandingMinorUnits: Long,
  val minimumPaid: Boolean,
  val paidInFull: Boolean,
  val isOverdue: Boolean,
)

/** The next EMI for one loan. */
data class LoanDue(
  val accountId: String,
  val accountName: String,
  val currency: Currency,
  val dueDate: LocalDate,
  val amountMinorUnits: Long,
  val remainingMinorUnits: Long,
  val originalPrincipalMinorUnits: Long?,
  val tenureMonths: Int?,
)

/** Unpaid card statements and loan EMIs, separated for the Home surface. */
data class UpcomingDues(
  val currency: Currency,
  val cards: List<CardDue>,
  val loans: List<LoanDue>,
) {
  val isEmpty: Boolean
    get() = cards.isEmpty() && loans.isEmpty()
}
