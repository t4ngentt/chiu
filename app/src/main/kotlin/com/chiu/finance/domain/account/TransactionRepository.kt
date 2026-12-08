package com.chiu.finance.domain.account

import kotlinx.coroutines.flow.Flow

/** Persistence boundary for transactions. No Android or Room types here. */
interface TransactionRepository {

  fun observeAll(): Flow<List<Transaction>>

  suspend fun getById(id: String): Transaction?

  suspend fun save(transaction: Transaction)

  suspend fun delete(id: String)
}
