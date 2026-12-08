package com.chiu.finance.data.saved

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.chiu.finance.data.ChiuDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SavedTransactionDaoTest {

  private lateinit var database: ChiuDatabase
  private lateinit var dao: SavedTransactionDao

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database =
      Room.inMemoryDatabaseBuilder(context, ChiuDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    dao = database.savedTransactionDao()
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun upsert_then_get_round_trips() = runTest {
    val entity = entity("coffee", "Coffee")

    dao.upsert(entity)

    assertEquals(entity, dao.getById("coffee"))
  }

  @Test
  fun entries_are_sorted_by_order_then_label() = runTest {
    dao.upsert(entity("b", "Tea", sortOrder = 1))
    dao.upsert(entity("a", "Coffee", sortOrder = 1))
    dao.upsert(entity("c", "Rent", sortOrder = 0))

    assertEquals(listOf("c", "a", "b"), dao.observeAll().first().map { it.id })
  }

  @Test
  fun delete_removes_the_template() = runTest {
    dao.upsert(entity("coffee", "Coffee"))

    dao.deleteById("coffee")

    assertNull(dao.getById("coffee"))
  }

  private fun entity(id: String, label: String, sortOrder: Int = 0) =
    SavedTransactionEntity(
      id = id,
      label = label,
      accountId = "cash",
      categoryId = "food",
      amountMinorUnits = 4_000,
      type = "EXPENSE",
      merchant = null,
      note = null,
      sortOrder = sortOrder,
    )
}
