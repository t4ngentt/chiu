package com.chiu.finance.data.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.chiu.finance.domain.account.AccountRepository
import com.chiu.finance.domain.account.TransactionRepository
import com.chiu.finance.domain.budget.BudgetRepository
import com.chiu.finance.domain.category.CategoryRepository
import com.chiu.finance.domain.preferences.PreferencesRepository
import com.chiu.finance.domain.recurring.RecurringBillRepository
import com.chiu.finance.domain.reminders.ReminderChannel
import com.chiu.finance.domain.reminders.ReminderPlanner
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

@EntryPoint
@InstallIn(SingletonComponent::class)
interface ReminderEntryPoint {
  fun preferences(): PreferencesRepository

  fun accounts(): AccountRepository

  fun transactions(): TransactionRepository

  fun budgets(): BudgetRepository

  fun categories(): CategoryRepository

  fun recurringBills(): RecurringBillRepository
}

class ReminderWorker(
  appContext: Context,
  params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

  override suspend fun doWork(): Result {
    return try {
      val entry =
        EntryPointAccessors.fromApplication(applicationContext, ReminderEntryPoint::class.java)
      val preferences = entry.preferences().preferences.first()
      if (!preferences.notificationsEnabled) return Result.success()

      val today = LocalDate.now()
      val month = YearMonth.from(today)
      val reminders =
        ReminderPlanner.plan(
          today = today,
          accounts = entry.accounts().observeAllAccounts().first(),
          transactions = entry.transactions().observeAll().first(),
          budgets = entry.budgets().observeCategoryBudgets().first(),
          plans = entry.budgets().observePlans().first(),
          categories = entry.categories().observeAll().first(),
          preferences = preferences,
          recurringBills = entry.recurringBills().observeBills().first(),
          recurringOccurrences = entry.recurringBills().observeOccurrences().first(),
        )

      val posted = reminders.filter { ReminderNotifications.post(applicationContext, it) }
      if (posted.any { it.channel == ReminderChannel.DUES }) {
        entry.preferences().markDueReminder(today)
      }
      if (posted.any { it.channel == ReminderChannel.BUDGETS }) {
        entry.preferences().markBudgetReminder(month)
      }
      if (posted.any { it.channel == ReminderChannel.REVIEW }) {
        entry.preferences().markMonthlyReview(month)
      }
      if (posted.any { it.channel == ReminderChannel.BACKUP }) {
        entry.preferences().markBackupReminder(month)
      }
      Result.success()
    } catch (error: Exception) {
      if (error is CancellationException) throw error
      Result.retry()
    }
  }
}
