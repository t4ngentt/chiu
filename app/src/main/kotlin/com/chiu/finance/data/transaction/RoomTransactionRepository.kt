package com.chiu.finance.data.transaction

import androidx.room.withTransaction
import com.chiu.finance.data.ChiuDatabase
import com.chiu.finance.data.tag.TransactionTagDao
import com.chiu.finance.data.tag.TransactionTagEntity
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionRepository
import com.chiu.finance.domain.account.isTransferLeg
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

@Singleton
class RoomTransactionRepository
@Inject
constructor(
  private val dao: TransactionDao,
  private val tagDao: TransactionTagDao,
  private val database: ChiuDatabase,
) : TransactionRepository {

  override fun observeAll(): Flow<List<Transaction>> =
    combine(dao.observeAll(), tagDao.observeAll()) { rows, links ->
      val tagIdsByTransaction = links.groupBy({ it.transactionId }, { it.tagId })
      rows.map { entity -> entity.toDomain(tagIdsByTransaction[entity.id].orEmpty()) }
    }

  override fun observeForAccount(accountId: String): Flow<List<Transaction>> =
    combine(dao.observeForAccount(accountId), tagDao.observeAll()) { rows, links ->
      val tagIdsByTransaction = links.groupBy({ it.transactionId }, { it.tagId })
      rows.map { entity -> entity.toDomain(tagIdsByTransaction[entity.id].orEmpty()) }
    }

  override fun observeRecentMerchants(): Flow<List<String>> = dao.observeRecentMerchants()

  override suspend fun getById(id: String): Transaction? =
    dao.getById(id)?.toDomain(tagDao.tagIdsFor(id))

  override suspend fun save(transaction: Transaction) {
    database.withTransaction {
      dao.upsert(transaction.toEntity())
      replaceLinks(transaction.id, transaction.tagIds)
    }
  }

  override suspend fun saveTransfer(outLeg: Transaction, inLeg: Transaction) {
    require(outLeg.type.isTransferLeg && inLeg.type.isTransferLeg) {
      "Both transfer legs must be transfer types"
    }
    require(outLeg.transferGroupId != null && outLeg.transferGroupId == inLeg.transferGroupId) {
      "Transfer legs must share a group id"
    }
    require(outLeg.accountId != inLeg.accountId) { "A transfer needs two accounts" }
    database.withTransaction {
      dao.insertTransfer(outLeg.toEntity(), inLeg.toEntity())
      replaceLinks(outLeg.id, outLeg.tagIds)
      replaceLinks(inLeg.id, inLeg.tagIds)
    }
  }

  override suspend fun categorize(ids: List<String>, categoryId: String) {
    if (ids.isEmpty()) return
    dao.updateCategory(ids, categoryId)
  }

  override suspend fun delete(id: String) {
    database.withTransaction {
      tagDao.deleteForTransaction(id)
      dao.deleteById(id)
    }
  }

  override suspend fun deleteTransfer(groupId: String) {
    database.withTransaction {
      dao.idsForTransferGroup(groupId).forEach { id -> tagDao.deleteForTransaction(id) }
      dao.deleteByTransferGroup(groupId)
    }
  }

  private suspend fun replaceLinks(transactionId: String, tagIds: List<String>) {
    tagDao.deleteForTransaction(transactionId)
    if (tagIds.isNotEmpty()) {
      tagDao.insertAll(tagIds.distinct().map { TransactionTagEntity(transactionId, it) })
    }
  }
}
