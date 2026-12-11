package com.chiu.finance.data.tag

import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.domain.tag.TagRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomTagRepository @Inject constructor(private val dao: TagDao) : TagRepository {

  override fun observeAll(): Flow<List<Tag>> =
    dao.observeAll().map { entities -> entities.map(TagEntity::toDomain) }

  override fun observeActive(): Flow<List<Tag>> =
    dao.observeActive().map { entities -> entities.map(TagEntity::toDomain) }

  override fun observeUsageCounts(): Flow<Map<String, Int>> =
    dao.observeUsageCounts().map { rows -> rows.associate { it.tagId to it.usageCount } }

  override suspend fun getById(id: String): Tag? = dao.getById(id)?.toDomain()

  override suspend fun save(tag: Tag) {
    dao.upsert(tag.toEntity())
  }

  override suspend fun archive(id: String) {
    dao.setArchived(id, archived = true)
  }

  override suspend fun restore(id: String) {
    dao.setArchived(id, archived = false)
  }
}

private fun TagEntity.toDomain(): Tag =
  Tag(
    id = id,
    name = name,
    icon = icon,
    color = color,
    archived = archived,
  )

private fun Tag.toEntity(): TagEntity =
  TagEntity(
    id = id,
    name = name,
    icon = icon,
    color = color,
    archived = archived,
  )
