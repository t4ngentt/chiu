package com.chiu.finance.di

import android.content.Context
import androidx.room.Room
import com.chiu.finance.data.ChiuDatabase
import com.chiu.finance.data.account.AccountDao
import com.chiu.finance.data.attachment.TransactionAttachmentDao
import com.chiu.finance.data.budget.BudgetDao
import com.chiu.finance.data.budget.GoalDao
import com.chiu.finance.data.category.CategoryDao
import com.chiu.finance.data.recurring.RecurringBillDao
import com.chiu.finance.data.security.DatabaseEncryptionMigrator
import com.chiu.finance.data.security.DatabaseKeyManager
import com.chiu.finance.data.saved.SavedTransactionDao
import com.chiu.finance.data.tag.SavedTransactionTagDao
import com.chiu.finance.data.tag.TagDao
import com.chiu.finance.data.tag.TransactionTagDao
import com.chiu.finance.data.transaction.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

  @Provides
  @Singleton
  fun provideDatabase(
    @ApplicationContext context: Context,
    keyManager: DatabaseKeyManager,
    migrator: DatabaseEncryptionMigrator,
  ): ChiuDatabase {
    System.loadLibrary("sqlcipher")
    val passphrase = keyManager.passphrase()
    // One-time plaintext-to-SQLCipher conversion can touch every page; keep the disk work
    // off the main thread even though Hilt providers are synchronous.
    kotlinx.coroutines.runBlocking(kotlinx.coroutines.Dispatchers.IO) {
      migrator.migrateIfNeeded(context, passphrase)
    }
    return Room.databaseBuilder(context, ChiuDatabase::class.java, "chiu.db")
      .openHelperFactory(SupportOpenHelperFactory(passphrase))
      .addMigrations(
        ChiuDatabase.MIGRATION_1_2,
        ChiuDatabase.MIGRATION_2_3,
        ChiuDatabase.MIGRATION_3_4,
        ChiuDatabase.MIGRATION_4_5,
        ChiuDatabase.MIGRATION_5_6,
        ChiuDatabase.MIGRATION_6_7,
        ChiuDatabase.MIGRATION_7_8,
        ChiuDatabase.MIGRATION_8_9,
        ChiuDatabase.MIGRATION_9_10,
        ChiuDatabase.MIGRATION_10_11,
        ChiuDatabase.MIGRATION_11_12,
        ChiuDatabase.MIGRATION_12_13,
        ChiuDatabase.MIGRATION_13_14,
      )
      .addCallback(ChiuDatabase.SEED_CALLBACK)
      .build()
  }

  @Provides fun provideAccountDao(database: ChiuDatabase): AccountDao = database.accountDao()

  @Provides
  fun provideTransactionDao(database: ChiuDatabase): TransactionDao = database.transactionDao()

  @Provides
  fun provideTransactionAttachmentDao(database: ChiuDatabase): TransactionAttachmentDao =
    database.attachmentDao()

  @Provides fun provideCategoryDao(database: ChiuDatabase): CategoryDao = database.categoryDao()

  @Provides
  fun provideRecurringBillDao(database: ChiuDatabase): RecurringBillDao =
    database.recurringBillDao()

  @Provides
  fun provideSavedTransactionDao(database: ChiuDatabase): SavedTransactionDao =
    database.savedTransactionDao()

  @Provides fun provideBudgetDao(database: ChiuDatabase): BudgetDao = database.budgetDao()

  @Provides fun provideGoalDao(database: ChiuDatabase): GoalDao = database.goalDao()

  @Provides fun provideTagDao(database: ChiuDatabase): TagDao = database.tagDao()

  @Provides
  fun provideTransactionTagDao(database: ChiuDatabase): TransactionTagDao =
    database.transactionTagDao()

  @Provides
  fun provideSavedTransactionTagDao(database: ChiuDatabase): SavedTransactionTagDao =
    database.savedTransactionTagDao()
}
