package com.chiu.finance.di

import com.chiu.finance.data.account.RoomAccountRepository
import com.chiu.finance.data.attachment.AndroidAttachmentSourceReader
import com.chiu.finance.data.attachment.AttachmentSourceReader
import com.chiu.finance.data.attachment.RoomTransactionAttachmentRepository
import com.chiu.finance.data.budget.RoomBudgetRepository
import com.chiu.finance.data.budget.RoomGoalRepository
import com.chiu.finance.data.category.RoomCategoryRepository
import com.chiu.finance.data.export.AndroidCsvDataExporter
import com.chiu.finance.data.preferences.DataStorePreferencesRepository
import com.chiu.finance.data.recurring.RoomRecurringBillRepository
import com.chiu.finance.data.reminders.AndroidReminderScheduler
import com.chiu.finance.data.preferences.LocalDataResetter
import com.chiu.finance.data.saved.RoomSavedTransactionRepository
import com.chiu.finance.data.tag.RoomTagRepository
import com.chiu.finance.data.transaction.RoomTransactionRepository
import com.chiu.finance.domain.account.AccountRepository
import com.chiu.finance.domain.account.TransactionRepository
import com.chiu.finance.domain.attachment.AttachmentRepository
import com.chiu.finance.domain.budget.BudgetRepository
import com.chiu.finance.domain.budget.GoalRepository
import com.chiu.finance.domain.category.CategoryRepository
import com.chiu.finance.domain.export.DataExporter
import com.chiu.finance.domain.preferences.LocalDataRepository
import com.chiu.finance.domain.preferences.PreferencesRepository
import com.chiu.finance.domain.recurring.RecurringBillRepository
import com.chiu.finance.domain.reminders.ReminderScheduler
import com.chiu.finance.domain.saved.SavedTransactionRepository
import com.chiu.finance.domain.tag.TagRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

  @Binds @Singleton abstract fun bindAccountRepository(impl: RoomAccountRepository): AccountRepository

  @Binds
  @Singleton
  abstract fun bindTransactionRepository(impl: RoomTransactionRepository): TransactionRepository

  @Binds
  @Singleton
  abstract fun bindPreferencesRepository(impl: DataStorePreferencesRepository): PreferencesRepository

  @Binds
  @Singleton
  abstract fun bindCategoryRepository(impl: RoomCategoryRepository): CategoryRepository

  @Binds
  @Singleton
  abstract fun bindSavedTransactionRepository(
    impl: RoomSavedTransactionRepository
  ): SavedTransactionRepository

  @Binds
  @Singleton
  abstract fun bindBudgetRepository(impl: RoomBudgetRepository): BudgetRepository

  @Binds @Singleton abstract fun bindGoalRepository(impl: RoomGoalRepository): GoalRepository

  @Binds @Singleton abstract fun bindTagRepository(impl: RoomTagRepository): TagRepository

  @Binds @Singleton abstract fun bindDataExporter(impl: AndroidCsvDataExporter): DataExporter

  @Binds @Singleton abstract fun bindReminderScheduler(impl: AndroidReminderScheduler): ReminderScheduler

  @Binds
  @Singleton
  abstract fun bindRecurringBillRepository(
    impl: RoomRecurringBillRepository
  ): RecurringBillRepository

  @Binds
  @Singleton
  abstract fun bindLocalDataRepository(impl: LocalDataResetter): LocalDataRepository

  @Binds
  @Singleton
  abstract fun bindAttachmentRepository(
    impl: RoomTransactionAttachmentRepository
  ): AttachmentRepository

  @Binds
  @Singleton
  abstract fun bindAttachmentSourceReader(
    impl: AndroidAttachmentSourceReader
  ): AttachmentSourceReader
}
