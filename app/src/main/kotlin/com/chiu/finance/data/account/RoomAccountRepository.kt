package com.chiu.finance.data.account

import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomAccountRepository @Inject constructor(private val dao: AccountDao) : AccountRepository {

  override fun observeActiveAccounts(): Flow<List<Account>> =
    dao.observeActive().map { entities -> entities.map(AccountEntity::toDomain) }

  override fun observeAllAccounts(): Flow<List<Account>> =
    dao.observeAll().map { entities -> entities.map(AccountEntity::toDomain) }

  override suspend fun getAccount(id: String): Account? = dao.getById(id)?.toDomain()

  override suspend fun save(account: Account) {
    dao.upsert(account.toEntity())
  }

  override suspend fun archive(id: String) {
    dao.archive(id)
  }
}
