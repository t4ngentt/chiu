package com.chiu.finance.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabase.Callback
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.chiu.finance.core.id.UuidV7
import com.chiu.finance.data.account.AccountDao
import com.chiu.finance.data.account.AccountEntity
import com.chiu.finance.data.attachment.TransactionAttachmentDao
import com.chiu.finance.data.attachment.TransactionAttachmentEntity
import com.chiu.finance.data.budget.BudgetDao
import com.chiu.finance.data.budget.BudgetPlanEntity
import com.chiu.finance.data.budget.CategoryBudgetEntity
import com.chiu.finance.data.budget.GoalContributionEntity
import com.chiu.finance.data.budget.GoalDao
import com.chiu.finance.data.budget.SavingsGoalEntity
import com.chiu.finance.data.category.CategoryDao
import com.chiu.finance.data.category.CategoryEntity
import com.chiu.finance.data.recurring.RecurringBillDao
import com.chiu.finance.data.recurring.RecurringBillEntity
import com.chiu.finance.data.recurring.RecurringOccurrenceEntity
import com.chiu.finance.data.saved.SavedTransactionDao
import com.chiu.finance.data.saved.SavedTransactionEntity
import com.chiu.finance.data.tag.SavedTransactionTagDao
import com.chiu.finance.data.tag.SavedTransactionTagEntity
import com.chiu.finance.data.tag.TagDao
import com.chiu.finance.data.tag.TagEntity
import com.chiu.finance.data.tag.TransactionTagDao
import com.chiu.finance.data.tag.TransactionTagEntity
import com.chiu.finance.data.transaction.TransactionDao
import com.chiu.finance.data.transaction.TransactionEntity
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.StarterCategories
import com.chiu.finance.domain.tag.TagPalette
import java.util.Locale

@Database(
  entities = [
    AccountEntity::class,
    TransactionEntity::class,
    CategoryEntity::class,
    SavedTransactionEntity::class,
    CategoryBudgetEntity::class,
    BudgetPlanEntity::class,
    SavingsGoalEntity::class,
    GoalContributionEntity::class,
    TagEntity::class,
    TransactionTagEntity::class,
    SavedTransactionTagEntity::class,
    RecurringBillEntity::class,
    RecurringOccurrenceEntity::class,
    TransactionAttachmentEntity::class,
  ],
  version = 14,
  exportSchema = true,
)
abstract class ChiuDatabase : RoomDatabase() {
  abstract fun accountDao(): AccountDao

  abstract fun transactionDao(): TransactionDao

  abstract fun attachmentDao(): TransactionAttachmentDao

  abstract fun categoryDao(): CategoryDao

  abstract fun savedTransactionDao(): SavedTransactionDao

  abstract fun budgetDao(): BudgetDao

  abstract fun goalDao(): GoalDao

  abstract fun tagDao(): TagDao

  abstract fun transactionTagDao(): TransactionTagDao

  abstract fun savedTransactionTagDao(): SavedTransactionTagDao

  abstract fun recurringBillDao(): RecurringBillDao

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
          seedLegacyCategories(db)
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

    /** v9 → v10: monthly budgets, overall plans, savings goals, and goal contributions. */
    val MIGRATION_9_10 =
      object : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `category_budgets` (
              `id` TEXT NOT NULL,
              `categoryId` TEXT NOT NULL,
              `currencyCode` TEXT NOT NULL,
              `monthlyLimitMinorUnits` INTEGER NOT NULL,
              PRIMARY KEY(`id`)
            )
            """
              .trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_category_budgets_categoryId` " +
              "ON `category_budgets` (`categoryId`)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_category_budgets_currencyCode` " +
              "ON `category_budgets` (`currencyCode`)"
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `budget_plans` (
              `currencyCode` TEXT NOT NULL,
              `monthlyCapMinorUnits` INTEGER NOT NULL,
              `committedRecurringMinorUnits` INTEGER NOT NULL,
              PRIMARY KEY(`currencyCode`)
            )
            """
              .trimIndent()
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `savings_goals` (
              `id` TEXT NOT NULL,
              `name` TEXT NOT NULL,
              `currencyCode` TEXT NOT NULL,
              `targetMinorUnits` INTEGER NOT NULL,
              `targetEpochDay` INTEGER,
              `archived` INTEGER NOT NULL,
              `sortOrder` INTEGER NOT NULL,
              PRIMARY KEY(`id`)
            )
            """
              .trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_savings_goals_archived` " +
              "ON `savings_goals` (`archived`)"
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `goal_contributions` (
              `id` TEXT NOT NULL,
              `goalId` TEXT NOT NULL,
              `amountMinorUnits` INTEGER NOT NULL,
              `dateEpochDay` INTEGER NOT NULL,
              `note` TEXT,
              PRIMARY KEY(`id`)
            )
            """
              .trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_goal_contributions_goalId` " +
              "ON `goal_contributions` (`goalId`)"
          )
        }
      }

    /** v10 → v11: optional card billing-cycle and loan terms. */
    val MIGRATION_10_11 =
      object : Migration(10, 11) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE accounts ADD COLUMN statementDayOfMonth INTEGER")
          db.execSQL("ALTER TABLE accounts ADD COLUMN paymentDueDayOfMonth INTEGER")
          db.execSQL("ALTER TABLE accounts ADD COLUMN minimumDuePercent INTEGER")
          db.execSQL("ALTER TABLE accounts ADD COLUMN minimumDueFloorMinorUnits INTEGER")
          db.execSQL("ALTER TABLE accounts ADD COLUMN originalPrincipalMinorUnits INTEGER")
          db.execSQL("ALTER TABLE accounts ADD COLUMN emiAmountMinorUnits INTEGER")
          db.execSQL("ALTER TABLE accounts ADD COLUMN tenureMonths INTEGER")
          db.execSQL("ALTER TABLE accounts ADD COLUMN emiDayOfMonth INTEGER")
        }
      }

    /** v11 → v12: tags become a catalog with joins; categoryId becomes nullable. */
    val MIGRATION_11_12 =
      object : Migration(11, 12) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `tags` (
              `id` TEXT NOT NULL,
              `name` TEXT NOT NULL,
              `icon` TEXT,
              `color` TEXT NOT NULL,
              `archived` INTEGER NOT NULL,
              PRIMARY KEY(`id`)
            )
            """
              .trimIndent()
          )
          db.execSQL("CREATE INDEX IF NOT EXISTS `index_tags_archived` ON `tags` (`archived`)")
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `transaction_tags` (
              `transactionId` TEXT NOT NULL,
              `tagId` TEXT NOT NULL,
              PRIMARY KEY(`transactionId`, `tagId`)
            )
            """
              .trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transaction_tags_tagId` " +
              "ON `transaction_tags` (`tagId`)"
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `saved_transaction_tags` (
              `savedTransactionId` TEXT NOT NULL,
              `tagId` TEXT NOT NULL,
              PRIMARY KEY(`savedTransactionId`, `tagId`)
            )
            """
              .trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_saved_transaction_tags_tagId` " +
              "ON `saved_transaction_tags` (`tagId`)"
          )

          val transactionTags = readCsvTags(db, "transactions", "id", "tagsCsv")
          val savedTags = readCsvTags(db, "saved_transactions", "id", "tagsCsv")

          val names = LinkedHashMap<String, String>()
          (transactionTags.values.flatten() + savedTags.values.flatten()).forEach { name ->
            names.putIfAbsent(name.lowercase(Locale.ROOT), name)
          }
          val tagIdByName = LinkedHashMap<String, String>()
          names.entries.forEachIndexed { index, entry ->
            val tagId = UuidV7.generate()
            tagIdByName[entry.key] = tagId
            db.execSQL(
              "INSERT INTO tags (id, name, icon, color, archived) VALUES (?, ?, ?, ?, ?)",
              arrayOf<Any?>(tagId, entry.value, null, TagPalette.colorAt(index), 0),
            )
          }

          rebuildTransactions(db)
          rebuildSavedTransactions(db)

          transactionTags.forEach { (transactionId, tagNames) ->
            linkTags(db, "transaction_tags", "transactionId", transactionId, tagNames, tagIdByName)
          }
          savedTags.forEach { (savedId, tagNames) ->
            linkTags(
              db,
              "saved_transaction_tags",
              "savedTransactionId",
              savedId,
              tagNames,
              tagIdByName,
            )
          }
        }
      }

    /** v12 → v13: manual recurring bills and their materialised occurrences. */
    val MIGRATION_12_13 =
      object : Migration(12, 13) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `recurring_bills` (
              `id` TEXT NOT NULL,
              `name` TEXT NOT NULL,
              `accountId` TEXT NOT NULL,
              `categoryId` TEXT,
              `amountMinorUnits` INTEGER NOT NULL,
              `type` TEXT NOT NULL,
              `cadence` TEXT NOT NULL,
              `dayOfMonth` INTEGER,
              `dayOfWeek` TEXT,
              `monthOfYear` INTEGER,
              `startEpochDay` INTEGER NOT NULL,
              `endEpochDay` INTEGER,
              `leadDays` INTEGER NOT NULL,
              `active` INTEGER NOT NULL,
              `note` TEXT,
              PRIMARY KEY(`id`)
            )
            """
              .trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_recurring_bills_active` " +
              "ON `recurring_bills` (`active`)"
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `recurring_occurrences` (
              `id` TEXT NOT NULL,
              `billId` TEXT NOT NULL,
              `dueEpochDay` INTEGER NOT NULL,
              `amountMinorUnits` INTEGER NOT NULL,
              `status` TEXT NOT NULL,
              `paidTransactionId` TEXT,
              `snoozedUntilEpochDay` INTEGER,
              PRIMARY KEY(`id`)
            )
            """
              .trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_recurring_occurrences_billId` " +
              "ON `recurring_occurrences` (`billId`)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_recurring_occurrences_dueEpochDay` " +
              "ON `recurring_occurrences` (`dueEpochDay`)"
          )
          db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS " +
              "`index_recurring_occurrences_billId_dueEpochDay` " +
              "ON `recurring_occurrences` (`billId`, `dueEpochDay`)"
          )
        }
      }

    /** v13 → v14: local transaction attachment metadata. */
    val MIGRATION_13_14 =
      object : Migration(13, 14) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `transaction_attachments` (
              `id` TEXT NOT NULL,
              `transactionId` TEXT NOT NULL,
              `displayName` TEXT NOT NULL,
              `mimeType` TEXT NOT NULL,
              `sizeBytes` INTEGER NOT NULL,
              `storedFileName` TEXT NOT NULL,
              `createdAtEpochMillis` INTEGER NOT NULL,
              PRIMARY KEY(`id`)
            )
            """
              .trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transaction_attachments_transactionId` " +
              "ON `transaction_attachments` (`transactionId`)"
          )
        }
      }

    /** Seeds the built-in catalog on a fresh database so first launch is never empty. */
    val SEED_CALLBACK =
      object : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
          seedStarterCategories(db)
        }
      }

    fun seedStarterCategories(db: SupportSQLiteDatabase) {
      seedCategories(db, StarterCategories.all)
    }

    fun seedLegacyCategories(db: SupportSQLiteDatabase) {
      seedCategories(db, Categories.all)
    }

    private fun seedCategories(db: SupportSQLiteDatabase, categories: List<Category>) {
      categories.forEach { category ->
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

    private fun readCsvTags(
      db: SupportSQLiteDatabase,
      table: String,
      idColumn: String,
      tagsColumn: String,
    ): Map<String, List<String>> {
      val result = LinkedHashMap<String, List<String>>()
      db.query("SELECT `$idColumn`, `$tagsColumn` FROM `$table`").use { cursor ->
        while (cursor.moveToNext()) {
          val names =
            cursor
              .getString(1)
              .orEmpty()
              .split("|")
              .map { it.trim() }
              .filter { it.isNotEmpty() }
              .distinctBy { it.lowercase(Locale.ROOT) }
          if (names.isNotEmpty()) result[cursor.getString(0)] = names
        }
      }
      return result
    }

    private fun linkTags(
      db: SupportSQLiteDatabase,
      table: String,
      ownerColumn: String,
      ownerId: String,
      tagNames: List<String>,
      tagIdByName: Map<String, String>,
    ) {
      tagNames.forEach { name ->
        val tagId = tagIdByName[name.lowercase(Locale.ROOT)] ?: return@forEach
        db.execSQL(
          "INSERT OR IGNORE INTO `$table` (`$ownerColumn`, `tagId`) VALUES (?, ?)",
          arrayOf(ownerId, tagId),
        )
      }
    }

    private fun rebuildTransactions(db: SupportSQLiteDatabase) {
      db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS `transactions_new` (
          `id` TEXT NOT NULL,
          `accountId` TEXT NOT NULL,
          `categoryId` TEXT,
          `amountMinorUnits` INTEGER NOT NULL,
          `type` TEXT NOT NULL,
          `dateEpochDay` INTEGER NOT NULL,
          `note` TEXT,
          `merchant` TEXT,
          `transferGroupId` TEXT,
          `spendClass` TEXT NOT NULL,
          PRIMARY KEY(`id`)
        )
        """
          .trimIndent()
      )
      db.execSQL(
        """
        INSERT INTO `transactions_new`
          (`id`, `accountId`, `categoryId`, `amountMinorUnits`, `type`, `dateEpochDay`,
           `note`, `merchant`, `transferGroupId`, `spendClass`)
        SELECT
          `id`, `accountId`, `categoryId`, `amountMinorUnits`, `type`, `dateEpochDay`,
          `note`, `merchant`, `transferGroupId`, `spendClass`
        FROM `transactions`
        """
          .trimIndent()
      )
      db.execSQL("DROP TABLE `transactions`")
      db.execSQL("ALTER TABLE `transactions_new` RENAME TO `transactions`")
      db.execSQL(
        "CREATE INDEX IF NOT EXISTS `index_transactions_accountId` " +
          "ON `transactions` (`accountId`)"
      )
      db.execSQL(
        "CREATE INDEX IF NOT EXISTS `index_transactions_categoryId` " +
          "ON `transactions` (`categoryId`)"
      )
      db.execSQL(
        "CREATE INDEX IF NOT EXISTS `index_transactions_dateEpochDay` " +
          "ON `transactions` (`dateEpochDay`)"
      )
    }

    private fun rebuildSavedTransactions(db: SupportSQLiteDatabase) {
      db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS `saved_transactions_new` (
          `id` TEXT NOT NULL,
          `label` TEXT NOT NULL,
          `accountId` TEXT NOT NULL,
          `categoryId` TEXT,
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
      db.execSQL(
        """
        INSERT INTO `saved_transactions_new`
          (`id`, `label`, `accountId`, `categoryId`, `amountMinorUnits`, `type`,
           `merchant`, `note`, `sortOrder`)
        SELECT
          `id`, `label`, `accountId`, `categoryId`, `amountMinorUnits`, `type`,
          `merchant`, `note`, `sortOrder`
        FROM `saved_transactions`
        """
          .trimIndent()
      )
      db.execSQL("DROP TABLE `saved_transactions`")
      db.execSQL("ALTER TABLE `saved_transactions_new` RENAME TO `saved_transactions`")
    }
  }
}
