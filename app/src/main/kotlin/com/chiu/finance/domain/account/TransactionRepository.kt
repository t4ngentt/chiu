package com.chiu.finance.domain.account

import kotlinx.coroutines.flow.Flow

/** Persistence boundary for transactions. No Android or Room types here. */
interface TransactionRepository {

  fun observeAll(): Flow<List<Transaction>>

  fun observeForAccount(accountId: String): Flow<List<Transaction>>

  /** Distinct past merchants, newest activity first, for entry autocomplete. */
  fun observeRecentMerchants(): Flow<List<String>>

  suspend fun getById(id: String): Transaction?

  suspend fun save(transaction: Transaction)

  /** Writes both transfer legs atomically; either both rows exist or neither does. */
  suspend fun saveTransfer(outLeg: Transaction, inLeg: Transaction)

  /** Replaces the category on every transaction in [ids] in one query. */
  suspend fun categorize(ids: List<String>, categoryId: String)

  suspend fun delete(id: String)

  /** Removes both legs of one transfer atomically; either both disappear or neither does. */
  suspend fun deleteTransfer(groupId: String)
}
