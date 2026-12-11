package com.chiu.finance.data.account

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
class AccountDaoTest {

  private lateinit var database: ChiuDatabase
  private lateinit var dao: AccountDao

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database =
      Room.inMemoryDatabaseBuilder(context, ChiuDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    dao = database.accountDao()
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun upsert_then_get_round_trips() = runTest {
    val entity = entity(id = "a", name = "Bank")

    dao.upsert(entity)

    assertEquals(entity, dao.getById("a"))
  }

  @Test
  fun observe_active_excludes_archived_accounts() = runTest {
    dao.upsert(entity(id = "a", name = "Bank"))
    dao.upsert(entity(id = "b", name = "Old", archived = true))

    assertEquals(listOf("a"), dao.observeActive().first().map { it.id })
  }

  @Test
  fun archive_hides_the_account_without_deleting_it() = runTest {
    dao.upsert(entity(id = "a", name = "Bank"))

    dao.archive("a")

    assertEquals(emptyList<String>(), dao.observeActive().first().map { it.id })
    assertEquals("a", dao.getById("a")?.id)
  }

  @Test
  fun active_accounts_are_sorted_by_name() = runTest {
    dao.upsert(entity(id = "b", name = "Zeta"))
    dao.upsert(entity(id = "a", name = "Alpha"))

    assertEquals(listOf("Alpha", "Zeta"), dao.observeActive().first().map { it.name })
  }

  @Test
  fun card_terms_round_trip_through_the_dao() = runTest {
    val entity =
      entity(id = "card", name = "Card").copy(
        statementDayOfMonth = 5,
        paymentDueDayOfMonth = 20,
        minimumDuePercent = 5,
        minimumDueFloorMinorUnits = 50_000,
      )

    dao.upsert(entity)

    assertEquals(entity, dao.getById("card"))
  }

  private fun entity(id: String, name: String, archived: Boolean = false) =
    AccountEntity(
      id = id,
      name = name,
      type = "BANK",
      currencyCode = "INR",
      openingBalanceMinorUnits = 0,
      creditLimitMinorUnits = null,
      archived = archived,
    )
}
