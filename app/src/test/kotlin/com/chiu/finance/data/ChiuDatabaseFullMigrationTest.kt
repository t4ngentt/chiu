package com.chiu.finance.data

import androidx.room.testing.MigrationTestHelper
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ChiuDatabaseFullMigrationTest {

  @get:Rule
  val helper =
    MigrationTestHelper(
      InstrumentationRegistry.getInstrumentation(),
      ChiuDatabase::class.java,
    )

  private val migrations =
    arrayOf(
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

  @Test
  fun every_prior_schema_reaches_fourteen() {
    for (version in 1..13) {
      val name = "full-migration-$version"
      helper.createDatabase(name, version).close()
      val migrated = helper.runMigrationsAndValidate(name, 14, true, *migrations)
      migrated.close()
    }
  }

  @Test
  fun a_v1_account_survives_the_whole_chain() {
    val name = "full-migration-v1-data"
    helper
      .createDatabase(name, 1)
      .apply {
        execSQL(
          "INSERT INTO accounts " +
            "(id, name, type, currencyCode, openingBalanceMinorUnits, creditLimitMinorUnits, archived) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)",
          arrayOf<Any?>("bank", "HDFC Savings", "BANK", "INR", 1_00_000L, null, 0),
        )
        close()
      }

    val migrated = helper.runMigrationsAndValidate(name, 14, true, *migrations)
    migrated.query("SELECT name, openingBalanceMinorUnits FROM accounts WHERE id = 'bank'").use {
      it.moveToFirst()
      assertEquals("HDFC Savings", it.getString(0))
      assertEquals(1_00_000L, it.getLong(1))
    }
    migrated.close()
  }
}
