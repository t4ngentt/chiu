package com.chiu.finance.data.saved

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedTransactionDao {

  @Query("SELECT * FROM saved_transactions ORDER BY sortOrder ASC, label COLLATE NOCASE ASC")
  fun observeAll(): Flow<List<SavedTransactionEntity>>

  @Query("SELECT * FROM saved_transactions WHERE id = :id LIMIT 1")
  suspend fun getById(id: String): SavedTransactionEntity?

  @Upsert suspend fun upsert(entity: SavedTransactionEntity)

  @Query("DELETE FROM saved_transactions WHERE id = :id")
  suspend fun deleteById(id: String)
}
