package com.chiu.finance.data.category

import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomCategoryRepository @Inject constructor(private val dao: CategoryDao) :
  CategoryRepository {

  override fun observeAll(): Flow<List<Category>> =
    dao.observeAll().map { entities -> entities.map(CategoryEntity::toDomain) }

  override fun observeActive(): Flow<List<Category>> =
    dao.observeActive().map { entities -> entities.map(CategoryEntity::toDomain) }

  override suspend fun getById(id: String): Category? = dao.getById(id)?.toDomain()

  override suspend fun save(category: Category) {
    dao.upsert(category.toEntity())
  }

  override suspend fun archive(id: String) {
    dao.archive(id)
  }
}
