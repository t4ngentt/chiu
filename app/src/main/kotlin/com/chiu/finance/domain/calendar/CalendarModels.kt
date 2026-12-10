package com.chiu.finance.domain.calendar

import com.chiu.finance.core.money.Currency
import java.time.LocalDate
import java.time.YearMonth

/** One day in a calendar month: spending on it and how many money events it carries. */
data class CalendarDay(
  val date: LocalDate,
  val spendMinorUnits: Long,
  val eventCount: Int,
)

/** A complete month for one currency. Every day of the month is present. */
data class CalendarMonth(
  val yearMonth: YearMonth,
  val currency: Currency,
  val days: List<CalendarDay>,
  val monthSpendMinorUnits: Long,
  val maxDaySpendMinorUnits: Long,
)
