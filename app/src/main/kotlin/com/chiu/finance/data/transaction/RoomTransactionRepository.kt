package com.chiu.finance.data.transaction

import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionRepository
import com.chiu.finance.domain.account.isTransferLeg
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomTransactionRepository @Inject constructor(private val dao: TransactionDao) :
  TransactionRepository {

  override fun observeAll(): Flow<List<Transaction>> =
    dao.observeAll().map { entities -> entities.map(TransactionEntity::toDomain) }

  override fun observeForAccount(accountId: String): Flow<List<Transaction>> =
    dao.observeForAccount(accountId).map { entities -> entities.map(TransactionEntity::toDomain) }

  override fun observeRecentMerchants(): Flow<List<String>> = dao.observeRecentMerchants()

  override suspend fun getById(id: String): Transaction? = dao.getById(id)?.toDomain()

  override suspend fun save(transaction: Transaction) {
    dao.upsert(transaction.toEntity())
  }

  override suspend fun saveTransfer(outLeg: Transaction, inLeg: Transaction) {
    require(outLeg.type.isTransferLeg && inLeg.type.isTransferLeg) {
      "Both transfer legs must be transfer types"
    }
    require(outLeg.transferGroupId != null && outLeg.transferGroupId == inLeg.transferGroupId) {
      "Transfer legs must share a group id"
    }
    require(outLeg.accountId != inLeg.accountId) { "A transfer needs two accounts" }
    dao.insertTransfer(outLeg.toEntity(), inLeg.toEntity())
  }

  override suspend fun categorize(ids: List<String>, categoryId: String) {
    if (ids.isEmpty()) return
    dao.updateCategory(ids, categoryId)
  }

  override suspend fun delete(id: String) {
    dao.deleteById(id)
  }
}
