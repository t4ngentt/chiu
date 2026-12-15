package com.chiu.finance.domain.report

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Categories
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FlowCalculatorTest {

  private val december = ReportPeriod.Month(YearMonth.of(2026, 12))
  private val bank =
    Account(
      id = "bank",
      name = "Bank",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 0,
    )

  @Test
  fun sankey_nodes_sum_to_the_month_total_on_both_sides() {
    val report = build()

    assertEquals(report.totalMinorUnits, report.incomeNodes.sumOf { it.amountMinorUnits })
    assertEquals(report.totalMinorUnits, report.expenseNodes.sumOf { it.amountMinorUnits })
    assertEquals(report.totalMinorUnits, report.links.sumOf { it.amountMinorUnits })
  }

  @Test
  fun sankey_handles_uncategorized_spending() {
    val report =
      build(
        listOf(
          tx("income", 1_00_000, TransactionType.INCOME, "salary"),
          tx("mystery", 10_000, TransactionType.EXPENSE, "a-category-that-does-not-exist"),
        )
      )

    assertTrue(report.expenseNodes.any { it.label == "Uncategorized" })
  }

  @Test
  fun uncategorized_expenses_share_one_stable_node() {
    val report =
      build(
        listOf(
          tx("uncat-1", 10_000, TransactionType.EXPENSE, null),
          tx("uncat-2", 5_000, TransactionType.EXPENSE, null),
        )
      )

    val uncategorized = report.expenseNodes.single { it.label == "Uncategorized" }
    assertEquals("expense-__uncategorized__", uncategorized.id)
    assertEquals(15_000L, uncategorized.amountMinorUnits)
  }

  @Test
  fun sankey_has_an_accessible_data_table() {
    val report = build()

    assertTrue(report.rows.isNotEmpty())
    assertEquals(report.totalMinorUnits, report.rows.sumOf { it.amountMinorUnits })
    assertTrue(report.summary.contains("Dec 2026"))
  }

  @Test
  fun a_surplus_becomes_a_saved_sink_and_a_deficit_a_source() {
    val surplus =
      build(
        listOf(
          tx("income", 1_00_000, TransactionType.INCOME, "salary"),
          tx("food", 40_000, TransactionType.EXPENSE, "food"),
        )
      )
    assertTrue(surplus.expenseNodes.any { it.label == "Saved" })

    val deficit =
      build(
        listOf(
          tx("income", 40_000, TransactionType.INCOME, "salary"),
          tx("food", 1_00_000, TransactionType.EXPENSE, "food"),
        )
      )
    assertTrue(deficit.incomeNodes.any { it.label == "Deficit" })
  }

  @Test
  fun more_than_eight_expense_categories_collapse_into_other() {
    val transactions =
      listOf(tx("income", 1_00_000, TransactionType.INCOME, "salary")) +
        (0 until 12).map { index ->
          tx("cat-$index", 1_000L + index, TransactionType.EXPENSE, "other")
        }

    val report = build(transactions)
    val categories = report.expenseNodes.filter { it.id != "saved" }

    assertTrue(categories.size <= 8)
    assertTrue(categories.any { it.label == "Other" })
    assertEquals(report.totalOutMinorUnits, categories.sumOf { it.amountMinorUnits })
  }

  @Test
  fun more_than_six_expense_categories_collapse_into_other() {
    val transactions =
      listOf(tx("income", 1_00_000, TransactionType.INCOME, "salary")) +
        (0 until 9).map { index ->
          tx("cat-$index", 1_000L + index, TransactionType.EXPENSE, "cat-$index")
        }

    val report = build(transactions)
    val categories = report.expenseNodes.filter { it.id != "saved" }

    assertTrue(categories.size <= 6)
    assertTrue(categories.any { it.label == "Other" })
    assertEquals(report.totalOutMinorUnits, categories.sumOf { it.amountMinorUnits })
  }

  @Test
  fun p2p_is_an_outflow_in_the_flow_but_not_spending() {
    val report =
      build(
        listOf(
          tx("income", 1_00_000, TransactionType.INCOME, "salary"),
          tx("p2p", 30_000, TransactionType.EXPENSE, "other", SpendClass.P2P),
        )
      )

    assertEquals(30_000L, report.totalOutMinorUnits)
  }

  private fun build(
    transactions: List<Transaction> =
      listOf(
        tx("income", 1_00_000, TransactionType.INCOME, "salary"),
        tx("food", 30_000, TransactionType.EXPENSE, "food"),
        tx("rent", 20_000, TransactionType.EXPENSE, "rent"),
      )
  ) = FlowCalculator.build(december, Currencies.INR, listOf(bank), transactions, Categories.all)

  private fun tx(
    id: String,
    amount: Long,
    type: TransactionType,
    categoryId: String?,
    spendClass: SpendClass = SpendClass.SPEND,
  ) =
    Transaction(
      id = id,
      accountId = "bank",
      categoryId = categoryId,
      amountMinorUnits = amount,
      type = type,
      date = LocalDate.of(2026, 12, 5),
      spendClass = spendClass,
    )
}
