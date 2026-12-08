package com.chiu.finance.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.chiu.finance.data.account.AccountDao
import com.chiu.finance.data.account.AccountEntity

@Database(entities = [AccountEntity::class], version = 1, exportSchema = true)
abstract class ChiuDatabase : RoomDatabase() {
  abstract fun accountDao(): AccountDao
}
