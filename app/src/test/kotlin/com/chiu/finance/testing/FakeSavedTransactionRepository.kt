package com.chiu.finance.testing

import com.chiu.finance.domain.saved.SavedTransaction
import com.chiu.finance.domain.saved.SavedTransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSavedTransactionRepository : SavedTransactionRepository {

  val templates = MutableStateFlow<List<SavedTransaction>>(emptyList())
  val written = mutableListOf<SavedTransaction>()
  val deleted = mutableListOf<String>()

  override fun observeAll(): Flow<List<SavedTransaction>> = templates

  override suspend fun getById(id: String): SavedTransaction? =
    templates.value.firstOrNull { it.id == id }

  override suspend fun save(saved: SavedTransaction) {
    written += saved
    templates.value = templates.value.filterNot { it.id == saved.id } + saved
  }

  override suspend fun delete(id: String) {
    deleted += id
    templates.value = templates.value.filterNot { it.id == id }
  }
}
