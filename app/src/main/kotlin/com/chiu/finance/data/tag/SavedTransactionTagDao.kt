package com.chiu.finance.data.tag

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedTransactionTagDao {

  @Query("SELECT * FROM saved_transaction_tags")
  fun observeAll(): Flow<List<SavedTransactionTagEntity>>

  @Query("SELECT tagId FROM saved_transaction_tags WHERE savedTransactionId = :id")
  suspend fun tagIdsFor(id: String): List<String>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAll(rows: List<SavedTransactionTagEntity>)

  @Query("DELETE FROM saved_transaction_tags WHERE savedTransactionId = :id")
  suspend fun deleteForSaved(id: String)

  @Query("DELETE FROM saved_transaction_tags WHERE tagId = :id")
  suspend fun deleteForTag(id: String)
}
