package com.chiu.finance.testing

import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** In-memory account repository for ViewModel tests. */
class FakeAccountRepository : AccountRepository {

  val accounts = MutableStateFlow<List<Account>>(emptyList())
  val saved = mutableListOf<Account>()
  val archived = mutableListOf<String>()

  override fun observeActiveAccounts(): Flow<List<Account>> = accounts

  override suspend fun getAccount(id: String): Account? =
    accounts.value.firstOrNull { it.id == id }

  override suspend fun save(account: Account) {
    saved += account
    accounts.value = accounts.value.filterNot { it.id == account.id } + account
  }

  override suspend fun archive(id: String) {
    archived += id
    accounts.value = accounts.value.filterNot { it.id == id }
  }
}
