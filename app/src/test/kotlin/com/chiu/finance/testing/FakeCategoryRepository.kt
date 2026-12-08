package com.chiu.finance.testing

import com.chiu.finance.domain.category.Categories
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory category repository seeded with the built-in catalog. */
class FakeCategoryRepository(seed: List<Category> = Categories.all) : CategoryRepository {

  val categories = MutableStateFlow(seed)
  val saved = mutableListOf<Category>()
  val archived = mutableListOf<String>()

  override fun observeAll(): Flow<List<Category>> = categories

  override fun observeActive(): Flow<List<Category>> =
    categories.map { all -> all.filterNot { it.archived } }

  override suspend fun getById(id: String): Category? = categories.value.firstOrNull { it.id == id }

  override suspend fun save(category: Category) {
    saved += category
    categories.value = categories.value.filterNot { it.id == category.id } + category
  }

  override suspend fun archive(id: String) {
    archived += id
    categories.value = categories.value.map { if (it.id == id) it.copy(archived = true) else it }
  }
}
