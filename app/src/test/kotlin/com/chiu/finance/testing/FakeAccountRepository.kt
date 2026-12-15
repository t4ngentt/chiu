package com.chiu.finance.testing

import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory account repository for ViewModel tests. */
class FakeAccountRepository : AccountRepository {

  val accounts = MutableStateFlow<List<Account>>(emptyList())
  val saved = mutableListOf<Account>()
  val archived = mutableListOf<String>()
  var failSave = false

  override fun observeActiveAccounts(): Flow<List<Account>> =
    accounts.map { all -> all.filterNot { it.archived } }

  override fun observeAllAccounts(): Flow<List<Account>> = accounts

  override suspend fun getAccount(id: String): Account? =
    accounts.value.firstOrNull { it.id == id }

  override suspend fun save(account: Account) {
    if (failSave) throw IllegalStateException("Simulated account save failure")
    saved += account
    accounts.value = accounts.value.filterNot { it.id == account.id } + account
  }

  override suspend fun archive(id: String) {
    archived += id
    accounts.value = accounts.value.map { if (it.id == id) it.copy(archived = true) else it }
  }
}
