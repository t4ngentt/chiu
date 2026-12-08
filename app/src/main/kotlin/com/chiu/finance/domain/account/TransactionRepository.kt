package com.chiu.finance.domain.account

import kotlinx.coroutines.flow.Flow

/** Persistence boundary for transactions. No Android or Room types here. */
interface TransactionRepository {

  fun observeAll(): Flow<List<Transaction>>

  fun observeForAccount(accountId: String): Flow<List<Transaction>>

  suspend fun getById(id: String): Transaction?

  suspend fun save(transaction: Transaction)

  /** Writes both transfer legs atomically; either both rows exist or neither does. */
  suspend fun saveTransfer(outLeg: Transaction, inLeg: Transaction)

  suspend fun delete(id: String)
}
