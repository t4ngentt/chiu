package com.chiu.finance.data.saved

import com.chiu.finance.domain.saved.SavedTransaction
import com.chiu.finance.domain.saved.SavedTransactionRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomSavedTransactionRepository @Inject constructor(private val dao: SavedTransactionDao) :
  SavedTransactionRepository {

  override fun observeAll(): Flow<List<SavedTransaction>> =
    dao.observeAll().map { entities -> entities.map(SavedTransactionEntity::toDomain) }

  override suspend fun getById(id: String): SavedTransaction? = dao.getById(id)?.toDomain()

  override suspend fun save(saved: SavedTransaction) {
    dao.upsert(saved.toEntity())
  }

  override suspend fun delete(id: String) {
    dao.deleteById(id)
  }
}
