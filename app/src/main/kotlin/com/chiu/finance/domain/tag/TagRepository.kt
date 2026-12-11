package com.chiu.finance.domain.tag

import kotlinx.coroutines.flow.Flow

/** Persistence boundary for the user-owned tag catalog. */
interface TagRepository {

  fun observeAll(): Flow<List<Tag>>

  fun observeActive(): Flow<List<Tag>>

  /** How many transactions currently carry each tag, keyed by tag id. */
  fun observeUsageCounts(): Flow<Map<String, Int>>

  suspend fun getById(id: String): Tag?

  suspend fun save(tag: Tag)

  suspend fun archive(id: String)

  suspend fun restore(id: String)
}
