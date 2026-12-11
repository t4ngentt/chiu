package com.chiu.finance.data.tag

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

data class TagUsage(val tagId: String, val usageCount: Int)

@Dao
interface TagDao {

  @Query("SELECT * FROM tags ORDER BY archived ASC, name COLLATE NOCASE ASC")
  fun observeAll(): Flow<List<TagEntity>>

  @Query(
    "SELECT * FROM tags WHERE archived = 0 ORDER BY name COLLATE NOCASE ASC"
  )
  fun observeActive(): Flow<List<TagEntity>>

  @Query("SELECT tagId, COUNT(*) AS usageCount FROM transaction_tags GROUP BY tagId")
  fun observeUsageCounts(): Flow<List<TagUsage>>

  @Query("SELECT * FROM tags WHERE id = :id LIMIT 1")
  suspend fun getById(id: String): TagEntity?

  @Upsert suspend fun upsert(entity: TagEntity)

  @Query("UPDATE tags SET archived = :archived WHERE id = :id")
  suspend fun setArchived(id: String, archived: Boolean)
}
