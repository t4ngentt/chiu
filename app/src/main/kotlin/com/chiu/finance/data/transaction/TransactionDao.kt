package com.chiu.finance.data.transaction

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Minimal merchant projection used to build the local completion directory. */
data class MerchantRow(val id: String, val merchant: String?, val dateEpochDay: Long)

@Dao
interface TransactionDao {

  @Query("SELECT * FROM transactions ORDER BY dateEpochDay DESC, id DESC")
  fun observeAll(): Flow<List<TransactionEntity>>

  @Query(
    "SELECT * FROM transactions WHERE accountId = :accountId ORDER BY dateEpochDay DESC, id DESC"
  )
  fun observeForAccount(accountId: String): Flow<List<TransactionEntity>>

  @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
  suspend fun getById(id: String): TransactionEntity?

  @Query(
    "SELECT merchant FROM transactions " +
      "WHERE merchant IS NOT NULL AND TRIM(merchant) != '' " +
      "GROUP BY merchant " +
      "ORDER BY MAX(dateEpochDay) DESC, merchant COLLATE NOCASE ASC " +
      "LIMIT 20"
  )
  fun observeRecentMerchants(): Flow<List<String>>

  @Query(
    "SELECT id, merchant, dateEpochDay FROM transactions " +
      "WHERE merchant IS NOT NULL AND TRIM(merchant) != ''"
  )
  fun observeMerchantRows(): Flow<List<MerchantRow>>

  @Upsert suspend fun upsert(entity: TransactionEntity)

  /** Both legs are written in one Room transaction; a failure rolls both back. */
  @Transaction
  suspend fun insertTransfer(outLeg: TransactionEntity, inLeg: TransactionEntity) {
    upsert(outLeg)
    upsert(inLeg)
  }

  @Query("UPDATE transactions SET categoryId = :categoryId WHERE id IN (:ids)")
  suspend fun updateCategory(ids: List<String>, categoryId: String)

  @Query("DELETE FROM transactions WHERE id = :id")
  suspend fun deleteById(id: String)

  @Query("SELECT id FROM transactions WHERE transferGroupId = :groupId")
  suspend fun idsForTransferGroup(groupId: String): List<String>

  @Query("SELECT id FROM transactions")
  suspend fun allIds(): List<String>

  @Query("DELETE FROM transactions WHERE transferGroupId = :groupId")
  suspend fun deleteByTransferGroup(groupId: String)
}
