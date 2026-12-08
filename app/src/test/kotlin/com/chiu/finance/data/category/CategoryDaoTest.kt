package com.chiu.finance.data.category

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.chiu.finance.data.ChiuDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CategoryDaoTest {

  private lateinit var database: ChiuDatabase
  private lateinit var dao: CategoryDao

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database =
      Room.inMemoryDatabaseBuilder(context, ChiuDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    dao = database.categoryDao()
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun upsert_then_get_round_trips() = runTest {
    val entity = entity("custom", "Custom", "EXPENSE", sortOrder = 3)

    dao.upsert(entity)

    assertEquals(entity, dao.getById("custom"))
  }

  @Test
  fun observe_active_excludes_archived_categories() = runTest {
    dao.upsert(entity("a", "Food", "EXPENSE", sortOrder = 0))
    dao.upsert(entity("b", "Old", "EXPENSE", sortOrder = 1, archived = true))

    assertEquals(listOf("a"), dao.observeActive().first().map { it.id })
  }

  @Test
  fun archive_keeps_the_row_for_history() = runTest {
    dao.upsert(entity("a", "Food", "EXPENSE", sortOrder = 0))

    dao.archive("a")

    assertEquals(emptyList<String>(), dao.observeActive().first().map { it.id })
    assertEquals("a", dao.getById("a")?.id)
  }

  @Test
  fun categories_are_ordered_by_kind_then_sort_order() = runTest {
    dao.upsert(entity("income", "Salary", "INCOME", sortOrder = 0))
    dao.upsert(entity("second", "Rent", "EXPENSE", sortOrder = 2))
    dao.upsert(entity("first", "Food", "EXPENSE", sortOrder = 1))

    assertEquals(listOf("first", "second", "income"), dao.observeAll().first().map { it.id })
  }

  @Test
  fun upsert_all_seeds_the_catalog() = runTest {
    dao.upsertAll(
      listOf(
        entity("food", "Food", "EXPENSE", sortOrder = 0),
        entity("salary", "Salary", "INCOME", sortOrder = 0),
      )
    )

    assertEquals(2, dao.observeAll().first().size)
  }

  private fun entity(
    id: String,
    name: String,
    kind: String,
    parentId: String? = null,
    sortOrder: Int = 0,
    archived: Boolean = false,
  ) =
    CategoryEntity(
      id = id,
      name = name,
      kind = kind,
      parentId = parentId,
      icon = null,
      color = null,
      sortOrder = sortOrder,
      archived = archived,
    )
}
