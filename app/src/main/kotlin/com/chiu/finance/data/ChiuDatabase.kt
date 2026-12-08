package com.chiu.finance.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.chiu.finance.data.account.AccountDao
import com.chiu.finance.data.account.AccountEntity

@Database(entities = [AccountEntity::class], version = 2, exportSchema = true)
abstract class ChiuDatabase : RoomDatabase() {
  abstract fun accountDao(): AccountDao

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
  }
}
