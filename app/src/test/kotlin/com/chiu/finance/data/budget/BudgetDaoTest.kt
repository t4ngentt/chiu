package com.chiu.finance.data.budget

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
class BudgetDaoTest {

  private lateinit var database: ChiuDatabase
  private lateinit var dao: BudgetDao

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database =
      Room.inMemoryDatabaseBuilder(context, ChiuDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    dao = database.budgetDao()
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun a_category_budget_round_trips() = runTest {
    val entity = CategoryBudgetEntity("b1", "food", "INR", 10_000)

    dao.upsertBudget(entity)

    assertEquals(listOf(entity), dao.observeBudgets().first())
  }

  @Test
  fun a_plan_is_upserted_per_currency() = runTest {
    dao.upsertPlan(BudgetPlanEntity("INR", 1_00_000, 20_000))
    dao.upsertPlan(BudgetPlanEntity("INR", 2_00_000, 30_000))

    assertEquals(1, dao.observePlans().first().size)
    assertEquals(2_00_000L, dao.observePlans().first().single().monthlyCapMinorUnits)
  }

  @Test
  fun deleting_a_budget_removes_only_that_row() = runTest {
    dao.upsertBudget(CategoryBudgetEntity("b1", "food", "INR", 10_000))
    dao.upsertBudget(CategoryBudgetEntity("b2", "rent", "INR", 50_000))

    dao.deleteBudget("b1")

    assertEquals(listOf("b2"), dao.observeBudgets().first().map { it.id })
  }
}
