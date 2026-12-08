package com.chiu.finance.data.category

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

  @Query("SELECT * FROM categories ORDER BY kind ASC, sortOrder ASC, name COLLATE NOCASE ASC")
  fun observeAll(): Flow<List<CategoryEntity>>

  @Query(
    "SELECT * FROM categories WHERE archived = 0 " +
      "ORDER BY kind ASC, sortOrder ASC, name COLLATE NOCASE ASC"
  )
  fun observeActive(): Flow<List<CategoryEntity>>

  @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
  suspend fun getById(id: String): CategoryEntity?

  @Upsert suspend fun upsert(entity: CategoryEntity)

  @Upsert suspend fun upsertAll(entities: List<CategoryEntity>)

  @Query("UPDATE categories SET archived = 1 WHERE id = :id")
  suspend fun archive(id: String)
}
