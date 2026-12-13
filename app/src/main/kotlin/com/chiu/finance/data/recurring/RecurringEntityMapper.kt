package com.chiu.finance.data.recurring

import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.recurring.RecurringBill
import com.chiu.finance.domain.recurring.RecurringCadence
import com.chiu.finance.domain.recurring.RecurringOccurrence
import com.chiu.finance.domain.recurring.RecurringOccurrenceStatus
import java.time.DayOfWeek
import java.time.LocalDate

fun RecurringBillEntity.toDomain(): RecurringBill =
  RecurringBill(
    id = id,
    name = name,
    accountId = accountId,
    categoryId = categoryId,
    amountMinorUnits = amountMinorUnits,
    type = TransactionType.valueOf(type),
    cadence = RecurringCadence.valueOf(cadence),
    dayOfMonth = dayOfMonth,
    dayOfWeek = dayOfWeek?.let(DayOfWeek::valueOf),
    monthOfYear = monthOfYear,
    startDate = LocalDate.ofEpochDay(startEpochDay),
    endDate = endEpochDay?.let(LocalDate::ofEpochDay),
    leadDays = leadDays,
    active = active,
    note = note,
  )

fun RecurringBill.toEntity(): RecurringBillEntity =
  RecurringBillEntity(
    id = id,
    name = name,
    accountId = accountId,
    categoryId = categoryId,
    amountMinorUnits = amountMinorUnits,
    type = type.name,
    cadence = cadence.name,
    dayOfMonth = dayOfMonth,
    dayOfWeek = dayOfWeek?.name,
    monthOfYear = monthOfYear,
    startEpochDay = startDate.toEpochDay(),
    endEpochDay = endDate?.toEpochDay(),
    leadDays = leadDays,
    active = active,
    note = note,
  )

fun RecurringOccurrenceEntity.toDomain(): RecurringOccurrence =
  RecurringOccurrence(
    id = id,
    billId = billId,
    dueDate = LocalDate.ofEpochDay(dueEpochDay),
    amountMinorUnits = amountMinorUnits,
    status = RecurringOccurrenceStatus.valueOf(status),
    paidTransactionId = paidTransactionId,
    snoozedUntil = snoozedUntilEpochDay?.let(LocalDate::ofEpochDay),
  )

fun RecurringOccurrence.toEntity(): RecurringOccurrenceEntity =
  RecurringOccurrenceEntity(
    id = id,
    billId = billId,
    dueEpochDay = dueDate.toEpochDay(),
    amountMinorUnits = amountMinorUnits,
    status = status.name,
    paidTransactionId = paidTransactionId,
    snoozedUntilEpochDay = snoozedUntil?.toEpochDay(),
  )
