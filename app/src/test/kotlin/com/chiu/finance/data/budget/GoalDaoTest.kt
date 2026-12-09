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
class GoalDaoTest {

  private lateinit var database: ChiuDatabase
  private lateinit var dao: GoalDao

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database =
      Room.inMemoryDatabaseBuilder(context, ChiuDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    dao = database.goalDao()
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun a_goal_round_trips_with_its_date() = runTest {
    val entity = goal("goal", "Emergency", targetEpochDay = 10L)

    dao.upsertGoal(entity)

    assertEquals(listOf(entity), dao.observeGoals().first())
  }

  @Test
  fun archiving_hides_a_goal_from_the_active_list_but_keeps_it() = runTest {
    dao.upsertGoal(goal("goal", "Emergency"))

    dao.archiveGoal("goal")

    assertEquals(emptyList<SavingsGoalEntity>(), dao.observeActiveGoals().first())
    assertEquals(listOf("goal"), dao.observeGoals().first().map { it.id })
  }

  @Test
  fun contributions_are_newest_first() = runTest {
    dao.upsertContribution(contribution("old", 3_000, day = 1))
    dao.upsertContribution(contribution("new", 5_000, day = 9))

    assertEquals(listOf("new", "old"), dao.observeContributions().first().map { it.id })
  }

  private fun goal(id: String, name: String, targetEpochDay: Long? = null) =
    SavingsGoalEntity(
      id = id,
      name = name,
      currencyCode = "INR",
      targetMinorUnits = 1_00_000,
      targetEpochDay = targetEpochDay,
      archived = false,
      sortOrder = 0,
    )

  private fun contribution(id: String, amount: Long, day: Long) =
    GoalContributionEntity(
      id = id,
      goalId = "goal",
      amountMinorUnits = amount,
      dateEpochDay = day,
      note = null,
    )
}
