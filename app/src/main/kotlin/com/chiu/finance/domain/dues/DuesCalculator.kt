package com.chiu.finance.domain.dues

import com.chiu.finance.core.money.Currency
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.BalanceCalculator
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * Derives card statements and loan EMIs from the ledger. No statement snapshots are stored;
 * edits recompute. Payments are [TransactionType.TRANSFER_IN] or [TransactionType.INCOME]
 * legs on the card; expenses are every [TransactionType.EXPENSE] row, regardless of
 * [com.chiu.finance.domain.account.SpendClass].
 */
object DuesCalculator {

  private const val DEFAULT_MINIMUM_PERCENT = 5

  fun cards(
    today: LocalDate,
    currency: Currency,
    accounts: List<Account>,
    transactions: List<Transaction>,
  ): List<CardDue> =
    accounts
      .filter { it.type == AccountType.CREDIT_CARD && it.currency == currency }
      .mapNotNull { cardDue(it, today, transactions) }
      .sortedBy { it.dueDate }

  fun loans(
    today: LocalDate,
    currency: Currency,
    accounts: List<Account>,
    transactions: List<Transaction>,
  ): List<LoanDue> =
    accounts
      .filter { it.type == AccountType.LOAN && it.currency == currency }
      .mapNotNull { loanDue(it, today, transactions) }
      .sortedBy { it.dueDate }

  fun upcoming(
    today: LocalDate,
    currency: Currency,
    accounts: List<Account>,
    transactions: List<Transaction>,
  ): UpcomingDues =
    UpcomingDues(
      currency = currency,
      cards = cards(today, currency, accounts, transactions).filter { it.amountDueMinorUnits > 0 },
      loans = loans(today, currency, accounts, transactions),
    )

  /**
   * Loan EMIs that should reserve room in [month]'s safe-to-spend. Past months reserve zero.
   * Card dues are deliberately excluded: their purchases are already spending.
   */
  fun loanReserve(
    month: YearMonth,
    today: LocalDate,
    currency: Currency,
    accounts: List<Account>,
    transactions: List<Transaction>,
  ): Long {
    if (month < YearMonth.from(today)) return 0L
    return accounts
      .filter { it.type == AccountType.LOAN && it.currency == currency }
      .sumOf { account ->
        val emi = account.emiAmountMinorUnits ?: return@sumOf 0L
        val day = account.emiDayOfMonth ?: return@sumOf 0L
        val remaining =
          BalanceCalculator.balance(
            account,
            transactions.filter { !it.date.isAfter(today) },
          ).owedMinorUnits
        if (remaining <= 0) 0L else if (day in 1..31) min(emi, remaining) else 0L
      }
  }

  private fun cardDue(account: Account, today: LocalDate, transactions: List<Transaction>): CardDue? {
    val statementDay = account.statementDayOfMonth ?: return null
    val dueDay = account.paymentDueDayOfMonth ?: return null
    val rows = transactions.filter { it.accountId == account.id && !it.date.isAfter(today) }
    val close = latestStatementDate(today, statementDay)
    val dueDate = dueDateAfter(close, dueDay)
    val charges =
      rows.filter {
        it.type == TransactionType.EXPENSE || it.type == TransactionType.TRANSFER_OUT
      }
    val payments =
      rows.filter {
        it.type == TransactionType.TRANSFER_IN || it.type == TransactionType.INCOME
      }
    val chargesToClose = charges.filter { !it.date.isAfter(close) }.sumOf { it.amountMinorUnits }
    val paymentsToClose = payments.filter { !it.date.isAfter(close) }.sumOf { it.amountMinorUnits }
    val statementAmount =
      max(
        0L,
        account.openingBalanceMinorUnits + chargesToClose - paymentsToClose -
          account.adjustmentMinorUnits,
      )
    val paidAfter = payments.filter { it.date.isAfter(close) }.sumOf { it.amountMinorUnits }
    val amountDue = max(0L, statementAmount - paidAfter)
    val chargesAfter = charges.filter { it.date.isAfter(close) }.sumOf { it.amountMinorUnits }
    val excessPayments = max(0L, paidAfter - statementAmount)
    val unbilled = max(0L, chargesAfter - excessPayments)
    val outstanding =
      max(
        0L,
        account.openingBalanceMinorUnits +
          charges.sumOf { it.amountMinorUnits } -
          payments.sumOf { it.amountMinorUnits } -
          account.adjustmentMinorUnits,
      )
    val percent = account.minimumDuePercent ?: DEFAULT_MINIMUM_PERCENT
    val floor = account.minimumDueFloorMinorUnits ?: 0L
    val percentDue = ceil(statementAmount * percent / 100.0).toLong()
    val minimumDue =
      if (statementAmount == 0L) 0L else min(statementAmount, max(floor, percentDue))
    val minimumPaid = statementAmount == 0L || paidAfter >= minimumDue

    return CardDue(
      accountId = account.id,
      accountName = account.name,
      currency = account.currency,
      statementDate = close,
      dueDate = dueDate,
      statementAmountMinorUnits = statementAmount,
      paidAfterStatementMinorUnits = paidAfter,
      amountDueMinorUnits = amountDue,
      minimumDueMinorUnits = minimumDue,
      unbilledMinorUnits = unbilled,
      outstandingMinorUnits = outstanding,
      minimumPaid = minimumPaid,
      paidInFull = amountDue == 0L,
      isOverdue = amountDue > 0 && !minimumPaid && dueDate.isBefore(today),
    )
  }

  private fun loanDue(account: Account, today: LocalDate, transactions: List<Transaction>): LoanDue? {
    val emi = account.emiAmountMinorUnits ?: return null
    val emiDay = account.emiDayOfMonth ?: return null
    val remaining =
      BalanceCalculator.balance(
        account,
        transactions.filter { !it.date.isAfter(today) },
      ).owedMinorUnits
    if (remaining <= 0) return null
    return LoanDue(
      accountId = account.id,
      accountName = account.name,
      currency = account.currency,
      dueDate = nextEmiDate(today, emiDay),
      amountMinorUnits = min(emi, remaining),
      remainingMinorUnits = remaining,
      originalPrincipalMinorUnits = account.originalPrincipalMinorUnits,
      tenureMonths = account.tenureMonths,
    )
  }

  private fun latestStatementDate(today: LocalDate, statementDay: Int): LocalDate {
    val candidate = clampDay(YearMonth.from(today), statementDay)
    return if (candidate.isAfter(today)) {
      clampDay(YearMonth.from(today).minusMonths(1), statementDay)
    } else {
      candidate
    }
  }

  private fun dueDateAfter(statementDate: LocalDate, dueDay: Int): LocalDate {
    val sameMonth = clampDay(YearMonth.from(statementDate), dueDay)
    return if (sameMonth.isAfter(statementDate)) {
      sameMonth
    } else {
      clampDay(YearMonth.from(statementDate).plusMonths(1), dueDay)
    }
  }

  private fun nextEmiDate(today: LocalDate, emiDay: Int): LocalDate {
    val candidate = clampDay(YearMonth.from(today), emiDay)
    return if (candidate.isBefore(today)) {
      clampDay(YearMonth.from(today).plusMonths(1), emiDay)
    } else {
      candidate
    }
  }

  private fun clampDay(month: YearMonth, day: Int): LocalDate =
    month.atDay(min(day, month.lengthOfMonth()))
}
