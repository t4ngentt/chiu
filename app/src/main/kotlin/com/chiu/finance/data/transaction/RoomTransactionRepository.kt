package com.chiu.finance.data.transaction

import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomTransactionRepository @Inject constructor(private val dao: TransactionDao) :
  TransactionRepository {

  override fun observeAll(): Flow<List<Transaction>> =
    dao.observeAll().map { entities -> entities.map(TransactionEntity::toDomain) }

  override suspend fun getById(id: String): Transaction? = dao.getById(id)?.toDomain()

  override suspend fun save(transaction: Transaction) {
    dao.upsert(transaction.toEntity())
  }

  override suspend fun delete(id: String) {
    dao.deleteById(id)
  }
}
