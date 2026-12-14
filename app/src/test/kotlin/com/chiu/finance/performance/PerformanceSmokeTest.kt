package com.chiu.finance.performance

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.budget.BudgetCalculator
import com.chiu.finance.domain.budget.BudgetPlan
import com.chiu.finance.domain.budget.CategoryBudget
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.domain.report.FlowCalculator
import com.chiu.finance.domain.report.NetWorthCalculator
import com.chiu.finance.domain.report.ReportCalculator
import com.chiu.finance.domain.report.ReportPeriod
import java.time.LocalDate
import java.time.YearMonth
import kotlin.system.measureTimeMillis
import org.junit.Assert.assertTrue
import org.junit.Test

class PerformanceSmokeTest {

  @Test
  fun five_thousand_transactions_render_reports_within_ten_seconds() {
    val accounts =
      (1..10).map { index ->
        Account(
          id = "bank-$index",
          name = "Bank $index",
          type = AccountType.BANK,
          currency = Currencies.INR,
          openingBalanceMinorUnits = 10_00_000,
        )
      }
    val transactions =
      (1..5_000).map { index ->
        Transaction(
          id = "tx-$index",
          accountId = accounts[index % accounts.size].id,
          categoryId = Categories.Expense[index % Categories.Expense.size].id,
          amountMinorUnits = 1_000L + index,
          type = TransactionType.EXPENSE,
          date = LocalDate.of(2026, 1, 1).plusDays((index % 365).toLong()),
        )
      }
    val period = ReportPeriod.Month(YearMonth.of(2026, 12))

    val elapsed =
      measureTimeMillis {
        val report = ReportCalculator.build(period, accounts, transactions, Categories.all)
        FlowCalculator.build(period, Currencies.INR, accounts, transactions, Categories.all)
        NetWorthCalculator.build(accounts, transactions, LocalDate.of(2026, 12, 31))
        BudgetCalculator.month(
          month = YearMonth.of(2026, 12),
          currency = Currencies.INR,
          accounts = accounts,
          transactions = transactions,
          budgets = listOf(CategoryBudget("food", "food", Currencies.INR, 1_00_000)),
          plan = BudgetPlan(Currencies.INR, 5_00_000, 0),
          categories = Categories.all,
        )
        assertTrue(report.currencies.isNotEmpty())
      }

    println("5k transaction report pass: ${elapsed}ms")
    assertTrue("Reports took ${elapsed}ms", elapsed < 10_000)
  }
}
