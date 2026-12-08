package com.chiu.finance.domain.saved

import kotlinx.coroutines.flow.Flow

/** Persistence boundary for reusable transaction templates. */
interface SavedTransactionRepository {

  fun observeAll(): Flow<List<SavedTransaction>>

  suspend fun getById(id: String): SavedTransaction?

  suspend fun save(saved: SavedTransaction)

  suspend fun delete(id: String)
}
