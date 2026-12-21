package com.chiu.finance.data.attachment

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionAttachmentDao {

  @Query(
    "SELECT * FROM transaction_attachments WHERE transactionId = :transactionId " +
      "ORDER BY createdAtEpochMillis ASC, id ASC"
  )
  fun observeForTransaction(transactionId: String): Flow<List<TransactionAttachmentEntity>>

  @Query(
    "SELECT * FROM transaction_attachments WHERE transactionId = :transactionId " +
      "ORDER BY createdAtEpochMillis ASC, id ASC"
  )
  suspend fun forTransaction(transactionId: String): List<TransactionAttachmentEntity>

  @Query("SELECT * FROM transaction_attachments") suspend fun getAll(): List<TransactionAttachmentEntity>

  @Query("SELECT * FROM transaction_attachments WHERE id IN (:ids)")
  suspend fun getByIds(ids: List<String>): List<TransactionAttachmentEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(rows: List<TransactionAttachmentEntity>)

  @Query("DELETE FROM transaction_attachments WHERE id IN (:ids)")
  suspend fun deleteByIds(ids: List<String>)

  @Query("DELETE FROM transaction_attachments WHERE transactionId = :transactionId")
  suspend fun deleteForTransaction(transactionId: String)
}
