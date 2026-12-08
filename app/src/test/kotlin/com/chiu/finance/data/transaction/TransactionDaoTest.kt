package com.chiu.finance.data.transaction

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
class TransactionDaoTest {

  private lateinit var database: ChiuDatabase
  private lateinit var dao: TransactionDao

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database =
      Room.inMemoryDatabaseBuilder(context, ChiuDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    dao = database.transactionDao()
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun upsert_then_get_round_trips() = runTest {
    val entity = entity(id = "tx", accountId = "bank", day = 10)

    dao.upsert(entity)

    assertEquals(entity, dao.getById("tx"))
  }

  @Test
  fun observe_all_returns_newest_first() = runTest {
    dao.upsert(entity(id = "old", accountId = "bank", day = 1))
    dao.upsert(entity(id = "new", accountId = "bank", day = 20))

    assertEquals(listOf("new", "old"), dao.observeAll().first().map { it.id })
  }

  @Test
  fun observe_for_account_filters_other_accounts() = runTest {
    dao.upsert(entity(id = "a", accountId = "bank", day = 1))
    dao.upsert(entity(id = "b", accountId = "card", day = 2))

    assertEquals(listOf("a"), dao.observeForAccount("bank").first().map { it.id })
  }

  @Test
  fun insert_transfer_writes_both_legs_in_one_call() = runTest {
    dao.insertTransfer(
      entity(id = "out", accountId = "bank", day = 1),
      entity(id = "in", accountId = "cash", day = 1),
    )

    assertEquals(listOf("in", "out"), dao.observeAll().first().map { it.id }.sorted())
  }

  @Test
  fun recent_merchants_are_distinct_and_newest_first() = runTest {
    dao.upsert(entity(id = "a", accountId = "bank", day = 1).copy(merchant = "Cafe"))
    dao.upsert(entity(id = "b", accountId = "bank", day = 2).copy(merchant = "Cafe"))
    dao.upsert(entity(id = "c", accountId = "bank", day = 3).copy(merchant = "Uber"))
    dao.upsert(entity(id = "d", accountId = "bank", day = 4).copy(merchant = "  "))

    assertEquals(listOf("Uber", "Cafe"), dao.observeRecentMerchants().first())
  }

  @Test
  fun update_category_changes_every_selected_row() = runTest {
    dao.upsert(entity(id = "a", accountId = "bank", day = 1))
    dao.upsert(entity(id = "b", accountId = "bank", day = 2))
    dao.upsert(entity(id = "c", accountId = "bank", day = 3))

    dao.updateCategory(listOf("a", "c"), "rent")

    assertEquals("rent", dao.getById("a")?.categoryId)
    assertEquals("food", dao.getById("b")?.categoryId)
    assertEquals("rent", dao.getById("c")?.categoryId)
  }

  @Test
  fun delete_removes_the_transaction() = runTest {
    dao.upsert(entity(id = "tx", accountId = "bank", day = 1))

    dao.deleteById("tx")

    assertNull(dao.getById("tx"))
  }

  private fun entity(id: String, accountId: String, day: Long) =
    TransactionEntity(
      id = id,
      accountId = accountId,
      categoryId = "food",
      amountMinorUnits = 25_000,
      type = "EXPENSE",
      dateEpochDay = day,
      note = null,
      merchant = null,
    )
}
