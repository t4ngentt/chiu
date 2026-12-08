package com.chiu.finance.testing

import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory transaction repository for ViewModel tests. */
class FakeTransactionRepository : TransactionRepository {

  val transactions = MutableStateFlow<List<Transaction>>(emptyList())
  val saved = mutableListOf<Transaction>()
  val deleted = mutableListOf<String>()
  val recategorizedIds = mutableListOf<String>()
  var recategorizedTo: String? = null

  /** Simulates a failed atomic write so rollback behaviour can be tested. */
  var failSaveTransfer = false

  override fun observeAll(): Flow<List<Transaction>> = transactions

  override fun observeForAccount(accountId: String): Flow<List<Transaction>> =
    transactions.map { all -> all.filter { it.accountId == accountId } }

  override fun observeRecentMerchants(): Flow<List<String>> =
    transactions.map { all ->
      all
        .mapNotNull { transaction -> transaction.merchant?.takeIf { it.isNotBlank() } }
        .groupBy { it }
        .entries
        .sortedWith(
          compareByDescending<Map.Entry<String, List<String>>> { entry ->
            all.filter { it.merchant == entry.key }.maxOf { it.date }
          }
            .thenBy { it.key.lowercase() }
        )
        .map { it.key }
    }

  override suspend fun getById(id: String): Transaction? =
    transactions.value.firstOrNull { it.id == id }

  override suspend fun save(transaction: Transaction) {
    saved += transaction
    transactions.value =
      transactions.value.filterNot { it.id == transaction.id } + transaction
  }

  override suspend fun saveTransfer(outLeg: Transaction, inLeg: Transaction) {
    if (failSaveTransfer) throw IllegalStateException("Simulated write failure")
    saved += outLeg
    saved += inLeg
    transactions.value =
      transactions.value.filterNot { it.id == outLeg.id || it.id == inLeg.id } + outLeg + inLeg
  }

  override suspend fun categorize(ids: List<String>, categoryId: String) {
    recategorizedIds += ids
    recategorizedTo = categoryId
    transactions.value =
      transactions.value.map { if (it.id in ids) it.copy(categoryId = categoryId) else it }
  }

  override suspend fun delete(id: String) {
    deleted += id
    transactions.value = transactions.value.filterNot { it.id == id }
  }
}
