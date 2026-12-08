package com.chiu.finance.data.transaction

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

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

  @Upsert suspend fun upsert(entity: TransactionEntity)

  /** Both legs are written in one Room transaction; a failure rolls both back. */
  @Transaction
  suspend fun insertTransfer(outLeg: TransactionEntity, inLeg: TransactionEntity) {
    upsert(outLeg)
    upsert(inLeg)
  }

  @Query("DELETE FROM transactions WHERE id = :id")
  suspend fun deleteById(id: String)
}
