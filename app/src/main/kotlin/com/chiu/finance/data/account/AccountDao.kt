package com.chiu.finance.data.account

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {

  @Query("SELECT * FROM accounts WHERE archived = 0 ORDER BY name COLLATE NOCASE ASC")
  fun observeActive(): Flow<List<AccountEntity>>

  @Query("SELECT * FROM accounts ORDER BY name COLLATE NOCASE ASC")
  fun observeAll(): Flow<List<AccountEntity>>

  @Query("SELECT * FROM accounts WHERE id = :id LIMIT 1")
  suspend fun getById(id: String): AccountEntity?

  @Upsert suspend fun upsert(entity: AccountEntity)

  @Query("UPDATE accounts SET archived = 1 WHERE id = :id")
  suspend fun archive(id: String)
}
