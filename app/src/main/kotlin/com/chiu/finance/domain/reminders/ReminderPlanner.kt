package com.chiu.finance.domain.reminders

import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.budget.BudgetCalculator
import com.chiu.finance.domain.budget.BudgetPlan
import com.chiu.finance.domain.budget.CategoryBudget
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.dues.DuesCalculator
import com.chiu.finance.domain.preferences.UserPreferences
import com.chiu.finance.domain.recurring.RecurringBill
import com.chiu.finance.domain.recurring.RecurringOccurrence
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

/**
 * Decides which local reminders are worth posting today. The worker only posts; all the
 * policy and deduplication live here so it can be tested without Android.
 */
object ReminderPlanner {

  private const val DUE_SOON_DAYS = 3L
  private const val REVIEW_WINDOW_DAYS = 7
  private const val BACKUP_AGE_DAYS = 30L

  fun plan(
    today: LocalDate,
    accounts: List<Account>,
    transactions: List<Transaction>,
    budgets: List<CategoryBudget>,
    plans: List<BudgetPlan>,
    categories: List<Category>,
    preferences: UserPreferences,
    recurringBills: List<RecurringBill> = emptyList(),
    recurringOccurrences: List<RecurringOccurrence> = emptyList(),
  ): List<Reminder> {
    if (!preferences.notificationsEnabled) return emptyList()

    val active = accounts.filterNot { it.archived }
    if (active.isEmpty()) return emptyList()

    val currencies = active.map { it.currency }.distinct().sortedBy { it.code }
    val month = YearMonth.from(today)
    val reminders = mutableListOf<Reminder>()

    if (preferences.lastDueReminderEpochDay != today.toEpochDay()) {
      val due = currencies.any { currency -> hasDueSoon(today, currency, active, transactions) }
      val billsById = recurringBills.associateBy { it.id }
      val recurringDue =
        recurringOccurrences.any { occurrence ->
          val bill = billsById[occurrence.billId] ?: return@any false
          bill.active &&
            occurrence.isOpen &&
            !occurrence.effectiveDueDate.isAfter(today.plusDays(bill.leadDays.toLong()))
        }
      if (due || recurringDue) {
        reminders +=
          Reminder(
            id = "dues-${today}",
            channel = ReminderChannel.DUES,
            title = "A payment is due soon",
            body = "Open Chiu to see the card, loan, or bill due date.",
          )
      }
    }

    if (preferences.lastBudgetReminderMonth != month.toString()) {
      val atRisk =
        currencies.any { currency ->
          val plan = plans.firstOrNull { it.currency == currency } ?: BudgetPlan.empty(currency)
          val currencyBudgets = budgets.filter { it.currency == currency }
          if (plan.monthlyCapMinorUnits == 0L && currencyBudgets.isEmpty()) {
            false
          } else {
            BudgetCalculator.month(
                month = month,
                currency = currency,
                accounts = active,
                transactions = transactions,
                budgets = currencyBudgets,
                plan = plan,
                categories = categories,
              )
              .alerts
              .isNotEmpty()
          }
        }
      if (atRisk) {
        reminders +=
          Reminder(
            id = "budget-${month}",
            channel = ReminderChannel.BUDGETS,
            title = "A budget needs attention",
            body = "Open Chiu to see which category is close to its limit.",
          )
      }
    }

    if (today.dayOfMonth <= REVIEW_WINDOW_DAYS &&
      preferences.lastMonthlyReviewMonth != month.toString()
    ) {
      reminders +=
        Reminder(
          id = "review-${month}",
          channel = ReminderChannel.REVIEW,
          title = "Your monthly review is ready",
          body = "A few minutes with Chiu can close out the month.",
        )
    }

    val backupAgeDays =
      preferences.lastBackupAtEpochMillis?.let { last ->
        ChronoUnit.DAYS.between(
          Instant.ofEpochMilli(last).atZone(ZoneOffset.UTC).toLocalDate(),
          today,
        )
      }
    if (today.dayOfMonth <= REVIEW_WINDOW_DAYS &&
      transactions.isNotEmpty() &&
      preferences.lastBackupReminderMonth != month.toString() &&
      (backupAgeDays == null || backupAgeDays >= BACKUP_AGE_DAYS)
    ) {
      reminders +=
        Reminder(
          id = "backup-${month}",
          channel = ReminderChannel.BACKUP,
          title = "Back up your ledger",
          body = "Export a CSV so your data survives a lost phone.",
        )
    }

    return reminders
  }

  private fun hasDueSoon(
    today: LocalDate,
    currency: com.chiu.finance.core.money.Currency,
    accounts: List<Account>,
    transactions: List<Transaction>,
  ): Boolean {
    val dues = DuesCalculator.upcoming(today, currency, accounts, transactions)
    val horizon = today.plusDays(DUE_SOON_DAYS)
    return dues.cards.any {
      !it.paidInFull && it.amountDueMinorUnits > 0 && !it.dueDate.isAfter(horizon)
    } ||
      dues.loans.any { !it.dueDate.isAfter(horizon) }
  }
}
