package com.chiu.finance.data.tag

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionTagDao {

  @Query("SELECT * FROM transaction_tags")
  fun observeAll(): Flow<List<TransactionTagEntity>>

  @Query("SELECT tagId FROM transaction_tags WHERE transactionId = :id")
  suspend fun tagIdsFor(id: String): List<String>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAll(rows: List<TransactionTagEntity>)

  @Query("DELETE FROM transaction_tags WHERE transactionId = :id")
  suspend fun deleteForTransaction(id: String)

  @Query("DELETE FROM transaction_tags WHERE tagId = :id")
  suspend fun deleteForTag(id: String)
}
