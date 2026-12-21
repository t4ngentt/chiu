package com.chiu.finance.data

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.chiu.finance.domain.category.StarterCategories
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ChiuDatabaseMigrationTest {

  @get:Rule
  val helper =
    MigrationTestHelper(
      InstrumentationRegistry.getInstrumentation(),
      ChiuDatabase::class.java,
    )

  @Test
  fun migration_v11_to_v12_converts_csv_tags_to_rows() {
    val databaseName = "migration-v11-v12"
    helper
      .createDatabase(databaseName, 11)
      .apply {
        execSQL(
          "INSERT INTO categories " +
            "(id, name, kind, parentId, icon, color, sortOrder, archived) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
          arrayOf<Any?>("food", "Food", "EXPENSE", null, "food", "#E99537", 0, 0),
        )
        execSQL(
          "INSERT INTO transactions " +
            "(id, accountId, categoryId, amountMinorUnits, type, dateEpochDay, note, merchant, " +
            "transferGroupId, tagsCsv, spendClass) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
          arrayOf<Any?>(
            "tagged",
            "bank",
            "food",
            25_000L,
            "EXPENSE",
            20_364L,
            "Lunch",
            "Cafe",
            null,
            "work|reimbursable",
            "SPEND",
          ),
        )
        execSQL(
          "INSERT INTO transactions " +
            "(id, accountId, categoryId, amountMinorUnits, type, dateEpochDay, note, merchant, " +
            "transferGroupId, tagsCsv, spendClass) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
          arrayOf<Any?>("plain", "bank", "food", 5_000L, "EXPENSE", 20_364L, null, null, null, "", "SPEND"),
        )
        execSQL(
          "INSERT INTO saved_transactions " +
            "(id, label, accountId, categoryId, amountMinorUnits, type, merchant, note, " +
            "sortOrder, tagsCsv) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
          arrayOf<Any?>("saved", "Coffee", "cash", "food", 4_000L, "EXPENSE", "Cafe", "Regular", 0, "work"),
        )
        close()
      }

    val db = helper.runMigrationsAndValidate(databaseName, 12, true, ChiuDatabase.MIGRATION_11_12)

    assertTrue(tableHasColumn(db, "transactions", "tagsCsv").not())
    assertTrue(tableHasColumn(db, "saved_transactions", "tagsCsv").not())

    assertEquals(2, count(db, "SELECT COUNT(*) FROM tags"))
    assertEquals(2, count(db, "SELECT COUNT(*) FROM transaction_tags WHERE transactionId = 'tagged'"))
    assertEquals(1, count(db, "SELECT COUNT(*) FROM saved_transaction_tags WHERE savedTransactionId = 'saved'"))

    db.query("SELECT categoryId FROM transactions WHERE id = 'tagged'").use { cursor ->
      assertTrue(cursor.moveToFirst())
      assertEquals("food", cursor.getString(0))
    }
    db.query("SELECT name, icon FROM categories WHERE id = 'food'").use { cursor ->
      assertTrue(cursor.moveToFirst())
      assertEquals("Food", cursor.getString(0))
      assertEquals("food", cursor.getString(1))
    }

    db.execSQL(
      "INSERT INTO transactions " +
        "(id, accountId, categoryId, amountMinorUnits, type, dateEpochDay, note, merchant, " +
        "transferGroupId, spendClass) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
      arrayOf<Any?>("uncategorized", "bank", null, 100L, "EXPENSE", 20_364L, null, null, null, "SPEND"),
    )
    db.query("SELECT categoryId FROM transactions WHERE id = 'uncategorized'").use { cursor ->
      assertTrue(cursor.moveToFirst())
      assertNull(cursor.getString(0))
    }
    db.close()
  }

  @Test
  fun migration_v12_to_v13_creates_recurring_tables() {
    val databaseName = "migration-v12-v13"
    helper.createDatabase(databaseName, 12).close()

    val db = helper.runMigrationsAndValidate(databaseName, 13, true, ChiuDatabase.MIGRATION_12_13)

    assertTrue(tableHasColumn(db, "recurring_bills", "cadence"))
    assertTrue(tableHasColumn(db, "recurring_occurrences", "paidTransactionId"))
    db.execSQL(
      "INSERT INTO recurring_bills " +
        "(id, name, accountId, categoryId, amountMinorUnits, type, cadence, dayOfMonth, " +
        "dayOfWeek, monthOfYear, startEpochDay, endEpochDay, leadDays, active, note) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
      arrayOf<Any?>(
        "bill",
        "Rent",
        "bank",
        null,
        1_00_000L,
        "EXPENSE",
        "MONTHLY",
        1,
        null,
        null,
        20_000L,
        null,
        3,
        1,
        null,
      ),
    )
    assertEquals(1, count(db, "SELECT COUNT(*) FROM recurring_bills"))
    db.close()
  }

  @Test
  fun migration_v13_to_v14_creates_transaction_attachments_table() {
    val databaseName = "migration-v13-v14"
    helper.createDatabase(databaseName, 13).close()

    val db = helper.runMigrationsAndValidate(databaseName, 14, true, ChiuDatabase.MIGRATION_13_14)

    assertTrue(tableHasColumn(db, "transaction_attachments", "id"))
    assertTrue(tableHasColumn(db, "transaction_attachments", "transactionId"))
    assertTrue(tableHasColumn(db, "transaction_attachments", "displayName"))
    assertTrue(tableHasColumn(db, "transaction_attachments", "mimeType"))
    assertTrue(tableHasColumn(db, "transaction_attachments", "sizeBytes"))
    assertTrue(tableHasColumn(db, "transaction_attachments", "storedFileName"))
    assertTrue(tableHasColumn(db, "transaction_attachments", "createdAtEpochMillis"))
    assertEquals(1, count(db, "SELECT COUNT(*) FROM sqlite_master WHERE type = 'index' AND name = 'index_transaction_attachments_transactionId'"))
    db.close()
  }

  @Test
  fun fresh_database_seeds_five_starter_categories() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db =
      Room.inMemoryDatabaseBuilder(context, ChiuDatabase::class.java)
        .addCallback(ChiuDatabase.SEED_CALLBACK)
        .allowMainThreadQueries()
        .build()
    try {
      val categories = db.categoryDao().observeAll().first()
      assertEquals(StarterCategories.all.map { it.name }.toSet(), categories.map { it.name }.toSet())
      assertEquals(5, categories.size)
      assertEquals(emptyList<String>(), categories.filter { it.archived }.map { it.name })
    } finally {
      db.close()
    }
  }

  private fun tableHasColumn(
    db: androidx.sqlite.db.SupportSQLiteDatabase,
    table: String,
    column: String,
  ): Boolean {
    db.query("PRAGMA table_info(`$table`)").use { cursor ->
      val nameIndex = cursor.getColumnIndex("name")
      while (cursor.moveToNext()) {
        if (cursor.getString(nameIndex) == column) return true
      }
    }
    return false
  }

  private fun count(
    db: androidx.sqlite.db.SupportSQLiteDatabase,
    sql: String,
  ): Int =
    db.query(sql).use { cursor ->
      assertTrue(cursor.moveToFirst())
      cursor.getInt(0)
    }
}
