package com.chiu.finance.data.saved

import androidx.room.withTransaction
import com.chiu.finance.data.ChiuDatabase
import com.chiu.finance.data.tag.SavedTransactionTagDao
import com.chiu.finance.data.tag.SavedTransactionTagEntity
import com.chiu.finance.domain.saved.SavedTransaction
import com.chiu.finance.domain.saved.SavedTransactionRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

@Singleton
class RoomSavedTransactionRepository
@Inject
constructor(
  private val dao: SavedTransactionDao,
  private val tagDao: SavedTransactionTagDao,
  private val database: ChiuDatabase,
) : SavedTransactionRepository {

  override fun observeAll(): Flow<List<SavedTransaction>> =
    combine(dao.observeAll(), tagDao.observeAll()) { rows, links ->
      val tagIdsBySaved = links.groupBy({ it.savedTransactionId }, { it.tagId })
      rows.map { entity -> entity.toDomain(tagIdsBySaved[entity.id].orEmpty()) }
    }

  override suspend fun getById(id: String): SavedTransaction? =
    dao.getById(id)?.toDomain(tagDao.tagIdsFor(id))

  override suspend fun save(saved: SavedTransaction) {
    database.withTransaction {
      dao.upsert(saved.toEntity())
      tagDao.deleteForSaved(saved.id)
      if (saved.tagIds.isNotEmpty()) {
        tagDao.insertAll(saved.tagIds.distinct().map { SavedTransactionTagEntity(saved.id, it) })
      }
    }
  }

  override suspend fun delete(id: String) {
    database.withTransaction {
      tagDao.deleteForSaved(id)
      dao.deleteById(id)
    }
  }
}
