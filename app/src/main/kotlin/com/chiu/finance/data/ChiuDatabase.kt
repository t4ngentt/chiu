package com.chiu.finance.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabase.Callback
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.chiu.finance.data.account.AccountDao
import com.chiu.finance.data.account.AccountEntity
import com.chiu.finance.data.category.CategoryDao
import com.chiu.finance.data.category.CategoryEntity
import com.chiu.finance.data.saved.SavedTransactionDao
import com.chiu.finance.data.saved.SavedTransactionEntity
import com.chiu.finance.data.transaction.TransactionDao
import com.chiu.finance.data.transaction.TransactionEntity
import com.chiu.finance.domain.category.Categories

@Database(
  entities = [
    AccountEntity::class,
    TransactionEntity::class,
    CategoryEntity::class,
    SavedTransactionEntity::class,
  ],
  version = 9,
  exportSchema = true,
)
abstract class ChiuDatabase : RoomDatabase() {
  abstract fun accountDao(): AccountDao

  abstract fun transactionDao(): TransactionDao

  abstract fun categoryDao(): CategoryDao

  abstract fun savedTransactionDao(): SavedTransactionDao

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

    /** v4 → v5: the static category catalog becomes an editable table, seeded with its ids. */
    val MIGRATION_4_5 =
      object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `categories` (
              `id` TEXT NOT NULL,
              `name` TEXT NOT NULL,
              `kind` TEXT NOT NULL,
              `parentId` TEXT,
              `icon` TEXT,
              `color` TEXT,
              `sortOrder` INTEGER NOT NULL,
              `archived` INTEGER NOT NULL,
              PRIMARY KEY(`id`)
            )
            """
              .trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_categories_parentId` ON `categories` (`parentId`)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_categories_archived` ON `categories` (`archived`)"
          )
          seedCategories(db)
        }
      }

    /** v5 → v6: tags are a pipe-delimited list on the transaction row. */
    val MIGRATION_5_6 =
      object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE transactions ADD COLUMN tagsCsv TEXT NOT NULL DEFAULT ''")
        }
      }

    /** v6 → v7: reusable transaction templates for quick repeat entry. */
    val MIGRATION_6_7 =
      object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `saved_transactions` (
              `id` TEXT NOT NULL,
              `label` TEXT NOT NULL,
              `accountId` TEXT NOT NULL,
              `categoryId` TEXT NOT NULL,
              `amountMinorUnits` INTEGER NOT NULL,
              `type` TEXT NOT NULL,
              `merchant` TEXT,
              `note` TEXT,
              `sortOrder` INTEGER NOT NULL,
              PRIMARY KEY(`id`)
            )
            """
              .trimIndent()
          )
        }
      }

    /** v7 → v8: saved templates keep the tags a repeat should carry forward. */
    val MIGRATION_7_8 =
      object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE saved_transactions ADD COLUMN tagsCsv TEXT NOT NULL DEFAULT ''"
          )
        }
      }

    /** v8 → v9: expenses gain a spend/P2P classification for spending totals. */
    val MIGRATION_8_9 =
      object : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE transactions ADD COLUMN spendClass TEXT NOT NULL DEFAULT 'SPEND'"
          )
        }
      }

    /** Seeds the built-in catalog on a fresh database so first launch is never empty. */
    val SEED_CALLBACK =
      object : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
          seedCategories(db)
        }
      }

    fun seedCategories(db: SupportSQLiteDatabase) {
      Categories.all.forEach { category ->
        db.execSQL(
          "INSERT OR IGNORE INTO categories " +
            "(id, name, kind, parentId, icon, color, sortOrder, archived) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
          arrayOf<Any?>(
            category.id,
            category.name,
            category.kind.name,
            category.parentId,
            category.icon,
            category.color,
            category.sortOrder,
            0,
          ),
        )
      }
    }
  }
}
