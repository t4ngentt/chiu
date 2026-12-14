package com.chiu.finance.data.export

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.budget.BudgetPlan
import com.chiu.finance.domain.budget.CategoryBudget
import com.chiu.finance.domain.budget.GoalContribution
import com.chiu.finance.domain.budget.SavingsGoal
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.recurring.RecurringBill
import com.chiu.finance.domain.recurring.RecurringOccurrence
import com.chiu.finance.domain.tag.Tag
import java.io.OutputStream
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class ChiuExport(val files: Map<String, String>)

/**
 * Builds a portable snapshot of the local ledger without touching Android. The caller owns
 * the destination stream so this stays testable on the JVM.
 */
object ChiuCsvExporter {

  const val SCHEMA_VERSION = 13

  fun build(
    accounts: List<Account>,
    transactions: List<Transaction>,
    categories: List<Category>,
    tags: List<Tag>,
    budgets: List<CategoryBudget>,
    plans: List<BudgetPlan>,
    goals: List<SavingsGoal>,
    contributions: List<GoalContribution>,
    exportedAt: Instant = Instant.now(),
    recurringBills: List<RecurringBill> = emptyList(),
    recurringOccurrences: List<RecurringOccurrence> = emptyList(),
  ): ChiuExport {
    val accountsById = accounts.associateBy { it.id }
    val categoriesById = categories.associateBy { it.id }
    val tagsById = tags.associateBy { it.id }

    return ChiuExport(
      files =
        mapOf(
          "transactions.csv" to transactionsCsv(accountsById, categoriesById, tagsById, transactions),
          "accounts.csv" to accountsCsv(accounts),
          "categories.csv" to categoriesCsv(categories),
          "tags.csv" to tagsCsv(tags),
          "category_budgets.csv" to categoryBudgetsCsv(categoriesById, budgets),
          "budget_plans.csv" to budgetPlansCsv(plans),
          "savings_goals.csv" to goalsCsv(goals),
          "goal_contributions.csv" to contributionsCsv(contributions),
          "recurring_bills.csv" to recurringBillsCsv(accountsById, recurringBills),
          "recurring_occurrences.csv" to recurringOccurrencesCsv(recurringOccurrences),
          "manifest.txt" to manifest(exportedAt),
        )
    )
  }

  fun zip(export: ChiuExport, output: OutputStream) {
    ZipOutputStream(output).use { zip ->
      export.files.toSortedMap().forEach { (name, content) ->
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
      }
    }
  }

  /**
   * Streams the same archive without retaining every CSV string at once. Used by the
   * Android exporter; the JVM-friendly [build]/[zip] pair stays for tests and previews.
   */
  fun writeZip(
    output: OutputStream,
    accounts: List<Account>,
    transactions: List<Transaction>,
    categories: List<Category>,
    tags: List<Tag>,
    budgets: List<CategoryBudget>,
    plans: List<BudgetPlan>,
    goals: List<SavingsGoal>,
    contributions: List<GoalContribution>,
    exportedAt: Instant,
    recurringBills: List<RecurringBill> = emptyList(),
    recurringOccurrences: List<RecurringOccurrence> = emptyList(),
  ) {
    val accountsById = accounts.associateBy { it.id }
    val categoriesById = categories.associateBy { it.id }
    val tagsById = tags.associateBy { it.id }
    ZipOutputStream(output).use { zip ->
      fun entry(name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
      }
      entry("accounts.csv", accountsCsv(accounts))
      entry(
        "transactions.csv",
        transactionsCsv(accountsById, categoriesById, tagsById, transactions),
      )
      entry("categories.csv", categoriesCsv(categories))
      entry("tags.csv", tagsCsv(tags))
      entry("category_budgets.csv", categoryBudgetsCsv(categoriesById, budgets))
      entry("budget_plans.csv", budgetPlansCsv(plans))
      entry("savings_goals.csv", goalsCsv(goals))
      entry("goal_contributions.csv", contributionsCsv(contributions))
      entry("recurring_bills.csv", recurringBillsCsv(accountsById, recurringBills))
      entry(
        "recurring_occurrences.csv",
        recurringOccurrencesCsv(recurringOccurrences),
      )
      entry("manifest.txt", manifest(exportedAt))
    }
  }

  private fun transactionsCsv(
    accountsById: Map<String, Account>,
    categoriesById: Map<String, Category>,
    tagsById: Map<String, Tag>,
    transactions: List<Transaction>,
  ): String =
    buildString {
      append(
        CsvWriter.row(
          "id",
          "date",
          "account_id",
          "account_name",
          "type",
          "amount",
          "currency",
          "category_id",
          "category_name",
          "tags",
          "merchant",
          "note",
          "transfer_group_id",
          "spend_class",
        )
      )
      transactions.sortedWith(compareBy<Transaction> { it.date }.thenBy { it.id }).forEach { tx ->
        val account = accountsById[tx.accountId]
        append(
          CsvWriter.row(
            tx.id,
            tx.date.toString(),
            tx.accountId,
            account?.name,
            tx.type.name,
            amount(tx.amountMinorUnits, account?.currency ?: Currencies.INR),
            account?.currency?.code,
            tx.categoryId,
            tx.categoryId?.let(categoriesById::get)?.name,
            tx.tagIds.mapNotNull { tagsById[it]?.name }.sorted().joinToString(";"),
            tx.merchant,
            tx.note,
            tx.transferGroupId,
            tx.spendClass.name,
          )
        )
      }
    }

  private fun accountsCsv(accounts: List<Account>): String =
    buildString {
      append(
        CsvWriter.row(
          "id",
          "name",
          "type",
          "currency",
          "opening_balance",
          "credit_limit",
          "archived",
          "adjustment",
          "statement_day",
          "payment_due_day",
          "minimum_due_percent",
          "minimum_due_floor",
          "original_principal",
          "emi_amount",
          "tenure_months",
          "emi_day",
        )
      )
      accounts.sortedBy { it.id }.forEach { account ->
        append(
          CsvWriter.row(
            account.id,
            account.name,
            account.type.name,
            account.currency.code,
            amount(account.openingBalanceMinorUnits, account.currency),
            account.creditLimitMinorUnits?.let { amount(it, account.currency) },
            account.archived.toString(),
            amount(account.adjustmentMinorUnits, account.currency),
            account.statementDayOfMonth?.toString(),
            account.paymentDueDayOfMonth?.toString(),
            account.minimumDuePercent?.toString(),
            account.minimumDueFloorMinorUnits?.let { amount(it, account.currency) },
            account.originalPrincipalMinorUnits?.let { amount(it, account.currency) },
            account.emiAmountMinorUnits?.let { amount(it, account.currency) },
            account.tenureMonths?.toString(),
            account.emiDayOfMonth?.toString(),
          )
        )
      }
    }

  private fun categoriesCsv(categories: List<Category>): String =
    buildString {
      append(
        CsvWriter.row(
          "id",
          "name",
          "kind",
          "parent_id",
          "icon",
          "color",
          "sort_order",
          "archived",
        )
      )
      categories.sortedBy { it.id }.forEach { category ->
        append(
          CsvWriter.row(
            category.id,
            category.name,
            category.kind.name,
            category.parentId,
            category.icon,
            category.color,
            category.sortOrder.toString(),
            category.archived.toString(),
          )
        )
      }
    }

  private fun tagsCsv(tags: List<Tag>): String =
    buildString {
      append(CsvWriter.row("id", "name", "icon", "color", "archived"))
      tags.sortedBy { it.id }.forEach { tag ->
        append(
          CsvWriter.row(
            tag.id,
            tag.name,
            tag.icon,
            tag.color,
            tag.archived.toString(),
          )
        )
      }
    }

  private fun categoryBudgetsCsv(
    categoriesById: Map<String, Category>,
    budgets: List<CategoryBudget>,
  ): String =
    buildString {
      append(CsvWriter.row("id", "category_id", "category_name", "currency", "monthly_limit"))
      budgets.sortedBy { it.id }.forEach { budget ->
        append(
          CsvWriter.row(
            budget.id,
            budget.categoryId,
            categoriesById[budget.categoryId]?.name,
            budget.currency.code,
            amount(budget.monthlyLimitMinorUnits, budget.currency),
          )
        )
      }
    }

  private fun budgetPlansCsv(plans: List<BudgetPlan>): String =
    buildString {
      append(CsvWriter.row("currency", "monthly_cap", "committed_recurring"))
      plans.sortedBy { it.currency.code }.forEach { plan ->
        append(
          CsvWriter.row(
            plan.currency.code,
            amount(plan.monthlyCapMinorUnits, plan.currency),
            amount(plan.committedRecurringMinorUnits, plan.currency),
          )
        )
      }
    }

  private fun goalsCsv(goals: List<SavingsGoal>): String =
    buildString {
      append(
        CsvWriter.row("id", "name", "currency", "target", "target_date", "archived", "sort_order")
      )
      goals.sortedBy { it.id }.forEach { goal ->
        append(
          CsvWriter.row(
            goal.id,
            goal.name,
            goal.currency.code,
            amount(goal.targetMinorUnits, goal.currency),
            goal.targetDate?.toString(),
            goal.archived.toString(),
            goal.sortOrder.toString(),
          )
        )
      }
    }

  private fun contributionsCsv(contributions: List<GoalContribution>): String =
    buildString {
      append(CsvWriter.row("id", "goal_id", "amount", "date", "note"))
      contributions.sortedBy { it.id }.forEach { contribution ->
        append(
          CsvWriter.row(
            contribution.id,
            contribution.goalId,
            BigDecimal.valueOf(contribution.amountMinorUnits).movePointLeft(2).toPlainString(),
            contribution.date.toString(),
            contribution.note,
          )
        )
      }
    }

  private fun recurringBillsCsv(
    accountsById: Map<String, Account>,
    bills: List<RecurringBill>,
  ): String =
    buildString {
      append(
        CsvWriter.row(
          "id",
          "name",
          "account_id",
          "account_name",
          "category_id",
          "amount",
          "currency",
          "type",
          "cadence",
          "day_of_month",
          "day_of_week",
          "month_of_year",
          "start_date",
          "end_date",
          "lead_days",
          "active",
          "note",
        )
      )
      bills.sortedBy { it.id }.forEach { bill ->
        val account = accountsById[bill.accountId]
        append(
          CsvWriter.row(
            bill.id,
            bill.name,
            bill.accountId,
            account?.name,
            bill.categoryId,
            account?.let { amount(bill.amountMinorUnits, it.currency) },
            account?.currency?.code,
            bill.type.name,
            bill.cadence.name,
            bill.dayOfMonth?.toString(),
            bill.dayOfWeek?.name,
            bill.monthOfYear?.toString(),
            bill.startDate.toString(),
            bill.endDate?.toString(),
            bill.leadDays.toString(),
            bill.active.toString(),
            bill.note,
          )
        )
      }
    }

  private fun recurringOccurrencesCsv(occurrences: List<RecurringOccurrence>): String =
    buildString {
      append(
        CsvWriter.row(
          "id",
          "bill_id",
          "due_date",
          "amount",
          "status",
          "paid_transaction_id",
          "snoozed_until",
        )
      )
      occurrences.sortedWith(compareBy<RecurringOccurrence> { it.dueDate }.thenBy { it.id }).forEach {
        occurrence ->
        append(
          CsvWriter.row(
            occurrence.id,
            occurrence.billId,
            occurrence.dueDate.toString(),
            BigDecimal.valueOf(occurrence.amountMinorUnits).movePointLeft(2).toPlainString(),
            occurrence.status.name,
            occurrence.paidTransactionId,
            occurrence.snoozedUntil?.toString(),
          )
        )
      }
    }

  private fun manifest(exportedAt: Instant): String =
    buildString {
      appendLine("app=Chiu")
      appendLine("schema=$SCHEMA_VERSION")
      appendLine("exported_at=${exportedAt}")
      appendLine("format=zip of UTF-8 CSV files")
      appendLine("amounts=decimal in the row currency")
    }

  private fun amount(minorUnits: Long, currency: Currency): String =
    BigDecimal.valueOf(minorUnits).movePointLeft(currency.minorUnits).toPlainString()
}
