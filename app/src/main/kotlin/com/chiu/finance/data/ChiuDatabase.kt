package com.chiu.finance.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.chiu.finance.data.account.AccountDao
import com.chiu.finance.data.account.AccountEntity
import com.chiu.finance.data.transaction.TransactionDao
import com.chiu.finance.data.transaction.TransactionEntity

@Database(
  entities = [AccountEntity::class, TransactionEntity::class],
  version = 4,
  exportSchema = true,
)
abstract class ChiuDatabase : RoomDatabase() {
  abstract fun accountDao(): AccountDao

  abstract fun transactionDao(): TransactionDao

  companion object {
    /** v1 → v2: reconciliation adjustments are stored separately from the opening balance. */
    val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE accounts ADD COLUMN adjustmentMinorUnits INTEGER NOT NULL DEFAULT 0"
          )
        }
      }

    /** v2 → v3: transaction ledger with indexed account, category, and date. */
    val MIGRATION_2_3 =
      object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `transactions` (
              `id` TEXT NOT NULL,
              `accountId` TEXT NOT NULL,
              `categoryId` TEXT NOT NULL,
              `amountMinorUnits` INTEGER NOT NULL,
              `type` TEXT NOT NULL,
              `dateEpochDay` INTEGER NOT NULL,
              `note` TEXT,
              `merchant` TEXT,
              PRIMARY KEY(`id`)
            )
            """
              .trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_accountId` ON `transactions` (`accountId`)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_categoryId` ON `transactions` (`categoryId`)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_dateEpochDay` ON `transactions` (`dateEpochDay`)"
          )
        }
      }

    /** v3 → v4: transfer legs share a group id so they can be treated atomically. */
    val MIGRATION_3_4 =
      object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE transactions ADD COLUMN transferGroupId TEXT")
        }
      }
  }
}
