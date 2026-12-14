package com.chiu.finance.data.export

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.budget.BudgetPlan
import com.chiu.finance.domain.budget.CategoryBudget
import com.chiu.finance.domain.budget.GoalContribution
import com.chiu.finance.domain.budget.SavingsGoal
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.domain.tag.Tag
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.time.Instant
import java.time.LocalDate
import java.util.zip.ZipInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChiuCsvExporterTest {

  private val account =
    Account(
      id = "bank",
      name = "HDFC, Savings",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 1_00_000,
    )
  private val card =
    Account(
      id = "card",
      name = "Card",
      type = AccountType.CREDIT_CARD,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 0,
      creditLimitMinorUnits = 5_00_000,
    )
  private val food = Category("food", "Food", CategoryKind.EXPENSE)
  private val work = Tag("work", "Work")
  private val travel = Tag("travel", "Travel")
  private val transaction =
    Transaction(
      id = "tx-1",
      accountId = "bank",
      categoryId = "food",
      amountMinorUnits = 1_23_456,
      type = TransactionType.EXPENSE,
      date = LocalDate.of(2026, 12, 8),
      note = "Lunch, team",
      merchant = "Cafe \"Blue\"",
      tagIds = listOf("travel", "work"),
      spendClass = SpendClass.P2P,
    )

  @Test
  fun streaming_zip_matches_the_built_export() {
    val expected = build().files
    val bytes =
      ByteArrayOutputStream()
        .also { output ->
          ChiuCsvExporter.writeZip(
            output = output,
            accounts = listOf(account, card),
            transactions = listOf(transaction),
            categories = listOf(food),
            tags = listOf(work, travel),
            budgets = listOf(CategoryBudget("b-1", "food", Currencies.INR, 50_000)),
            plans = listOf(BudgetPlan(Currencies.INR, 2_00_000, 25_000)),
            goals = listOf(SavingsGoal("g-1", "Emergency", Currencies.INR, 5_00_000)),
            contributions =
              listOf(GoalContribution("c-1", "g-1", 10_000, LocalDate.of(2026, 12, 1))),
            exportedAt = Instant.parse("2026-12-13T10:00:00Z"),
          )
        }
        .toByteArray()

    val entries = mutableMapOf<String, String>()
    ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
      while (true) {
        val entry = zip.nextEntry ?: break
        entries[entry.name] = zip.readBytes().toString(Charsets.UTF_8)
        zip.closeEntry()
      }
    }

    assertEquals(expected, entries)
  }

  @Test
  fun csv_escapes_commas_quotes_and_newlines() {
    assertEquals("\"a,b\"", CsvWriter.escape("a,b"))
    assertEquals("\"a\"\"b\"", CsvWriter.escape("a\"b"))
    assertEquals("\"a\nb\"", CsvWriter.escape("a\nb"))
    assertEquals("plain", CsvWriter.escape("plain"))
  }

  @Test
  fun csv_neutralizes_spreadsheet_formulas_without_breaking_negative_numbers() {
    assertEquals("'=1+1", CsvWriter.escape("=1+1"))
    assertEquals("'+1", CsvWriter.escape("+1"))
    assertEquals("'@cmd", CsvWriter.escape("@cmd"))
    assertEquals("-123.45", CsvWriter.escape("-123.45"))
  }

  @Test
  fun transaction_row_is_machine_readable_and_keeps_the_decimal_amount() {
    val export = build(transactions = listOf(transaction))
    val csv = export.files.getValue("transactions.csv")

    assertTrue(csv.startsWith("id,date,account_id,account_name,type,amount,currency"))
    assertTrue(csv.contains("\"HDFC, Savings\""))
    assertTrue(csv.contains("1234.56"))
    assertTrue(csv.contains("2026-12-08"))
    assertTrue(csv.contains("Food"))
    assertTrue(csv.contains("Travel;Work"))
  }

  @Test
  fun zip_contains_every_file_and_a_manifest() {
    val export = build()
    val bytes = ByteArrayOutputStream().also { ChiuCsvExporter.zip(export, it) }.toByteArray()

    val entries = mutableMapOf<String, String>()
    ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
      while (true) {
        val entry = zip.nextEntry ?: break
        entries[entry.name] = zip.readBytes().toString(Charsets.UTF_8)
        zip.closeEntry()
      }
    }

    assertEquals(
      setOf(
        "transactions.csv",
        "accounts.csv",
        "categories.csv",
        "tags.csv",
        "category_budgets.csv",
        "budget_plans.csv",
        "savings_goals.csv",
        "goal_contributions.csv",
        "recurring_bills.csv",
        "recurring_occurrences.csv",
        "manifest.txt",
      ),
      entries.keys,
    )
    assertTrue(entries.getValue("manifest.txt").contains("schema=13"))
    assertTrue(entries.getValue("accounts.csv").contains("HDFC, Savings"))
  }

  @Test
  fun an_empty_export_still_writes_headers() {
    val export =
      ChiuCsvExporter.build(
        accounts = emptyList(),
        transactions = emptyList(),
        categories = emptyList(),
        tags = emptyList(),
        budgets = emptyList(),
        plans = emptyList(),
        goals = emptyList(),
        contributions = emptyList(),
        exportedAt = Instant.parse("2026-12-13T10:00:00Z"),
      )

    assertTrue(export.files.getValue("transactions.csv").startsWith("id,date,account_id"))
    assertTrue(export.files.getValue("accounts.csv").startsWith("id,name,type"))
    assertTrue(export.files.getValue("manifest.txt").contains("2026-12-13T10:00:00Z"))
  }

  private fun build(transactions: List<Transaction> = listOf(transaction)): ChiuExport =
    ChiuCsvExporter.build(
      accounts = listOf(account, card),
      transactions = transactions,
      categories = listOf(food),
      tags = listOf(work, travel),
      budgets = listOf(CategoryBudget("b-1", "food", Currencies.INR, 50_000)),
      plans = listOf(BudgetPlan(Currencies.INR, 2_00_000, 25_000)),
      goals = listOf(SavingsGoal("g-1", "Emergency", Currencies.INR, 5_00_000)),
      contributions = listOf(GoalContribution("c-1", "g-1", 10_000, LocalDate.of(2026, 12, 1))),
      exportedAt = Instant.parse("2026-12-13T10:00:00Z"),
    )
}
