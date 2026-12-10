package com.chiu.finance.domain.calendar

import com.chiu.finance.core.money.Currency
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.SpendingCalculator
import com.chiu.finance.domain.account.Transaction
import java.time.DayOfWeek
import java.time.YearMonth

/**
 * Buckets one currency's transactions into a calendar month.
 *
 * Spending uses [SpendingCalculator.isSpending], so P2P, income, and transfer legs never
 * heat a day. Every leg still counts as an event for the day sheet.
 */
object CalendarCalculator {

  fun build(
    yearMonth: YearMonth,
    currency: Currency,
    accounts: List<Account>,
    transactions: List<Transaction>,
  ): CalendarMonth {
    val accountIds = accounts.filter { it.currency == currency }.map { it.id }.toSet()
    val inMonth =
      transactions.filter { it.accountId in accountIds && YearMonth.from(it.date) == yearMonth }
    val byDay = inMonth.groupBy { it.date }

    val days =
      (1..yearMonth.lengthOfMonth()).map { dayOfMonth ->
        val date = yearMonth.atDay(dayOfMonth)
        val rows = byDay[date].orEmpty()
        CalendarDay(
          date = date,
          spendMinorUnits =
            rows.filter(SpendingCalculator::isSpending).sumOf { it.amountMinorUnits },
          eventCount = rows.size,
        )
      }

    return CalendarMonth(
      yearMonth = yearMonth,
      currency = currency,
      days = days,
      monthSpendMinorUnits = days.sumOf { it.spendMinorUnits },
      maxDaySpendMinorUnits = days.maxOfOrNull { it.spendMinorUnits } ?: 0L,
    )
  }

  /** Empty cells before the first day, for a grid that starts on [firstDayOfWeek]. */
  fun leadingBlanks(yearMonth: YearMonth, firstDayOfWeek: DayOfWeek): Int =
    (yearMonth.atDay(1).dayOfWeek.value - firstDayOfWeek.value + 7) % 7
}
