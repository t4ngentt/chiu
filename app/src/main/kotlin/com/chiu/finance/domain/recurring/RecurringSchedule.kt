package com.chiu.finance.domain.recurring

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.min

/** Pure occurrence generator shared by the repository and tests. */
object RecurringSchedule {

  const val DEFAULT_COUNT = 24

  fun generate(bill: RecurringBill, count: Int = DEFAULT_COUNT): List<LocalDate> {
    if (count <= 0) return emptyList()
    val dates = mutableListOf<LocalDate>()
    var cursor = firstOnOrAfter(bill)
    while (dates.size < count && (bill.endDate == null || !cursor.isAfter(bill.endDate))) {
      dates += cursor
      cursor = next(bill, cursor)
    }
    return dates
  }

  private fun firstOnOrAfter(bill: RecurringBill): LocalDate =
    when (bill.cadence) {
      RecurringCadence.MONTHLY -> firstMonthly(bill)
      RecurringCadence.WEEKLY -> firstWeekly(bill)
      RecurringCadence.YEARLY -> firstYearly(bill)
    }

  private fun firstMonthly(bill: RecurringBill): LocalDate {
    val day = bill.dayOfMonth ?: bill.startDate.dayOfMonth
    var month = YearMonth.from(bill.startDate)
    var candidate = month.atDay(min(day, month.lengthOfMonth()))
    while (candidate.isBefore(bill.startDate)) {
      month = month.plusMonths(1)
      candidate = month.atDay(min(day, month.lengthOfMonth()))
    }
    return candidate
  }

  private fun firstWeekly(bill: RecurringBill): LocalDate {
    val day: DayOfWeek = bill.dayOfWeek ?: bill.startDate.dayOfWeek
    var candidate = bill.startDate
    while (candidate.dayOfWeek != day) candidate = candidate.plusDays(1)
    return candidate
  }

  private fun firstYearly(bill: RecurringBill): LocalDate {
    val month = bill.monthOfYear ?: bill.startDate.monthValue
    val day = bill.dayOfMonth ?: bill.startDate.dayOfMonth
    var year = bill.startDate.year
    var candidate = yearlyDate(year, month, day)
    while (candidate.isBefore(bill.startDate)) {
      year += 1
      candidate = yearlyDate(year, month, day)
    }
    return candidate
  }

  private fun next(bill: RecurringBill, current: LocalDate): LocalDate =
    when (bill.cadence) {
      RecurringCadence.MONTHLY -> {
        val day = bill.dayOfMonth ?: bill.startDate.dayOfMonth
        val month = YearMonth.from(current).plusMonths(1)
        month.atDay(min(day, month.lengthOfMonth()))
      }
      RecurringCadence.WEEKLY -> current.plusWeeks(1)
      RecurringCadence.YEARLY -> {
        val month = bill.monthOfYear ?: current.monthValue
        val day = bill.dayOfMonth ?: current.dayOfMonth
        yearlyDate(current.year + 1, month, day)
      }
    }

  private fun yearlyDate(year: Int, month: Int, day: Int): LocalDate {
    val yearMonth = YearMonth.of(year, month)
    return yearMonth.atDay(min(day, yearMonth.lengthOfMonth()))
  }
}
