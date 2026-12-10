package com.chiu.finance.domain.calendar

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.SpendingCalculator
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarCalculatorTest {

  private val bank = Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0)
  private val usd = Account("usd", "US", AccountType.BANK, Currencies.USD, 0)
  private val december = YearMonth.of(2026, 12)

  @Test
  fun transaction_is_placed_on_its_correct_day() {
    val report =
      CalendarCalculator.build(
        december,
        Currencies.INR,
        listOf(bank),
        listOf(tx("rent", 15_00_000, LocalDate.of(2026, 12, 5))),
      )

    assertEquals(15_00_000L, report.days.first { it.date.dayOfMonth == 5 }.spendMinorUnits)
    assertEquals(0L, report.days.first { it.date.dayOfMonth == 4 }.spendMinorUnits)
  }

  @Test
  fun same_day_spending_is_summed() {
    val report =
      CalendarCalculator.build(
        december,
        Currencies.INR,
        listOf(bank),
        listOf(
          tx("food", 25_000, LocalDate.of(2026, 12, 2)),
          tx("cab", 15_000, LocalDate.of(2026, 12, 2)),
        ),
      )

    val day = report.days.first { it.date.dayOfMonth == 2 }
    assertEquals(40_000L, day.spendMinorUnits)
    assertEquals(2, day.eventCount)
  }

  @Test
  fun calendar_day_total_matches_the_ledger() {
    val rows =
      listOf(
        tx("a", 30_000, LocalDate.of(2026, 12, 2)),
        tx("b", 20_000, LocalDate.of(2026, 12, 2)),
        tx("c", 10_000, LocalDate.of(2026, 12, 20)),
        tx("p2p", 99_000, LocalDate.of(2026, 12, 3), spendClass = SpendClass.P2P),
        tx(
          "salary",
          1_00_000,
          LocalDate.of(2026, 12, 1),
          type = TransactionType.INCOME,
          categoryId = "salary",
        ),
      )

    val report = CalendarCalculator.build(december, Currencies.INR, listOf(bank), rows)

    assertEquals(60_000L, report.monthSpendMinorUnits)
    assertEquals(SpendingCalculator.total(rows, Currencies.INR), report.monthSpendMinorUnits)
  }

  @Test
  fun p2p_and_income_are_excluded_from_spend_but_count_as_events() {
    val report =
      CalendarCalculator.build(
        december,
        Currencies.INR,
        listOf(bank),
        listOf(
          tx("food", 10_000, LocalDate.of(2026, 12, 2)),
          tx("p2p", 5_000, LocalDate.of(2026, 12, 2), spendClass = SpendClass.P2P),
          tx(
            "salary",
            50_000,
            LocalDate.of(2026, 12, 2),
            type = TransactionType.INCOME,
            categoryId = "salary",
          ),
        ),
      )

    val day = report.days.first { it.date.dayOfMonth == 2 }
    assertEquals(10_000L, day.spendMinorUnits)
    assertEquals(3, day.eventCount)
    assertEquals(10_000L, report.monthSpendMinorUnits)
  }

  @Test
  fun transfers_count_as_events_without_spend() {
    val report =
      CalendarCalculator.build(
        december,
        Currencies.INR,
        listOf(bank),
        listOf(
          tx(
            "out",
            20_000,
            LocalDate.of(2026, 12, 4),
            type = TransactionType.TRANSFER_OUT,
            categoryId = "transfer",
            transferGroupId = "group-1",
          ),
          tx(
            "in",
            20_000,
            LocalDate.of(2026, 12, 4),
            type = TransactionType.TRANSFER_IN,
            categoryId = "transfer",
            transferGroupId = "group-1",
          ),
        ),
      )

    val day = report.days.first { it.date.dayOfMonth == 4 }
    assertEquals(0L, day.spendMinorUnits)
    assertEquals(2, day.eventCount)
    assertEquals(0L, report.monthSpendMinorUnits)
  }

  @Test
  fun other_currency_accounts_are_excluded() {
    val rows =
      listOf(
        tx("inr", 30_000, LocalDate.of(2026, 12, 2)),
        tx("usd", 2_000, LocalDate.of(2026, 12, 2), accountId = "usd"),
      )

    val inr = CalendarCalculator.build(december, Currencies.INR, listOf(bank, usd), rows)
    val reportUsd = CalendarCalculator.build(december, Currencies.USD, listOf(bank, usd), rows)

    assertEquals(30_000L, inr.monthSpendMinorUnits)
    assertEquals(1, inr.days.first { it.date.dayOfMonth == 2 }.eventCount)
    assertEquals(2_000L, reportUsd.monthSpendMinorUnits)
    assertEquals(1, reportUsd.days.first { it.date.dayOfMonth == 2 }.eventCount)
  }

  @Test
  fun month_boundaries_and_leap_day_are_handled() {
    val leap =
      CalendarCalculator.build(
        YearMonth.of(2028, 2),
        Currencies.INR,
        listOf(bank),
        listOf(
          tx("leap", 10_000, LocalDate.of(2028, 2, 29)),
          tx("first", 5_000, LocalDate.of(2028, 2, 1)),
          tx("march", 7_000, LocalDate.of(2028, 3, 1)),
        ),
      )

    assertEquals(29, leap.days.size)
    assertEquals(10_000L, leap.days.last().spendMinorUnits)
    assertEquals(15_000L, leap.monthSpendMinorUnits)

    val normal =
      CalendarCalculator.build(YearMonth.of(2027, 2), Currencies.INR, listOf(bank), emptyList())
    assertEquals(28, normal.days.size)
  }

  @Test
  fun empty_month_returns_every_day_with_zero_spend() {
    val report = CalendarCalculator.build(december, Currencies.INR, listOf(bank), emptyList())

    assertEquals(31, report.days.size)
    assertTrue(report.days.all { it.spendMinorUnits == 0L && it.eventCount == 0 })
    assertEquals(0L, report.monthSpendMinorUnits)
    assertEquals(0L, report.maxDaySpendMinorUnits)
  }

  @Test
  fun leading_blanks_follow_the_locale_week_start() {
    val february2027 = YearMonth.of(2027, 2) // 1 February 2027 is a Monday
    assertEquals(0, CalendarCalculator.leadingBlanks(february2027, DayOfWeek.MONDAY))
    assertEquals(1, CalendarCalculator.leadingBlanks(february2027, DayOfWeek.SUNDAY))
    assertEquals(6, CalendarCalculator.leadingBlanks(YearMonth.of(2026, 3), DayOfWeek.MONDAY))
  }

  private fun tx(
    id: String,
    amount: Long,
    date: LocalDate,
    type: TransactionType = TransactionType.EXPENSE,
    categoryId: String = "food",
    accountId: String = "bank",
    spendClass: SpendClass = SpendClass.SPEND,
    transferGroupId: String? = null,
  ) =
    Transaction(
      id = id,
      accountId = accountId,
      categoryId = categoryId,
      amountMinorUnits = amount,
      type = type,
      date = date,
      transferGroupId = transferGroupId,
      spendClass = spendClass,
    )
}
