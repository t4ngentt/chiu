package com.chiu.finance.domain.account

import kotlinx.coroutines.flow.Flow

/**
 * Persistence boundary for accounts. The domain owns this contract; the data layer
 * implements it. No Android or Room types may appear here.
 */
interface AccountRepository {

  fun observeActiveAccounts(): Flow<List<Account>>

  /** Includes archived accounts, so transaction history can still name them. */
  fun observeAllAccounts(): Flow<List<Account>>

  suspend fun getAccount(id: String): Account?

  suspend fun save(account: Account)

  suspend fun archive(id: String)
}
