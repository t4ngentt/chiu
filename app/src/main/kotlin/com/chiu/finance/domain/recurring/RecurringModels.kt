package com.chiu.finance.domain.recurring

import com.chiu.finance.domain.account.TransactionType
import java.time.DayOfWeek
import java.time.LocalDate

enum class RecurringCadence {
  MONTHLY,
  WEEKLY,
  YEARLY,
}

enum class RecurringOccurrenceStatus {
  DUE,
  PAID,
  SKIPPED,
  SNOOZED,
}

/**
 * A manually declared recurring bill or income. The schedule is the source of truth; occurrences
 * are materialised ahead of time so they can be marked paid, skipped, or snoozed individually.
 */
data class RecurringBill(
  val id: String,
  val name: String,
  val accountId: String,
  val categoryId: String? = null,
  val amountMinorUnits: Long,
  val type: TransactionType,
  val cadence: RecurringCadence,
  val dayOfMonth: Int? = null,
  val dayOfWeek: DayOfWeek? = null,
  val monthOfYear: Int? = null,
  val startDate: LocalDate,
  val endDate: LocalDate? = null,
  val leadDays: Int = 3,
  val active: Boolean = true,
  val note: String? = null,
) {
  init {
    require(id.isNotBlank()) { "Recurring bill id must not be blank" }
    require(name.isNotBlank()) { "Recurring bill name must not be blank" }
    require(accountId.isNotBlank()) { "Recurring bill account must not be blank" }
    require(amountMinorUnits > 0) { "Recurring bill amount must be positive" }
    require(type == TransactionType.EXPENSE || type == TransactionType.INCOME) {
      "Recurring bills support expense and income only"
    }
    require(dayOfMonth == null || dayOfMonth in 1..31) { "dayOfMonth must be 1..31" }
    require(monthOfYear == null || monthOfYear in 1..12) { "monthOfYear must be 1..12" }
    require(leadDays >= 0) { "leadDays must not be negative" }
    require(endDate == null || !endDate.isBefore(startDate)) {
      "endDate must not be before startDate"
    }
  }
}

data class RecurringOccurrence(
  val id: String,
  val billId: String,
  val dueDate: LocalDate,
  val amountMinorUnits: Long,
  val status: RecurringOccurrenceStatus = RecurringOccurrenceStatus.DUE,
  val paidTransactionId: String? = null,
  val snoozedUntil: LocalDate? = null,
) {
  init {
    require(id.isNotBlank()) { "Occurrence id must not be blank" }
    require(billId.isNotBlank()) { "Occurrence billId must not be blank" }
    require(amountMinorUnits > 0) { "Occurrence amount must be positive" }
    require(status == RecurringOccurrenceStatus.PAID || paidTransactionId == null) {
      "Only paid occurrences carry a transaction id"
    }
    require(status != RecurringOccurrenceStatus.PAID || paidTransactionId != null) {
      "Paid occurrences need a transaction id"
    }
    require(status == RecurringOccurrenceStatus.SNOOZED || snoozedUntil == null) {
      "Only snoozed occurrences carry a snooze date"
    }
  }

  val effectiveDueDate: LocalDate
    get() = snoozedUntil ?: dueDate

  val isOpen: Boolean
    get() =
      status == RecurringOccurrenceStatus.DUE || status == RecurringOccurrenceStatus.SNOOZED
}
