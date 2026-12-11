package com.chiu.finance.testing

import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.domain.tag.TagRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory tag catalog for ViewModel tests. */
class FakeTagRepository(seed: List<Tag> = emptyList()) : TagRepository {

  val tags = MutableStateFlow(seed)
  val counts = MutableStateFlow<Map<String, Int>>(emptyMap())
  val saved = mutableListOf<Tag>()
  val archived = mutableListOf<String>()
  val restored = mutableListOf<String>()

  override fun observeAll(): Flow<List<Tag>> = tags

  override fun observeActive(): Flow<List<Tag>> =
    tags.map { all -> all.filterNot { it.archived } }

  override fun observeUsageCounts(): Flow<Map<String, Int>> = counts

  override suspend fun getById(id: String): Tag? = tags.value.firstOrNull { it.id == id }

  override suspend fun save(tag: Tag) {
    saved += tag
    tags.value = tags.value.filterNot { it.id == tag.id } + tag
  }

  override suspend fun archive(id: String) {
    archived += id
    tags.value = tags.value.map { if (it.id == id) it.copy(archived = true) else it }
  }

  override suspend fun restore(id: String) {
    restored += id
    tags.value = tags.value.map { if (it.id == id) it.copy(archived = false) else it }
  }
}
