package com.chiu.finance.domain.recurring

import com.chiu.finance.domain.account.TransactionType
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class RecurringScheduleTest {

  @Test
  fun monthly_clamps_to_the_last_day_and_returns_to_the_configured_day() {
    val bill = bill(dayOfMonth = 31, start = LocalDate.of(2026, 1, 31))

    val dates = RecurringSchedule.generate(bill, count = 4)

    assertEquals(
      listOf(
        LocalDate.of(2026, 1, 31),
        LocalDate.of(2026, 2, 28),
        LocalDate.of(2026, 3, 31),
        LocalDate.of(2026, 4, 30),
      ),
      dates,
    )
  }

  @Test
  fun a_monthly_day_before_the_start_moves_to_the_next_month() {
    val bill = bill(dayOfMonth = 15, start = LocalDate.of(2026, 1, 31))

    assertEquals(LocalDate.of(2026, 2, 15), RecurringSchedule.generate(bill, count = 1).single())
  }

  @Test
  fun weekly_uses_the_configured_weekday() {
    val bill =
      bill(
        cadence = RecurringCadence.WEEKLY,
        dayOfWeek = DayOfWeek.MONDAY,
        start = LocalDate.of(2026, 12, 9),
      )

    assertEquals(
      listOf(
        LocalDate.of(2026, 12, 14),
        LocalDate.of(2026, 12, 21),
        LocalDate.of(2026, 12, 28),
      ),
      RecurringSchedule.generate(bill, count = 3),
    )
  }

  @Test
  fun yearly_handles_a_leap_day() {
    val bill =
      bill(
        cadence = RecurringCadence.YEARLY,
        dayOfMonth = 29,
        monthOfYear = 2,
        start = LocalDate.of(2024, 2, 29),
      )

    assertEquals(
      listOf(
        LocalDate.of(2024, 2, 29),
        LocalDate.of(2025, 2, 28),
        LocalDate.of(2026, 2, 28),
      ),
      RecurringSchedule.generate(bill, count = 3),
    )
  }

  @Test
  fun the_end_date_is_inclusive() {
    val bill = bill(dayOfMonth = 1, start = LocalDate.of(2026, 1, 1), end = LocalDate.of(2026, 3, 1))

    assertEquals(
      listOf(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1), LocalDate.of(2026, 3, 1)),
      RecurringSchedule.generate(bill, count = 24),
    )
  }

  private fun bill(
    cadence: RecurringCadence = RecurringCadence.MONTHLY,
    dayOfMonth: Int? = null,
    dayOfWeek: DayOfWeek? = null,
    monthOfYear: Int? = null,
    start: LocalDate,
    end: LocalDate? = null,
  ) =
    RecurringBill(
      id = "bill",
      name = "Rent",
      accountId = "bank",
      amountMinorUnits = 1_00_000,
      type = TransactionType.EXPENSE,
      cadence = cadence,
      dayOfMonth = dayOfMonth,
      dayOfWeek = dayOfWeek,
      monthOfYear = monthOfYear,
      startDate = start,
      endDate = end,
    )
}
