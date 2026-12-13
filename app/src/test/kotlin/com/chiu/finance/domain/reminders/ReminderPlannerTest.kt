package com.chiu.finance.domain.reminders

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.budget.BudgetPlan
import com.chiu.finance.domain.budget.CategoryBudget
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.domain.preferences.UserPreferences
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderPlannerTest {

  private val today = LocalDate.of(2026, 12, 18)
  private val enabled = UserPreferences(notificationsEnabled = true)

  @Test
  fun disabled_reminders_plan_nothing() {
    val reminders =
      ReminderPlanner.plan(
        today = today,
        accounts = listOf(card()),
        transactions = listOf(cardExpense()),
        budgets = emptyList(),
        plans = emptyList(),
        categories = Categories.all,
        preferences = UserPreferences(notificationsEnabled = false),
      )

    assertTrue(reminders.isEmpty())
  }

  @Test
  fun a_card_due_within_three_days_produces_one_due_reminder() {
    val reminders =
      ReminderPlanner.plan(
        today = today,
        accounts = listOf(card()),
        transactions = listOf(cardExpense()),
        budgets = emptyList(),
        plans = emptyList(),
        categories = Categories.all,
        preferences = enabled,
      )

    assertEquals(listOf(ReminderChannel.DUES), reminders.map { it.channel })
  }

  @Test
  fun an_overdue_card_produces_a_due_reminder() {
    val reminders =
      ReminderPlanner.plan(
        today = today,
        accounts = listOf(card()),
        transactions = listOf(cardExpense().copy(date = LocalDate.of(2026, 11, 2))),
        budgets = emptyList(),
        plans = emptyList(),
        categories = Categories.all,
        preferences = enabled,
      )

    assertTrue(reminders.any { it.channel == ReminderChannel.DUES })
  }

  @Test
  fun a_paid_card_does_not_produce_a_due_reminder() {
    val reminders =
      ReminderPlanner.plan(
        today = today,
        accounts = listOf(card()),
        transactions =
          listOf(
            cardExpense(),
            Transaction(
              id = "payment",
              accountId = "card",
              categoryId = null,
              amountMinorUnits = 10_000,
              type = TransactionType.TRANSFER_IN,
              date = LocalDate.of(2026, 12, 6),
              transferGroupId = "payment-group",
            ),
          ),
        budgets = emptyList(),
        plans = emptyList(),
        categories = Categories.all,
        preferences = enabled,
      )

    assertTrue(reminders.none { it.channel == ReminderChannel.DUES })
  }

  @Test
  fun a_budget_at_eighty_percent_produces_one_budget_reminder() {
    val reminders =
      ReminderPlanner.plan(
        today = today,
        accounts = listOf(bank()),
        transactions = listOf(foodExpense()),
        budgets = listOf(CategoryBudget("food-budget", "food", Currencies.INR, 10_000)),
        plans = listOf(BudgetPlan(Currencies.INR, 20_000, 0)),
        categories = Categories.all,
        preferences = enabled,
      )

    assertTrue(reminders.any { it.channel == ReminderChannel.BUDGETS })
  }

  @Test
  fun the_first_week_produces_review_and_backup_reminders() {
    val reminders =
      ReminderPlanner.plan(
        today = LocalDate.of(2026, 12, 3),
        accounts = listOf(bank()),
        transactions = listOf(foodExpense()),
        budgets = emptyList(),
        plans = emptyList(),
        categories = Categories.all,
        preferences = enabled,
      )

    assertTrue(reminders.any { it.channel == ReminderChannel.REVIEW })
    assertTrue(reminders.any { it.channel == ReminderChannel.BACKUP })
  }

  @Test
  fun a_recurring_bill_due_within_its_lead_time_produces_a_due_reminder() {
    val bill =
      com.chiu.finance.domain.recurring.RecurringBill(
        id = "rent",
        name = "Rent",
        accountId = "bank",
        amountMinorUnits = 1_00_000,
        type = TransactionType.EXPENSE,
        cadence = com.chiu.finance.domain.recurring.RecurringCadence.MONTHLY,
        dayOfMonth = 20,
        startDate = LocalDate.of(2026, 12, 1),
        leadDays = 3,
      )
    val occurrence =
      com.chiu.finance.domain.recurring.RecurringOccurrence(
        id = "rent-20",
        billId = "rent",
        dueDate = LocalDate.of(2026, 12, 20),
        amountMinorUnits = 1_00_000,
      )

    val reminders =
      ReminderPlanner.plan(
        today = today,
        accounts = listOf(bank()),
        transactions = emptyList(),
        budgets = emptyList(),
        plans = emptyList(),
        categories = Categories.all,
        preferences = enabled,
        recurringBills = listOf(bill),
        recurringOccurrences = listOf(occurrence),
      )

    assertTrue(reminders.any { it.channel == ReminderChannel.DUES })
  }

  @Test
  fun dedupe_fields_suppress_the_same_reminder_twice() {
    val preferences =
      enabled.copy(
        lastDueReminderEpochDay = today.toEpochDay(),
        lastBudgetReminderMonth = "2026-12",
        lastMonthlyReviewMonth = "2026-12",
        lastBackupReminderMonth = "2026-12",
      )
    val reminders =
      ReminderPlanner.plan(
        today = LocalDate.of(2026, 12, 3),
        accounts = listOf(card()),
        transactions = listOf(cardExpense(), foodExpense()),
        budgets = listOf(CategoryBudget("food-budget", "food", Currencies.INR, 10_000)),
        plans = listOf(BudgetPlan(Currencies.INR, 20_000, 0)),
        categories = Categories.all,
        preferences = preferences,
      )

    assertTrue(reminders.isEmpty())
  }

  @Test
  fun no_accounts_plan_nothing() {
    val reminders =
      ReminderPlanner.plan(
        today = today,
        accounts = emptyList(),
        transactions = emptyList(),
        budgets = emptyList(),
        plans = emptyList(),
        categories = emptyList(),
        preferences = enabled,
      )

    assertTrue(reminders.isEmpty())
  }

  private fun bank() =
    Account(
      id = "bank",
      name = "Bank",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 1_00_000,
    )

  private fun card() =
    Account(
      id = "card",
      name = "Card",
      type = AccountType.CREDIT_CARD,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 0,
      statementDayOfMonth = 5,
      paymentDueDayOfMonth = 20,
      minimumDuePercent = 5,
    )

  private fun cardExpense() =
    Transaction(
      id = "card-expense",
      accountId = "card",
      categoryId = "food",
      amountMinorUnits = 10_000,
      type = TransactionType.EXPENSE,
      date = LocalDate.of(2026, 12, 2),
    )

  private fun foodExpense() =
    Transaction(
      id = "food",
      accountId = "bank",
      categoryId = "food",
      amountMinorUnits = 9_000,
      type = TransactionType.EXPENSE,
      date = LocalDate.of(2026, 12, 2),
    )
}
