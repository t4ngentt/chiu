package com.chiu.finance.data.recurring

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "recurring_bills", indices = [Index("active")])
data class RecurringBillEntity(
  @PrimaryKey val id: String,
  val name: String,
  val accountId: String,
  val categoryId: String?,
  val amountMinorUnits: Long,
  val type: String,
  val cadence: String,
  val dayOfMonth: Int?,
  val dayOfWeek: String?,
  val monthOfYear: Int?,
  val startEpochDay: Long,
  val endEpochDay: Long?,
  val leadDays: Int,
  val active: Boolean,
  val note: String?,
)

@Entity(
  tableName = "recurring_occurrences",
  indices = [
    Index("billId"),
    Index("dueEpochDay"),
    Index(value = ["billId", "dueEpochDay"], unique = true),
  ],
)
data class RecurringOccurrenceEntity(
  @PrimaryKey val id: String,
  val billId: String,
  val dueEpochDay: Long,
  val amountMinorUnits: Long,
  val status: String,
  val paidTransactionId: String?,
  val snoozedUntilEpochDay: Long?,
)
