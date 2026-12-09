package com.chiu.finance.domain.report

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/** A closed date range used by the dashboard, reports, and the Flow screen. */
sealed interface ReportPeriod {

  val start: LocalDate
  val endInclusive: LocalDate

  fun contains(date: LocalDate): Boolean = !date.isBefore(start) && !date.isAfter(endInclusive)

  /** The comparable previous period, or null when there is no natural predecessor. */
  fun previous(): ReportPeriod?

  val label: String

  data class Month(val yearMonth: YearMonth) : ReportPeriod {
    override val start: LocalDate = yearMonth.atDay(1)
    override val endInclusive: LocalDate = yearMonth.atEndOfMonth()
    override fun previous(): ReportPeriod = Month(yearMonth.minusMonths(1))
    override val label: String =
      yearMonth.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault()))
  }

  data class Year(val year: Int) : ReportPeriod {
    override val start: LocalDate = LocalDate.of(year, 1, 1)
    override val endInclusive: LocalDate = LocalDate.of(year, 12, 31)
    override fun previous(): ReportPeriod = Year(year - 1)
    override val label: String = year.toString()
  }

  data class Custom(
    override val start: LocalDate,
    override val endInclusive: LocalDate,
  ) : ReportPeriod {
    init {
      require(!start.isAfter(endInclusive)) { "A custom period must not end before it starts" }
    }

    override fun previous(): ReportPeriod? = null
    override val label: String =
      "${start.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))} – " +
        endInclusive.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()))
  }

  companion object {
    fun month(yearMonth: YearMonth): ReportPeriod = Month(yearMonth)
    fun year(year: Int): ReportPeriod = Year(year)
  }
}
