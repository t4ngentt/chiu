package com.chiu.finance.domain.dues

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DuesCalculatorTest {

  private val card =
    Account(
      id = "card",
      name = "HDFC Card",
      type = AccountType.CREDIT_CARD,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 1_00_000,
      creditLimitMinorUnits = 5_00_000,
      statementDayOfMonth = 5,
      paymentDueDayOfMonth = 20,
      minimumDuePercent = 5,
      minimumDueFloorMinorUnits = 500_00,
    )

  private val loan =
    Account(
      id = "loan",
      name = "Car loan",
      type = AccountType.LOAN,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 10_00_000,
      originalPrincipalMinorUnits = 20_00_000,
      emiAmountMinorUnits = 25_000,
      tenureMonths = 60,
      emiDayOfMonth = 15,
    )

  @Test
  fun statement_day_clamps_to_the_end_of_february() {
    val today = LocalDate.of(2027, 2, 28)
    val februaryCard = card.copy(statementDayOfMonth = 31, paymentDueDayOfMonth = 31)

    val due = DuesCalculator.cards(today, Currencies.INR, listOf(februaryCard), emptyList()).single()

    assertEquals(LocalDate.of(2027, 2, 28), due.statementDate)
    assertEquals(LocalDate.of(2027, 3, 31), due.dueDate)
  }

  @Test
  fun transaction_on_the_statement_day_is_billed_and_later_is_unbilled() {
    val rows =
      listOf(
        tx("billed", 30_000, LocalDate.of(2026, 12, 5)),
        tx("unbilled", 7_000, LocalDate.of(2026, 12, 6)),
      )
    val due =
      DuesCalculator.cards(LocalDate.of(2026, 12, 20), Currencies.INR, listOf(card), rows).single()

    assertEquals(1_30_000L, due.statementAmountMinorUnits)
    assertEquals(0L, due.paidAfterStatementMinorUnits)
    assertEquals(7_000L, due.unbilledMinorUnits)
  }

  @Test
  fun payments_after_the_statement_reduce_amount_due_first() {
    val rows =
      listOf(
        tx("spend", 1_00_000, LocalDate.of(2026, 12, 2)),
        tx("pay", 40_000, LocalDate.of(2026, 12, 10), TransactionType.TRANSFER_IN),
        tx("refund", 5_000, LocalDate.of(2026, 12, 11), TransactionType.INCOME),
      )

    val due =
      DuesCalculator.cards(LocalDate.of(2026, 12, 20), Currencies.INR, listOf(card), rows).single()

    // 1,00,000 opening + 1,00,000 spend = 2,00,000 statement; 45,000 paid after the statement.
    assertEquals(1_55_000L, due.amountDueMinorUnits)
    assertEquals(2_00_000L, due.statementAmountMinorUnits)
    assertEquals(45_000L, due.paidAfterStatementMinorUnits)
  }

  @Test
  fun minimum_due_uses_percent_floor_and_cap() {
    val rows = listOf(tx("spend", 1_00_000, LocalDate.of(2026, 12, 2)))
    val due =
      DuesCalculator.cards(LocalDate.of(2026, 12, 20), Currencies.INR, listOf(card), rows).single()

    // 5% of 2,00,000 = 10,000; the ₹500 floor (50,000) dominates, under the cap.
    assertEquals(50_000L, due.minimumDueMinorUnits)
    val noFloor =
      DuesCalculator.cards(
          LocalDate.of(2026, 12, 20),
          Currencies.INR,
          listOf(card.copy(minimumDueFloorMinorUnits = 0)),
          rows,
        )
        .single()
    assertEquals(10_000L, noFloor.minimumDueMinorUnits)
  }

  @Test
  fun minimum_paid_and_paid_in_full_are_distinct() {
    val rows =
      listOf(
        tx("spend", 1_00_000, LocalDate.of(2026, 12, 2)),
        tx("minimum", 50_000, LocalDate.of(2026, 12, 10), TransactionType.TRANSFER_IN),
      )
    val due =
      DuesCalculator.cards(LocalDate.of(2026, 12, 20), Currencies.INR, listOf(card), rows).single()

    assertTrue(due.minimumPaid)
    assertFalse(due.paidInFull)
    assertEquals(1_50_000L, due.amountDueMinorUnits)
  }

  @Test
  fun due_date_rolls_when_due_day_precedes_statement_day() {
    val rolling = card.copy(statementDayOfMonth = 20, paymentDueDayOfMonth = 5)
    val due =
      DuesCalculator.cards(
          LocalDate.of(2026, 12, 21),
          Currencies.INR,
          listOf(rolling),
          listOf(tx("spend", 10_000, LocalDate.of(2026, 12, 20))),
        )
        .single()

    assertEquals(LocalDate.of(2026, 12, 20), due.statementDate)
    assertEquals(LocalDate.of(2027, 1, 5), due.dueDate)
  }

  @Test
  fun overdue_card_is_flagged() {
    val due =
      DuesCalculator.cards(
          LocalDate.of(2026, 12, 25),
          Currencies.INR,
          listOf(card),
          listOf(tx("spend", 10_000, LocalDate.of(2026, 12, 5))),
        )
        .single()

    assertTrue(due.isOverdue)
  }

  @Test
  fun loan_next_emi_rolls_after_the_emi_day() {
    val early =
      DuesCalculator.loans(LocalDate.of(2026, 12, 10), Currencies.INR, listOf(loan), emptyList())
        .single()
    val late =
      DuesCalculator.loans(LocalDate.of(2026, 12, 16), Currencies.INR, listOf(loan), emptyList())
        .single()

    assertEquals(LocalDate.of(2026, 12, 15), early.dueDate)
    assertEquals(LocalDate.of(2027, 1, 15), late.dueDate)
  }

  @Test
  fun loan_remaining_comes_from_the_ledger() {
    val rows =
      listOf(
        tx(
          "emi",
          25_000,
          LocalDate.of(2026, 12, 15),
          TransactionType.TRANSFER_IN,
          accountId = "loan",
          transferGroupId = "g1",
        )
      )
    val due =
      DuesCalculator.loans(LocalDate.of(2026, 12, 20), Currencies.INR, listOf(loan), rows).single()

    assertEquals(9_75_000L, due.remainingMinorUnits)
  }

  @Test
  fun loan_reserve_sums_only_loans_due_in_the_month() {
    val reserve =
      DuesCalculator.loanReserve(
        YearMonth.of(2026, 12),
        LocalDate.of(2026, 12, 10),
        Currencies.INR,
        listOf(card, loan),
        emptyList(),
      )

    assertEquals(25_000L, reserve)
    assertEquals(
      0L,
      DuesCalculator.loanReserve(
        YearMonth.of(2026, 11),
        LocalDate.of(2026, 12, 10),
        Currencies.INR,
        listOf(loan),
        emptyList(),
      ),
    )
  }

  @Test
  fun cards_without_terms_or_with_nothing_due_are_omitted_from_upcoming() {
    val bare = card.copy(statementDayOfMonth = null, paymentDueDayOfMonth = null)
    val upcoming =
      DuesCalculator.upcoming(
        LocalDate.of(2026, 12, 20),
        Currencies.INR,
        listOf(bare, loan),
        emptyList(),
      )

    assertEquals(0, upcoming.cards.size)
    assertEquals(1, upcoming.loans.size)
  }

  @Test
  fun overdue_ignores_a_paid_minimum() {
    val rows =
      listOf(
        tx("spend", 1_00_000, LocalDate.of(2026, 12, 2)),
        tx("minimum", 50_000, LocalDate.of(2026, 12, 10), TransactionType.TRANSFER_IN),
      )
    val due =
      DuesCalculator.cards(LocalDate.of(2026, 12, 25), Currencies.INR, listOf(card), rows).single()

    assertTrue(due.minimumPaid)
    assertFalse(due.paidInFull)
    assertFalse(due.isOverdue)
  }

  @Test
  fun reconciliation_adjustment_reduces_the_due() {
    val due =
      DuesCalculator.cards(
          LocalDate.of(2026, 12, 20),
          Currencies.INR,
          listOf(card.copy(adjustmentMinorUnits = 20_000)),
          emptyList(),
        )
        .single()

    assertEquals(80_000L, due.amountDueMinorUnits)
    assertEquals(80_000L, due.outstandingMinorUnits)
  }

  @Test
  fun cash_advance_transfer_out_is_a_charge() {
    val due =
      DuesCalculator.cards(
          LocalDate.of(2026, 12, 20),
          Currencies.INR,
          listOf(card),
          listOf(tx("advance", 30_000, LocalDate.of(2026, 12, 2), TransactionType.TRANSFER_OUT)),
        )
        .single()

    assertEquals(1_30_000L, due.statementAmountMinorUnits)
  }

  @Test
  fun future_loan_transfer_does_not_reduce_remaining_or_reserve() {
    val future =
      listOf(
        tx(
          "future-emi",
          25_000,
          LocalDate.of(2026, 12, 20),
          TransactionType.TRANSFER_IN,
          accountId = "loan",
          transferGroupId = "g1",
        )
      )
    val today = LocalDate.of(2026, 12, 10)
    val due =
      DuesCalculator.loans(today, Currencies.INR, listOf(loan), future).single()

    assertEquals(10_00_000L, due.remainingMinorUnits)
    assertEquals(
      25_000L,
      DuesCalculator.loanReserve(
        YearMonth.of(2026, 12),
        today,
        Currencies.INR,
        listOf(loan),
        future,
      ),
    )
  }

  @Test
  fun final_emi_is_capped_at_the_remaining_balance() {
    val nearlyDone = loan.copy(openingBalanceMinorUnits = 10_000)
    val due =
      DuesCalculator.loans(LocalDate.of(2026, 12, 10), Currencies.INR, listOf(nearlyDone), emptyList())
        .single()

    assertEquals(10_000L, due.amountMinorUnits)
    assertEquals(
      10_000L,
      DuesCalculator.loanReserve(
        YearMonth.of(2026, 12),
        LocalDate.of(2026, 12, 10),
        Currencies.INR,
        listOf(nearlyDone),
        emptyList(),
      ),
    )
  }

  @Test
  fun excess_payment_does_not_make_due_negative() {
    val rows =
      listOf(
        tx("spend", 10_000, LocalDate.of(2026, 12, 2)),
        tx("pay", 1_50_000, LocalDate.of(2026, 12, 10), TransactionType.TRANSFER_IN),
      )
    val due =
      DuesCalculator.cards(LocalDate.of(2026, 12, 20), Currencies.INR, listOf(card), rows).single()

    assertEquals(0L, due.amountDueMinorUnits)
    assertTrue(due.paidInFull)
  }

  private fun tx(
    id: String,
    amount: Long,
    date: LocalDate,
    type: TransactionType = TransactionType.EXPENSE,
    accountId: String = "card",
    transferGroupId: String? = null,
  ) = Transaction(
    id = id,
    accountId = accountId,
    categoryId = "other",
    amountMinorUnits = amount,
    type = type,
    date = date,
    transferGroupId =
      transferGroupId
        ?: if (type == TransactionType.TRANSFER_IN || type == TransactionType.TRANSFER_OUT) {
          "group-$id"
        } else {
          null
        },
  )
}
