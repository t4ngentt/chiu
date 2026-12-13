package com.chiu.finance.data.export

import android.content.Context
import android.net.Uri
import com.chiu.finance.domain.account.AccountRepository
import com.chiu.finance.domain.account.TransactionRepository
import com.chiu.finance.domain.budget.BudgetRepository
import com.chiu.finance.domain.budget.GoalRepository
import com.chiu.finance.domain.category.CategoryRepository
import com.chiu.finance.domain.export.DataExporter
import com.chiu.finance.domain.recurring.RecurringBillRepository
import com.chiu.finance.domain.tag.TagRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

@Singleton
class AndroidCsvDataExporter
@Inject
constructor(
  @ApplicationContext private val context: Context,
  private val accountRepository: AccountRepository,
  private val transactionRepository: TransactionRepository,
  private val categoryRepository: CategoryRepository,
  private val tagRepository: TagRepository,
  private val budgetRepository: BudgetRepository,
  private val goalRepository: GoalRepository,
  private val recurringBillRepository: RecurringBillRepository,
  private val preferencesRepository: com.chiu.finance.domain.preferences.PreferencesRepository,
  private val clock: Clock,
) : DataExporter {

  override suspend fun exportCsv(uri: String) {
    withContext(Dispatchers.IO) {
      val accounts = accountRepository.observeAllAccounts().first()
      val transactions = transactionRepository.observeAll().first()
      val categories = categoryRepository.observeAll().first()
      val tags = tagRepository.observeAll().first()
      val budgets = budgetRepository.observeCategoryBudgets().first()
      val plans = budgetRepository.observePlans().first()
      val goals = goalRepository.observeGoals().first()
      val contributions = goalRepository.observeContributions().first()
      val recurringBills = recurringBillRepository.observeBills().first()
      val recurringOccurrences = recurringBillRepository.observeOccurrences().first()

      val export =
        ChiuCsvExporter.build(
          accounts = accounts,
          transactions = transactions,
          categories = categories,
          tags = tags,
          budgets = budgets,
          plans = plans,
          goals = goals,
          contributions = contributions,
          exportedAt = clock.instant(),
          recurringBills = recurringBills,
          recurringOccurrences = recurringOccurrences,
        )

      val output =
        context.contentResolver.openOutputStream(Uri.parse(uri))
          ?: error("Could not open the selected export file")
      output.use { ChiuCsvExporter.zip(export, it) }
      preferencesRepository.markBackupExported(clock.instant())
    }
  }
}
