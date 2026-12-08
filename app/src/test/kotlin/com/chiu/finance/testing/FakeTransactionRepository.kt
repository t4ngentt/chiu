package com.chiu.finance.testing

import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** In-memory transaction repository for ViewModel tests. */
class FakeTransactionRepository : TransactionRepository {

  val transactions = MutableStateFlow<List<Transaction>>(emptyList())
  val saved = mutableListOf<Transaction>()
  val deleted = mutableListOf<String>()

  override fun observeAll(): Flow<List<Transaction>> = transactions

  override suspend fun getById(id: String): Transaction? =
    transactions.value.firstOrNull { it.id == id }

  override suspend fun save(transaction: Transaction) {
    saved += transaction
    transactions.value =
      transactions.value.filterNot { it.id == transaction.id } + transaction
  }

  override suspend fun delete(id: String) {
    deleted += id
    transactions.value = transactions.value.filterNot { it.id == id }
  }
}
